# 2026-12-18 r19 实机卡在角色进入游戏：技能目录异常定位与修复

分支：`server-0.5.17-protocol-repair`

## 用户实测现象

用户可以登录、看到角色选择界面；点击进入游戏后卡住。服务端日志显示：

- HTTP `/getVersion`、`/login`、`/recommendServerList`、`/roleList` 均返回 200。
- TCP 收到 `30101` 并返回 `30102`。
- TCP 收到 `30201` 并返回 `30202`。
- TCP 收到 `30207`，角色归属检查 `owned=true`，返回 `30208`、`30209`、`30210`。
- 后续下发背包/属性/货币同步消息。
- 会话随后报错：`IllegalArgumentException: magic.tsv invalid definition sn=1207`，连接断开。
- 断开后客户端另建连接并发出 `30103` 重连；之后出现未实现消息 `30227`、`61368`。

## 代码路径核对

`GameTcpProtocolServer.kt` 的角色登录成功分支在初始化背包、属性和货币后调用：

```kotlin
send(output, SC_GET_MAGIC_INFO, scGetMagicInfo(roleId))
```

技能槽构建路径通过 `magicDef(sn)` 调用 `MagicCatalog.get(context, sn)`。首次访问会加载整个 `magic.tsv`，并对每行执行定义校验。因此日志中的 `sn=1207` 异常发生在角色登录初始化的技能目录阶段；该次会话尚未继续发送后续的技能快照、HUD等级、引导和 `SC_ROLE_ENTER_SCENE (60001)`。这比“地图加载失败”更靠前，是目前首要阻塞点。

## 本轮代码修改

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/MagicCatalog.kt`

- 保留 `maxLevel` 源字段，但不再把 `maxLevel >= level` 作为登录初始化的致命条件。该关系尚未被证明是客户端构造技能快照所必需的约束。
- 对仍然参与技能定义有效性判断的字段保留检查：`sn > 0`、`skillId > 0`、`level > 0`、`requireLevel >= 0`。
- 若这些字段仍有异常，新的异常消息会同时打印 `skillId/level/maxLevel/requireLevel`，便于精确定位，不再只显示SN。

本轮没有猜测性实现 `30227` 或 `61368`，也没有宣称场景进入已经修复。

## 需要验证

1. 等待本次提交对应的 Android build workflow 完成。
2. 安装新构建并重复：账号登录 -> 选择角色 -> 点击进入游戏。
3. 检查是否不再出现 `magic.tsv invalid definition sn=1207`。
4. 检查服务端是否继续发出 `32902`、`30301`、`33902`、`60001`，以及后续客户端是否发送 `60002`。
5. 若仍出现 catalog 异常，使用新增字段值定位真实坏字段；若越过此处，再根据新日志分析下一处阻塞。

## 证据边界

- 这次修改针对日志中明确出现的首个服务端异常。
- 尚无新APK实机验证结果。
- 尚未证明客户端已成功加载场景或进入可操作状态。
- `30227`、`61368` 出现在重连阶段，后续仍需依据客户端请求来源与协议结构处理。
