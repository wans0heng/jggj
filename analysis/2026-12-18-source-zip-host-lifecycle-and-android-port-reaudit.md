# 2026-12-18 — 原始源码 ZIP 与全分支 Android 核心接入复核

本轮以用户重新上传的 `/mnt/data/源码.zip` 为原始服务端源码依据，并结合仓库六个分支的整合基线复核。ZIP 可读取，7044 entries；本轮直接读取了 ZxGame / ZxGateway 的真实文件，而不是只依赖历史摘要。

## 核心结论

Android Host 不能只调用现有 `Program.RunServerCore()`：它是同步、无限运行的桌面式入口，内部启动多个不可取消的长期循环，且数据库/日志/配置路径固定指向 `AppContext.BaseDirectory`。应先抽出可托管的 `GameServerHost` 生命周期，再由 Android `ServerRuntime` 持有并启动/停止它。

## 本轮从源码 ZIP 直接确认

### TCP 与启动顺序 — `源码/ZxGame/Program.cs`

- `RunServerCore()` 同步启动 TCP listener，端口硬编码 14001。
- 启动顺序：读 `s2c_template.txt` → listener.Start → `RoleDb.Init()` / giftcode table → `StartAutoSave()` → SpawnData / QuestData / ProtocolMap / GameConf / RawConf → `StartAdminTool()` → `GatewayHost.Start()` → `Task.Run(AiLoop)` → 无限 `AcceptSocket()`。
- Accept 循环无 CancellationToken；AcceptSocket 阻塞。
- 每个客户端通过 Task.Run(HandleClient) 启动，HandleClient 以阻塞 Socket.Receive 循环读取；停止服务时必须关闭活动 socket 或用可取消异步接收。
- `AiLoop()` 是 while(true) + Task.Delay(500)，无取消令牌。
- `ProcessBuffer()` 的 while(true) 是逐帧消费缓冲区，属于有条件退出的解析循环，不应误判为服务生命周期循环。

### Gateway / Admin — `GatewayHost.cs`, `AdminTool.cs`

- 游戏进程内 Gateway 监听 38880，Task.Run 内 while(true) + AcceptSocket；没有公开 Stop/Dispose 或取消机制。
- AdminTool 默认监听 Loopback:14002，后台 while(true) + AcceptTcpClient；没有公开停止入口。
- Gateway 在独立任务内启动，启动失败会记录异常并降级，不影响 TCP 核心启动；但 Android 需要可配置绑定地址/端口及显式关闭。
- 0.5.x branches 的 Kotlin 测试 Gateway 端口/JSON 行为只能作为客户端协议兼容参考，不能替代正式 GatewayHost。

### 自动存档 — `AutoSave.cs`

- `StartAutoSave()` 每次启动都创建一个新的后台 Task。
- `AutoSaveLoop()` while(true) + Task.Delay(ms)，没有 CancellationToken；重复启动可能产生重复循环。
- 存档扫描在线会话并写 SQLite；关闭时应先停止接入新会话，再停止 AI/自动存档，最后 flush 在线角色数据并关闭 DB。
- 不能简单在 Android Service OnDestroy 同步阻塞调用 StopAsync；需要异步、幂等的 Host StopAsync。

### 数据和资源路径

ZIP 中 C# 文件扫描结果：至少 21 处 `AppContext.BaseDirectory` 使用。关键可写路径：
- `RoleDb.cs`: `zx.db`
- `Program.cs`: `zxgame_console.log`, `s2c_template.txt`
- `GatewayHost.cs` / `ZxGateway/Program.cs`: `gateway_requests.log`
- `GameConf.cs`, `ProtocolMap.cs`, `QuestData.cs`, `RawConf.cs`, `ServerConf.cs`, `SpawnData.cs`: data/config inputs.

Android 不能把所有 BaseDirectory 引用一律替换成 filesDirectory：数据库、日志、备份必须在可写私有目录；打包的 TSV/conf/template 等应从 App assets 或只读 content root 读取。建议注入 `ServerEnvironment`，分别提供 `ContentRoot`、`DataRoot`、`LogRoot`、端口配置。

### SQLite

- `ZxGame.csproj` target net8.0，引用 `Microsoft.Data.Sqlite 9.0.0`，没有在 csproj 声明 Android native sqlite asset。
- `RoleDb.Init()` 建立 `AppContext.BaseDirectory/zx.db` 连接，启用 WAL 和 busy_timeout。
- 必须在 Android arm64 真机验证 Microsoft.Data.Sqlite / SQLitePCLRaw native provider 加载、WAL sidecar、目录权限及重启持久性；当前不能仅凭 net8.0 TargetFramework 宣称兼容。

## 六分支材料如何使用

- `zx-android-server-standalone`: 只作最终 Android Host / UI / 前台 Service 宿主。
- `android-server-port-zx-source`: 客户端协议逆向、角色登录启动顺序、ARM64 wire-format 等证据来源。
- `server-0.5.2-client-test-gateway`: HTTP JSON / TCP 帧 / 角色测试数据库协议夹具。固定 `zx-local-test-ticket` 和自动创建任意 UID 账号仅用于本地测试，不可当正式认证。
- `server-0.5.1-tcp-diagnostic`: TCP 连通性诊断和 framing 测试来源。
- `feature/original-resource-update`: 只选择性移植原版资源更新/资源目录逻辑；该分支整体删除了其他服务文件，不整支合并。
- `main`: 作为主项目历史和版本对照，不覆盖专用 Android Host。

## 建议下一步代码变更（依赖顺序）

1. 新增 `ServerEnvironment`：区分 content/data/log roots、TCP/Gateway/Admin ports、advertised host。
2. 将 `RoleDb.Init(string dbPath)` 和其他配置加载器改为接收路径/环境对象；保留现有默认 overload，避免桌面端回归。
3. 将 `RunServerCore()` 拆成 `StartAsync(ServerEnvironment, CancellationToken)` + `StopAsync`；listener 用 AcceptSocketAsync(token) 或 Stop() 解除阻塞。
4. 把 `AiLoop`、`AutoSaveLoop`、Gateway accept、Admin accept 和 client receive 纳入同一生命周期；Stop 顺序为关闭 listener → 停止新连接 → 关闭客户端 sockets → await worker loops → flush saves → dispose DB/resources。
5. 处理 Scene/Combat/Quest 中延迟 ContinueWith 任务的取消或在执行前验证 session/world generation，避免服务停止后回调写状态。
6. 将 C# `ZxGame`、`ZxProtocol`、`ZxGateway` 纳入 Android .NET MAUI 项目引用，处理 SQLite native assets 和 content assets。
7. Android Service 只调用上述 Host API，不在 UI thread 执行阻塞 Main，也不在 OnDestroy 同步等待网络线程。

## 验证边界

- 本轮完成 ZIP 可读性、源码路径存在性、生命周期循环、监听端口、BaseDirectory 引用扫描及关键方法源码阅读。
- 未修改正式 C# 游戏核心；未运行 dotnet build / Android publish；未进行 Android 真机 SQLite / TCP / Service 生命周期测试。
- 本报告提供真实改造清单；不能据此声称 ServerRuntime 已接入或游戏可登录。
