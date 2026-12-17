# Zx Android 独立服务端：源码导入与 Android 适配审计

日期：2026-12-17
分支：`zx-android-server-standalone`
输入：用户上传的 `源码.zip`（本地审阅；本次没有把压缩包整体上传仓库）

## 1. 本次实际检查范围

压缩包索引共 7,044 个条目，解压后约 555 MB。主要源代码与数据目录：

- `ZxGame`：约 150 个顶层 C# 业务文件；`ZxGame.csproj` 为 `net8.0`，引用 `ZxProtocol` 和 `Microsoft.Data.Sqlite 9.0.0`。
- `ZxProtocol`：约 1,942 个 `Messages` 源文件（另有协议基础文件）；`ZxProtocol.csproj` 为 `net8.0`。
- `ZxGateway`：独立 ASP.NET Core 工程，`net8.0`，引用 `ZxProtocol`。
- `ZxUiShell`：WinForms 管理界面，不能作为 Android UI 工程直接移植。
- `ZxTools`：开发机配置导出工具，不属于 Android 运行时必需组件。
- `ZxGame/data`：约 617 个配置/数据文件，包含 `all_conf`。

数量为 ZIP 条目按路径统计，尚未完成所有 C# 文件逐个编译与运行验证。

## 2. 可复用的业务入口与网络能力

### 游戏服入口

`ZxGame/Program.cs` 提供：

- `Program.RunServerCore()`：初始化游戏数据、协议映射、配置、SQLite、管理端和 Gateway，然后启动 AI 循环并接受 TCP 客户端。
- 游戏 TCP 监听地址为 `IPAddress.Any`，端口硬编码为 `14001`。
- 每个连接通过 `Task.Run(() => HandleClient(sock))` 处理。
- 入口使用同步 `AcceptSocket()` + `while(true)`，当前没有可供 Android Service 正常停止的 CancellationToken/Stop API。
- `HandleClient()` 本身也有持续读取循环，连接退出依赖 socket 关闭/异常，而不是统一宿主取消令牌。

### 后台循环与停止能力

本次进一步核对了这些入口：

| 文件 | 当前实现 | Android 适配要求 |
|---|---|---|
| `Program.cs` | 主监听 `while(true)` + 同步 `AcceptSocket()` | 保存 listener，提供 Start/StopAsync 与取消令牌 |
| `Program.cs` | `Task.Run(AiLoop)` | AI 循环接收令牌，停止时 await 退出 |
| `AutoSave.cs` | `Task.Run(AutoSaveLoop)`，循环持续运行 | 自动存档循环可取消，并在停止前执行最终 flush |
| `GatewayHost.cs` | 后台 Task 内部循环 accept；有局部 listener.Stop() 处理，但没有完整宿主级 await/状态管理 | 暴露 StartAsync/StopAsync，统一跟随主服务生命周期 |
| `HandleClient()` | 每连接单独循环 | 服务停止时关闭所有活动 socket，等待连接任务退出 |

所以 Android Service 不能只启动一个后台线程然后假定系统会替它管理服务端。必须先把游戏服改造成可启动、可停止、可等待退出的宿主。

### Gateway 与管理端

- `ZxGame/GatewayHost.cs`：裸 TCP Listener 实现 HTTP 网关，监听 `0.0.0.0:38880`。
- `ZxGame/AdminTool.cs`：本地管理 HTTP 端点监听 `127.0.0.1:14002`。
- Gateway 与游戏服被 `RunServerCore()` 同进程启动。

Android 端应先保持管理端只绑定 loopback；不得为了远程控制直接暴露无鉴权管理接口。网关对外地址/端口配置需单独审计。

## 3. Android 文件系统适配阻塞项

本次在 ZxGame 运行时代码中找到以下 `AppContext.BaseDirectory` 路径依赖：

| 文件 | 用途 |
|---|---|
| `RoleDb.cs` | SQLite 数据库固定为 `zx.db` |
| `GameConf.cs` | 读取 `data` 配置目录 |
| `ProtocolMap.cs` | 读取 `data/protocol_map.tsv` |
| `QuestData.cs` | 读取任务及奖励 TSV |
| `RawConf.cs` | 读取 `data/all_conf` |
| `SpawnData.cs` | 读取场景刷怪配置 |
| `ServerConf.cs` | 读取 `data/server.json` |
| `Program.cs` | 读 `s2c_template.txt`，写 `zxgame_console.log` |
| `GatewayHost.cs` | 写 `gateway_requests.log` |

Android 应用包内资源不应作为 SQLite、日志和可变配置的写入目录。建议拆分为：

- **只读资源目录**：随 APK 打包的初始配置、协议模板、TSV。
- **私有可写目录**：`files/zx-server/`，存放独立数据库 `zx_game_server.db`、日志、用户配置和运行状态。

需要在 ZxGame 增加统一路径抽象（例如 `ServerPaths`），以 Android Host 提供的数据根目录为准；不可只改数据库路径而遗漏配置、模板与日志路径。

## 4. SQLite 风险

`ZxGame.csproj` 当前引用 `Microsoft.Data.Sqlite 9.0.0`，`RoleDb.Init()` 直接建立连接并初始化表结构。

尚未验证：

- 该依赖组合在目标 .NET for Android 运行时的资产选择与 native SQLite 加载；
- SQLitePCLRaw native provider 在 `arm64-v8a` 真机可加载；
- 数据库文件可写、事务/并发和重启恢复正常。

不能把 Windows 上现有 `zx.db` 复制进新 App 作为初始数据库，也不能沿用旧 Android 测试 App 的数据库。应由新 App 首次启动时在私有目录创建 `zx_game_server.db`。

## 5. 安全清理结果与禁止提交项

压缩包包含 `gateway.pfx`，并含有数据库文件、发布目录、`bin/`、`obj/` 和大量构建产物。

本次仅在本地 ZIP 索引中检查，没有把压缩包整体上传 GitHub。后续导入必须排除：

- `gateway.pfx` 及任何私钥、签名证书、凭据；
- `*.db`、`*.sqlite*`、用户数据、账号数据、运行日志；
- 所有 `bin/`、`obj/`、`publish*/`、`*.pdb`、`*.exe`、`*.dll` 构建输出；
- 开发机绝对路径、临时测试输出和本地密钥。

如果 Gateway 的 TLS 证书是运行必需项，应在 Android App 中设计用户自行导入证书/密钥的安全流程，而不是将 ZIP 中现成 PFX 打包。

## 6. 当前结论与下一步

**可以保留 C# 游戏业务层作为移植起点，但尚未证明能直接编译/运行于 Android。**

下一步顺序：

1. 安全导入 `ZxGame`、`ZxProtocol` 源代码和必要的运行时配置数据，排除敏感与构建产物。
2. 建立 `ServerPaths`，统一数据根目录、只读资源与可写私有目录。
3. 把数据库文件名切换为独立的 `zx_game_server.db`，不触碰旧 App 数据。
4. 重构 TCP/Gateway/AI/自动存档/连接处理为可停止的宿主生命周期。
5. 建立独立 .NET for Android Host（独立包名、版本 0.1.0、前台服务）。
6. 单独解决并验证 SQLite Android arm64 native provider。
7. 通过 CI 构建 APK，再进入设备安装、监听和客户端登录链测试。

## 7. 本轮验证限制

当前执行环境没有安装 `dotnet` SDK（`dotnet: command not found`），因此本轮没有声称完成 C# 编译、Android APK 构建或真机验证。