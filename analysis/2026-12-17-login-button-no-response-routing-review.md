# 2026-12-17 登录按钮无响应：网关链路复核

## 本轮复核范围

分支：`server-0.5.2-client-test-gateway`  
当前测试服务端：`0.5.10`  
目标：解释客户端点击登录后停留在登录界面，不把“HTTP 200”误认为登录完成。

## 已确认的客户端请求链

从客户端网络分析记录可确认：

- 登录 API URL 模板为 `{base}login?serviceId={serviceId}&uid={uid}&version={version}&token={token}`（另有不带 token 的模板）。
- 客户端 `Main.LoadWebFile` 经 `WebTask`、`AssetUtils.Get` 发起 `UnityWebRequest.Get(url)`，因此该路径是 GET。
- 客户端登录成功回调 `OnSCLoginGateway` 会解析 JSON 中的 `ret`、`cdk`、`token`，然后调用 `ServerDataMgr.SetSelectServerData` 和 `PatchHost.GatewayLogin`。
- 已分析的 `OnCSLoginGateway` 会把精确前缀 `https://lb.zxgl.net/game/login` 替换为 `http://127.0.0.1:19011/login`。
- 若客户端配置的 base 已经是 `http://127.0.0.1:8787/game/`，上述精确字符串替换不会命中；但 8787 当前也路由 `/game/login` 等兼容端点。

## 当前服务端代码复核

`ClientGatewayProtocol`：

- 19011 支持短路径 `/login` 等；8787 支持 `/game/*` 别名。
- 只接受 GET/HEAD；客户端已知请求链使用 GET，因此方法不匹配目前不是首要嫌疑。
- 登录响应包含 `ret=0`、`cdk`、`token`、`uid` 等字段，覆盖了已知回调直接读取的核心字段。
- 服务器目录项同时返回 `id`、`serverId`、`sid`，但客户端 native `ParseServerConfig` 的 ID 字段映射仍未完全证明；不能仅凭别名存在认定客户端一定成功解析。
- 网关日志目前只记方法、路径和 HTTP 状态，不记录请求参数键名、服务 ID、版本号、UID 是否为空，也不记录响应 JSON 的字段集合。因此一次 200 还不能说明客户端拿到了可用的登录身份和服务器数据。

`GameTcpProtocolServer`：

- 19012 在收到客户端 TCP 帧后才会记录 `游戏 TCP 接入` 和 `msgId`。
- 若没有 TCP 接入，当前 30101/30102 协议响应与问题无关；不应继续把场景协议当作登录按钮无响应的直接原因。

## 当前最可能的分界点

按客户端调用顺序，必须先确定：

1. 点击登录后是否发出本地 HTTP GET；
2. 实际命中 19011 `/login` 还是 8787 `/game/login`；
3. 响应是否包含非空 token，且客户端回调是否继续调用服务器列表解析；
4. 是否请求 `roleList`、`getARecommendServer`、`recommendServerList` 或 `selectServerList`；
5. 是否最终建立 19012 TCP 连接。

若 1-3 未通过，后续 30101、角色创建和 60001 场景入口不构成当前故障定位重点。

## 尚未证明 / 不可夸大的结论

- 没有当前设备本次点击登录的运行日志，故不能断言请求实际到达了哪个端口。
- 服务端代码返回 200 不等于客户端 JSON 解析成功。
- 之前记录的部分 TCP 消息类来自另一份客户端构建的动态程序集；兼容性报告明确指出它们尚未全部与用户的 `sjkwj.zip` 对齐。TCP 消息 ID 的实现必须保留“待同版本验证”标记。
- 当前没有证据支持修改 127.0.0.1 或 19012 地址；客户端与服务端同设备时，loopback 地址本身正确。

## 下一步的最小验证要求

一次点击登录后，只需读取服务端日志中从点击前到点击后的一段连续记录，按上述五个阶段定位。若只有 19011/8787 的 200 而没有选服请求，下一轮应优先对照客户端 `OnSCLoginGateway` 的完整回调与服务器目录 JSON；若连登录请求都没有，则应转查 SDK 登录按钮及账号回调，暂不修改 TCP 协议。
