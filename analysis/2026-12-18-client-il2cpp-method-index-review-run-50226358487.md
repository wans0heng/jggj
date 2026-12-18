# 2026-12-18 原始客户端 IL2CPP 方法索引复核（Run 50226358487）

## 工作流结果

- Workflow run: [50226358487](https://github.com/wans0heng/jggj/actions/runs/50226358487)
- Job: `analyze-client`
- 结果：completed / success
- APK 下载、配置提取、JADX、IL2CPP dump、协议提取、报告提交均成功。
- 私有分析 artifact 上传步骤为 skipped（workflow 配置为禁用），因此不代表 artifact 已上传。
- 报告已提交到 `server-0.5.17-protocol-repair` 分支。

## 本轮提取产物

- `analysis/client-protocol-message-schemas.txt`：568,410 字符。
- `analysis/client-jadx-relevant.txt`：JADX 相关代码摘录。
- IL2CPP dump 输入规模：dump.cs 21,328,354 bytes；il2cpp.h 41,963,847 bytes；script.json 57,329,182 bytes；stringliteral.json 1,308,870 bytes。

## 已确认的当前 APK 证据

focused method index 成功生成（约 314 行，含标题/统计），包含以下实际方法：

- `GOEGame.NetMod.Connect(ip, port)`、`Send`、`onTcpClientConnected`、`onTcpClientConnectFailed`。
- `GOEGame.TcpClient.Connect`、`WriteBuffer`、`Send`、`DealMessage`、`ReceivePayload`、`setBufferInt`、`getBufferInt`、`BeginRead/EndRead`、`BeginWrite/EndWrite`。
- `GOEGame.TcpClient.InitAllMsgType`。
- `GOEGame.Message.MessageBase.get_MessageID`。
- `GOEGame.Message.MsgParser.Parse(msgid, codedInput)`。
- `Google.ProtocolBuffers.IMessageBase.get_MessageID`。
- `GOEGame.ServerDataMgr.parseServerData`、`parseServerJson`、`ParseServerConfig`、`ParseRecommendConfig`、`ParseMyServerConfig`、`GetSelectServerData` 等。

这些证据能证明当前 APK 包含游戏 TCP 客户端、消息 ID、消息解析器及选服数据管理相关方法。当前方法索引只提供方法名和 native signature，不等于已还原方法体或所有消息字段。

## 仍未提取/不能推断的内容

- 在当前 IL2CPP dump 与 metadata 的定向搜索中，`SCInitRoleDetailData`、`DHuman`、`SCCharacterQuery`、`SCCharacterLogin` 等精确类型名仍未命中。
- `SCInitRoleBaseData` 命中的是 `OnSCInitRoleBaseData` 回调符号，不是消息类声明。
- `DCharacter`、`TcpClient` 的部分普通全文搜索结果有明显误匹配；不能把它们当作协议类型证据。
- 当前 index 没有提取出明确的 `CSCharacterQuery/SCCharacterQuery`、`CSCharacterLogin/SCCharacterLogin` 或 `SCInitRoleDetailData` 的类型字段定义。
- JADX摘录主要命中 Laohu/完美世界平台 SDK 登录回调与 Android 辅助代码；不能将平台 SDK 登录回调误认为游戏 TCP 登录流程。

## 对服务端的影响

本轮不据此修改角色协议。服务端当前角色登录仍按 30207 -> 30209 -> 30210 -> 背包/装备/属性/货币/技能的顺序发送；其中 30210 字段依据现有 C# 服务端源码和历史协议资料，尚未由当前 APK 的精确类型定义独立验证。

下一步应使用已确认的 `MsgParser.Parse`、`MessageBase.get_MessageID`、`TcpClient.InitAllMsgType` 和消息类注册表线索，进一步定位实际消息类型、MessageID映射与序列化/反序列化字段；必要时分析对应 native RVA/汇编。不得将旧版 ILProject 字段定义直接当作当前 APK 的 schema。
