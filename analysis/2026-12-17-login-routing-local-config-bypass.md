# 2026-12-17 登录路由补充：本地 SERVER_LIST_HOST 会绕过 19011

## 本轮确认的配置事实

仓库中的客户端测试包说明文件 `docs/client-server-test-kit-0.5.10/01-client-test/SERVER_LIST_HOST.patch.txt` 指定完整客户端的配置补丁为：

`SERVER_LIST_HOST=http://127.0.0.1:8787/game/`

用户此前提供的 `sjkwj.zip` 分析记录也记载其 config.txt 已指向本机 8787 的 `/game/` 路径。

## 对登录路由的直接影响

客户端 `LoginMod.OnCSLoginGateway` 的 URL 替换规则是把精确字符串：

`https://lb.zxgl.net/game/login`

替换成：

`http://127.0.0.1:19011/login`

当运行时 `SERVER_LIST_HOST` 已经是 `http://127.0.0.1:8787/game/` 时，原 URL 是：

`http://127.0.0.1:8787/game/login?... `

它不包含上述 HTTPS 原始前缀，因此这次字符串替换不会命中。登录请求应走：

`127.0.0.1:8787/game/login`

同样，getVersion、roleList、recommendServerList、getARecommendServer、selectServerList 等服务器列表 API 也以 8787/game 为基础地址。

## 结论与排查优先级调整

- 在使用上述本地 SERVER_LIST_HOST 补丁的客户端中，19011 并不是预期登录请求入口；19011 监听正常也不能证明客户端登录网关被调用。
- 8787 的 `/game/login` 路由才是该配置下首先要观察的登录入口。
- 19011 仅适用于仍使用原始 `https://lb.zxgl.net/game/` 配置、并且客户端代码替换规则实际命中的构建。
- 同设备时 127.0.0.1 仍然正确，无需修改地址或端口。
- 当前最关键的日志是点击登录后是否出现 `HTTP GET /game/login -> 200`，以及随后是否出现 `HTTP GET /game/roleList`、`/game/getARecommendServer`、`/game/recommendServerList`、`/game/selectServerList`。
- 若只有 `/game/login` 而没有任何后续服务器列表请求，应继续追踪登录回调对 JSON 的解析和成功分支；若服务器列表请求出现但无 TCP 接入，则继续核对列表响应的字段映射和选服动作。

## 兼容性边界

`client-local-test-v1` 是从另一份完整客户端构建生成的配置补丁，仓库兼容性说明明确标记为尚未验证与用户的 `sjkwj.zip` 兼容。不得宣称用户安装的客户端已经应用此补丁，也不得将其当成已验证的完整 APK。
