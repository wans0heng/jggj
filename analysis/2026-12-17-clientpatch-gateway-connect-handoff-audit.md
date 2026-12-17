# 2026-12-17 当前 ClientPatch 与 0.5.11 网关路由闭环审计

## 检查来源

- GitHub Actions run 24 artifact：`17073177380`，本轮重新下载并解压。
- 当前 APK 对应的 ClientPatch SHA-256：`17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`。
- 对照反编译文件：`DiagnosticPatch.cs`、`AccountDirectoryClient.cs`、`CharacterSelectionClient.cs`。
- 对照当前服务端分支：`ClientGatewayProtocol.kt`、`GameTcpProtocolServer.kt`。

## 一、当前 APK 实际映射的 ClientPatch 行为

当前 patch_lib bundle 映射到 SHA-256 `17b1635f…bb19b` 的程序集。其入口 `PatchEntry.Initialize()` 安装 `DiagnosticPatch`。本轮在 run 24 artifact 中重新读取对应反编译源码，确认：

1. `OnGatewayLogin(json)` 只调用 `AccountDirectoryClient.OnGatewayLogin(json)`。
2. `AccountDirectoryClient` 仅在 `ret == 0` 且 JSON 含 `uid` 时缓存 gateway UID。
3. `RewriteDirectoryUrl(url)` 只处理 query string 中的 `uid` 参数：若 UID 为空则不修改；若原 URL 的 uid 已有非空值则保持原样；若 uid 缺失或为空则填入缓存 UID。
4. `PrepareCharacterQuery` 与 `ResolveCharacterSelection` 只处理角色列表/角色索引。
5. 当前 `DiagnosticPatch` 没有覆盖 `NetMod.Connect`、`LoginMod.ConnectToServer` 或 TCP socket 地址；也没有把 TCP 端口重定向到其他地址。
6. `OnRoleReady` 仅在 GameState=5、角色已进入场景、HumanID>0、NetStatus=4 且 `Net.Send` 可用时发送诊断消息 65001。

因此当前客户端连接地址仍由原生登录/选服代码决定，不能把 PatchHost 的 UID/query 改写误认为 TCP 地址改写。

## 二、0.5.11 当前 HTTP 路由与客户端 URL 分流匹配

当前客户端 URL 分流（原始 ILProject/metadata 记录）：

| 请求 | 客户端目标 |
|---|---|
| login | 精确替换成功时走 `127.0.0.1:19011/login`；若 config base URL 已是本地 `8787/game/`，未命中原域名替换时由 8787 兼容路由处理 |
| getVersion | 登录模块的重写目标 `127.0.0.1:19011/getVersion`；8787 也提供 `/game/getVersion` 兼容别名 |
| serverMaintenanceInfo | 登录模块的重写目标 `127.0.0.1:19011/serverMaintenanceInfo`；8787 也提供 `/game/serverMaintenanceInfo` 兼容别名 |
| roleList | `SERVER_LIST_HOST` 目录地址，经 PatchHost.DirectoryUrl；当前本地路径为 8787 `/game/roleList` |
| getARecommendServer | 8787 `/game/getARecommendServer` |
| recommendServerList | 8787 `/game/recommendServerList` |
| selectServerList | 8787 `/game/selectServerList` |

当前 `ClientGatewayProtocol.endpoint()` 会把 `/game/` 前缀剥离后统一路由，因此 8787 同时兼容短路径与 `/game/` 路径。19011 网关只处理登录模块指定的短路径。该分流与原客户端配置相容，不应把目录 API 全部改到 19011。

## 三、无角色账号的正常服务器选择路径

当前服务端 `roleList()` 返回空 `roleList[]`。客户端 UI 的既有行为是：没有我的服务器记录时切换到推荐服务器列表。随后 `recommendServerList` 的响应必须提供顶层 `serverLists` 数组，解析器对每个元素调用单服解析路径。

0.5.11 当前实现：
- `roleList`: `ret/errMsg/serverNum/roleList[]`。
- `getARecommendServer`: `ret/server/serverLists[]`。
- `recommendServerList`: `ret/serverLists[]`。
- `selectServerList`: `ret/offset/serverLists[]`。
- 列表条目包含 `sid/id/serverId`、`name/ip/port`、`recommend`、`debug`、`status/serverStatus/serverLoadStatus`、`platform`、白名单/维护/type 候选字段。

这套实现已经覆盖客户端报告中已确认的顶层列表容器和已确认的 `sid/recommend/debug` 键。尚未证明 `getARecommendServer` 的 `server` 单对象在当前 UI 路径中是否必读；因此保留 `server` 与 `serverLists` 双形态是兼容策略，不把它记为客户端必需契约。

## 四、选服到 TCP 的已确认交接

- 当前活动 ClientPatch 不改 TCP 地址。
- 客户端选中的 `ServerData` 对象携带 ip/port。
- `NetMod.Connect(string ip, int port)` RVA `0x12CE18C` 把参数原样交给 `TcpClient.Connect(string ip, int port)` RVA `0xFACC74`。
- `TcpClient.Connect` 保存 IP 到对象 `+0x90`、端口到 `+0x98`，再进入异步连接。
- 成功 socket 回调经过 `NetMod.onTcpClientConnected`（RVA `0x12CE70C`），按上层状态对象的两个回调槽之一分发；成功/失败 socket 委托的 MethodInfo 全局槽映射已分别确认。
- 尚未确认状态对象的具体类型、两个状态回调的订阅者，以及哪个订阅者发送 `CSLogin(30101)`。

## 五、对当前服务端实现的审计结论

本轮没有发现必须立刻修改的已证实 JSON 路由错误。0.5.11 的目录端口/登录端口分流与客户端代码一致；空角色列表引导到推荐服务器列表也符合已恢复的 UI 流程。服务端提供多组兼容别名字段是有意的，不应在缺少运行时键名证据时贸然删减。

目前最大的未闭合点已经从“TCP 连接 IP/端口从哪里来”缩小为“NetMod 成功连接后，上层状态对象的哪个回调订阅者负责发送 CSLogin”。下一步应以该状态对象的 metadata usage / 字段布局为中心，恢复状态值及两个委托的订阅方法；如拿到客户端日志，则用日志确认是否实际到达 TCP 连接及 30101。

## 证据边界

- 本报告基于同构建 ARM64/ClientPatch 静态产物和服务端源码。
- 没有客户端设备侧日志或抓包。
- 不将 APK build/release 成功、HTTP 路由静态正确、TCP listener 已启动，视为真实客户端已连接或已登录。
