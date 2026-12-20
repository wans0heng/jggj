# 2026-12-17 服务器目录响应兼容性复核

## 本轮检查范围

- `ClientGatewayProtocol.kt` 当前 8787/19011 共用的 JSON 响应实现。
- `TestServerService.kt` 中 8787 路由与请求日志。
- `analysis/client-network-findings.md`、`analysis/2026-12-17-login-button-no-response-routing-review.md`。
- 已存档的 IL2CPP 分析结果 `docs/analysis-results/run15/il2cpp-target-methods.txt`。

## 已确认的响应行为

1. 8787 的 `GameResourceHttpServer.route()` 首先检查 `ClientGatewayProtocol.handles(path)`，因此 `/game/login`、`/game/roleList`、`/game/selectServerList` 等别名由同一网关处理。
2. `ClientGatewayProtocol.endpoint()` 只去除开头的 `/game`，不会改变 JSON 结构。
3. 登录响应固定返回 HTTP 200 JSON，包含 `ret=0`、`cdk`、`token`、`uid` 等字段。
4. 服务器列表接口当前返回 `serverLists` 数组；推荐接口同时返回 `serverLists` 数组和单个 `server` 对象。
5. 每个 server entry 目前带有 `id/serverId/sid`、`name`、`ip`、`port`、`recommend`、`status`、`platform`、`whiteliststatus`、`maintenanceNotice`、`type`、`debug/isDebug` 等别名/字段。
6. 服务端请求日志仅记录 HTTP 方法、路径、状态码和耗时，不记录参数是否存在，也不记录响应结构。

## 本轮没有证明的部分

- 已存档的 `client-network-findings.md` 仅确认 ServerData 字段布局和解析函数名称，没有提供 `ParseServerConfig` 的完整反汇编或 JSON 键名映射。
- 当前仓库的 IL2CPP dump 来自另一份 APK；`client-message-schema-compatibility.md` 已明确其消息类型与此前推断不完全匹配，不能拿它替代用户的 `sjkwj.zip`。
- `run15/il2cpp-target-methods.txt` 不是 `ServerDataMgr.ParseServerConfig` 的函数体反汇编，不能据此推断服务器 ID 的真实 JSON key。
- 因此目前无法严谨地说 `id`、`serverId` 或 `sid` 哪一个是客户端真正读取的键，也不能证明列表顶层键一定是 `serverLists`。

## 结论

当前 JSON 是兼容性尝试，不是已验证的原客户端协议。没有足够证据修改字段或发布 0.5.11；盲目替换 ID 键名可能只是制造新的不兼容。

在继续实现前，必须取得与用户 `sjkwj.zip` 同一构建的 `ServerDataMgr.ParseServerConfig`、`ParseRecommendConfig`、`SetSelectServerData` 的真实函数体/字符串交叉引用，或从客户端实际响应解析日志验证。优先从归档中已有的 ARM64 `libil2cpp.so` 和 `global-metadata.dat` 做静态分析，不把另一份 APK 的动态程序集结论混用。

## 当前测试入口优先级

若客户端运行时使用 `SERVER_LIST_HOST=http://127.0.0.1:8787/game/`，优先检查 8787 请求序列：
- `GET /game/login`
- `GET /game/roleList`
- `GET /game/getARecommendServer`
- `GET /game/recommendServerList`
- `GET /game/selectServerList`

只有在选服完成后出现 19012 TCP 接入，才进入下一阶段的游戏 TCP 消息兼容性排查。HTTP 200、列表 JSON 返回或 TCP 端口监听均不等于客户端成功进入游戏。


## 后续指令级校正（2026-12-17）

本报告早期将 `sid` 列为未验证字段。随后对 run 38 artifact 的 `parseServerJson` 函数体复核，确认函数开头从 metadata usage 槽 `0x324B598` 读取 JSON key `sid`，经 JsonData indexer 和整数转换后传入 `GetServerData(id)`，并写入 `ServerData.id`（对象偏移 `+0x10`）。因此 `sid → ServerData.id` 现已确认；本报告该项旧结论以 [sid 指令级确认报告](2026-12-17-parse-server-json-sid-id-confirmation.md) 为准。

`recommend → ServerData.recommend`、`debug → ServerData.isDebug` 也已完成槽位与函数写入路径的交叉确认。其余 `name/ip/port/platform/whitelistStatus/status/maintenanceNotice/type` 等键仍需继续解析 metadata usage 槽，不把字符串池候选直接写成已确认映射。
