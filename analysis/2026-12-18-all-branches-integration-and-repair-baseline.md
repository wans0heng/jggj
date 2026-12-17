# 2026-12-18 — 全分支源码整合审计与修复基线

目标仓库：`wans0heng/jggj`

## 范围与方法

本轮直接读取 GitHub 仓库信息、全部分支 refs、每个分支的 recursive Git tree，并对关键分支执行 compare commits。不是只看当前 `zx-android-server-standalone`。

截至本轮读取，仓库共有 6 个分支：

| 分支 | tip |
|---|---|
| `android-server-port-zx-source` | `70365f3012dd3970e185a7b4d61f5781b94aa53a` |
| `feature/original-resource-update` | `5c7fb7d0d88097df4b4a77d3f3acbd28cf81d2d7` |
| `main` | `0f2c4d7a0812cdf247c719999819d49e14ce3bec` |
| `server-0.5.1-tcp-diagnostic` | `a6c8f8ee159816c9b610e178747d46455a316973` |
| `server-0.5.2-client-test-gateway` | `bcdbcbd1117feb354a13680c13d590868a789029` |
| `zx-android-server-standalone` | `5c66b85638fdc47e17a1cacf9197d074aa0c23d8` |

Tree entry counts returned by GitHub:
- android-server-port-zx-source: 303
- feature/original-resource-update: 19
- main: 111
- server-0.5.1-tcp-diagnostic: 80
- server-0.5.2-client-test-gateway: 302
- zx-android-server-standalone: 173

## 分支关系：不可直接全量合并

GitHub compare 结果：
- main -> android-server-port-zx-source：diverged，port 分支 ahead 391、behind 197。
- android-server-port-zx-source -> server-0.5.2-client-test-gateway：compare 返回 behind 1 / ahead 0（两个 tip 极近，需保留各自文件级证据）。
- server-0.5.2-client-test-gateway -> zx-android-server-standalone：diverged，standalone ahead 322、behind 390。
- main -> feature/original-resource-update：diverged，resource 分支 ahead 57、behind 197。

结论：这些分支不是简单的线性版本升级。全量 merge 会把删除、旧版 UI、不同协议测试实现和 Android Host 混在一起。应按功能挑选文件/提交，逐个核对兼容性，不应把任一分支直接覆盖到目标分支。

## 已识别的功能来源

### 1. 客户端协议和逆向证据
优先从 `android-server-port-zx-source` 与 `server-0.5.2-client-test-gateway` 读取：
- CSLogin 从 ILRuntime LoginMod 到 NetMod.Send / TcpClient.Send 的链路证据。
- ClientPatch 与 HTTP Gateway 端口分流审计。
- 选服 JSON、目录 API、TCP 地址交接的静态证据。
- 30207 -> 30208 -> 30209 -> 30210 -> 60001 的角色登录启动顺序。
- ARM64 DVector3 字段证据及消息 ID 映射。

其中 `server-0.5.2-client-test-gateway` 的 `GameTcpProtocolServer.kt` 是明确标注 test-only 的最小协议测试服务器，不能当成完整游戏核心。

### 2. HTTP 网关和角色数据库
`server-0.5.2-client-test-gateway` 的 `ClientGatewayProtocol.kt` 与 `GameDatabase.kt` 提供可复用的客户端测试协议参考：
- 19011 登录短路径、8787 /game/目录路径的分流。
- 登录 JSON 根节点携带选中服务器字段。
- roleList、recommendServerList、selectServerList 的 JSON 容器形状。
- SQLite accounts / roles / role_state / role_inventory 的测试数据模型。
- 角色查询/登录前 accountId 检查，以及选角时 role ownership 检查。

但该实现用任意客户端 UID 自动创建账号，并返回固定测试票据 `zx-local-test-ticket`；源码注释明确说明不认证平台账号。因此只可作为协议兼容测试夹具，不可提升为生产认证方案。

### 3. 0.5.1 TCP 诊断
`server-0.5.1-tcp-diagnostic` 提供独立 TCP 诊断服务器，可作为帧格式、连接和诊断测试参考；不能代替完整角色/场景服务。

### 4. 原版资源更新
`feature/original-resource-update` 仅有 19 个 tree entries，集中在：
- `OriginalUpdateProtocol.kt`
- `ResourceCatalog.kt`
- `ResourceManagerActivity.kt`
- `AppFileManager.kt`
- `extract-game-control-files.yml`

该分支还删除了主分支中的数据库备份、ServerLog、TestServerService 等多项文件。应只挑选资源更新协议/资源目录功能，不能把该分支整体合并。

### 5. 独立 Android Host
`zx-android-server-standalone` 包含：
- `zx-android-server-app/` C# Android Host、前台服务、路径、日志、备份和 TCP 帧 codec。
- `tests/TcpFrameCodec.Tests/` 帧 codec 测试项目。
- 独立 Host CI workflow。

当前 Host 的 `ServerRuntime.cs` 仍是占位 runtime，未启动真正 ZxGame TCP/Gateway/AI/DB 核心。此分支是目标 App 宿主，不代表完整游戏核心已接入。

## 建议整合基线

不以单一分支作为全部源码权威，采用分层整合：

1. **Android Host 外壳**：保留 `zx-android-server-standalone`。
2. **客户端协议证据**：优先使用 `android-server-port-zx-source` / `server-0.5.2-client-test-gateway` 中较新的分析与测试证据。
3. **资源更新功能**：从 `feature/original-resource-update` 选择性移植，先比较接口和资源目录约定。
4. **TCP诊断与帧测试**：参考 `server-0.5.1-tcp-diagnostic`、`server-0.5.2-client-test-gateway`，保留独立测试端口/协议，不覆盖正式游戏 TCP 端口。
5. **正式游戏核心**：以用户提供的完整 ZxGame/ZxGateway/ZxProtocol 源码为来源，逐项 Android 化后再接入 Host；不能用 Kotlin test server 伪装正式核心。
6. **协议实现**：把客户端已确认的字段、消息顺序、DVector3、JSON根节点等证据落实到正式服务端，并保留 golden packet tests。

## 本轮发现的高风险兼容点

- `GameTcpProtocolServer.kt` 的默认测试角色/测试场景和空场景响应只是协议夹具。
- `ClientGatewayProtocol.kt` 的固定 token 只用于测试，不能作为安全凭据。
- 0.5.2 客户端网关的 19011 与 8787 分工已在客户端静态分析中说明，不应把所有目录 API 强行迁移到登录端口。
- 30210 角色详情 payload 已从早期空响应升级为非空背包夹具；旧报告若称其为空，需要按对应 commit 和版本区分。
- feature/original-resource-update 分支有大量删除，不能整支合并。
- standalone Host 的 ServerRuntime 仍是占位实现，接入真正核心仍是主阻塞。

## 本轮执行边界

本轮完成了全部 6 个分支的 refs/tree 盘点、关键分支 compare、重点协议/网关/数据库源码读取，并形成整合基线。
本轮尚未把不同分支源码合并到正式项目目录，也没有运行 Gradle/.NET 编译或设备端测试。后续每次代码移植都应记录来源分支、源 commit、文件路径、改动理由和验证结果。
