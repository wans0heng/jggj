# C# → Android Kotlin 转换台账

只把有 Kotlin 实现且完成对应验证的文件标为已转换；协议元数据不算转换完成。

| 原始 C# 路径 | Kotlin 路径 | 状态 | 验证证据 |
|---|---|---|---|
| ZxProtocol/Messages/DTransactionRecord.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DTransactionRecord.kt | 已转换 | DTransactionRecordTest：字段、序列化往返、presence、Reset、负 int32、重复字段 |
| ZxProtocol/Messages/DFriendInvite.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DFriendInvite.kt | 已转换 | DFriendInviteTest：字段、序列化往返、Reset、未知 tag 源码语义 |
| ZxProtocol/Messages/DPassenger.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DPassenger.kt | 已转换 | DSceneVehicleTest 间接覆盖嵌套读写 |
| ZxProtocol/Messages/DSceneVehicle.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DSceneVehicle.kt | 已转换 | DSceneVehicleTest：嵌套往返、Reset、未知 tag |
| ZxProtocol/Messages/CSLogin.cs | android-test-server/app/src/main/java/net/zxgl/testserver/CSLogin.kt | 已转换（待CI验证） | 22字段、字段号/类型/默认值/Has标志/Reset/MessageID按原文件迁移 |
| ZxProtocol/Messages/SCLogin.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCLogin.kt | 已转换（待CI验证） | 5字段、字段号/类型/默认值/Has标志/Reset/MessageID按原文件迁移 |
| ZxProtocol/Messages/CSCharacterQuery.cs | android-test-server/app/src/main/java/net/zxgl/testserver/CSCharacterQuery.kt | 已转换（待CI验证） | 空消息、MessageID、空序列化及Reset |
| ZxProtocol/Messages/CSCharacterLogin.cs | android-test-server/app/src/main/java/net/zxgl/testserver/CSCharacterLogin.kt | 已转换（待CI验证） | 必填Id、int64、MessageID、Reset |
| ZxProtocol/Messages/SCCharacterLogin.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCCharacterLogin.kt | 已转换（待CI验证） | 必填Result、字段类型/编号、MessageID、Reset |
| ZxProtocol/AotDataTypes.cs:DIntKeyIntValue | android-test-server/app/src/main/java/net/zxgl/testserver/DIntKeyIntValue.kt | 已实现（待测试/CI） | AOT类型定义位于AotDataTypes.cs而非独立文件；2个int32字段，Reset同时清presence和backing值 |
| ZxProtocol/AotDataTypes.cs:DWearShowPriority | android-test-server/app/src/main/java/net/zxgl/testserver/DWearShowPriority.kt | 已实现（待测试/CI） | 枚举默认值1，保留未知枚举数值；2个枚举字段 |
| ZxProtocol/AotDataTypes.cs:DExteriorColor | android-test-server/app/src/main/java/net/zxgl/testserver/DExteriorColor.kt | 已实现（待测试/CI） | 3字段，colorSns按源码逐项unpacked写入 |
| ZxProtocol/AotDataTypes.cs:DExterior | android-test-server/app/src/main/java/net/zxgl/testserver/DExterior.kt | 已实现（待测试/CI） | 6字段，嵌套颜色数据，嵌套长度边界读取 |
| ZxProtocol/Messages/SCCharacterQuery.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCCharacterQuery.kt | 已实现（待测试/CI） | MessageID 30202、重复DCharacter字段1、嵌套limit、Reset及CharacterProtocolPortTest |
| ZxProtocol/Messages/DCharacter.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DCharacter.kt | 已实现（待测试/CI） | 按DCharacter.cs字段号、类型、嵌套读取、重复字段及Reset行为实现；AotDataTypes.cs中找到此前遗漏的依赖定义 |
| ZxProtocol/Messages/DCharacterDiy.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DCharacterDiy.kt | 已实现（待测试/CI） | 按原文件单字段字符串、presence、Reset和未知tag行为实现 |
| ZxProtocol/Messages/DDressSelect.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DDressSelect.kt | 已实现（待测试/CI） | 按原文件3个int32字段、presence、Reset实现 |
| ZxProtocol/Messages/DEquipInfo.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DEquipInfo.kt | 已实现（待测试/CI） | 按原文件10字段、unpacked/packed int32读取、嵌套DIntKeyIntValue和Reset实现 |
| ZxProtocol/Messages/DExteriorPrioriry.cs | android-test-server/app/src/main/java/net/zxgl/testserver/DExteriorPrioriry.kt | 已实现（待测试/CI） | 保留原始Prioriry拼写；2个int32字段和Reset实现 |
| ZxProtocol/Messages/SCCharacterQuery.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCCharacterQuery.kt | 已实现（待CI验证） | 上方Kotlin实现及CharacterProtocolPortTest覆盖 |

## 本轮迁移批次

追加批次：从AotDataTypes.cs确认DIntKeyIntValue、DWearShowPriority、DExteriorColor、DExterior实际存在，修正了此前“依赖源码缺失”的判断。新增DCharacter、DCharacterDiy、DExteriorPrioriry、DDressSelect、DEquipInfo及上述AOT数据类型的Kotlin实现，并新增CharacterProtocolPortTest覆盖嵌套角色数据、外观、装备属性、重复/packed字段、SCCharacterQuery响应和Reset行为。此批尚未取得CI通过结果，不能标记为验证完成。


本轮新增了CSLogin、SCLogin、CSCharacterQuery、CSCharacterLogin、SCCharacterLogin五个独立Kotlin类，并添加LoginMessagePortTest。类实现包含MessageID、字段访问器与Has标志、默认值、Reset保留backing value、wire读写和必填字段规则。C#原始MergeFrom的switch无default行为按原样保留（未知tag只消费tag，不主动skip payload）。

验证状态：Android Test Server CI run 68（50355763222）正在执行；尚未报告通过，因此上述五项仍标记为待CI验证。APK构建工作流不是本轮迁移的验收依据。

| ZxProtocol/Messages/CSCharacterCreate.cs | android-test-server/app/src/main/java/net/zxgl/testserver/CSCharacterCreate.kt | 已实现（待CI验证） | 5字段、嵌套DCharacterDiy、MessageID 30203、presence与Reset |
| ZxProtocol/Messages/SCCharacterCreate.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCCharacterCreate.kt | 已实现（待CI验证） | 必填Result、可选DCharacter、MessageID 30204及嵌套长度边界 |
| ZxProtocol/Messages/CSCharacterDelete.cs | android-test-server/app/src/main/java/net/zxgl/testserver/CSCharacterDelete.kt | 已实现（待CI验证） | 必填int64 Id、MessageID 30205、Reset |
| ZxProtocol/Messages/SCCharacterDelete.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCCharacterDelete.kt | 已实现（待CI验证） | 必填Result、int64 Id/SurviveTime、MessageID 30206 |
| ZxProtocol/Messages/CSCharacterDeleteCancel.cs | android-test-server/app/src/main/java/net/zxgl/testserver/CSCharacterDeleteCancel.kt | 已实现（待CI验证） | 可选int64 RoleId、MessageID 30225 |
| ZxProtocol/Messages/SCCharacterDeleteCancel.cs | android-test-server/app/src/main/java/net/zxgl/testserver/SCCharacterDeleteCancel.kt | 已实现（待CI验证） | 可选int64 RoleId与int32 Result、MessageID 30226 |

## 本轮新增批次（角色创建/删除）
直接依据原始C#文件 CSCharacterCreate.cs、SCCharacterCreate.cs、CSCharacterDelete.cs、SCCharacterDelete.cs、CSCharacterDeleteCancel.cs、SCCharacterDeleteCancel.cs 实现6个Kotlin类；新增 CharacterLifecycleProtocolPortTest 覆盖嵌套DIY/角色数据、必填字段、int64大数、MessageID、序列化往返和Reset。所有项目等待CI实际执行后再更新为验证通过。


### 2026-12-19 验证更正：重复 int32 列表

对照原始 `ZxProtocol/ProtoRuntime/CodedInputStream.cs` 的 `ReadInt32Array`、`ZxProtocol/ProtoRuntime/CodedOutputStream.cs` 的 `WriteInt32Array`，以及 `ZxProtocol/Messages/DEquipInfo.cs`、`DCharacter.cs` 的 `MergeFrom`：原实现每次遇到 unpacked 重复字段都会重新 new 列表，因此多次 unpacked occurrence 最终只保留最后一个值；单个 packed occurrence 则读取完整列表。此前 `CharacterProtocolPortTest` 对 unpacked 数据要求累积全部元素，测试断言与原始 C# 不符。已在 commit `87271fce0a3bf462db39fdb9e40c7981d64780d9` 修正测试期望，并增加 DEquipInfo packed 输入验证；未修改协议实现。当前该修正尚未取得新的 CI 运行结果，不能标记为验证通过。


### 2026-12-19 角色嵌套往返测试长度断言更正

已检查本地原始 C# 文件：`ZxProtocol/ProtoRuntime/CodedOutputStream.cs` 的 `WriteInt32Array` 对每个元素分别调用 `WriteInt32`（unpacked）；`ZxProtocol/ProtoRuntime/CodedInputStream.cs` 的 `ReadInt32Array` 对每次字段读取追加到传入集合；`ZxProtocol/Messages/DCharacter.cs` 与 `DEquipInfo.cs` 在每次重复字段 occurrence 前重新创建 List。因此解析多个 unpacked occurrence 后只保留最后一个元素是源代码的既有行为。Kotlin 测试此前错误地要求 parse 后 serializedSize 等于原始输入长度。已在 commit `2859a060834a973e3a1c0100adfa132b13978bb1` 改为验证解析对象的 `serializedSize` 等于其重新编码长度，并验证因原始 C# 列表替换语义导致重新编码长度小于原输入。该测试修改等待 CI 验证；没有改动协议实现。


## 2026-12-19 自检：服务端自身代码的转换覆盖范围

本次不再只按 Kotlin 文件名统计协议类，而是对照原始解决方案的项目结构检查逻辑归属：

- 原始 `ZxGame` 目录有 150 个顶层 C# 源文件；Android 测试服没有按这 150 个文件逐个建立同名 Kotlin 文件，因此不能把当前测试服称为完整 ZxGame 移植。
- 已找到的核心逻辑对应关系（属于合并式移植，不代表每个原方法都已逐项验收）：
  - `ZxGame/Login.cs`、`Scene.cs`、`MoveState.cs`、`Combat.cs` 的部分登录、角色、场景、移动和战斗路径集中在 `GameTcpProtocolServer.kt`。
  - `ZxGame/RoleDb.cs` 的账号/角色、背包、装备、货币、任务、位置和技能数据由 `GameDatabase.kt` 承担。
  - `ZxGame/SpawnData.cs`、`GameConf.cs` 的部分场景刷新与配置读取由资源 assets 及各 Catalog 类承担。
  - `ZxGame/Net.cs` 的 TCP 帧和 protobuf 编解码由 `GameTcpProtocolServer.kt`、`ProtoWireRuntime.kt` 等承担。
  - `ZxGateway` 的部分本地网关接口由 `ClientGatewayProtocol.kt` 承担。
- 明确仍未完成的范围：原始 ZxGame 其他玩法域的大量逻辑；RoleDb 中礼品码管理/兑换及部分管理功能；原始 ProtocolMap 的通用协议映射处理；C# `MessageBase.cs` / `ICodedStreams.cs` 的独立公共契约层尚未逐项迁成 Kotlin 接口。协议元数据 `SourceProtocolContract.kt` 仅是描述，不算这些功能的转换。
- 因此本项目当前定位仍是 Android 测试服的部分移植，不是 150 个 ZxGame 文件的完整替代。后续按现有登录、选区、角色登录、场景、移动和怪物链路所需依赖优先补齐，不机械搬运无关玩法模块。

### 自检修正：重复字段语义测试

重新逐行核对 `AotDataTypes.cs` 后确认：`DExteriorColor.MergeFrom` 对字段 2 是向既有列表 `Add`，因此 [11,12] 应完整保留；此前测试错误地把它套用了 `DCharacter`/`DEquipInfo` 每次 occurrence 重建列表的行为。另，角色图测试在解析后仍错误要求原始字节长度相等。已在 commit `72b3eb77281e6feacc503a11a2be72fe48bcf3e7` 修正这两处断言：DExteriorColor 按源代码累积；DCharacter/DEquipInfo 验证解析后列表替换导致重新编码长度变短。验证结果：CI run 50362618900 在 commit `72b3eb77281e6feacc503a11a2be72fe48bcf3e7` 上通过，协议静态检查、protobuf runtime unit tests 和 debug APK 构建步骤全部成功；Build Android Test Server App run 50362618875 也成功。


## 2026-12-19 自检补转：通用协议应答映射

- 原始 C#：`ZxGame/ProtocolMap.cs`
- 原始数据：`ZxGame/data/protocol_map.tsv`（501 行，含表头/注释，随源码原样压缩保存）
- Kotlin：`android-test-server/app/src/main/java/net/zxgl/testserver/ProtocolReplyMap.kt`
- Android 数据：`android-test-server/app/src/main/assets/data/protocol_map.tsv.gz.b64`
- 测试：`android-test-server/app/src/test/java/net/zxgl/testserver/ProtocolReplyMapTest.kt`
- 转换内容：加载 C# 协议映射、解析十进制消息号和十六进制默认体、保留重复键后值覆盖、按映射应答、未映射请求不回包、首包日志、请求计数、`ZX_GENERIC_OFF=1` 禁用开关和停止时统计。
- 已接入 `GameTcpProtocolServer.start()` 初始化，并在未知消息分支使用映射结果；已有明确业务处理的消息仍优先走原有处理分支，不会被通用应答覆盖。
- 依据：逐段对照 `ZxGame/ProtocolMap.cs` 的 `LoadProtocolMap`、`GenericReply`、`DumpProtocolStats`，以及 `Program.cs` 的启动加载和 default 分发路径。
- 状态：Kotlin 实现、原始映射数据和单元测试已提交；新一轮 GitHub Actions 正在排队，等待编译和测试结果。


### 2026-12-19 自检修正：ProtocolReplyMap 非法十六进制行

- 自检发现 ProtocolReplyMap.parseTsv 对奇数长度十六进制字段错误地接受为空响应体；对非十六进制字符则直接抛出 NumberFormatException，与现有测试定义的无效映射行跳过规则不一致。
- 已修正为：空字段表示合法空响应体；非空字段必须为偶数长度且全部为十六进制字符，否则跳过该行。
- Kotlin：android-test-server/app/src/main/java/net/zxgl/testserver/ProtocolReplyMap.kt
- 对应测试：ProtocolReplyMapTest.rejectsOddOrNonHexDefaultBodies、skipsInvalidIdsAndLastDuplicateWinsLikeSourceDictionary。
- 提交：8ceaf00918eb8da304899e38bc8e1128974f6ff2。
- 状态：等待最新 CI；此修正只处理映射文件解析，不改动游戏登录、场景、移动和战斗处理逻辑。


## 2026-12-19 源码恢复后：任务奖励经验路径对照

本轮重新读取用户上传的源码归档，直接对照以下原始文件：
- `ZxGame/Quest.cs`：`HandleSubmitQuest`、`DoSubmit`、`GrantQuestReward`。
- `ZxGame/Combat.cs`：`AddExp`。
- `ZxGame/Build60001.cs`：`BuildSCRefreshCurrencyExp`。
- `ZxGame/QuestData.cs`：任务奖励配置读取。

发现并修正两处行为差异：
1. 原版任务经验奖励调用 `AddExp`，经验条同步使用 30344（key=1104、当前经验值、changeExp），同时发送 61307；升级时还发送 30301、61306、61351、60013 并更新角色等级/血量/属性。Kotlin 原先把任务经验当普通货币增量入账，未执行等级升级流程。现已抽取共用 `grantExperience`，供击杀奖励和任务奖励调用，按现有击杀升级路径同步数据库与协议。
2. 原版 `GrantQuestReward` 对配置经验 `Exp <= 0`（包括显式 0）使用 `30 + level * 20` 兜底；Kotlin 原先只有奖励缺失时才兜底。现新增 `questExperienceReward` 并覆盖 null、0、负数及正数配置。

同时，原版 `HandleSubmitQuest` 只校验请求任务是否为当前任务，不额外要求状态必须为 FINISHED 或进度达到 Need；Kotlin 原先增加了这两项拒绝条件。现已按原版校验范围调整。

相关 Kotlin：
- `GameTcpProtocolServer.kt`：共用经验升级/同步路径、任务提交校验与奖励发放。
- `QuestCatalog.kt`：`questExperienceReward`。
- 测试：`QuestRewardPortTest`（经验奖励为 null/0/负数时的源代码兜底及正数保留）。

提交：`4b4b06dd194dd33a73b653195d138f0b9289ca4a`、`31d21cb4b6fca283452f9ddbdb311cfbe78c578e`、`002a20fc8bcf8501cc53926b4ee8fb21fc1f1e96`、`017edafada10835a3ccaa3e38e62caa5e43216b3`。
状态：代码及测试已提交；最新 CI run 50365863355 与 APK build run 50365863404 正在执行，尚未验收通过。

### 本轮确认的剩余任务域差异
- 原始 `ZxGame/data/quests.tsv` 有 392 条任务，`quest_rewards.tsv` 有 659 条奖励记录；当前 Kotlin `QuestCatalog.kt` 仅含 11 条开篇任务。当前任务数据覆盖不能标为完整。
- 原始 `Quest.cs` 在目标完成后延迟 600ms 重发 FINISHED 状态，并在目标类型为 1 时再延迟 400ms 自动提交/接续。Kotlin 已新增相同的延迟重发与 NPC 目标自动提交路径，提交前会重新读取数据库并确认任务仍处于同一 FINISHED 状态。
- 以上两项继续保持未完成，不以本轮经验奖励修正替代整体任务系统转换。


### 2026-12-19 任务完成时序补转

- 原始依据：`ZxGame/Quest.cs:QuestAdvance`，完成目标后立即发送 FINISHED；延迟 600ms 再次发送；仅 `GoalType == 1` 时再等待 400ms，在角色仍停留于同一 FINISHED 任务时调用 `DoSubmit`。
- Kotlin：`GameTcpProtocolServer.kt` 新增 `scheduleQuestCompletion`，通过 `advanceQuest` 完成回调触发；异步阶段重新读取任务状态，避免玩家已手动提交/切换任务后重复发奖。
- NPC 对话与 CSFinishQuestGoal、击杀目标完成路径均接入 FINISHED 重发；仅 NPC 对话目标自动提交，与 C# 条件一致。
- 提交：`54871d4d80b7e223d289112cc331909ae6b7f8fb`。
- 状态：等待 CI 和 APK build；未做真实客户端回归。


## 2026-12-19：完整任务配置与奖励数据接入

原始依据：
- `ZxGame/QuestData.cs`：任务字段、`Need` 计算规则、`FirstMain` 排序、`NextOf` 主线链构建、奖励字典读取。
- `ZxGame/data/quests.tsv`：392 条任务配置（187 条主线、205 条支线）。
- `ZxGame/data/quest_rewards.tsv`：659 条奖励配置，521 个物品奖励引用。
- `ZxGame/data/items.tsv`：奖励物品品质与叠加上限；对原始物品表中不存在的奖励物品，按 C# `GiveItem` 的缺省值 quality=0、overlap=999 处理。

本轮修改：
- 新增 Android assets：`data/quests.tsv.gz.b64`、`data/quest_rewards.tsv.gz.b64`，内容为原始 TSV 的 gzip+Base64 资源。
- 重写 `QuestCatalog.kt`：启动时读取完整数据，保留 questSn/name/type/preQuest/goalSn/goalType/goalNum/npcSn/monSn/killCount/rewardSn/priority；奖励解析 exp/copper/items；奖励物品的 quality/overlap 与 C# `GiveItem` 对齐。
- 按原版字典行为构建索引：`bySn` 后值覆盖、`nextByPre` 只保留第一个主线子任务、`FirstMain` 按 priority 再按 sn 排序。
- `Need` 规则严格按原版：仅 `GoalType == 2` 使用 `max(1, KillCount)`，其它类型为 1。
- `GameTcpProtocolServer.start()` 在打开 TCP 监听前加载任务资源，资源缺失/行数不符时 fail-fast，避免空任务表运行。
- 新增 `QuestCatalogTest` 覆盖任务字段、击杀目标 Need、奖励字段和物品元数据。

数据核验：
- 392 条 questSn 均唯一；659 条 reward questSn 均唯一。
- 15 种 GoalType 存在。当前服务端对 NPC 对话（1）、击杀（2）有专门事件路径；其它 GoalType 可通过通用 CSFinishQuestGoal 入口推进，但尚未证明其所有客户端触发方式都已复刻。
- 奖励配置有 34 种不同物品，其中 30 种在 items.tsv 找到元数据；其余 4 种按原版缺省物品元数据处理。

相关提交：
- 数据资源：`ba59b61e223b6c1daca7e4f5b41f78978ea16dc7`（随后已将资源存储形式修正为 Base64 文本）。
- 完整任务目录：`9a7d28ebd2dd4de6a087eed09504fc1d622f6c23`。
- 解析索引修正：`28363c2d991883f4b6a8c702af430c8ec98c30e3`。
- 解析测试：`cf4c82d0bf246232ae916c08f940f4d45a968654`。
- 服务启动加载：`1ef6c9448a4cab730be6de516a69d32bd664f7d4`。

状态：代码、资源、测试均已提交；最新 CI run 50367776629 与签名 APK build run 50367776803 正在执行。尚未获得该提交的通过结果，也尚未做真实游戏客户端任务链回归。

## RoleDb / 管理工具审计（待移植）

原始 `ZxGame/RoleDb.cs` 还包含全局角色列表、按 UID 列表、角色改名、删除保护期清理、礼品码表初始化/批量生成/列表/禁用/核销；`ZxGame/AdminTool.cs` 暴露相应管理 API。当前 Kotlin `GameDatabase.kt` 已有账号内角色列表、创建/删除标记/取消/到期清理、登录状态和角色数据等基础能力，但未发现 giftcodes 表、礼品码管理 API 或完整的 AdminTool 管理端点；角色改名与全局 UID 维度列表也未证明等价。此域继续标记为未完成，不将角色登录/删除实现误记为 RoleDb 全量移植。


### 2026-12-19：RoleDb 礼品码持久化层移植

- 原始依据：`ZxGame/RoleDb.cs` 的 `InitGiftCodeTable`、`GcGenerate`、`GcList`、`GcDisable`、`GcRedeem`；`ZxGame/AdminTool.cs` 的礼品码管理路由与请求/响应字段。
- Kotlin：`android-test-server/app/src/main/java/net/zxgl/testserver/GameDatabase.kt`。
- 新增 `giftcodes` 表及数据库版本 11 迁移；保留 card、created_at、expire_at、disabled、used_by、used_at、note 字段与默认值。
- 新增礼品码生成、列表、禁用、单次核销方法：生成数量限制 1..500、有效天数限制 1..365、ZX+12位大写十六进制样式；列表限制 1..500 并按 created_at 倒序；核销检查不存在、禁用、已使用、过期，并写入使用角色与时间。
- 新旧数据库均有建表路径：新库在 onCreate 建表，旧库通过 10→11 onUpgrade 建表；保留已有角色数据。
- 提交：`d40a8260a0144b3c4af4be8dc401b5a37967106c`。
- 验证状态：代码已提交，等待 GitHub CI 编译/测试。当前工程只有本地 JUnit 依赖，没有 Android SQLite 测试运行环境，因此本批尚无数据库行为单元测试证据。
- 范围说明：本次只移植 RoleDb 礼品码存储/操作层；AdminTool 的 HTTP 路由与 JSON 管理端点尚未移植，客户端礼品码兑换协议也未在原始 AdminTool 注释中实现（原版注明由 GM 代核销）。


### 2026-12-19：Android 本地礼包码管理页面

- 新增 `GiftCodeManagerActivity.kt`：独立礼包码中心页面，采用卡片式布局、状态标签与筛选。
- 页面功能：输入数量/有效天数/备注并生成；生成后展示卡号并支持批量复制；列表查看有效期、备注和使用角色 ID；支持复制单个卡号、二次确认后禁用。
- 主页面新增“礼包码管理”入口；Manifest 注册为 `exported=false` 的内部 Activity。
- 数据读写复用 `GameDatabase.generateGiftCodes/listGiftCodes/disableGiftCode`，没有开放 HTTP 管理接口。
- 提交：`0f4a865f70ff4423ad6588abab756f912f9a6bf9`（页面）、`680f0917426b99e54df088e427370521d7323103`（主页入口）、`685b2a6f39f4f7fee9b5d44a03afa07ac13bba1b`（Manifest）。
- 验证状态：代码已提交；最新 Android CI 与签名 APK 构建正在排队/执行，尚未以成功构建作为验收结论。未做真机 UI 回归。
- 范围说明：当前页面提供生成、列表、复制、禁用；核销仍由游戏服务端业务流程/GM流程完成，尚未接入礼包奖励发放。


### 2026-12-19：礼包码页面编译修复与数据库管理 UI 第一版

- CI 日志定位到此前测试与 APK 构建失败的共同原因：`GiftCodeManagerActivity.kt:56` 使用了 Android `EditText.singleLine` 不存在的 Kotlin 属性，报错 `Unresolved reference 'singleLine'`。改为调用 `setSingleLine(true)`。
- 新增 `DatabaseManagerActivity.kt`，作为独立页面由主 UI 进入，并提供返回主 UI 入口。
- 数据库页显示真实数据库文件大小、数据库版本、表数量；按实际 `GameDatabase.kt` schema 提供 11 张表的记录数量与表选择。
- 数据浏览采用表名白名单，只读查询，每张表最多显示 100 条；BLOB 仅显示字节数，不把二进制内容转成文本。
- 新增通过 Android 系统文件选择器导出备份；导出前执行 WAL checkpoint(TRUNCATE)，关闭数据库后复制主数据库文件，完成后重新打开数据库。
- Manifest 注册 `DatabaseManagerActivity` 为 `exported=false`；主 UI 新增“数据库管理”入口。
- 安全边界：本版暂不开放任意 SQL、记录编辑/删除或数据库恢复，避免未经校验破坏账号/角色数据；恢复功能待加入结构校验、完整性检查与二次确认。
- 提交：礼包码编译修复 `7159f0f6cef6a68c20bbff38f1135339f29a08e2`；数据库页面 `db8464ddd9f68b6fd7ff62234b24513ebf009c6e`；主页入口 `d2b634376db0c0830eefb95de1e7c03d9820b742`；Manifest `8c7445e4dd9a370c6901f8b0b98384deba52a50e`。
- 验证状态：以上代码已提交 GitHub；尚待新一轮 CI 与 APK 构建结果，未宣称编译通过或真机验证完成。


## 账号与角色管理页面

- 新增 `AccountRoleManagerActivity.kt`，作为账号与角色共用的独立管理页面；主页面增加入口，Manifest 注册为 `exported=false`。
- 当前支持按客户端 UID 查询本地账号、查看账号 ID、关联角色数量、角色 ID/名称/等级/职业/区服和删除保护截止时间。
- 页面采用只读查询；改名、删除、账号状态修改暂不开放，需先逐项核对原版 C# 业务规则与客户端交互，避免破坏存档。
- 本页面读取现有 `GameDatabase.findAccount/listRoles`，不新增账号注册或密码认证行为。
- 本次代码已提交，等待 CI 编译和单元测试验证；未进行真机 UI 验证。


## 玩家网页注册（首版）

- 新增 `RegistrationWeb.kt`：提供 `GET /register` 注册页面和 `POST /api/register` 注册接口，运行于现有资源 HTTP 服务 8787。
- 主页面新增“玩家账号注册网页”入口；服务未启动时提示先启动服务。
- 数据库 schema 升至 v12：为 accounts 增加 `web_username`、`password_salt`、`password_hash`，旧账号数据通过显式迁移保留。
- 密码使用 PBKDF2-HMAC-SHA256（160,000轮、随机盐、256位摘要）保存，不存明文密码；账号名限4-24位字母/数字/下划线，密码限8-72位。
- 注册创建本地账号记录。**当前仍未将网页账号与客户端 SDK 返回的 uid/token 认证链路打通**；不能据此宣称注册后已可直接进入游戏。需继续确认客户端实际登录身份来源并实现安全绑定。
- 注册页明确提示当前 HTTP 仅适合可信私人局域网测试，禁止重复使用其他网站密码；正式公网部署前必须提供 HTTPS、速率限制和账号验证机制。
- 本次改动等待 Android CI 编译/测试；尚未进行设备浏览器实测。


### 2026-12-19：账号角色页编译修复与数据库版本显示同步

- 最新 CI run 50373479445 的失败点并非 protobuf 测试断言：Kotlin 编译器报 AccountRoleManagerActivity.kt:60 Unresolved reference 'singleLine'，导致单元测试任务在编译阶段失败，APK 构建步骤被跳过。
- 已将账号与角色页面的 EditText 配置由不存在的 singleLine 属性改为 Android API setSingleLine(true)。
- 同步修正 DatabaseManagerActivity.kt 中硬编码的数据库版本显示：schema 已升级至 v12，页面原先仍显示 v11，现更新为 v12；表数量仍为 11（新增的是列，不是表）。
- 修复提交：6529d240fb4bb5d32062531b8c4c45921361f320；版本显示提交：0169d7eb8322616522616ab9cefaac6a0315ad14。
- 状态：代码已推送，等待这两个新提交触发的 CI 与 APK 构建；未宣称构建成功或真机验证完成。

 
### CSLogin UID/Token 解析移植（2026-12-19）
 
- 对照原始 C# `ZxGame/Login.cs` 的 `HandleCSLogin`：字段 3 为 UID，字段 4 为 Token；其余字段按 protobuf wire type 0/1/2/5 跳过。原始 C# 仅解析 Token，没有验证 Token。
- 新增 `CSLoginIdentity.kt`，使用已有 wire runtime 解码完整字段，保留 UID 默认 guest、忽略空 UID、读取 Token、跳过未知字段；日志只记录 token 是否存在，不记录 token 内容。
- TCP 30101 handler 改为调用该解析器，账号建档行为不变；没有伪造密码认证或 token 校验。
- 新增测试覆盖未知 wire type、UID/Token 读取、重复 UID、空包默认 guest。
- 状态：代码已提交，等待 CI；尚未真机验证。


### 2026-12-19：CSLogin UID/Token 解析转义修复

- CI run 50374427938 的协议静态检查通过，但 Kotlin 编译在 CSLoginIdentity.kt:20 失败，原因是 tab 字符判断误写成双反斜杠转义；签名 APK workflow 同样在编译阶段失败，未生成 APK。
- 已修正为 Kotlin 字符常量 '\\t'（源码中为单反斜杠加 t），只允许 tab 作为控制字符例外，与注释和原始 C# TryUtf8 规则一致。
- 修复提交：ed8e2fd9cc6029766ad940bacf7014b1f9f5f2b2。
- 状态：修复已推送；截至本记录，尚未取得该修复提交对应的 CI 运行结果，不能标记为编译或测试通过。


### 2026-12-19：CSLogin 未知字段测试样本修正

- 签名 APK workflow run 50374735642 已成功：永久签名 APK 编译和 private test release 发布步骤均通过。
- Android CI run 50374735690 的 Kotlin 编译和协议静态检查通过，但 67 项单元测试中 1 项失败。失败原因为新增测试把长度为 6 的 token 字符串 ticket 写成长度 5，最后一个字节 t 被误解析为新字段 tag；同时 fixed32 样本字段号与注释不一致。
- 已修正为字段 33 wire type 5，并把 token 长度改为 6。测试修复提交：4e5d93f646c1f34f63760bc5434a052c2cba5e3c。
- 状态：等待该提交触发的 CI 重跑；APK 编译已在前一提交成功，但单元测试尚未全绿。


### 2026-12-19：角色查询行为与原始 C# 对齐

- 原始依据：`ZxGame/Login.cs` 的 `HandleCharQuery` 只执行到期删除清理、`RoleDb.ListByUid(sess.Uid)`，随后返回 `30202`；不会在查询时自动创建默认角色。
- Kotlin 自检发现 `CS_CHARACTER_QUERY` 在列出角色前调用 `database.ensureDefaultRole(accountId)`，会让新账号在尚未创建角色时被自动塞入“测试角色”，与 C# 行为不一致，也会掩盖客户端真实角色创建流程。
- 已移除查询时自动建角调用；现在只清理到期删除角色并返回账号已有角色列表。保留 `ensureDefaultRole` 方法本身，避免无关删除数据库兼容代码，但游戏登录路径不再调用它。
- 修改提交：`81817c4d814f2c7344d0dcf55172a83173ea1871`。
- 状态：已推送，等待新 CI 和签名 APK 构建；未进行真实客户端角色创建/查询回归。

- 后续验证：Android CI run `50375585957` 全部步骤成功（协议静态检查、Protobuf 单元测试、Debug APK 构建与校验和上传）；正式签名 APK run `50375585939` 成功并完成 private test release 发布。上述验证覆盖本次角色查询修正提交 `81817c4d`。


### 2026-12-19：角色创建返回字段与重名规则对齐

- 原始依据：`ZxGame/Login.cs` 的 `ToDCharacter(RoleRow)` 将 `r.ProfessionSn` 同时赋给 `DCharacter.CharacterSn` 和 `DCharacter.Profession`；`HandleCharCreate` 将请求 `CharacterSn`（缺省 1）传入 `RoleDb.Create`。`RoleDb.Create` 先调用全局 `NameExists(name)`，其 SQL 按 `name` 全表查重，不按 UID 分区。
- Kotlin 原实现将职业固定为 `1001`，与 C# 返回字段不一致；且只在同账号同服务器内查重。
- 已调整建角时 profession 值为 characterSn，并在 SQLite 事务内对 `roles.role_name` 全表查重；创建校验要求 profession == characterSn。保留旧复合唯一约束，不对已有跨账号重名角色做自动改名或删除。
- 修改提交：`851d1d81c9c2a7a39728a0d0e994cc02c5e5afdb`（协议处理）和 `a44f75a01a579f546e48c46131b9a7d85b06e9f7`（数据库规则）。
- 状态：已推送，等待 CI；尚未进行真实客户端建角回归。

- 后续继续核对 `Session.CharName` 默认值（C# 为“侠客”）及 `HandleCharCreate` 的字段缺省行为：Kotlin 现对缺失 name 字段使用“侠客”，不再擅自 trim 名称；`RoleDb.Create` 原版不在该层限制名称长度/控制字符或 CharacterSn 范围，Kotlin 对应移除了这些额外限制，并原样保存请求 CharacterSn 到 Profession。显式空字符串仍按原版传入。补充修改提交：`de32a2a2de8ffa6a9d12242ea140de97a30b4011`、`61d25540dd6e578ad77992f73595ebf19d4bfe95`、`a06a6cf6f0d1c2a1819658eb2f1b535d90a05bbc`。

- 验证结果：Android CI run `50376274330` 全部成功（协议静态检查、Protobuf 单元测试、Debug APK 构建与上传）；签名 APK run `50376274407` 全部成功并完成 private test release 发布。覆盖本组角色创建映射/名称规则修改。

- CI 验证：run `50376274330` 全部通过（协议静态检查、Protobuf 测试、Debug APK 构建和上传）；签名 APK run `50376274407` 全部通过，private test release 发布成功。覆盖本组最终角色创建语义修正。


### 2026-12-19：角色初始化 30209 / 30210 对齐

- 原始依据：`ZxGame/Login.cs` 的 `HandleCharLogin` 明确先发送 `30209`、`30210`；`Build60001.cs` 的 `Build30209` 固定初始 `characterSn=1`、`level=1`、HP=150、MP=120、XP=0；`Build30210` 含四个背包描述、22个装备槽×2模式、功能解锁27项、13组冷却、邮件红点、称号/付费/时装/体力/首登等初始状态字段。
- Kotlin 原 `scInitRoleDetail` 只发四个背包、少量联盟字段，并错误地把物品列表映射到 `30210` field 4；缺少装备槽、功能解锁、冷却及其他默认状态。
- 已按 C# `Build30210` 的字段号和数值补齐完整结构；背包内物品仍由后续 `30001` 同步，不混入初始化模板。`scInitRoleBase` 的 characterSn/level/hp/mp/xp 初始字段也对齐 C# 固定值。
- 修改提交：`7e0a62bec0c61633b2b593d4ee255e7c38018619`、`9caa7e5611ee8f2dd2f7f1219c830272cc56ce3e`。
- 状态：已推送，等待 CI；尚未真实客户端回归。

- 验证结果：Android CI run `50376915800` 全部成功（协议静态检查、Protobuf 单元测试、Debug APK 构建与上传）；签名 APK run `50376915811` 全部成功并发布 private test release。以上仅证明构建/单测通过，不等于真实客户端进场验证。

### 2026-12-19：角色进场时序审计（待继续）

- 原始依据：`ZxGame/Login.cs` 的 `HandleCharLogin` 明确顺序为：30208/30209/30210；按 `s2cRef` 从 30210 后重放到 60105 前（其中 60001、60013、32802、32814、33902、31027 等按会话重建）；然后 30344、30301；再 `SyncFullState`、`OnRoleEnter`、场景对象、怪物、同场玩家广播；最后在场景对象创建后用 60010 恢复下线位置。`CSSceneObjectsInView` 后才允许 60026。
- Kotlin 当前在 30210 后直接发送背包物品、装备、属性、HP、货币、技能、等级、引导和 60001，再发怪物及 60010；因此与 C# 的整体分段顺序存在偏差，不能宣称进场爆发完全一致。
- 已确认 Kotlin 将 60026 放在 `CS_SCENE_OBJECTS_IN_VIEW` 请求处理内，延后到客户端完成场景加载后，符合 C# 注释约束；此处保留。
- 原始压缩包未包含 `s2c_template.txt` 与 `Build60001.cs`，当前不能取得真实参考帧完整顺序及 60013/60001 字节模板。为避免臆造协议字段，本轮只完成源码审计，不盲目改写发送顺序；需要从原服务端部署目录或原始客户端/服务端完整包取得这两个文件后再做逐帧等价移植。
- Kotlin 代码本轮未修改；待办：获取模板与构造器后，将参考帧序列转为 Kotlin 有序目录/测试，按 C# 的三个阶段重排，并加入帧 ID 与顺序回归测试。


### 2026-12-19：在线会话生命周期与场景对象同步审计（待修复）

本轮直接对照 GitHub 当前 Kotlin `GameTcpProtocolServer.kt` 与本地原始 C# `Login.cs`、`Program.cs`：

**C# 可直接确认的行为**
- `Program.HandleClient` 接入时创建 Session 并加入全局 `Sessions`。
- 断线 finally 先广播 `BroadcastPeerLeave`，再从 `Sessions` 移除并将 `sess.Sock=null`，随后 `UnregisterOnline`，最后独立保护地保存角色等级/经验/血蓝与位置，执行瞬态状态收尾并关闭 socket。
- `Login.HandleCharLogin` 在同角色登录时扫描 `Sessions`，踢掉旧 TCP 会话，避免同一角色被僵尸连接继续持有。
- `Login.HandleAccountReconnect` 成功后调用 `RegisterOnline`，但不重复执行进世界爆发。
- `CSSceneObjectsInView`（60002）在场景加载完成后重发场景对象、怪物和同伴，再发送 60026；这与延迟 60026 的约束一致。

**Kotlin 当前可确认的差异**
- `GameTcpProtocolServer` 只有 `sockets` 连接集合；`activeRoleId` / `activeAccountId` 是每连接局部变量，没有按 roleId 维护在线会话登记。
- `CS_CHARACTER_LOGIN` 绑定角色时没有查找并关闭同角色旧 socket；同一角色可在多个 TCP 会话上同时处于 active 状态。
- `CS_ACCOUNT_RECONNECT` 成功时只在当前连接设置 active IDs 并回属性/HP；没有等价的在线会话注册表。
- 断线处理仅移除 `sockets` 并写断开日志；未见等价的同伴离场广播、在线登记注销、断线时保存进度/位置或瞬态状态收尾。尤其 `CS_ACCOUNT_LOGOUT` 先将 active IDs 清空，随后关闭连接，因此若依赖断线 finally 保存角色数据，角色身份也已丢失。
- `CS_SCENE_OBJECTS_IN_VIEW` 会验证当前连接角色 ID，刷新附近怪物并发送任务初始化与 60026；但当前 Kotlin 没有同伴在线表，因此不能实现 C# 60003 同伴快照/入场离场广播的完整行为。NPC 由客户端本地创建、服务端只下发怪物的注释与现有单场景资源相符。

**边界与结论**
- 本地归档没有 `RegisterOnline`、`UnregisterOnline`、`BroadcastPeerEnter/Leave`、`SendScenePeers` 等方法定义，也没有这些方法所在的其他 C# 源文件；因此只确认 `Login.cs` / `Program.cs` 的调用关系，不能臆造在线表字段、推送消息结构或离场协议。
- 当前已确认的高优先级差异是：Kotlin 缺少同角色旧连接踢除及断线持久化收尾。它们会影响多端重复登录、异常断线后数据保存和在线状态一致性。
- 本轮只完成审计并记录差异，未修改 Kotlin 运行逻辑，也未声称真实客户端回归通过。
- 后续优先：先依据完整 C# 在线管理实现补齐会话登记/注销与同角色互斥；再补断线安全收尾（保留断线时角色 ID 快照，防止 logout 清空后丢失保存目标）；最后依据完整 `SendScenePeers` 实现补同伴快照/广播，并添加并发登录、异常断线、logout、reconnect 的测试。


### 2026-12-19：复核在线会话与断线存档（补充 C# 证据）

重新检查本地 Program.cs 与 RoleDb.cs 后，补充上一条审计：

**已找到的 C# 连接生命周期证据（Program.cs:225-267）**
- HandleClient 接入后将 Session 加入 Sessions。
- finally 逐段 try/catch：先 BroadcastPeerLeave，再从 Sessions 移除并立即 sess.Sock=null，然后 UnregisterOnline(roleId,sock)。
- 对有效角色调用 RoleDb.SaveProgress(roleId,level,xp,hp,mp) 和 RoleDb.SavePosition(roleId,x,y,z)，再执行 FinalizeTransients、FinalizeMoveState，最后关闭 socket。注释明确指出：必须先摘除会话再存档，避免自动存档继续把旧会话的陈旧内存状态覆盖回库；各清理步骤必须独立兜底，不能因一次 DB 异常跳过 socket 清理。
- CSSceneObjectsInView(60002) 的 C# 顺序为：SendSceneObjects → SendMonsters(forceResend) → SendScenePeers → 60026。

**Kotlin 端复核**
- handle(socket) 的 catch 后只执行 sockets.remove(socket) 和断开日志；没有 finally 中的角色存档、在线注销、同伴离场或瞬态收尾。
- CS_ACCOUNT_LOGOUT 先把 activeRoleId/activeAccountId 设为 null，再令连接关闭；现有断线尾部因此无法得知刚登出的角色。
- CS_CHARACTER_LOGIN 没有同角色旧 socket 查找/踢除；CS_ACCOUNT_RECONNECT 成功也没有连接级在线注册。
- Kotlin roles 表没有 C# roles.hp/mp/xp 对应列；已有 role_currency(1104)、role_position、role_data 可分别承载经验、位置和扩展状态，但尚未建立与 C# HP/MP 的持久化映射。当前登录/重连把 HP/MP 设为计算出的满值，不能声称已恢复下线血蓝。
- Kotlin 断线保存不能简单照搬为“任何 socket finally 都写库”：同角色新连接踢掉旧连接时，旧连接的 finally 若继续保存旧内存值，会覆盖新会话数据。应增加 roleId→当前 socket 的所有权校验，只有当前持有者可以存档/注销；主动 logout 也要在清空活动变量前保留待清理身份。

**实现决定**
- 本轮仅补充证据台账，没有修改 Kotlin 代码、没有运行 CI。
- 下一次实现应先引入线程安全的在线角色会话映射，并让 30207 与 30103 成功路径统一注册/替换；旧 socket 被踢后不能再写入新会话的状态。
- 再实现统一 finally 收尾：保留绑定角色快照、先撤销当前会话所有权，再保存等级/经验/位置/HP/MP（HP/MP 需明确 schema 映射），每一步独立异常保护。logout、异常断线、服务停止都要覆盖测试。
- 同伴广播依赖 RegisterOnline/UnregisterOnline/SendScenePeers 等 C# 方法定义；这些定义仍不在当前四文件归档中，不能按调用名臆造 60003 的 DSceneRole 内容。


## 2026-12-19 — Kotlin 角色在线连接互斥与断线存档
- C# 依据：`ZxGame/Program.cs` 的 `HandleClient` finally 会先广播离开、移除会话、断开 Session.Socket，再保存角色进度与位置，最后清理临时状态并关闭 socket；每一步独立保护，避免存档异常阻止连接清理。C# 同角色登录会踢除旧会话。
- Kotlin 目标：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`。
- 本次实现：新增 roleId -> Socket 在线映射；角色登录和账号重连时新连接接管并关闭旧连接；旧连接退出时通过 `ConcurrentHashMap.remove(roleId, socket)` 条件移除，只有仍持有在线映射的连接可执行存档，避免旧连接覆盖新连接状态。
- 断线存档：保存等级、经验（currency key 1104）、场景与坐标；HP/MP 使用现有 `role_data` 的 `core_progress` 键保存，并在角色登录/账号重连时恢复且按当前最大值限幅。账号登出清空 activeRoleId 后保留 boundRoleId，确保断线 finally 仍能保存。
- 证据/限制：C# 原表结构为角色 HP/MP 字段；Kotlin 当前 schema 没有对应列，因此用 role_data 扩展键兼容，不改变 schema。C# 在线广播/场景同屏方法定义仍不在已提供的四个源文件中，本次不虚构 peer-enter/leave 包。
- 状态：代码已提交，待 Android CI 编译与测试；尚未进行真实客户端双连接、断线重连或 HP/MP 回归验证。

- CI 验证结果（2026-12-19）：Android Test Server CI run `50379282999` 全部通过（协议回归检查、protobuf 单元测试、Debug APK 构建与上传）；签名 APK workflow run `50379282941` 成功（永久签名 APK 构建及私有测试 Release 发布步骤成功）。Actions artifact 上传步骤因仓库配额耗尽而跳过。以上为编译/自动化测试，不代表真机客户端登录与断线重连已验证。


## 2026-12-19 — 服务停止时等待断线存档
- Kotlin 目标：`GameTcpProtocolServer.kt` 的 `stop()`。
- 风险：此前停止服务时先关闭所有客户端 socket，随后立即 `shutdownNow()` 并关闭 SQLite；正在运行的连接处理线程可能尚未执行完 finally 中的角色进度/位置/HP/MP 存档，导致数据库已关闭或存档被中断。
- 本次修改：先关闭客户端 socket，使用 executor `shutdown()` 等待处理线程最多 5 秒；超时才 `shutdownNow()` 并再等待 2 秒；线程收尾后清理连接映射并关闭数据库。中断时恢复线程中断标记。
- 状态：代码已提交，待 CI。等待超时后仍可能存在极端情况下的存档丢失风险；服务停止/重启的完整生命周期尚未真机验证。

- CI 验证结果（2026-12-19）：Android Test Server CI run `50379982085` 成功，协议回归检查、protobuf 单元测试、Debug APK 编译及上传均通过；签名 APK workflow run `50379982091` 成功，永久签名 APK 构建及私有测试 Release 发布步骤成功。Actions artifact 上传因仓库配额耗尽而跳过。尚未进行 Android 真机断线存档/服务停止压力测试。


### 2026-12-19：补齐完整 C# 源码后的同屏玩家协议移植

- 本轮重新检查本地上传的 `源码.zip`，确认它包含完整的 `ZxGame/Scene.cs`、`Build60001.cs`、`GameData.cs`、`Login.cs` 等文件；此前只解压出的四文件目录并非完整归档。后续以完整归档为准，修正“缺少 Scene/Build60001 源码”的旧审计边界。
- C# `Scene.cs` 明确：`60003` 的 field 1 是 repeated `DSceneRole`；`60004` 的 field 1 是玩家 roleIds；`SendScenePeers` 在 60002 请求中下发同场景在线玩家；`BroadcastPeerEnter` 在角色进场后向同场景玩家广播；`BroadcastPeerLeave` 在断线 finally 中广播离场。玩家坐标/朝向/血蓝/经验/职业/等级和装备外观均写入 `DSceneRole`。
- C# `Build60001.BuildPeerSceneRole` 已逐字段核对：外层 DSceneRole、内层 DSceneRoleStruct、DSceneObject、DAura 和 DHumanModel 的字段号/值。与怪物的 `60003` field 2（DSceneUnit）严格区分，玩家角色必须放在 field 1。
- Kotlin 新增 `ScenePeerProtocol.kt`，按上述 C# 构造器生成玩家 60003 field 1 和 60004 field 1；新增 `ScenePeerProtocolTest.kt`，检查嵌套角色 ID/名称/等级/光环/装备模型及玩家离场字段号。
- `GameTcpProtocolServer.kt` 新增在线同屏快照表：30207 完成初始场景对象与位置恢复后注册并广播新玩家；30103 重连恢复在线快照但不额外广播入场（与 C# 重连仅 RegisterOnline 的行为一致）；60002 在怪物刷新后、60026 前下发同场景玩家快照；当前在线连接断开/logout 时先移除在线所有权，再向同场景其他连接发送 60004。相同角色新连接接管时清除旧 peer 快照，避免旧连接状态残留。
- 移动输入/移动停止/坐标同步后刷新同屏状态快照；尚未移植 C# `BuildMoveSync` 的 60103 实时移动广播，玩家在其他客户端上的持续移动同步仍待后续完成。
- 代码已推送，等待 CI 与签名 APK 构建验证；没有进行双客户端真机同屏测试。构建通过也不等于真实客户端同屏行为已验证。

- 验证结果（2026-12-19）：Android Test Server CI run `50381164777` 全部成功，包含协议静态检查、protobuf 单元测试（含新增 ScenePeerProtocolTest）、Debug APK 构建和测试 APK 上传；签名 APK workflow run `50381164757` 的永久签名构建、版本化 APK 和私有测试 Release 发布均成功。Actions artifact 上传按仓库配额策略跳过。以上不代表双客户端真机同屏验证。


### 2026-12-19：60103 玩家移动同步移植

- C# 源码 `ZxGame/Scene.cs` 的 `HandleMove`：对客户端 `60102` 原始 body 调用 `Build60001.BuildMoveSync(roleId, body)`，先向本人回显 `60103`，再经 `BroadcastMoveSync` 广播给同场景玩家；然后读取 field 1 起点更新权威位置。
- C# `Build60001.BuildMoveSync` 字段契约：输出 field 1=roleId，原样转发客户端 field 1-4（curPos、velocity、faceDir、moveType），field 6=Unix 毫秒 double；忽略其他字段。遇到截断 varint/长度字段或非法 wire type 时退化为仅 roleId+服务器时间，不因畸形移动包丢失整条连接。
- C# `HandleMoveStop`：保存终点后向同场景玩家广播 `60103`，field 1=roleId、field 2=终点 Vec3、field 3=零速度 Vec3，防止接收端继续按上一帧 velocity 滑动。
- Kotlin 新增 `MoveSyncProtocol.kt`，按 C# wire 字段实现正常回显、忽略 field 5+、异常包最小帧回退和零速度停止帧；新增 `MoveSyncProtocolTest.kt` 覆盖字段转发、角色 ID/服务器时间、畸形包及停止终点。
- `GameTcpProtocolServer.kt` 的 60102 handler 现在向本人回显并广播 60103 给同场景 peers；60104 handler 保存终点并广播零速度 60103。广播目标通过在线角色快照表筛选同场景玩家。
- 代码已推送，等待 CI 和签名 APK 工作流。未进行双客户端真机移动同步测试；协议单元测试/构建通过不能替代客户端实际表现验证。

- 仓库分支校正：移动同步测试文件曾短暂误建在默认 `main`（该分支不包含完整 Android 服务端工程，因此其独立构建失败与本开发分支代码无关）。现已将测试文件复制到 `server-0.5.17-protocol-repair`，并从 `main` 删除误建文件；后续只在服务端开发分支验证。本开发分支的 CI 运行号为后续提交对应的 workflow。


### 2026-12-19：修复 Web 注册请求处理与密码缓冲区清理

- 目标：`RegistrationWeb.kt`、`GameDatabase.registerWebAccount`。
- 修复注册请求解析：不再依赖 NanoHTTPD 的参数映射结果，明确要求浏览器表单的 `application/x-www-form-urlencoded`，从请求 body 解析字段；校验必需字段、拒绝重复/未知字段，并限制请求体不超过 4096 字节。URL 解码按 UTF-8 处理，密码中的 `+`、`&` 等字符不会被错误拆分。
- HTTP 响应增加 `Cache-Control: no-store` 与 `X-Content-Type-Options: nosniff`；不支持的请求媒体类型明确返回 415。
- 修复密码内存清理边界：无论用户名/密码校验、PBKDF2 计算或数据库写入在哪一步失败，均清理传入的密码字符数组、PBEKeySpec、salt 与 hash 缓冲区。
- 新增 `RegistrationWebTest`：覆盖 URL 编码特殊字符、缺失字段、重复字段、未知字段、空请求和超大请求。
- 说明：这轮修复的是网页注册表单到本地 SQLite 账号记录的请求链路；注册账号与游戏客户端 SDK UID/Token 的身份桥接仍是独立未完成项。HTTP 注册页仍只建议用于可信私人局域网测试，不应直接暴露公网。
- 状态：代码已提交，等待 Android CI 与签名 APK 工作流；尚未在 Android 真机上通过浏览器实际提交验证。


- 验证补充（2026-12-19）：签名 APK 工作流 `50383198928` 已成功，提交 `c535c04fa38760cbf2ef639f24ab22aad406454b`，更新了 `testserver-v0.5.21` 测试 Release，APK 文件为 `zx.server0.5.21.apk`。完整单元测试工作流 `50383198976` 编译成功，75 项测试中只有既有的 `MoveSyncProtocolTest.echoesOnlyClientMovementFieldsAndAddsRoleAndServerTime` 在第 27 行失败；日志没有报告注册测试失败，但此前未单独运行注册测试。为明确隔离注册验证，已修改 `.github/workflows/android-test-server-ci.yml`，先单独执行 `RegistrationWebTest`，再执行完整测试套件。待新一轮 CI 返回后记录单独测试结论。APK 构建成功不等同于完整单元测试通过，也不等同于真机浏览器注册验收。


- 60103 回归修复（2026-12-19）：新 CI `50383540663` 中 `RegistrationWebTest` 独立任务成功，完整测试唯一失败为 `MoveSyncProtocolTest.echoesOnlyClientMovementFieldsAndAddsRoleAndServerTime`。回查完整客户端协议生成代码：60102 的字段1..4分别为 pos/velocity/faceDir/moveType；60103 的字段1为 roleId，字段2..5才是上述四项，字段6为 server time。此前 Kotlin 将客户端字段原编号原样复制，导致60103 field1出现 roleId 与 pos 的 wire-type 冲突。已修复 `MoveSyncProtocol.kt` 将客户端字段1..4映射到输出字段2..5，并调整测试验证字段编号、值和过滤 field5 客户端附加内容。提交：`7647cf1`、`dcbcffb`、`5f8a167`。待新 CI 确认。注意：原 C# `Build60001.BuildMoveSync` 的 raw copy 也存在相同的字段编号冲突；Android 端按协议定义修复，不照搬该处缺陷。


- 最终验证补充（2026-12-19）：提交 `5f8a16764d50bec489831b696d244e0abc90ae9b` 对应 Android Test Server CI run `50384029840` 全部成功：协议契约检查、Web 注册专项测试、完整单元测试、Debug APK 构建及上传均通过。Actions artifact：`zx-server-0.5.21-ci-184`，SHA-256 `bd7dc707addeac29c059216c209e180aaf1b0e675dae50050dfd07a20ffbe3e7`，有效期至 2027-01-17（以 GitHub 显示为准）。
- 同一提交的永久签名 APK workflow run `50384029850` 成功，签名构建及版本化 Release 发布步骤通过；Release `testserver-v0.5.21` 中 APK `zx.server0.5.21.apk`，SHA-256 `3e5547df62caab3b28783c20050230941eae306f91637afe1a9a01c432381122`。
- 以上只证明自动化测试、构建与发布流程成功；未进行 Android 真机安装、客户端浏览器提交注册、游戏客户端 SDK 身份桥接、双客户端同屏或移动同步实测。Web 注册账号仍未与游戏 SDK UID/Token 打通，不能据此声称网页注册账号可直接登录游戏。


### 2026-12-19：网页注册与游戏登录身份字段链路复核

- 对照完整 C# `ZxGame/Login.cs` 的 `HandleCSLogin`、客户端生成协议 `ZxProtocol/Messages/CSLogin.cs` 与 Kotlin `CSLoginIdentity.kt` / `GameTcpProtocolServer.kt`。
- 可确认的协议字段：`CSLogin` field 3 为 uid，field 4 为 token；C# 与 Kotlin 均按 protobuf wire type 安全消费其他字段。
- 重要更正/边界：C# `HandleCSLogin` 将 uid 写入 Session，并返回成功 `SCLogin`；它只记录 token，不校验 token，也没有在这条处理函数中向第三方 SDK 验证身份。Kotlin 注释和实现遵循这一行为。故不能把“服务端 SDK token 校验”说成当前缺失的 C# 等价步骤。
- 网页注册生成的 `web:<username>` 在服务端数据库侧是独立账号标识；从协议字段层面看，若客户端能合法地把 field 3 设置为该 UID，服务端现有账号创建/查找逻辑可以按该 UID 分配角色。但现有材料尚未证明原版客户端的 SDK 登录流程允许自定义 UID，也未取得可控的客户端登录注入点。因此网页注册账号能否由原版客户端直接使用仍未验证，不能声称已经打通，也不应伪造客户端 SDK token。
- 当前可执行的下一步是取得客户端实际发出的 30101 帧（或可控客户端 SDK 登录配置/回调证据），核对 field 3 是否可被设置为网页 UID；再决定需要做合法的账号绑定 UI/接口，还是保持原 SDK UID 登录。服务端协议测试通过不能替代这项客户端证据。


### 2026-12-19：补充客户端网关与网页账号身份链路审计

- 检查完整 C# 源码中的 `GatewayHost.cs`、`ZxGateway/Program.cs`、`Login.cs`、`CSLogin.cs`，并对照 Android `ClientGatewayProtocol.kt`、`CSLoginIdentity.kt`、`GameTcpProtocolServer.kt`、`GameDatabase.kt`。
- 确认客户端网关通过 GET `/login?uid=...` 传递 UID；随后 TCP `30101 CSLogin` field 3=uid、field 4=token。C# 与 Android 游戏登录处理均保存 UID 但不验证 Token。
- Android 网关按请求 UID 调用 `loginOrCreateAccount` 自动建档/查找；网页注册记录的 client_uid 为 `web:<username>`。如果客户端网关请求和 TCP CSLogin 都携带完全相同的 `web:<username>`，服务端数据库可复用同一账号记录。
- 关键限制：当前网关登录请求不提交网页密码，Android `gatewayLogin` 不校验 PBKDF2 密码摘要而是按 UID 自动建档/查找；因此同 UID 命中不构成安全的网页账号登录。尚无客户端登录 UI/SDK 源码或脱敏抓包证明原版客户端可自定义 UID。
- 安全风险：C# 网关允许调用方 query 指定 UID，测试 token 可预测；Android 网关也返回固定测试 ticket；游戏 TCP 不验证 token。两者只能用于隔离私人测试网络，不能公网部署或用于真实账号认证。
- 新增 `CLIENT_LOGIN_IDENTITY_AUDIT.md`，记录字段证据、网页账号复用条件、安全边界和后续实施顺序。未更改登录运行逻辑，避免在缺少客户端证据时错误接通账号或扩大未认证 UID 登录风险。
- 后续先取得客户端脱敏 HTTP/TCP 登录抓包并确认 UID 来源；如要网页登录，必须设计独立 POST 密码验证与短期服务端会话，并由客户端合法接入。禁止把密码放入 GET query 或伪造 SDK token。


## 2026-12-19：客户端登录 UID 运行日志补证

- 新证据来自用户上传源码归档内的 `gateway_requests.log`、`zxgame_console.log`、`game_run*.log` 和 `observe.ps1`，不只是静态协议定义。
- 网关日志观察到 `/login` query 参数包含 `serviceId`、`uid`、`version`、`token`；旧版 `0.1.29` 日志出现 `9_...` UID，0.3.30 测试运行出现 `a12580`。
- 游戏日志中 0.3.30 的 `30101` 实际包长 278B；手写 wire parser 成功读出 field 3 UID、field 4 凭据字段，并观察到额外 field 23 字符串值与 field 3 相同。原生成 `CSLogin.cs` 只定义 field 1..22。完整 Token 与完整设备标识不写入本台账。
- `game_run*.log` 另有 `CSLogin uid=9_...`、成功回 `30102` 和按该 UID 返回角色列表的记录；不能仅凭相近 UID 格式断言其上游 SDK 身份来源。
- 结论更新：客户端网关 UID 传入 TCP `CSLogin.field3` 已有运行日志实证；网页 `web:<username>` UID、网页密码验证和 SDK 身份映射仍无证据。
- Android 对照：`CSLoginIdentity.parse` 从 wire 解码结果提取 field 3/4，理论上可忽略额外 field 23；新增一项待办：补未知 field 23 的身份解析回归测试，并确保任何日志都不输出 Token 明文。
- 证据文档：`CLIENT_LOGIN_IDENTITY_AUDIT.md` 的“运行日志补证”章节。
- 本轮只更新证据审计，不更改登录认证行为；历史 C# 运行日志不能替代 Android 真机或双客户端实测。


### 2026-12-19：30101 额外 field 23 身份解析回归测试

- 依据归档运行日志观察到的 0.3.30 `30101` 样本，增加 `LoginMessagePortTest.csLoginIdentityIgnoresObservedExtraField23WhenReadingUid`。
- 构造 field 3 UID、field 4 token、field 23 同值字符串；断言身份解析只读取 field 3/4，不把 field 23 误当 UID。
- 文件：`android-test-server/app/src/test/java/net/zxgl/testserver/LoginMessagePortTest.kt`。
- 提交：`35d8b42b3ee0de4166953f25deace02354c076da`。
- 状态：已提交；尚未取得该提交对应的 CI 结果。此测试不验证 Token 签名或网页密码登录。


### 2026-12-19：登录身份证据审计状态更新

- `CLIENT_LOGIN_IDENTITY_AUDIT.md` 新增运行日志补证、field 23 回归测试和 Android 日志脱敏检查；最新审计文档提交：`a4ecfcb9a9e6cb522d0b97da402a8581ba0fd323`。
- Android `GameTcpProtocolServer.kt` 登录日志只记录 UID 长度、Token 是否存在和账号 ID；`ClientGatewayProtocol.kt` 只记录 Token 长度，不输出 Token 内容。
- field 23 测试提交 `35d8b42b3ee0de4166953f25deace02354c076da` 的 CI run `50385515416` 正在执行；截至本次检查，协议契约检查已通过，注册专项测试仍在执行，完整单测和 APK 构建尚未开始。APK build run `50385515364` 也在执行。
- 以上均为代码/日志审计与 CI 过程证据，不代表 Android 真机客户端登录或网页账号桥接验收完成。


### 2026-12-19：网关请求链、凭据日志风险与 CI 完成

- 归档 `gateway_requests.log` / `GatewayHost.cs` / `ZxGateway/Program.cs` 显示请求链包含 `/getVersion`、`/login`、`/serverMaintenanceInfo`；网关代码还实现 `/recommendserverlist` 和 `/rolelist`，但日志不足以证明所有接口在每次启动中均成功调用。
- 发现旧 C# 网关将完整 request target 写入日志，导致登录 query 中 Token 明文进入 `gateway_requests.log`；旧网关虽读取客户端 token 参数，但登录响应代码未校验该 token。未将任何 Token 值复制进台账。
- Android 网关当前日志只记录 Token 长度；TCP 登录日志只记录 tokenPresent，不输出 Token 明文。
- field 23 回归测试提交 `35d8b42b3ee0de4166953f25deace02354c076da` 的 CI `50385515416` 已全部通过：协议契约、注册专项测试、完整单测、Debug APK 构建及 artifact 上传。
- CI artifact：`zx-server-0.5.21-ci-185`，SHA256 `000da1ff7c84d7dfcd8ecf95ec4a4f3d0ce623484e3bc4a5417f366b89660247`，有效期至 2027-01-17。
- 同提交永久签名构建 workflow `50385515364` 成功，执行了永久签名 APK 构建和私有测试 Release 发布步骤；Actions artifact 因仓库配额耗尽跳过。Release 当前仍为 `testserver-v0.5.21`，资产文件名 `zx.server0.5.21.apk`。
- 这些 CI 结果不代表真机安装、真实 SDK 身份验证或网页账号接入已验收。


### 客户端 SDK 资料盘点

- 再次检查用户上传的 `源码.zip`：内容为服务端/工具工程及历史运行日志；未发现原版客户端 APK/DEX/AAR/so 或 Unity/Android 客户端工程。
- 所以目前不能从归档追踪 SDK 登录回调和 UID 的生成源，也不能确认原版客户端是否提供自定义 UID 入口。
- 注意不同 protobuf 消息的相同 field number 语义互不通用；`CSAccountReconnect` field 23 的定义不能直接套用到 `CSLogin` field 23。
- 下一步仍需有客户端 APK/脱敏 logcat 或真实网络抓包，才能确认 SDK 上游身份与网页登录桥接方案。


### 2026-12-19：网页账号密码与测试 UID 自动建档边界复核

- 复核 Android RegistrationWeb.kt、GameDatabase.kt、ClientGatewayProtocol.kt、CSLoginIdentity.kt 和 GameTcpProtocolServer.kt。
- 网页注册将账号保存为 client_uid=web:<username>，PBKDF2-HMAC-SHA256（160,000 轮）摘要及随机 salt 入库；没有明文密码字段。
- 当前 HTTP /login 从 query 取 UID 后直接调用 loginOrCreateAccount(uid)；该方法对任意非空 UID 自动建档/查找，不读取网页密码摘要。响应仍返回固定测试 ticket。
- TCP 30101 CSLogin 也按 field 3 UID 自动建档/查找，field 4 token 不参与验证，随后返回成功登录响应。因此网页密码目前只在注册时存储，游戏登录路径没有密码校验；若客户端可直接指定 web:<username>，存在不经网页密码验证命中该账号的风险。
- 参考 C# 服务端也采用 UID 自动建档、不验证 Token 的旧测试行为；未直接更改登录成功/失败协议，避免没有客户端失败码与重试行为证据时破坏旧版兼容。
- 结论：当前仅适用于隔离私人测试网络，不能公网部署；网页注册账号尚未安全接入游戏登录。新增审计细节见 CLIENT_LOGIN_IDENTITY_AUDIT.md。
- 本轮只提交审计文档，没有代码改动、没有新 CI，也没有真机/客户端实测。下一步需先确认客户端能否合法接入独立密码认证与短期服务端会话凭证，再实现并测试正式认证边界。


### 2026-12-19：新增网页账号认证密码校验与短期票据密码学基础

- 新增 `WebAccountAuth.kt`：按现有网页注册参数（PBKDF2-HMAC-SHA256、160,000 轮、256-bit 输出、16-byte salt）验证密码；使用恒定时间摘要比较；校验完成后清理密码字符数组、PBEKeySpec、salt/hash 缓冲区。
- 新增 32-byte SecureRandom 不透明票据生成、SHA-256 摘要（供后续仅摘要入库）、票据格式检查与过期边界辅助函数；票据默认有效期 5 分钟，允许的最大有效期 1 小时。
- 新增 `WebAccountAuthTest.kt`：覆盖正确/错误密码、缺失/损坏/错误长度凭据记录、票据随机性与摘要匹配、格式拒绝和过期边界。
- 当前阶段仅提交密码学基础与单元测试：尚未接入 HTTP POST 登录接口、SQLite 账号查询/会话表、TCP 30101 凭证消费或限流；因此尚不能称为完整认证功能，旧 UID 测试登录行为未改变。
- 客户端尚未证实可携带新会话票据，故不修改 CSLogin field 4 的既有 SDK Token 语义，也不把网页密码或新票据擅自塞入旧客户端协议。
- 提交：`451d3b1cdf3395c89186d8b974a64113142d77e`（实现）、`bb09cc3c61f9d87d0f718b3e5c04edee363ca5a3`（测试）。等待本提交触发的 CI；通过后仍需真机和客户端接入验证。


## 2026-12-19：删除 UID 免密登录入口
- 用户明确要求不保留测试登录模式，移除 Android 网关通过 `GET /login?uid=...` 自动创建/返回账号 UID 和固定测试票据的逻辑；`/login` 与 `/roleList` 旧 UID 查询路径统一返回 401，不再按 URL UID 查账号或泄露角色列表。
- 移除 TCP `30101 CSLogin` 的裸 UID 自动建档/登录逻辑；收到旧式登录包即关闭连接，不返回成功登录响应。
- 禁用 TCP `30103 CSAccountReconnect` 的 UID+角色号重连方式；在服务端票据认证接入前拒绝并关闭连接，避免绕过登录入口。
- 从 `GameDatabase` 删除 `loginOrCreateAccount(uid)` 自动建档方法。网页注册的账号与 PBKDF2 密码哈希保留。
- 重要限制：这次是移除免密通道并安全拒绝旧协议，不代表账号密码登录已完成。HTTPS/受保护 POST 登录、票据持久化与一次性消费、TCP 票据验证以及客户端凭证适配仍待实现；旧客户端目前会被拒绝登录。


### 2026-12-19：账号认证票据持久化基础

- 数据库 schema 从 v12 升至 v13，新增 `auth_tickets` 表，保存 SHA-256 ticket digest、account_id、签发/过期时间和撤销状态；外键绑定账号，账号删除时级联清理。
- 新增按网页注册用户名读取凭证材料的方法（不接受客户端 UID 作为查找条件）、保存票据摘要、按有效期/撤销状态/账号启用状态解析票据，以及单票据/账号级撤销和过期清理方法。
- 新库创建和 v12→v13 迁移均创建票据表及账号索引；旧账号/角色数据不删除。
- 本次只完成数据库持久化层，不代表 HTTP 密码登录、/roleList 票据接口或 TCP 票据验证已接通。当前客户端仍不能凭该提交登录；后续需先核对原客户端登录与角色列表 JSON 契约，再接入票据接口，避免猜测响应字段破坏客户端解析。
- 提交：`a07611958f29870823890ecb85a661639694855f`。
- 验证状态：尚未取得该提交的 CI 结果；未做 Android 设备迁移实测。


### 2026-12-19：密码登录与票据保护角色列表（HTTP 阶段）

- `POST /login`（含 `/game/login` 别名）现在只接受 `application/x-www-form-urlencoded` 的 username/password，拒绝 GET/查询参数登录、重复/未知字段和超大请求体。
- 服务端按注册用户名查凭证，使用 PBKDF2-HMAC-SHA256 验证；未知账号执行同轮数 dummy PBKDF2，账号不存在/密码错误/账号停用统一失败信息，不返回 UID。
- 密码正确后签发短期随机票据，数据库只持久化摘要；登录响应沿用已从客户端协议恢复的原网关字段（ret/token/uid/server 等），uid 仅在密码验证成功后返回。
- `GET /roleList`（含 `/game/roleList`）只接受 Authorization: Bearer 票据；服务端通过摘要解析账号身份，再查询该账号角色。忽略/不接受 URL 中的 uid 作为身份依据，保留原角色 JSON 字段 roleId/id/name/characterSn/profession/level/sid。
- 登录/角色列表响应设置 no-store；不记录账号密码、明文票据或 UID。
- 本次只接通 HTTP 登录和 HTTP 角色列表。TCP 30101 登录与 30103 重连仍保持拒绝，尚未把 HTTP 票据安全传入 TCP；因此不能宣称客户端已能进入游戏。
- 安全限制：当前服务端 HTTP 端点不能在不可信网络明文传输密码。只允许可信隔离 LAN 测试，或部署 TLS 反向代理后使用；公网必须 HTTPS。
- 代码提交：`64849af2f4f9e4130ffdb69c7c1f499ce8ccb412`（dummy PBKDF2），`ca6c519c75ed8b22466b2ac0070dd161270ead80`（HTTP 登录/角色列表）。
- CI：Android Test Server CI #193（run `50390238444`）与签名构建 #523（run `50390238493`）已启动，结果待定；无设备实测。

- 后续编译检查发现 HTTP 分支的成功响应在 try 表达式中漏包裹 NanoHTTPD Response，已在提交 `6fb65e2fb100e5022de391fed95846b71ea760f9` 修正；需以该修正提交后的 CI 为准。
- 首轮 Android Test Server CI #193（run `50390238444`）和签名构建 #523（run `50390238493`）均在 Kotlin 编译阶段失败；CI日志已定位到上述响应类型问题。修复提交后尚无新的 push workflow run，不能宣称修复已通过构建。


### 2026-12-19：网页账号认证 JVM 测试兼容性修复

- Android Test Server CI #195（run `50390496996`）的协议静态检查和网页注册专项测试均通过；完整单测 80 项中 4 项 `WebAccountAuthTest` 失败。日志定位为本地 JVM 测试调用 Android 框架 `android.util.Base64` 时抛出 RuntimeException，并非 PBKDF2 断言失败。
- 将 `WebAccountAuth.kt` 的 Base64 编解码替换为 Java 标准 `java.util.Base64`，测试代码同步替换；项目 minSdk=26，目标 Android 运行环境具备该 API。并补充清理派生摘要缓冲区。
- 修复提交：`f4e839249f89892bd10fd3e71c93de2baeecbbd6`（实现）、`77155835937cefeddb0846368eea8f55be2e99ae`（测试）。
- 截至台账更新时，Android Test Server CI #197（run `50391021322`）和签名 APK 构建 #527（run `50391021335`）仍在执行；尚不能宣称修复后单测通过。
- 30101/30103 TCP 仍保持拒绝状态。下一阶段将以已确认的 CSLogin field 3 UID、field 4 凭据字段为依据，验证短期票据是否可安全替代登录响应中的 token 并在 TCP 端按数据库摘要解析；不恢复裸 UID 免密，也不把未知字段当作凭据。30103 的完整字段语义需先取得协议定义，不盲目复用 30101 的字段编号。


- CI #197（run `50391021322`）在编译阶段发现本次替换时 Kotlin 字符清理字面量转义错误（`Unsupported escape sequence`，两处）。协议静态检查已通过；注册专项测试未能开始执行，故本轮不能评价认证单测结果。
- 已将密码数组清理改为等价且无转义歧义的 `password.fill(0.toChar())`，提交：`d810288f2315016604a617e0d20e17a0a6123c97`。等待该提交后续 CI；此前签名 APK #527 结果仍需单独核对。


### 2026-12-19：网页密码票据接入 TCP 30101（首轮实现，待 CI）

- Android Test Server CI #198（run 50391223906，提交 d810288f2315016604a617e0d20e17a0a6123c97）已全部通过：协议静态检查、注册专项测试、完整单元测试、Debug APK 构建和 artifact 上传。Artifact zx-server-0.5.21-ci-198，SHA-256 07beeb3bd3bce08cff745b2e4045827ce6336cc9104b16e917ee45748690baf6，预计有效期至 2027-01-17。
- 同一提交签名构建 #528（run 50391224050）成功，更新私有 Release testserver-v0.5.21。APK zx.server0.5.21.apk SHA-256 d7f8f2f147500e79a62ba18fd35689c057f64ea1d1d4465b3aff6e59fc644ec3。该 APK 仅包含 Base64/JVM 测试修复，不包含下面的 TCP 票据接入改动。
- 根据同版客户端 CSLogin 协议定义，30101 field 3 为 UID、field 4 为 Token；客户端 OnSCLoginGateway 成功路径会把网关响应的 token 存入 PlayerPrefs login.ticket。运行日志亦证明 30101 field 4 为字符串凭据字段。尚未证明所有客户端版本都把该值原样送入 CSLogin field 4，因此必须以实际客户端运行日志验证。
- 新增 TcpLoginTicket.kt：把 field 4 票据解码为 SHA-256 摘要，通过数据库回调核验 field 3 UID 绑定；guest、缺失/畸形票据和 UID 不匹配均拒绝。
- GameDatabase 新增事务式 consumeAuthTicket(tokenDigest, expectedUid, now)：要求票据未撤销、未过期、账号启用、UID 一致，并在同一事务中将票据标记 revoked，防止同一短期票据开启第二条 TCP 登录会话。HTTP /roleList 可在 TCP 消费前使用同一票据。
- GameTcpProtocolServer 的 30101 现要求 field 4 为上述一次性票据，成功后绑定 accountId 并返回 30102；无效/过期/已使用/UID 不匹配时关闭连接，不返回成功响应。裸 UID 登录仍不可用。
- 30103 继续拒绝：已恢复的原始 CSAccountReconnect 仅确认 field 3 UID、field 12 HumanId，没有已确认的客户端票据字段；不能把 30101 field 4 的语义臆测套到 30103。需要另行设计客户端可传递的重连凭证。
- 本节 TCP 改动提交：8ce0d67f2bbf413c46c986941b693d4288f798e1（数据库消费）、32f1513c07fb1a9bafca40f69ab00e09c139d2e0（UID 绑定）、b7e4c1310100f5ca003f8a57029de018ebcc1c83（认证桥接）、1c1ec63a857c882194b6d75e6be55bcf22792d4e（测试）、d5cdfd391550fb6043a5907b896e0c41e487a448（TCP 接入）。
- 验证边界：以上 TCP 改动尚未取得 CI 结果、尚未生成包含该改动的新 APK，也未在原版客户端验证 login.ticket 是否到达 30101 field 4。不可宣称已能真机登录；30103 重连仍关闭。


- TCP 票据接入后验证更新：Android Test Server CI #203（run 50391649269）的协议静态检查、注册专项测试和完整单元测试均已通过；完整单测包含 TcpLoginTicketTest。检查时 Debug APK 构建步骤仍在执行，artifact 上传尚未完成。
- 同一代码提交签名构建 #533（run 50391649318）已成功，私有 Release testserver-v0.5.21 已更新为包含 TCP 30101 票据校验的 APK。APK SHA-256：3bc37775967e8a308bdc5a6d89a3e93efd58b41210d05356c206388de9e9bfad。
- 真机兼容性仍未验收：客户端 OnSCLoginGateway 会保存响应 token 为 login.ticket，OnCSLogin 会设置 CSLogin.Token，但两者赋值来源的直接数据流尚未闭环。新服务端要求 field 4 是网页登录签发的一次性票据；若客户端实际发送 SDK Token 而非 login.ticket，将被拒绝。下一步应继续客户端 OnCSLogin.Token 来源追踪并在必要时修改客户端补丁，不得通过放宽服务端 UID 登录来绕过。

- CI #203 最终完成（run 50391649269）：协议检查、注册专项、完整单测、Debug APK 构建及 artifact 上传全部成功。Artifact zx-server-0.5.21-ci-203，SHA-256 8d7ec3c60a71c7cab579b1bc241ac2ba892b44dd740536624f232b51d12c41e6，有效期至 2027-01-17。


### 2026-12-19：修复 NanoHTTPD 表单请求读取位置

- 根据用户真机注册页面截图及服务端日志，GET /register 正常返回 200，但 POST /api/register 连续返回 400，页面报“注册请求内容为空”。
- 根因：项目使用 NanoHTTPD 2.3.1。其 parseBody(files) 对 application/x-www-form-urlencoded 会把已解码字段写入 session.parameters，而不是 files[postData]；postData 仅用于非表单原始请求体。此前注册处理器错误读取 postData，所以正常浏览器表单也被误判为空。
- 同一错误也存在于 HTTP /login 密码登录处理器，故一并修复：调用 parseBody 后从 session.parameters 读取已解码表单字段；拒绝 URL query 参数；严格要求字段集合正确、每个字段仅出现一次，并限制字段字节总量。
- 注册表单保留对密码 +、& 等保留字符的正确解码；新增 NanoHTTPD 解码参数解析及重复字段测试。旧的 raw-body parser 测试保留作辅助验证。
- 代码提交：RegistrationWeb.kt 786d59d223ab24b619332b12edec224f359381d4；ClientGatewayProtocol.kt f9f371f6472af23c9527b53f1041c2615d7b3228；RegistrationWebTest.kt a3d32cffba0ab6431ce8e9b2fd7300c9ea826334。
- 本次修复尚待 CI 验证；尚未在用户设备上重装验证。HTTP 页面仍仅适用于可信隔离 LAN，公网密码传输必须使用 HTTPS。


### 2026-12-19：缩短网页账号密码长度限制

- 按用户确认，将账号统一调整为 3-16 位 ASCII 字母/数字/下划线，密码调整为 6-32 位。
- 同步修改注册页 HTML minlength/maxlength/pattern/placeholder、GameDatabase.registerWebAccount 服务端验证，以及 ClientGatewayProtocol 登录参数验证，确保注册与登录边界一致。
- 新增短账号/短密码表单解析回归测试。现有已注册账号的用户名/密码不被迁移或修改；长度调整只影响新注册和后续登录输入校验。6 位密码仅建议用于隔离本地测试环境，公网环境应启用 HTTPS 并使用更强密码。
- 本次提交后等待 CI；不代表设备端已安装验证。


### 2026-12-19：记录原版客户端 GET /game/login 请求结构（脱敏）

- 用户真机日志显示注册成功（POST /api/register -> 201），版本接口 GET /game/getVersion -> 200；随后客户端连续请求 GET /game/login，均返回 405。
- 资源 HTTP 8787 与登录网关 19011 共用 ClientGatewayProtocol；日志前缀 HTTP 表明这批 /game/login 请求进入 8787 路由。当前 /login 仅允许 POST username/password，因此与原版客户端当前 GET 行为不兼容。
- 不直接开放 GET 密码登录：查询字符串会进入 URL、代理/浏览器历史及日志等暴露面；也不恢复 UID 免密。先增加仅记录 GET 查询参数字段名、重复数量和值长度的脱敏诊断，不记录任何参数值，仍返回 405。
- 诊断提交：c68f26d83c0b9c371765dbe94a9b1ecbcadd7d2b。
- 下一步根据脱敏字段结构和原版客户端请求构造代码确认 GET 的真实字段语义；若 GET 实际携带密码，应设计兼容且不把密码留在 URL 的安全迁移方案；若是 SDK token/UID，则不得把它当作网页密码或无条件签发票据。
- 状态：诊断代码已提交，待 CI；真机重测尚未完成。


### 2026-12-19：原版 GET 登录模板与 SDK 身份链路证据复核

- 结合用户设备日志：注册成功（username=123456，POST /api/register -> 201）；GET /game/getVersion -> 200；原版客户端随后连续 GET /game/login，当前服务端返回 405。
- 复核仓库既有同版本客户端静态分析：`analysis/2026-12-18-client-sdk-token-to-gateway-login-review.md` 与 `analysis/2026-12-18-client-gateway-compatibility-review.md` 记录了两种 URL 模板：`login?serviceId={1}&uid={2}&version={3}` 和追加 `token={4}` 的变体；具体运行时分支/Token 是否必需仍未闭环。
- `analysis/2026-12-17-cslogin-token-source-dataflow-boundary.md` 确认成功 HTTP 回调会将响应 JSON 的 `token` 保存到 PlayerPrefs `login.ticket`；`OnCSLogin` 会写入 CSLogin.Token 并以 protobuf field 4 序列化，但该字段赋值是否直接读取 `login.ticket` 尚未确认。
- 因此当前阻塞不是注册问题：注册已真机成功；是网关 HTTP 登录方式与原版客户端 GET 请求不兼容。不能简单把 GET 改成 UID 免密，也不能假设 SDK token 可直接信任。
- 下一步应完成客户端 `LoginMod` 的 URL 构造分支、SDK callback 参数、网关响应解析与 `OnCSLogin` Token 来源的数据流闭环；随后设计可信 SDK 身份映射/密码账号绑定方案。若无法验证 SDK token 签发方，本地网关不能仅凭客户端传来的任意 token 发放 UID。
- 当前提交 c68f26d83c0b9c371765dbe94a9b1ecbcadd7d2b 仅增加 GET 请求参数结构脱敏日志；尚未获得用户安装诊断版后的该日志，也未实现 GET 登录放行。无真机登录成功声明。


### 2026-12-19：Android SDK 登录回调补充证据

- 从已提交的 JADX 提取报告 `analysis/client-jadx-relevant.txt` 复核 `com/longtugame/rjsdk/BaseSDK.java`：`BaseSDK.Login()` 调用 `XYSdk.login(...)`；成功回调 `onLoginSuccess(XYUserInfo xyUserInfo)` 将 `xyUserInfo.token` 写入 JSON 的 `token` 字段，再通过 `UnityPlayer.UnitySendMessage(..., LOGIN, ...)` 回传 Unity。
- 同一提取报告显示 `XYSDK_uid` 被平台角色上报接口单独使用。当前证据没有证明它就是网关 GET 参数 `uid` 的来源，也没有证明它与网页注册用户名 `123456` 有绑定关系。
- 这使得 GET 中的 token 与 Android SDK 登录回调字段具有一致性，但尚未闭环证明该回调值就是这次 GET 的 token 参数；更没有证据证明本地游戏网关能够验证其签名、签发方、受众或有效期。不能据此接受任意客户端 token，也不能恢复 UID 免密。
- 新报告：`analysis/2026-12-19-android-sdk-login-callback-evidence.md`。
- 工作流限制：仓库有 `.github/workflows/map-sdk-login-methods.yml`（workflow_dispatch），但当前连接的 GitHub 工具没有启动 workflow 的动作；旧运行 `50231655771` 的 artifact 已不可取回。本轮仅复核已提交的 JADX/IL2CPP 文本提取，不声称重新运行分析或解出方法体。
- 状态：仅静态报告与台账提交；没有改动认证行为、没有构建 APK、没有触发 CI、没有新增真机登录验证。下一步继续追 Unity/ILRuntime 回调消费者、GET URL 参数构造、网关响应解析，以及 `OnCSLogin.Token` 的赋值来源。


### 2026-12-19：登录 URL 双模板与 SDK 切换账号回调盘点

- 从 `analysis/client-login-role-stringliterals.txt` 确认客户端字符串表同时包含无 token 模板 `login?serviceId=...&uid=...&version=...` 与追加 token 的模板 `login?serviceId=...&uid=...&version=...&token=...`；同时存在 `getARecommendServer`、`recommendServerList`、`roleList`、`selectServerList`、`serverMaintenanceInfo` 等接口模板。
- 字符串表另含 `OnSDKLoginFinish` 与 `OnSDKSwitchLoginFinish` 两套回调诊断格式，字段包括 result/code/message/UID/token/userName。结合 JADX 已确认的 `BaseSDK.Login -> XYSdk.login -> onLoginSuccess(XYUserInfo) -> Unity JSON token`，可确认 SDK 初次登录与切换账号是需要分别追踪的生命周期路径。
- 用户真机脱敏日志观察到的请求是 token-bearing 形态，四个参数各一次；这与 token 模板一致，但字符串表不能证明运行时分支选择条件，也不能证明请求 token 的实际来源或可信验证方式。
- 完整报告：`analysis/2026-12-19-login-url-variants-sdk-callback-inventory.md`。
- 下一步仍是解析 ILRuntime `GOEGame.LoginMod` 方法体，定位 SDK 登录/切换账号回调消费者、GET URL 构造分支、响应 token 保存和 `OnCSLogin.Token` 赋值链。服务端不恢复 UID 免密，也不接受未经验证的任意 SDK token。
- 状态：仅静态文本提取与脱敏设备日志对照；无服务端代码改动、无 APK 构建、无 CI、无新增真机登录验证。


## 2026-12-19 上传源码.zip：登录与重连身份链对照

- 已读取用户上传归档中的 `ZxGame/Login.cs`、`ZxProtocol/Messages/CSLogin.cs`、`CSAccountReconnect.cs`，并与 Kotlin `ClientGatewayProtocol.kt`、`GameTcpProtocolServer.kt` 对照。
- 原始 C# 30101：UID field 3、Token field 4；`HandleCSLogin` 不验证 Token，UID 缺失时使用 `guest`，随后直接返回登录成功。
- 原始 C# 30103：UID field 3、Token field 4、HumanId field 12；重连只按 UID + HumanId/角色属主校验，不验证 Token。
- Kotlin 当前 30101 使用服务端短期票据校验；30103 暂时拒绝旧式 UID 免密重连；角色查询和角色进入都依赖已认证 accountId。
- 结论：不能照搬原始 C# 30101/30103 的认证入口；Kotlin 当前封闭方向正确，但需后续实现安全票据重连和客户端交接兼容。
- 详细证据：`analysis/2026-12-19-source-zip-csharp-kotlin-login-audit.md`。
- 安全处理：归档含 `gateway.pfx`、数据库和构建产物；未上传这些二进制/凭据，只提交文本分析。


## 2026-12-19 源码.zip 深入对照：网关模拟登录与用户名边界修复

- 原始 C# `ZxGame/Program.cs` 启动的是进程内 `GatewayHost.Start()`，监听 TCP 38880；注释说明独立 `ZxGateway` 曾因启动器只拉起 ZxGame 而未启动，所以集成进程内网关。
- `GatewayHost.Respond` 的 GET `/login` 从 query 读取 UID（缺省 `a12580`），拼接 `zxlt2|...` 模拟 Token 并返回 `ret=0`；GET `/rolelist` 固定返回空数组。独立 `ZxGateway/Program.cs` 也实现同类模拟逻辑。它们均不是账号密码认证。
- C# `Login.cs` 的 30101 解析 UID field 3 / Token field 4，但不校验 Token 即返回成功；30103 只做 UID + HumanId/角色属主检查，未验证 Token。
- Kotlin `ClientGatewayProtocol.kt` 已改为 POST username/password、PBKDF2 验证并签发短期票据；`TcpLoginTicket` 将 field 4 当作本服务签发票据，field 3 仅作为账号 UID 声明并与票据绑定。HTTP roleList可在 TCP 首次消费前验证票据；TCP 登录原子消费票据。
- 发现并修复 Kotlin 账号边界不一致：注册/登录表单接受 3–16 位用户名，但 `GameDatabase.findWebCredentials` 原先只查 4–24 位，导致合法的 3 位账号（例如 abc）永远查不到，密码正确也无法登录。提交 `c4edcf72546c9d530a4a1cb89b8572d59a6440b9` 将查找规则统一为 3–16 位。
- `ClientGatewayProtocol.parseLoginBody` 内还留有旧的 4–24 / 8–72 校验，但当前 NanoHTTPD 正式路径使用 `parseLoginParameters(session.parameters)`；该旧解析方法未见调用。后续应删除死代码或统一规则，避免误用。
- 本次仅修复用户名查询边界；未改动安全策略、未恢复 UID 免密、未改变 30103 关闭状态。

- 后续同步修正 `ClientGatewayProtocol.parseLoginBody` 中未使用的旧解析器限制：用户名统一为 3–16 位，密码统一为 6–32 位，提交 `2301af5d169ecac0dac111a46ac17465a84a8f27`。当前 NanoHTTPD 正式请求路径仍使用 `session.parameters` 解析。


### 2026-12-19：旧网关 Token 生成与验证缺口复核

- 深入读取进程内 ZxGame/GatewayHost.cs 与独立 ZxGateway/Program.cs：GET /login 以 query UID（缺省 a12580）拼接 zxlt2|uid|timestamp|expiry|... 模拟 Token，expiry 为当前时间后 30 分钟，并返回 UID/token/游戏服地址；这只能证明旧网关生成并返回字符串，不能证明它是可验证签名。
- 扫描归档 ZxGame、ZxGateway、ZxProtocol 的 C# 源文件，未发现对应 zxlt2 token parser/verifier 或 HMAC/SHA256 校验实现。结论限定于扫描范围。
- 旧 /rolelist 固定返回空 roleList；/recommendserverlist 与 /servermaintenanceinfo 也是固定区服/状态响应，均属兼容占位而非真实身份/角色查询。
- CSAccountReconnect 虽定义 Token field 4，HandleAccountReconnect 实际只读取 UID field 3 与 HumanId field 12，未消费 Token field 4；重连授权仍只是角色属主检查。
- 影响：不接受旧 zxlt2 字符串作为 Kotlin 票据，不开放 GET UID/token 免密；保持 30101 服务端短期票据验证。30103 未来需单独实现绑定 accountId + roleId 的可撤销重连票据。Kotlin /roleList 继续按认证账号真实查角色，不模仿旧 C# 空列表占位。
- 详细分析追加至 analysis/2026-12-19-source-zip-csharp-kotlin-login-audit.md。
- 本轮仅静态源码核查和文档提交；没有修改认证代码、没有触发 CI、没有构建 APK 或真机测试。


### 2026-12-19：角色列表与进入角色 TCP 协议核查

- 从原始 `ZxGame/Program.cs` 主消息分发确认：30201 → HandleCharQuery、30203 → HandleCharCreate、30207 → HandleCharLogin；30103 → HandleAccountReconnect。
- 30201 角色列表处理按 `sess.Uid` 调用 RoleDb.ListByUid，构造 30202 返回；这是真正的游戏 TCP 角色列表。旧 HTTP `/rolelist` 固定空数组只是网关占位接口，不能与 TCP 30201/30202 混淆。
- 30203 创建角色使用认证会话 UID 调用 RoleDb.Create；30207 的 CSCharacterLogin field 1 是 int64 roleId，服务端验证角色存在、删除保护期和 UID 属主后才恢复角色状态进入世界。保留角色属主检查，但会话 UID 必须来自可信认证。
- 原始 Login.cs 注释提到断线后客户端通过新 TCP 连接发送 30103，入口名 LoginMod.OnCSAccountReconnect，结果消费名 LoginMod.OnSCAccountReconnectResult；注释称携带 uid/token/humanId。但 handler 实际只读取 UID field 3 和 HumanId field 12，不验证 Token field 4。该注释不能替代直接解出客户端 ILRuntime 方法体。
- 详细证据已追加至 `analysis/2026-12-19-source-zip-csharp-kotlin-login-audit.md`。本轮仅静态分析和文档记录，没有认证代码改动、CI、APK或真机验证。


### 2026-12-19：角色协议 protobuf 字段逐项对照

- 原版 30202 `SCCharacterQuery` 使用 field 1 重复嵌入 `DCharacter`；当前 Kotlin `scCharacterQuery` 同样使用 field 1 repeated，并覆盖 id/name/characterSn/profession/level/surviveTime/diy/lastLoginTime/faceId/hairId/deleteOverTime 等角色选择关键字段。DCharacter 其余外观/装备扩展字段尚未全量实现，不能称完整字段等价。
- 原版 30203 `CSCharacterCreate` 字段为 name=1、characterSn=2、CharacterDiy=3（子消息 field1=diyData）、faceId=4、hairId=5；原版 handler 仅把 name/characterSn 传给 RoleDb.Create。Kotlin 当前解析并持久化 DIY/face/hair，属于协议兼容基础上的额外持久化扩展，仍需客户端实际字段回显测试。
- 原版 30204 `SCCharacterCreate` 为 result field1 + DCharacter field2；Kotlin 外层结构一致。
- 原版 30207 field1=int64 roleId；30208 field1=result、field2=banEndTime、field3=serverTimeZone。Kotlin 读取相同 roleId 字段，响应结构相同；角色读取使用 accountId + roleId 限定，避免越权。
- 详细分析追加到 `analysis/2026-12-19-source-zip-csharp-kotlin-login-audit.md`。本轮静态对照，无代码改动、无 CI、无 APK、无真机测试。


### 2026-12-19：账号密码登录链路复核与旧审计更正

- 当前 `ClientGatewayProtocol.kt` 已要求 POST form username/password；校验3–16位账号、6–32位密码，PBKDF2验证成功后签发短期随机票据并只存SHA-256摘要。GET /login 返回405，不再接受UID免密。
- HTTP /roleList 通过 Bearer 票据解析 accountId；TCP 30101 从 CSLogin field3读取UID、field4读取票据，调用原子消费验证，要求票据有效、未过期、未使用且绑定UID匹配。TCP 30103旧式免密重连继续拒绝。
- 原版客户端历史请求仍是 GET /login?serviceId&uid&version&token；因此原版客户端当前不会直接兼容POST网页账号密码登录。旧SDK token的issuer/signature/audience/expiry合同未知，不可冒充服务端短期票据。
- 当前服务端具备账号密码验证和HTTP/TCP票据校验基础，但“原版客户端账号密码登录并进入游戏”尚未闭环；需要客户端侧合法接入密码提交、接收服务端票据并写入CSLogin field4，同时field3 UID与票据绑定一致。不得恢复UID免密。
- 详细更正记录：`CLIENT_LOGIN_IDENTITY_AUDIT.md`，提交 `a59206d52764d845a62d04bdb1addc0fb4530395`。
- 本轮仅静态源码复核和文档提交；没有认证代码改动、CI、APK构建或真机验证。


### 2026-12-19：客户端账号密码桥接可行性复核

- 复核 `.github/workflows/build-local-client-patch.yml`：当前客户端补丁只改 `assets/config.txt` 的 `SERVER_LIST_HOST` 并重签，不修改ILRuntime程序集/DEX/libil2cpp；不能实现网页账号密码提交或CSLogin field4票据写入。
- 既有 ILRuntime 方法体报告确认 `LoginMod.Start` 注册 `Events.Net.CSLogin` 到 `LoginMod.OnCSLogin`；OnCSLogin构造CSLogin并通过 `Functions.Net.Send` 发送。协议field3=Uid、field4=Token。完整同构建响应token到PlayerPrefs再到OnCSLogin.Token的数据流仍需再次验证。
- 当前活动 ClientPatch 仅覆盖UID目录补全/角色选择，不具备已证实的账号密码UI或登录请求hook。当前客户端HTTP GET query与服务端POST username/password契约不兼容；不得把密码放入URL或TCP消息，不得把未知SDK token直接当服务端票据。
- 详细记录：`CLIENT_LOGIN_IDENTITY_AUDIT.md`，提交 `4cb4088b0910304f8028d6290aab513dae1be4dd`。
- 本轮静态报告复核与文档提交；未修改认证代码/客户端二进制，无CI、APK构建或真机验证。


## 2026-12-19 roleList HTTP header evidence follow-up
- Re-reviewed checked-in ARM64 network helper index/disassembly, targeted disassembly, login/server-flow disassembly, role/login symbol inventory, and URL string literals.
- Confirmed URL template includes `roleList?...&uid=...`; did not find a roleList callsite or HTTP header builder in these scoped artifacts. Authorization header behavior remains unknown; absence is not proven.
- Preserve server-side Bearer-only roleList authentication. Do not restore UID-only lookup. Next required artifact is a current-build callsite-to-HTTP-request-builder method/xref and response consumer.
- Report: `analysis/2026-12-19-rolelist-http-header-evidence-followup.md`.
- Static review/documentation only; no APK build, CI verification, or device test was performed.


## 2026-12-19 client server-list pagination compatibility audit
- Original client URL template includes both `offset` and `pageSize`; native method index also confirms page-state helpers `GetIdListByPage`, `IsLoadPage`, and `AddLoadPage`.
- Kotlin `/selectServerList` currently reads only offset; `serverPage(offset)` always returns one server even for nonzero offset. Page size is ignored. This is a concrete compatibility gap for multi-page server lists; offset zero with one test server may still work.
- Separate general/recommended/my-server parser methods exist. Exact response envelope and call order remain unknown.
- Preserve Bearer-only `/roleList`; UID query is not identity proof.
- Report: `analysis/2026-12-19-client-server-list-pagination-compatibility-audit.md`.
- Static audit only; no source behavior change, CI/APK build, or device test.


## 2026-12-19 server-list pagination implementation
- Implemented `/selectServerList` parsing for the original client's observed `offset` and `pageSize` query parameters. Both must appear exactly once; offset must be nonnegative; pageSize is bounded to 1..100.
- The one-server test catalog is now sliced using offset/pageSize. Offset 0 returns the configured server; offsets beyond the one-entry catalog return an empty `serverLists` array. Existing response envelope and `sid`/ServerData fields remain unchanged.
- Added `ClientGatewayPaginationTest.kt` for valid parameters and missing/duplicate/malformed/negative/oversized cases.
- This is a minimal one-server paging implementation. The exact client's offset interpretation and any response page metadata remain unproven; no total/page metadata was invented.
- Code commit: `2d19f9c35ba9cf2cf78efa7e9c44feb78008f1ab`; test commit: `5d9b7c600aaedb6d94f82e518832b017ff43c54f`.


## 2026-12-19：选服响应与 TCP CSLogin 触发边界复核
- 同构建 ILRuntime 记录确认 OnSCLoginGateway ret=0 后写入 PlayerPrefs login.ticket，将完整 JSON 根对象交给 ServerDataMgr.SetSelectServerData(JsonData)，随后调用 PatchHost.GatewayLogin。
- 当前网关 loginResponse 已将 serverEntry 全字段平铺到登录 JSON 根对象；包含 ServerData 的 sid/name/ip/port/recommend/status/platform/whiteliststatus/maintenanceNotice/type/isDebug 等字段及兼容别名。此前报告中“登录根对象缺少服务器记录”仅适用于早期版本，不适用于当前分支代码。
- NetMod.Connect(ip,port) 转发 TcpClient.Connect；NetMod.Send 在连接允许分支转发 TcpClient.Send。NetMod.onTcpClientConnected 根据 GameState.CurrentState：LOGIN/SWITCHROLES/CREATEROLE触发CSLogin.SafeInvoke，INIT/PRELOAD/NORMAL触发CSAccountReconnect.SafeInvoke。
- ILRuntime LoginMod.Start 订阅 Events.Net.CSLogin 到 LoginMod.OnCSLogin；OnCSLogin构造CSLogin，field3=Uid、field4=Token，并调用 Functions.Net.Send。
- 尚未证明 native CSLogin.SafeAction 与 ILRuntime事件订阅的委托绑定关系、选服后状态迁移至LOGIN、真机实际发送30101。不能仅凭静态调用链宣称TCP登录成功。
- CI run 50404035530（run #214）最新仍in_progress，job 155513502247 in_progress，artifact为空；没有构建成功/APK证据。
- 详细报告：analysis/2026-12-19-server-selection-connect-cslogin-boundary-review.md。
- 本轮静态复核和文档提交；没有修改业务代码、没有APK构建或真机验证。


### 2026-12-19：CSLogin委托证据与CI状态复核

- 复核发现此前“CSLogin.SafeAction订阅者尚未证明”的结论过时。已有 `analysis/2026-12-17-loginmod-cslogin-delegate-writer-confirmed.md` 通过ILRuntime实际方法体确认：`LoginMod.Start` 将 `LoginMod.OnCSLogin` 注册到 `Events.Net.CSLogin`；`OnCSLogin` 构造 `Message.CSLogin` 并调用 `Functions.Net.Send.Invoke`。
- 因此TCP连接成功回调→GameState分支→CSLogin.SafeAction→LoginMod.OnCSLogin→构造CSLogin→Functions.Net.Send 的静态事件链已有证据。仍未确认 Send 委托实际绑定目标、选服后状态迁移到LOGIN/角色态、30101真机到达及30201/角色返回完整链。
- CI更正：Android Test Server CI run #214（50404035530）最终 cancelled、无artifact；分页APK构建 run #545（50404048361）成功，但不能替代测试CI或真机登录验收。
- 详细审计：`analysis/2026-12-19-cslogin-delegate-and-ci-state-reconciliation.md`。


### 2026-12-19：客户端认证、选服与 TCP 发送集成缺口汇总

- 复核当前已审计 ClientPatch（SHA-256 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`）：`OnGatewayLogin`仅缓存成功响应中的 UID；`RewriteDirectoryUrl`仅补全缺失/空的 UID query。该补丁未注入 Bearer 请求头，也未实现账号密码提交或 TCP 地址改写。
- 同构建 ILRuntime证据确认 `LoginMod.OnCSLogin`构造CSLogin并写入UID/Token，调用 `Functions.Net.Send.Invoke`；ARM64反汇编确认 `NetMod.Send` RVA `0x12CE380`调用 `TcpClient.Send` RVA `0xFAD044`，后续进入 `WriteBuffer` RVA `0xFACE18`。
- 仍未证明 `Functions.Net.Send` 静态委托具体绑定到 `NetMod.Send`；原版 `roleList` 是否携带Bearer仍未知，选服回调是否切换到LOGIN也未确认。
- `ServerDataMgr.SetSelectServerData(ServerData)`只赋值 `curServerData`，不能替代选服确认和状态机；不得强制设置GameState。
- 服务端Bearer-only `/roleList` 与短期票据校验保持不变，不恢复UID免密。客户端下一阶段需在HTTPS账号密码登录后，将服务端票据同时用于roleList Bearer头和CSLogin field4，field3使用票据绑定UID，并走原版选服确认流程。
- 详细报告：`analysis/2026-12-19-client-auth-server-selection-integration-gap-review.md`，报告提交 `c786df073418666ce99b87a59c7a82b58e0982f0`。
- 本轮仅静态证据汇总与文档提交；没有改业务代码、没有触发CI、没有构建APK、没有真机登录验证。


### 2026-12-19：资源 CDN 与 ILRuntime 脚本来源边界复核
- 复核资源更新工作流及历史只读探测：官方版本接口曾返回资源版本 0.1.270 和 CDN updateUrl；该值是历史观测，不能视为当前实时版本。CDN根路径 version.json、recommend.json 曾可读，但根路径 filelist.txt、insidelist.txt、update.txt 返回文件不存在；只排除这些精确路径。
- 已有静态证据：Main.OnSDKCDNResult 成功分支写入 PlatformSDK.CDNList；PlatformSDK.GetCDNPath 读取该值；更新管理器按逗号拆分CDN候选并构造远程列表请求。Android Java侧已检查的 LT_GetUpdateCDNPath() 是空stub，静态链路不代表运行时一定成功回调。
- extract-runtime-config-assets.yml 只提取配置资产；build-local-client-patch.yml 只改 SERVER_LIST_HOST 并重签，不替换ILRuntime程序集或热更新资源。已检查的同名Unity Bundle只有空TextAsset，不能当作ILProject来源。
- 资源更新管线存在，但没有证据证明 script_lib_ILProject 由该CDN下发；脚本来源和加载器仍待确认。下一步从 Main.createModules() TypeInfo槽映射、AssetMod/DownloadMod生命周期及程序集加载入口继续追踪。
- 详细报告：analysis/2026-12-19-resource-cdn-ilruntime-source-boundary-review.md，报告提交 3e4ba7d1f63c25de26ba8d0e73d0c53e243bca64。
- 本轮仅静态证据复核与文档提交；未修改业务代码、未触发CI、未构建APK、未做真机登录。


### 2026-12-19：ILRuntime 运行时来源追踪续查
- 复核两份历史归档程序集：script_lib_ILProject（SHA-256 aecc4ac7...）和 a9902510919229aa1a20578c3c96d037_ILProject（SHA-256 77eb65ae...）均含 LoginMod 与登录UI类型，但二者不完全相同，不能互相盲目替换；旧归档存在不等于当前APK已确认加载路径。
- 已排除同名 assets/a9902510919229aa1a20578c3c96d037.bundle 作为DLL容器：UnityPy仅见AssetBundle对象及一个空TextAsset。
- Main.createModules 已确认有十个 ModuleMgr.AddModule 注册点，GameState.OnStateChange 遍历模块并调用生命周期虚方法；十个TypeInfo槽对应的具体模块类名尚未映射。trace-main-module-typeinfo.yml 已存在，但本轮未取得新运行产物。
- 当前客户端补丁只改配置并重签；资源更新分析工作流能追踪IL2CPP下载链，不是ILRuntime C#工程构建链。当前可见Actions artifacts中未找到历史ILProject归档的可用副本。
- 详细报告：analysis/2026-12-19-ilruntime-runtime-loader-followup.md，报告提交 0f863f16c298ae5ff459dfba7bd537249a53a02a。
- 本轮静态证据复核与文档提交；无APK构建、无真机验证、无业务代码修改。


### 2026-12-19：Main.createModules TypeInfo 映射路径复核
- 查回原始十槽映射报告：Main.createModules 的十个AddModule注册点分别使用0x032852D8、0x03270468、0x032924F8、0x0324C738、0x032A4FB8、0x03278120、0x032A4278、0x03259778、0x03295B68、0x03249DE8（采用已纠正地址）。
- 指令级报告确认每个槽经Il2CppClass静态字段块取出首个对象指针，再作为x1传给ModuleMgr.AddModule；不是直接new对象。
- 已知11个GOEModule候选类及ScriptMetadata地址，但没有证据把其中任一类映射到十个注册槽；不能推断哪一个候选类未注册。
- 旧xrefs扫描不解析ELF relocation/BSS/IL2CPP metadata-usage，Il2CppDumper输出的ScriptMetadataUsage等表为0，因此无法完成映射。下一步改从ELF注册结构、静态字段布局和类静态构造器三方交叉验证。
- 详细报告：analysis/2026-12-19-main-createmodules-typeinfo-mapping-review.md，提交55ccd8b872b871ff2f4bec751bedef5c331e9ea1。
- 本轮仅复核与文档；无新Actions运行、无业务代码修改、无APK构建、无真机登录。

- 2026-12-19补充：重新核对原始完整xrefs文件，较早摘要计数（35/9/56/51/53/75/11/8/13/24）与后续完整扫描计数（38/15/55/51/55/72/13/9/14/43）来自不同扫描口径/版本；当前以完整文件的后续计数为准，但两套计数均不是slot-to-class证明。扫描器仅有限窗口跟踪ADRP/ADD/部分内存指令，不建模完整控制流、ELF relocation或BSS初始化。已在报告中纠正计数口径，提交a8357799c314d4bfcbc9de12d56ef8ea19761176。


### 2026-12-19：原版客户端 ELF / Metadata 注册结构提取成功
- 新增 GitHub Actions 工作流 `.github/workflows/inspect-il2cpp-elf-registration.yml`，从 release asset 885431640 下载原版客户端归档，提取 arm64-v8a/libil2cpp.so 与 global-metadata.dat；本次 run 50408473537（run #1）全部步骤成功，报告已自动提交。
- ELF 确认为 ELF64/AArch64 DYN；包含可写 LOAD 段、.data/.bss、.rela.dyn 340,522 条记录。动态符号可见 il2cpp_class_from_type、il2cpp_class_get_static_field_data 等API。这为后续追踪静态字段初始化与全局注册结构提供了基础，但当前报告仅展示重定位记录的有限摘要，尚未完成槽位反向映射。
- Metadata 文件大小 9,068,280 bytes，SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`，magic `0xFAB11BAF`，version 27。
- 关键限制：报告没有证明十个 Main.createModules TypeInfo槽分别对应哪些类，也没有识别AssetMod/DownloadMod的实际程序集加载路径；不能将“ELF提取成功”写成“模块映射完成”。
- 报告：`analysis/2026-12-19-il2cpp-elf-registration-inspection.md`；workflow commit `725963aab042c18bc3cee2377094e192294bfc2d`；run: https://github.com/wans0heng/jggj/actions/runs/50408473537。
- 本轮为二进制静态结构提取和台账更新；没有修改认证/游戏业务代码，没有构建APK或进行真机登录验证。


### 2026-12-19：十个模块槽的 ELF 精确定位分析扩展
- 在原 ELF 提取工作流中新增 pyelftools + Capstone 阶段：按十个 Main.createModules 全局槽地址定位其所属 ELF section/file offset，查找落在槽位上的直接 RELA 重定位，并扫描可执行段中目标页匹配的 AArch64 ADRP 指令及其后续指令窗口。
- 新工作流提交：`17059d152bfbb5f9e4003e561a9db9c1f4abeefa`。自动 push run `50409229568` 已排队，尚未产生新报告；本次不得提前宣称槽位已映射。
- 此方法先解决“槽位落在哪个section、是否存在直接重定位、哪些指令页引用可能相关”的证据链；ADRP同页只是候选引用，后续仍须分析ADD/LDR偏移、寄存器流、metadata TypeInfo usage和静态字段初始化，才能确认类型映射。


### 2026-12-19：IL2CPP 十槽扫描器性能修订
- 复核 run 50409588118（run #3）：APK/ELF/Metadata提取步骤成功；扫描步骤被GitHub runner shutdown signal取消，未生成新报告或artifact。日志未显示Python异常，不能将其归因于Capstone解析错误。
- 将扫描器改为流式遍历可执行段，不再把整段反汇编结果全部物化为列表；只在命中目标ADRP页时解码局部指令窗口，减少内存占用。
- 修订提交：8dcd10f74094cd93127db8366fb548ce71151531。
- 新run：50410024510（run #4），当前queued；待其完成后核对槽位所属section、直接重定位和ADRP候选。即使扫描成功，同页ADRP仍只是候选，必须进一步核对ADD/LDR偏移与数据流。
- 仍无模块槽位到具体TypeInfo类的已确认映射；没有修改服务端业务代码、没有构建APK、没有真机登录验证。


### 2026-12-19：Capstone 细节模式修复
- run 50410024510（#4）已完成APK/ELF/Metadata提取，扫描步骤失败。日志明确报错：读取 `op.operands` 时 `CS_ERR_DETAIL`，原因是Capstone未启用detail模式；不是APK提取、ELF解析或runner资源问题。
- 已在ARM64反汇编器初始化后设置 `md.detail=True`，再试一次操作数读取。修复提交：fd8dabdbbd33686a9b90635c0e558cfba21db9db。
- 下一轮应验证扫描结果；即使成功，也需将ADRP页命中与ADD低12位、LDR偏移及寄存器数据流交叉验证后，才能确认具体槽位归属。


### 2026-12-19：Run #5 扫描缩进修复
- Run 50410209073 成功完成工具安装、1.87GB release归档下载、APK提取及ELF/Metadata提取；扫描步骤因 `md.detail=True` 缩进错误触发 `IndentationError`，因此没有生成槽位扫描结果。
- 已将detail设置移入Python扫描代码块的正确缩进层级。修复提交：9e886257d32c9c95c0c107fd65fc12dd9665418b。
- 新Run #6：50410456628，等待执行。模块槽位映射仍未完成。


### 2026-12-19：Run #6 完成十个 Main.createModules 槽位直接 relocation 映射
- Run 50410456628（#6）全部步骤成功：1.87GB客户端归档下载、APK/ELF/Metadata提取、Capstone detail-mode扫描及报告提交均成功；修复了前两轮扫描脚本问题后，首次取得完整槽位扫描输出。
- 十个全局槽均位于 .got，且每个槽位都有一条 .rela.dyn 直接重定位（type=1027）。其 addend 与已知 ScriptMetadata 地址逐项相符：0x032852D8→InputMod(0x33411B0)；0x03270468→NetMod(0x3342268)；0x032924F8→SoundMod(0x3343A80)；0x0324C738→ServerTimeMod(0x3343758)；0x032A4FB8→TimerMod(0x3344380)；0x03278120→MainHeroMod(0x3341C08)；0x032A4278→WaterReflectionProbeMod(0x3344D90)；0x03259778→AnimationCurveMod(0x333DA28)；0x03295B68→DownloadMod(0x333F7B0)；0x03249DE8→GridBuildMgr(0x3340548)。这是比ADRP同页候选更强的直接relocation证据，十槽映射现可建立。
- 十一个候选类中唯一未对应到这十个注册槽的是AssetMod(0x333DC68)。这只表示它不在当前Main.createModules十槽列表内；不能据此断言AssetMod未被创建或未参与资源加载，仍需追踪其他注册/初始化入口。
- 报告已由Actions自动提交：`analysis/2026-12-19-il2cpp-elf-registration-inspection.md`，commit cdedad43cc87387046d890c56bac188b9edb6d6f；Run链接：https://github.com/wans0heng/jggj/actions/runs/50410456628。
- 当前进展仅为原版客户端静态二进制结构映射；尚未完成AssetMod/DownloadMod的ILRuntime程序集加载路径、Functions.Net.Send委托绑定、roleList Bearer请求头及真实设备登录链验证。没有修改认证或游戏业务代码，没有构建APK、没有真机登录。


### 2026-12-19：继续追踪未进入 Main.createModules 十槽的 AssetMod
- Run #6 已完成并自动提交报告：十个槽位均有 .rela.dyn 直接重定位，addend逐一对应十个模块的ScriptMetadata地址；NetMod、DownloadMod映射已建立。报告提交 cdedad43cc87387046d890c56bac188b9edb6d6f；台账映射总结提交 66b8fd1e0d6340319e918170860b2dd8b19f8b85。
- 当前唯一已知候选但未落入十槽的是 AssetMod（ScriptMetadata地址0x333DC68）。这不能证明AssetMod没有实例或未参与加载，可能由其他初始化路径注册。
- 已扩展 .github/workflows/inspect-il2cpp-elf-registration.yml：除原十槽外，扫描所有ELF RELA记录中addend精确等于AssetMod ScriptMetadata地址的重定位，并将命中偏移纳入ADRP候选页扫描。工作流修改提交 cedb38b693e74a6ba0e3bbcc171e910cf05c97a5；等待新一轮Actions结果，尚无AssetMod槽位映射结论。
- 本轮仅静态分析工作流与文档；没有修改服务端认证或游戏业务代码、没有构建APK、没有真机验证。


### 2026-12-19：AssetMod TypeInfo 直接重定位发现及同页引用纠正
- Run #7（50410814244）成功完成。对已知 AssetMod ScriptMetadata 地址 0x0333DC68 的RELА扫描，找到一条直接重定位：.rela.dyn type=1027，目标槽位 0x03250DD8，所属section为 .got，addend=0x0333DC68。这确认该GOT槽在此归档构建中重定位到AssetMod TypeInfo。
- 严格复核ADRP候选后发现：指令0x95BF7C和0x95BFB8虽然访问同一0x03250000页，但LDR偏移为0xF10，实际地址是0x03250F10，并非AssetMod槽位0x03250DD8。故这些只能标记为同页候选，不能当作AssetMod TypeInfo槽的精确代码引用；当前仍未证明可执行代码实际读取该槽，也未证明AssetMod实例创建或程序集加载。
- 详细报告：analysis/2026-12-19-assetmod-typeinfo-relocation-audit.md，提交5f3b1edd6c674401d762c2b3a01810572c1a4d66；ELF工作流run：https://github.com/wans0heng/jggj/actions/runs/50410814244。
- 下一步修订扫描器，计算ADRP后续ADD/LDR/STR的有效地址，只报告精确命中0x03250DD8的指令；随后定位所在原生方法并检查数据流。并行继续追踪ILRuntime AppDomain程序集加载入口和Functions.Net.Send委托绑定。
- 本轮仅静态分析和文档记录；没有改动认证或游戏业务逻辑、没有构建APK、没有真机登录验证。UID免密路径未恢复，/roleList仍要求Bearer短期票据。


### 2026-12-19：Functions.Net.Send 委托绑定证据纠正
- 重新检索历史报告，找到 analysis/2026-12-17-functions-net-send-binding-confirmed.md：同一客户端构建的NetMod.Start（RVA 0x12CD954）反汇编明确读取Functions.Net静态字段+0x30，构造NetMod.Send委托，并在0x12CDBA4写回该字段。故“Functions.Net.Send绑定目标尚未确认”这一较新摘要是过时结论，现以直接赋值点报告为准。
- 与ILRuntime LoginMod.OnCSLogin调用Functions.Net.Send.Invoke(req)、NetMod.Send调用TcpClient.Send、WriteBuffer的证据合并后，静态客户端发送链已闭合。NetMod.Start中+0x08/+0x20/+0x28的SafeAction订阅是其他字段，不应与+0x30的Send委托混淆。
- 详细纠正报告：analysis/2026-12-19-functions-net-send-binding-evidence-reconciliation.md，提交 c28171f55b14a022b91b401e78f7b40f0e2ae0e0。
- 尚未确认CSLogin的精确消息ID/字段映射与Kotlin解码一致性，亦无真机发包/服务端收包证据；roleList Bearer头、账号密码换票客户端集成、选服后GameState转换仍待闭环。没有构建APK或真机登录。


### 2026-12-19：当前30210角色详细数据包与客户端必填字段差异
- 只读检查当前GameTcpProtocolServer.kt（blob b11712a1...）：scInitRoleDetail发送4个DItemBag（type 1/2/10/3），各含DBagPage但没有field 3 ItemsList；UseInfo field 10只写field 1/3/4/6，缺少field 2 Sn。角色登录流程随后另发SC_ITEM_CHANGE物品快照，修复时必须按itemId合并，避免重复创建。
- 对照已有ILProject生成类分析（sc-init-role-detail-required-fields、subscriber-fanout、valid-item-fixture）：该归档程序集的SCInitRoleDetailData要求BagList/UseInfoList非空；每个DItemBag要求非空ItemsList；DItem要求field2 Sn、field3 Num；DItemUseInfo要求field2 Sn、field3 Used。当前服务端外层列表非空，但嵌套数据不满足该版本的IsInitialized约束，静态上存在明显兼容风险。
- 当前Kotlin注释称其遵循上传的C# Build60001.cs，并称空列表允许；这与已分析ILProject生成类约束冲突。仓库存在两个不完全相同的ILProject归档，必须先确认目标APK实际加载哪一个，不能直接假定任一归档适用于运行时。
- 详细审计：analysis/2026-12-19-current-30210-payload-client-schema-compatibility-audit.md，提交 1cdc69da111dae03e4b054bd53e0c1e9686786ad。
- 本轮只读审计和文档；未改协议代码、未构建APK、未真机验证。下一步先核对目标ILProject实际加载版本及C# Build60001构造细节，再决定如何从数据库库存构造30210并与后续SC_ITEM_CHANGE去重。认证安全边界保持不变。


### 2026-12-19：AssetMod精确槽位扫描器运行结果与并发push修复
- Run #8（50411244976）已完成ELF提取和扫描步骤，但最终报告提交步骤失败：Actions在分支checkout后运行期间，其他分析提交推进了远端分支，导致push rejected (fetch first)。这是Git并发更新冲突，不是ELF扫描失败。由于扫描输出重定向到临时文件且未打印到日志，本轮没有保留可核验的精确命中结果，不能据此宣称命中或未命中。
- 已修订工作流：扫描结果同时输出到Actions日志；精确引用扫描只检查ADRP后紧邻的最多两条内存访问指令，降低跨越寄存器重写造成的误报；提交报告前执行git pull --rebase以处理远端并发推进。
- 工作流修订提交：7d7c96c98417c88cb6ea217ad5bc9f1d047fca3a。该提交触发下一轮运行，待检查完整扫描输出与报告push结果。
- 本轮没有修改服务端协议或认证逻辑；没有APK构建、部署或真机验证。


### 2026-12-19：30210的29个订阅者与库存修复前置条件
- 复核历史subscriber fan-out报告：30210有29个OnSCInitRoleDetailData注册处理器；ItemMod.InitBagItems会遍历每个DItemBag.ItemsList，Type=1时还读取首个DBagPage的GridNum/UnlockCount；随后InitUseInfo按DItemUseInfo.Sn建立使用计数。此前generated schema分析要求DItemBag.ItemsList非空、DItem.Sn/Num必填、UseInfo.Sn/Used必填。
- 已有配置证据表明203480（粗制小黄丹）是conf_Item有效SN，但仅能作为主背包候选物品。不能把同一个物品盲目复制到type 2/10/3袋子；这会造成错误分类/重复。若30210携带库存，必须使用数据库真实ItemId，与后续SC_ITEM_CHANGE保持相同ID以触发更新而非重复创建。
- 详细前置条件报告：analysis/2026-12-19-30210-inventory-subscriber-and-safe-patch-prerequisites.md，提交 d9c2d6b05f9e1594a9241fbbab97ba3b212585b8。
- 当前仍需确定目标运行时实际加载的ILProject归档、恢复Build60001.cs原始构造、查明ResetBagType及各包类型语义；本轮未改协议代码、未构建APK、未真机验证。


### 2026-12-19：AssetMod TypeInfo 精确 GOT 引用扫描 Run #9
- GitHub Actions Run #9（50411560277）成功。针对已确认指向 AssetMod TypeInfo（0x0333DC68）的 GOT 槽 0x03250DD8，Capstone 精确 ADRP+LDR 有效地址扫描找到7组可执行代码直接读取该槽的指令对（0x10CAE04、0x10CB2F4、0x10CB324、0x10EBD24、0x10EBD38、0x10EC160、0x10EC174）。这比先前仅同页候选更强。
- 当前只证明7处直接读取槽位；尚未映射包含它们的原生方法，也未证明AssetMod实例构造、ModuleMgr注册或ILRuntime程序集加载。下一步需把这些地址映射到IL2CPP method pointer/native ranges并扩展反汇编窗口。
- 报告：analysis/2026-12-19-assetmod-exact-got-reference-scan-run9.md，提交 ad935873ea384ffeeb5bc379b05f7d3ba6fdb0e2。
- 本轮静态分析，无服务端协议改动、无APK构建、无部署或真机测试。


### 2026-12-19：AssetMod xref 工作流输出路径修复
- 复核 Run #4（50412395349）完整日志：原始客户端归档（约1.87GB）下载完成；Il2CppDumper识别 Metadata v27、定位 CodeRegistration/MetadataRegistration，并完成 Dump、struct、dummy DLL生成，随后因非交互环境调用 Console.ReadKey退出134。
- 进一步确认该轮失败的直接原因是脚本只检查 `work/dump/dump.cs`，而Dumper输出路径并未保证为该固定位置；不是原始客户端损坏，也不是GNU/LLVM反汇编器问题。
- 已修订工作流：递归查找实际生成的非空 `dump.cs`，输出文件清单诊断，并统一复制到后续分析使用的路径。提交：`c8fe413a3e6f2ab460292589c142e560957fcec7`。
- 修复后需重新运行确认。当前尚无新的方法归属报告；7处AssetMod GOT精确读取仍只证明槽位被读取，未证明具体方法、AssetMod构造或ILRuntime加载路径。
- 本轮仅修复静态分析CI；没有修改服务端认证/协议业务代码，没有构建APK、部署或真机登录测试。


### 2026-12-19：AssetMod 七处精确引用的方法归属（Run #5）
- GitHub Actions Run #5（50412911937）成功，原始客户端和Il2CppDumper输出处理完成；报告列出七处AssetMod TypeInfo GOT读取点的dump.cs方法归属及机器码上下文。
- 三处引用（0x10CAE04、0x10CB2F4、0x10CB324）落在 `Main.createModules()`（RVA 0x10CADD8）函数范围内，下一方法从0x10CB3F4开始。
- 两处引用（0x10EBD24、0x10EBD38）落在 `AssetMod.get_Inst()`（RVA 0x10EBD0C）内；两处引用（0x10EC160、0x10EC174）落在 `AssetMod..cctor()`（RVA 0x10EC148）内。反汇编可见各自函数序言、返回指令及相邻方法边界。
- 这证明AssetMod TypeInfo在主模块创建方法中被引用，并有单例getter与静态构造代码；但仍未证明createModules将AssetMod实例注册进ModuleMgr，也未证明其加载script_lib_ILProject。不能将其擅自增加为已映射的第11个ModuleMgr槽。
- 详细报告：`analysis/2026-12-19-assetmod-xref-method-ownership-run5.md`，提交 `278c779f02375d3b6f46943fd530e32f5971b686`；原始上下文：`analysis/2026-12-19-assetmod-exact-xref-method-context.md`。
- 下一步分析Main.createModules完整方法体，追踪AssetMod TypeInfo读取后的helper调用、对象分配、字段写入及ModuleMgr注册；同时跟踪AssetMod静态字段和资源加载入口。
- 本轮仅静态分析与文档记录；未修改服务端认证/游戏协议业务代码、未构建APK、未部署、未真机登录测试。


### 2026-12-19：AssetMod createModules 调用链的下一轮精确提取
- 在Run #5已将AssetMod三处引用定位到 `Main.createModules()` 后，复核已有 `.github/workflows/trace-modulemgr-lifecycle.yml`：它已按精确RVA导出完整 `0x10CADD8–0x10CB3F4` 方法、ModuleMgr.AddModule实现及调用者、NetMod/模块生命周期方法，并上传artifact。
- 为避免只看7处引用附近的短窗口，新增 `Summarize AssetMod references inside Main.createModules` 步骤：从完整createModules反汇编中提取三处AssetMod xref前后指令，并列出所有直接调用 `ModuleMgr.AddModule`（RVA 0x12BC8E8）的指令，输出artifact文件 `assetmod-createModules-summary.md`。
- 工作流修改提交：`0b8eb8003a338979de294166e28a8e130cea7771`。push将触发新一轮静态提取；待Actions产物核对后再判断AssetMod是否实际加入ModuleMgr，不能仅凭TypeInfo读取下结论。
- 详细方法归属报告：`analysis/2026-12-19-assetmod-xref-method-ownership-run5.md`，提交 `278c779f02375d3b6f46943fd530e32f5971b686`。
- 本轮未修改服务端认证/游戏协议代码，没有构建APK、部署或真机登录测试。


### 2026-12-19：AssetMod 确认是 Main.createModules 的第十一个注册模块
- GitHub Actions Run #6（50413200970）成功，artifact `modulemgr-registration-lifecycle`（ID 17278780175，SHA-256 `1f46cf3733efc4c08e60bb3e820cb43d3974295db5c81b904e6486a44dc33dcd`）包含完整 `create-modules.txt`。
- 对完整反汇编逐条统计，`ModuleMgr.AddModule`（RVA 0x12BC8E8）共有11个注册入口：10个BL和1个函数尾部B尾调用。前十个已映射模块保持不变；AssetMod的GOT TypeInfo槽0x03250DD8在RVA 0x10CB2F4读取，其static_fields[0]对象最终于RVA 0x10CB368传入AddModule；GridBuildMgr在RVA 0x10CB3EC通过尾调用注册。
- 因此正确注册顺序为InputMod、NetMod、SoundMod、ServerTimeMod、TimerMod、MainHeroMod、WaterReflectionProbeMod、AnimationCurveMod、DownloadMod、AssetMod、GridBuildMgr。此前“十个注册槽”的报告不完整，现已由完整函数反汇编纠正。
- 关键报告：`analysis/2026-12-19-assetmod-eleventh-module-registration-confirmed.md`，提交 `c27bbaadae83cebdfe8beebc37c77485746a1aed`。
- 发现artifact中的摘要脚本转义错误（未能正确提取匹配行，且换行字面化）；完整create-modules.txt本身无此问题，结论直接来自原始反汇编。已修复工作流正则、换行处理，并同时纳入BL/B尾调用：工作流提交 `086143f853f818d5a7a2e86e2dc40fadf3c82ed1`。
- 下一步追踪AssetMod静态构造器的单例对象写入、生命周期回调及CDN/ILRuntime加载入口；不能仅凭注册关系推断其负责加载script_lib_ILProject。
- 本轮未修改服务端认证或游戏协议业务代码；没有构建APK、部署或登录测试。


### 2026-12-19：追加 AssetMod 单例初始化反汇编
- 在确认AssetMod为第十一个ModuleMgr注册模块后，扩展 `.github/workflows/trace-modulemgr-lifecycle.yml` 的精确反汇编目标，新增 `AssetMod.get_Inst()`（0x10EBD0C–0x10EBD70）和 `AssetMod..cctor()`（0x10EC148–0x10EC1A4），输出分别保存为 `assetmod-get-inst.txt` 与 `assetmod-cctor.txt`。
- 工作流修改提交：`64b96d681f5434a472f2aa3d814af1c90d4b3fa8`。该分支push触发下一轮Actions；产物到达后再分析static_fields单例创建与getter返回逻辑。
- 本轮只扩展静态反汇编任务，未修改服务端或客户端业务代码，未构建APK、部署或登录测试。


### 2026-12-19：AssetMod 单例构造和 getter 已由原生指令闭环确认（Run #10）
- Run #10（50413688037）success，artifact `modulemgr-registration-lifecycle` ID 17277992432，SHA-256 `3cc785bdb3def77b3b64f52b102e458525236f25e13f868e0220b09cb1d8a73d`。
- `AssetMod..cctor()`（0x10EC148–0x10EC1A4）从 AssetMod TypeInfo 取得 Il2CppClass，调用对象分配辅助函数 0xB5FFA8，调用 `AssetMod..ctor()`（0x10EBC94），再把构造对象写入 `static_fields[0]`（Il2CppClass+0xB8）。
- `AssetMod.get_Inst()`（0x10EBD0C–0x10EBD70）从相同 `static_fields[0]` 读取并返回对象。
- `Main.createModules()` 在 0x10CB358–0x10CB368 读取同一静态实例并传入 `ModuleMgr.AddModule()`。由此形成单例创建→静态字段保存→getter读取→模块注册的指令级证据链。
- ModuleMgr.Start/Init/Clear 的反汇编可见对模块集合遍历及虚分派，但 AssetMod 对应虚表槽的方法名及具体生命周期实现仍未映射；更没有证明 AssetMod 下载/加载 `script_lib_ILProject`。
- 报告：`analysis/2026-12-19-assetmod-singleton-construction-getter-run10.md`，提交 `9a0f0855ac651a4b424e89f988ed030a6c3344dd`。
- 下一步工作流增加 `AssetMod..ctor()`（0x10EBC94–0x10EBD0C）与 `Main.OnILAssemblyLoadFinish()`（0x10CB3F4 起）反汇编，提交 `0f81560266263325f4840d47f5c3f37d64450ae4`。
- 本轮仅静态分析；未修改服务端认证/协议代码，未构建APK、部署或登录测试。


### 2026-12-19：加速 AssetMod 构造函数与 IL 程序集回调追踪
- 原 Run 50413957417（head `0f81560266263325f4840d47f5c3f37d64450ae4`）仍停留在“Disassemble ModuleMgr lifecycle and scan direct callers”步骤；该步骤先对完整 `libil2cpp.so` 执行全量 `llvm-objdump -d`，再做调用点扫描，耗时明显且对本轮目标并非必要。
- 已优化 `.github/workflows/trace-modulemgr-lifecycle.yml`：去掉全 ELF 全量反汇编和全量调用点扫描，只针对已知 RVA 范围输出 ModuleMgr 生命周期、AssetMod 构造/getter/cctor、`Main.OnILAssemblyLoadFinish`、NetMod 方法。目标方法仍保留独立反汇编文件，避免对 1.8GB 级原始资源做无必要的全量指令解码。
- 优化提交：`0deafe6e5c3fde32a12825c01bf96a93c80271e2`，该 push 会触发新的针对性 Actions run。
- 注意：原 Run 50413957417 仍为 in_progress，不能声称失败或成功；本次优化不影响其已运行的旧工作流快照。
- 本轮没有修改游戏业务代码、服务端认证或协议，没有构建APK、部署或登录测试。


### 2026-12-19：Run 11 AssetMod 构造函数与 OnILAssemblyLoadFinish 首段
- Run #50414177000 成功，artifact `modulemgr-registration-lifecycle`，SHA-256 `c05c8e7d5599f0e07490da7c8c19727a94a055908e862a165707d6bf10fd7857`。
- `AssetMod..ctor()` RVA `0x10EBC94–0x10EBD0C` 初始化实例偏移 `+0x18`：先分配/取得一个对象，再将静态对象作为参数调用 RVA `0x21AD15C`，并保存其返回值。相关托管类型/字段名尚未映射，不将其臆断为资源下载器或ILRuntime loader。
- `Main.OnILAssemblyLoadFinish` 从 RVA `0x10CB3F4` 开始；本次只截取到 `0x10CB5B0`，截断点仍在函数内部。已见其访问多个 TypeInfo 静态对象并调用 `0x1DF989C`、`0x16CCB94`、`0xF08B58` 等方法，但不能据此断言它下载/加载了 `script_lib_ILProject`。
- 报告：`analysis/2026-12-19-assetmod-ctor-and-ilassembly-load-finish-run11.md`；提交 `cc3fe11db2b348804192030a3767f1fd152fb3d8`。
- 下一步需从原始 dump 的方法边界定位完整 `OnILAssemblyLoadFinish`，并映射相关 RVA 与 AssetMod `+0x18` 字段。无APK构建、部署或登录测试。


### 2026-12-19：扩展程序集加载完成回调反汇编区间
- Run #50414177000 成功，但 artifact 中 `OnILAssemblyLoadFinish` 的反汇编在 `0x10CB5B0` 处截断，且该处仍在函数内部。
- 已将工作流目标从 `0x10CB3F4–0x10CB5B0` 扩展到 `0x10CB3F4–0x10CBA00`，以覆盖已观察到的分支目标 `0x10CB868` 及后续清理/返回路径。
- 新 Run #50414372611 queued，工作流修改提交 `914d9fb2049728526df9d5adea8bb2ec3f575d2f`。
- 仍需结合 dump.cs 方法边界确认最终函数长度；扩展区间仅用于取证，不代表整个区间都属于同一个方法。


### 2026-12-19：Run 12 扩展 Main.OnILAssemblyLoadFinish 反汇编
- Run #50414372611 成功，artifact SHA-256 `77014496d37068a5e052c6db4315037e3349885fb69dc189ca9eb61b8353aaa0`。
- 已覆盖 `0x10CB3F4–0x10CBA00`，补齐此前 `0x10CB5B0` 截断后的正常返回与异常处理路径。回调包含多个 TypeInfo/static-field 访问、native 调用、`this+0x18` 对象的虚表间接调用及异常捕获/重抛。
- 尚无直接证据证明该回调就是 CDN 下载器或 `script_lib_ILProject` 的 ILRuntime.LoadAssembly 调用点。
- 报告：`analysis/2026-12-19-main-onilassemblyloadfinish-expanded-run12.md`，提交 `2d50d82215fbc44a9929869dc260a52075553541`。
- 新增匹配 APK + metadata 的 Il2CppDumper 符号映射步骤；Run #50414487723 仍在运行。工作流提交 `9eaad406efb1fb28c0b56a33cd7bac6843655f53`。
- 继续保持无登录测试、无APK构建和无部署。


### 2026-12-19：Il2CppDumper 符号映射失败与诊断重跑
- Run #50414487723 下载 1.87GB APK 成功，提取 ARM64 `libil2cpp.so` 与 `global-metadata.dat` 成功；Il2CppDumper 进程异常终止（exit 134 / Aborted），导致 `dump.cs` 未生成，符号映射步骤失败。
- 失败发生在工具处理阶段，不代表 APK 文件或客户端运行失败。由于原步骤把标准输出/错误重定向到 `output/dumper.log`，首轮 Actions 日志没有展示内部异常信息。
- 已更新工作流：启用 `DOTNET_gcServer=0` 重试，并在失败时直接输出 dumper 日志、写入 `dumper-failure.txt`；artifact 上传改为 `if: always()`，确保失败诊断材料仍可下载。
- 诊断重跑 Run #50414771330 queued/in_progress，工作流提交 `343561f47af3160dac6a236f2dae2a5ee2b9cb50`。
- 目前尚未获得 AssetMod 字段名或 RVA 托管方法名；不会以 native 地址猜测托管符号。无登录测试、无APK构建、无部署。


### 2026-12-19：Il2CppDumper CI ReadKey 根因确认
- Run #50414771330 artifact 显示 Dumper 已成功完成 metadata/IL2CPP 初始化、relocation、dump、struct 和 dummy DLL 生成；最终在 `Console.ReadKey()` 因无控制台/重定向输入抛异常（exit 134）。
- 因此这不是 IL2CPP metadata 版本不兼容或 dump 生成失败；之前的异常归因已精确修正。
- 已在工作流安装 util-linux，通过 `script` 伪终端运行 Dumper 并送入换行，以满足末尾 ReadKey。
- 诊断报告：`analysis/2026-12-19-il2cppdumper-readkey-pseudoterminal-fix.md`。
- 修复提交：`d41fd4167e69983470c9a455a7f6ff911ed2d454`；验证 Run #50414960737 pending。


### 2026-12-19：Dumper 已成功执行，符号文件路径需修正
- Run #50415038702：APK 下载与 ARM64 提取成功；Il2CppDumper 在伪终端下 exit 0，日志确认 Metadata v27、IL2CPP v27.1、CodeRegistration `0x323f3a8`、MetadataRegistration `0x3240820`，并完成 Dumping / Generate struct / Generate dummy dll。
- 本轮失败点已从 ReadKey 转移为分析脚本错误地假设输出位于 `output/dump.cs`；实际命令将输出目录指定为 `output/dump`，脚本未递归定位生成文件。
- 已修正为在 `output/dump` 内递归查找 `dump.cs` / `Dump.cs`，并在找不到时列出生成文件路径与大小用于诊断。
- 修复提交：`78eae41239c83a8c7724a8b0350044609bec9773`；触发的新运行见该提交的 Actions push run。
- Dumper 日志同时出现 `ERROR: This file may be protected.` 警告；虽仍生成 dump 输出，需将其视为可能受保护/不完整的分析结果，后续须核对目标 RVA 和类定义是否确实出现在符号文件中。
- 当前没有已确认的 AssetMod 托管字段/方法名；未构建APK、未部署、未进行登录测试。


### 2026-12-19：Dumper 输出目录再次诊断
- Run #50415203799：Dumper 在伪终端中 exit 0，日志完成 Dumping、Generate struct、Generate dummy dll；但工作区不存在 `output/dump/`，脚本递归查找时发现目录不存在，后续符号提取被跳过。
- 这次错误发生在输出路径/落盘阶段，尚不能断定是工具没生成文件还是参数目录语义不匹配；日志的 “Done” 不能单独证明输出文件在预期路径。
- 已提交进一步诊断：预先创建 `output/dump`，并在提取前列出 `output` 全部文件及大小；符号文件改为在整个 `output` 目录递归查找。若仍缺失，将 artifact 保留为可诊断目录清单。
- 工作流提交：`e7515c0e018231994240298d626cf06662d50b6c`。
- 无 AssetMod 符号映射结论，无客户端构建/部署/登录测试。


### 2026-12-19：Run 16 成功完成 AssetMod/ILRuntimeHelper 符号映射
- Run #50415389175 success，artifact ID `17278674899`，约14.3MB；Dumper生成 `dump/dump.cs`，元数据v27、IL2CPP 27.1，仍保留“file may be protected”警告，符号以原生反汇编交叉核验。
- AssetMod TypeDefIndex 10643：`GOEGame.AssetMod : GOEModule`；静态单例字段 `_inst`；实例字段 `Dictionary<string, AssetMod.PreloadInfo> preloadMap`；预加载方法 AddPreload/RemovePreload/PreloadModel/RemovePreloadModel。
- PreloadInfo TypeDefIndex 10642 implements IReference，含 ReferenceCount、IsLoaded、IResLoader、SafeAction callback；IResLoader 提供 GetResId/Release。
- AssetMod 由证据确认是资源预加载/引用管理模块，不是 CDN 或 ILRuntime 装载器。
- `Main.OnILAssemblyLoadFinish()` 原生 RVA `0x10CB3F4` 中，`0x16CCB94` 映射为 `Singleton<ILRuntimeHelper>.get_Instance()`，随后 `0xF08B58` 映射为 `ILRuntimeHelper.Start()`。这建立了原生完成回调到 ILRuntimeHelper.Start 的直接调用链。
- ILRuntimeHelper TypeDefIndex 9682，已映射 LoadILRuntimeDll、LoadFromBundle、LoadDllCorroutine、FinishLoadDynamicDLL、InitRuntime、Start、CreateDllInstance、GetMethod 等关键入口。
- 报告：`analysis/2026-12-19-assetmod-symbol-map-and-ilruntimehelper-entry-run16.md`。
- 新增 workflow 定点反汇编 AssetMod 预加载方法及 ILRuntimeHelper 加载生命周期，提交 `3a1f6d5c179934fb300a9bc6192bf14c311a8a26`。
- 本轮未构建/部署/登录测试；认证约束不变。


### 2026-12-19：Run 17 ILRuntimeHelper 加载链第一轮反汇编
- Run #50415742366 success，artifact `17278984217`（约14.3MB）。
- `ILRuntimeHelper` TypeDefIndex 9682 字段映射：ILName="ILProject"；httpClient、dllStream、pdbStream、mDllBytes、mPdbBytes、assembly、mLoadFinishAction、dllLoader、pdbLoader、times。协程状态机 `<LoadDllCorroutine>d__14` 含 UnityEngine.WWW 字段。
- `LoadILRuntimeDll(Action)` RVA `0xF084A0` 保存 callback 到 +0x40，调用 `LoadMetaDataForAotAssemblies()` RVA `0xF07DE4`，然后 tail-branch 到 `LoadFromBundle()` RVA `0xF08514`。
- `LoadFromBundle()` 生成回调 `<LoadFromBundle>b__15_0`（RVA `0xF08E10`），经虚表调用资源加载接口，并将返回 loader 存到 +0x48（dllLoader）。本轮不能恢复具体 bundle/asset key。
- `FinishLoadDynamicDLL()` RVA `0xF08768`；两个生成回调 RVA `0xF09070`、`0xF0915C`；协程 MoveNext RVA `0xEFB66C`。
- `ILName="ILProject"` 是逻辑程序集名，不是实际 URL/文件名。虽然类型含 HttpClient 和 WWW 协程，当前证据还不足以证明主路径具体走 CDN或恢复下载URL。
- 报告：`analysis/2026-12-19-ilruntimehelper-load-chain-run17.md`。
- 工作流增加协程/回调定点反汇编及 ELF 字符串筛选：`3ffdee3`、`7f2482a`。
- 本轮未构建、部署或登录测试。


### 2026-12-19：Run 19 确认 ILRuntime DLL 字节加载链
- Run #50416024562 success，artifact ID `17279062138`（约14.3MB）。
- `<LoadDllCorroutine>d__14.MoveNext()` RVA `0xEFB66C`：调用 `Application.get_dataPath()`，与两个静态字符串做 `String.Concat`，创建 `UnityEngine.WWW(url)`，等待 isDone，取 WWW.bytes 写入 `ILRuntimeHelper.mDllBytes`（+0x28），再调用 `FinishLoadDynamicDLL()`。此代码路径呈现本地路径式 WWW 读取；两个静态字符串尚未精确映射，不能说成 CDN HTTP。
- `LoadFromBundle()` RVA `0xF08514` 经 `IProjectResource.LoadAssetAsync`（接口 Slot 6）取得资源，保存 `dllLoader`；`<LoadFromBundle>b__15_0` RVA `0xF08E10` 成功时通过 `TextAsset.get_bytes()` 写入 `mDllBytes`，释放 loader 并调用 FinishLoadDynamicDLL。
- ProjectResource.LoadAssetAsync RVA `0x15918A0`；AssetLoader.LoadAssetAsync/OnLoadBundleAsync/OnLoadFinishAsync/OnLoadAssetAsync 分别为 `0x13F6F5C/0x13F6F8C/0x13F71E4/0x13F759C`，后续要追 bundle 下载策略。
- `<FinishLoadDynamicDLL>b__18_0` RVA `0xF09070` 明确按 PDB 是否存在调用 `Assembly.Load(byte[],byte[])` RVA `0x170F658` 或 `Assembly.Load(byte[])` RVA `0x170F620`，保存到 `assembly` +0x38。
- stringliteral确认 `ILProject.bytes`、`/../Bin/Res/ILProject.bytes`、`/Res/ScriptLib/ILProject.bytes` 等路径字面量；但尚未把每个常量与特定静态字段/运行路径对应，未声称唯一实际路径。
- 报告：`analysis/2026-12-19-ilruntime-dll-byte-loading-and-resource-path-run19.md`。
- 工作流定点反汇编扩展：`0c5a2a4`，后修正资源加载方法范围：`b5c3059`。
- 未构建、部署或登录测试。


### 2026-12-19：Run 21 校正 ILRuntime 入口并映射 AssetBundle manager
- Run #50416389476 success，artifact ID `17279811983`（约14.3MB）。
- 重要校正：普通 `LoadILRuntimeDll(Action)` RVA `0xF084A0` 调用 AOT metadata 后直接进入 `LoadFromBundle()`；`LoadILRuntimeDllEditor(string path,Action)` RVA `0xF086F0` 才创建 `LoadDllCorroutine`。WWW + Application.dataPath 的 MoveNext `0xEFB66C` 是 Editor path，不应当作 Android 主加载路径。
- AssetBundleManager TypeDefIndex8532：assetBundleMap、bundleLoadList、bundleUnloadList；LoadBundle `0x13F53B0`、CreateBundle `0x13F545C`、loadBundle `0x13F580C`。
- AssetBundleObject TypeDefIndex8525：bundleName、BundleData、Status、ReferenceCount、Priority、AssetBundleCreateRequest；LoadBundleAsync `0x13F648C`。
- AssetReferenceManager TypeDefIndex8538：asset2BundleMap、referenceMap、bundleName2AtlasMap、downloadedBundleMap；常量 `&BundleInfo%`；GetBundleName `0x13F7F00`、GetBundlePath `0x13F6718`、IsNeedDownloadBundle `0x13FB6B4`、initMapConfig `0x13FA964`、LoadFile `0x13FBCB4`、loadMapConfigCallback `0x13FB7BC`、parseBundleReference `0x13FBD2C`。
- ProjectResource/AssetLoader 通过 bundle依赖列表和 AssetBundleManager.LoadBundle 完成资源加载，确认正常 ILRuntime入口走资源系统。
- 尚未确认 bundle map 的URL/文件名、实际落盘目录、ILProject bundle/asset key。
- 报告：`analysis/2026-12-19-assetbundle-manager-and-ilruntime-entry-correction-run21.md`。
- 下一轮 workflow 追踪 AssetBundleObject、AssetBundleManager、AssetReferenceManager 配置和下载判断：`e46d4e5`。
- 未构建、部署或登录测试。


### 2026-12-19：Run 22 Bundle map 与资源下载符号定位
- Run #50416656209 success；artifact ID `17279837333`。
- AssetReferenceManager TypeDefIndex8538：asset2BundleMap、referenceMap、bundleName2AtlasMap、downloadedBundleMap；`&BundleInfo%` 元数据前缀。
- 确认方法：Init `0x13FA880`；GetBundleName `0x13F7F00`；GetDependencies `0x13F7FC8`；GetBundlePath `0x13F6718`；IsNeedDownloadBundle `0x13FB6B4`；initMapConfig `0x13FA964`；LoadFile `0x13FBCB4` / iterator MoveNext `0x182684C`；loadMapConfigCallback `0x13FB7BC`；parseBundleReference `0x13FBD2C`；addBundleDepencies `0x13FC254`。
- 字符串表确认 `/bundlemap.map.txt`、`bundlemap.map.txt`、`bundlemap.map.server.txt`，以及资源映射完成/缺失、Bundle开始下载等日志。仍未由字符串单独确定实际运行时URL和文件选择分支。
- AssetBundleObject LoadBundleAsync `0x13F648C`、DownloadCallback `0x13F6B68`；AssetBundleManager CreateBundle `0x13F545C`、loadBundle `0x13F580C`。具体本地缓存路径、CDN URL、ILProject资源key尚待反汇编确认。
- 报告：`analysis/2026-12-19-bundle-map-and-assetbundle-download-path-run22.md`。
- Run #23 扩展工作流提交 `9223ee0`。
- 未做登录/设备测试、APK构建或部署。


### 2026-12-19：Run 23 bundle map / UnityWebRequest 与 SysConf 字段
- Run #50416859505 success；artifact ID `17280051999`。
- `GOEngine.SysConf` TypeDefIndex8507：`BUNDLEMAP_FILE="bundlemap.map.txt"`，静态字段 `BUNDLEMAP_FILE_SERVER`、`GAME_RES_URL`；另有 `FILELIST`、`update.txt`、`ResIdxMapFact.bytes`、`index_map.bundle` 等资源配置常量。静态字段赋值待跟踪。
- `AssetReferenceManager.<LoadFile>d__17` 用 UnityWebRequest，url作为协程参数，成功后回调文本；MoveNext RVA `0x182684C`。不是 Editor-only WWW协程。
- `AssetReferenceManager` 持有 asset2BundleMap、referenceMap、bundleName2AtlasMap、downloadedBundleMap；解析函数 `parseBundleReference 0x13FBD2C`，依赖 `addBundleDepencies 0x13FC254`，GetBundlePath `0x13F6718`。
- AssetBundleObject.LoadBundleAsync `0x13F648C`、DownloadCallback `0x13F6B68`；实际URL与磁盘缓存路径仍未确认。
- ILProject.bytes的字符串存在，但实际LoadAssetAsync key未确认。
- 报告 `analysis/2026-12-19-bundle-map-unitywebrequest-and-sysconf-run23.md`；Run #24工作流 `9223ee0`之后的新提交见下。
- 未做登录、设备、APK构建或部署。


### 2026-12-19：Run 24 SysConf、Bundle本地缓存与ILProject参数边界
- Run #50417079719 success；artifact ID `17278979234`。
- SysConf.cctor RVA `0x15A5114` 只从另一个类型的 static_fields 复制静态字符串字段；没有直接硬编码GAME_RES_URL或BUNDLEMAP_FILE_SERVER URL字面量。源TypeInfo/字段映射待继续。
- AssetReferenceManager.initMapConfig `0x13FA964` 具有 String.Concat、File.Exists、File.ReadAllText与远程LoadFile分支；完整URL值/分支优先级尚未确认。
- AssetBundleObject.DownloadCallback `0x13F6B68` 取bundleName（+0x28），调用GetBundlePath `0x13F6718`，File.Exists后调用Unity AssetBundle.LoadFromFileAsync `0x25CF750`。确认本地Bundle存在时走文件加载；GetBundlePath导出范围需扩展，具体缓存目录未确认。
- ILRuntimeHelper.LoadFromBundle `0xF08514` 取得IProjectResource，调用接口slot6 `LoadAssetAsync(name,Type,callback,priority)`；name从静态字段槽位读取，但其托管类字段映射和值尚未证实为ILProject.bytes。
- 报告 `analysis/2026-12-19-sysconf-bundle-cache-and-ilproject-asset-argument-run24.md`。
- Run #25 workflow提交见后续；本轮未做设备/登录测试、APK构建或部署。


### 2026-12-19：Run 25 Bundle路径与ILProject资源键边界
- Run #50417402427 success；artifact ID `17279493433`。
- SysConf.cctor `0x15A5114` 证实 BUNDLEMAP_FILE_SERVER 从另一托管类 static_fields[0] 复制到 SysConf static_fields[0]；引用 TypeInfo slots `0x3269028`、`0x3278ED0`，源类名/URL仍未解析；GAME_RES_URL(+8)未在该cctor写入。
- GetBundlePath RVA `0x13F6718` 的Run25导出范围仍被截断至 `0x13F6800`，不能确认缓存目录/文件名。Run26扩展至 `0x13F6A00`。
- AssetBundleObject.LoadBundleAsync `0x13F648C` 读取bundleName，调用GetBundlePath，File.Exists后走Unity AssetBundle.LoadFromFileAsync `0x25CF750`。
- ILRuntimeHelper.LoadFromBundle `0xF08514` 经 IProjectResource.LoadAssetAsync(slot6) 加载静态string参数；尚未映射真实assetName。
- 报告 `analysis/2026-12-19-bundle-path-and-ilproject-key-run25.md`；Run26 workflow提交后续可查。
- 未做登录、设备、APK构建或部署。


### 2026-12-19：Run 26 GetBundlePath完整分支
- Run #50417649785 success；artifact ID `17280601461`。
- `GOEngine.Implement.AssetReferenceManager.GetBundlePath(string)` RVA `0x13F6718` 完整导出。路径逻辑按 `GameState.CurrentState` 分支。
- 同版States常量：PRELOAD=1、LOGIN=2、SWITCHROLES=3、CREATEROLE=4、NORMAL=5。
- PRELOAD分支使用Dictionary<string,string>.TryGetValue(bundleName,out path)，native泛型实例RVA `0x21B0204`。
- SWITCHROLES分支读取管理对象字段+0x50，调用Func<string,bool>委托RVA `0x17D0248`，并进一步调用ExistBundle；委托目标和具体路径尚未确定。
- CREATEROLE分支调用Application.dataPath并执行String.Concat(null,dataPath,bundleName)，确认该状态路径拼接为dataPath+bundleName；不可推广到所有状态。
- DownloadCallback `0x13F6B68` 读取bundleName→GetBundlePath→File.Exists→AssetBundle.LoadFromFileAsync `0x25CF750`。
- SysConf.cctor仍只确认BUNDLEMAP_FILE_SERVER从另一类static_fields[0]复制，两个TypeInfo slot类名未解析；GAME_RES_URL未在cctor写入。
- 报告 `analysis/2026-12-19-getbundlepath-state-branches-run26.md`。
- 未做登录、设备、APK构建或部署。


### 2026-12-19：Run 26 GetBundlePath完整分支
- Run #50417649785 success；artifact ID `17280601461`。
- `AssetReferenceManager.GetBundlePath(string)` RVA `0x13F6718` 按 GameState 分支：PRELOAD=1、LOGIN=2、SWITCHROLES=3、CREATEROLE=4、NORMAL=5。
- PRELOAD分支使用Dictionary<string,string>.TryGetValue(bundleName,out path)，RVA `0x21B0204`；映射写入点待查。
- SWITCHROLES分支读取管理对象字段+0x50并调用Func<string,bool>.Invoke `0x17D0248`，之后调用ExistBundle；委托目标、字段所属类和路径算法未解析。
- CREATEROLE分支调用Application.dataPath并String.Concat(null,dataPath,bundleName)，确认该状态路径=dataPath+bundleName，不可泛化。
- DownloadCallback `0x13F6B68`：bundleName→GetBundlePath→File.Exists→AssetBundle.LoadFromFileAsync `0x25CF750`。
- SysConf.cctor将另一类static_fields[0]复制到BUNDLEMAP_FILE_SERVER；TypeInfo slots `0x3269028`、`0x3278ED0`类名未解析；GAME_RES_URL未在cctor写入。
- 报告 `analysis/2026-12-19-getbundlepath-state-branches-run26.md`。
- 未做登录、设备、APK构建或部署。


### 2026-12-19：Run 27 SysConf TypeInfo全库交叉引用
- Run #50418150402 success；artifact ID `17279688137`。
- 全库扫描原客户端ARM64指令中对0x3269000、0x3278000、0x3267000页的ADRP引用。
- 精确TypeInfo槽位0x3269028（ADRP 0x3269000 + LDR #0x28）和0x3278ED0（ADRP 0x3278000 + LDR #0xED0）的直接引用仍集中于SysConf.cctor RVA `0x15A5114`；同页其他偏移是不同TypeInfo槽位，不能混淆。
- SysConf类型已由TypeDefIndex 8507确认；第二槽位类名/字段名和GAME_RES_URL初始化者仍未解析。
- 报告 `analysis/2026-12-19-sysconf-typeinfo-global-xrefs-run27.md`。
- 未做登录、设备、APK构建或部署。


### 2026-12-19：临时账号 + 密码 + UID 登录适配
- 按用户临时要求，网关 POST /login 与 /game/login alias 改为严格要求 username、password、uid 三字段；不允许缺失、重复或额外字段。
- 密码仍必须通过已有 PBKDF2-HMAC-SHA256 verifier；UID只与服务端账号记录中已绑定的 client_uid 精确比较，不用于查找/创建账号。验证通过后才签发短期票据。
- /roleList 仍只接受 Bearer 短期票据；未恢复 UID-only、测试登录或任意UID回退。
- 新增 ClientGatewayLoginParametersTest.kt，覆盖正确三字段、缺失UID、未知字段、重复UID、非法UID及无效账号/密码字段。
- 关键限制：当前网页注册 GameDatabase.registerWebAccount() 仍将 client_uid 设置为 web:<username>，并未完成真实游戏/SDK UID可信绑定。因此新注册账号输入真实客户端UID会被拒绝，直到管理员可信映射完成；不能让用户自行声明UID作为归属证明。
- GitHub提交：网关逻辑 8a930a838d2b694bf5a5eb869d70f725c0e945cc；回归测试 09cfdaf6eaba04fc58cb7bfc245a490d9ace4abd；旧解析器同步 8f94de0b5ba531438a026eb3ba2b20b26bf9d35b；本报告提交 99978906d48d376ade184bcc3a04232f57b660a8。
- Actions：Android Test Server CI run 50454032280；Build Android Test Server App run 50454032355（报告创建时尚未完成）。
- 当前仓库未跟踪原始 .cs 文件，本轮未声称完成新的C#逐行对照。未执行真实登录、设备测试、APK安装或部署。
- 报告：analysis/2026-12-19-temporary-username-password-uid-login-adaptation.md


### 2026-12-19：UID绑定阻塞与CI构建复核
- 复核 Android Test Server CI run 50454032280：head 09cfdaf6eaba04fc58cb7bfc245a490d9ace4abd 全部通过，包含协议契约回归、注册回归、全量单元测试、debug APK构建、校验和及artifact上传；artifact zx-server-0.5.21-ci-217 / 17295597999。
- 复核 Android APK build run 50454042245：head 8f94de0b5ba531438a026eb3ba2b20b26bf9d35b 构建及永久签名、私有Release发布成功；Actions artifact上传因仓库额度用尽而跳过。Release元数据列出 testserver-v0.5.21 / zx.server0.5.21.apk（1,217,171 bytes），本轮未下载或安装APK。
- 同一最新源码head的CI run 50454042222先前被并发取消，已重排队，报告时仍queued；因此不能把前一head的全量测试成功误写为最新head已通过。
- UID绑定审计：registerWebAccount()写入 client_uid="web:"+username；网关验证密码后要求请求UID精确匹配数据库绑定值；TCP CSLogin field3也必须匹配短期一次性票据的账号UID。管理页面仍只读，没有可信UID绑定/管理员变更流程。
- 结论：在可信绑定完成前，真实客户端UID不能登录；不得放宽UID匹配或让登录请求自行修改绑定。分支Git树没有跟踪原始.cs文件，未声称完成新一轮C#源码逐行对照。
- 未进行真实登录、设备测试、APK安装或部署。
- 报告：analysis/2026-12-19-uid-binding-blocker-and-build-verification-followup.md；报告提交：5b4441881c95970f8581ac6a9c11f797a0b4d817。


### 2026-12-19：网页注册自动分配六位数字 UID
- 按用户确认，网页注册改为由服务端自动分配唯一六位数字 UID（100000–999999），注册成功响应和页面向玩家显示UID。
- GameDatabase 新增 `registerWebAccountWithUid()`；在SQLite事务内生成随机数字UID并检查唯一性，密码仍以PBKDF2-HMAC-SHA256保存；保留原Boolean注册方法作为兼容入口。
- 数据库版本升级至14；迁移已有 `web:<username>` 网页账号为六位数字UID，保留账号ID、密码hash和角色数据。
- Gateway登录仍严格要求 username、password、uid 三字段；UID格式限制为六位数字，且必须与密码验证通过的账号绑定值精确一致。新增回归测试覆盖非数字/位数错误。
- 边界：该UID是本测试服本地分配的账号UID，不是第三方SDK平台UID；不提供UID单独登录或自行覆盖绑定。
- 提交：GameDatabase `37cde5781e07808a425a7fa3777ee172a9f8d16c`；注册页面 `e82eabc13af8160eda1aa4a43f12eae9c44df21a`；网关UID规则 `9aae0064455e214cec7853f1ee93e57797ce7f95`；回归测试 `d7e84b2ca68681383ef99dbcad74bc8323e73eb0`；页面换行修正 `750a7058ad4be5ca6eb692b200cd31abb5bd82a2`。
- CI run 50454677572 对应最终页面修正提交，报告创建时尚未完成；尚未设备实测、真实登录或发布新APK。
- 报告：`analysis/2026-12-19-web-registration-numeric-uid.md`。


## 2026-12-19 独立账号体系与数字 UID 验证更新

- 按用户决定，游戏服务端不依赖官方 SDK；测试服自建账号体系继续使用网页注册、账号+密码+六位数字 UID、服务端短期票据。
- 网页注册 UID 变更相关代码提交经 GitHub commit 文件列表核对：GameDatabase.kt `37cde5781e07808a425a7fa3777ee172a9f8d16c`；RegistrationWeb.kt `e82eabc13af8160eda1aa4a43f12eae9c44df21a`；ClientGatewayProtocol.kt `9aae0064455e214cec7853f1ee93e57797ce7f95`；ClientGatewayLoginParametersTest.kt `d7e84b2ca68681383ef99dbcad74bc8323e73eb0`。
- Android Test Server CI run `50454677572`（head `750a7058ad4be5ca6eb692b200cd31abb5bd82a2`）成功：协议回归、注册回归、全量单元测试、Debug APK、checksum 和 artifact 上传全部成功。Artifact `zx-server-0.5.21-ci-223`，SHA-256 `ef0074ec0aa15d6a850c7f327e12b3c9a02cf76c67e28cfc2e1abd98f71f5d7f`。
- Android APK build run `50454677615` 成功；Release `testserver-v0.5.21` 发布 `zx.server0.5.21.apk`（1,218,935 bytes），SHA-256 `3543d42346b257ba5869fb5bec52eb40eed9ae378abfc57448808cb53019b222`。Actions artifact 因仓库额度不足而跳过，但 Release asset 上传成功。
- 客户端链路静态复核：TCP `CSLogin`（30101）字段3作为UID身份声明、字段4必须是账号密码登录后签发的短期票据；票据成功后设置 `activeAccountId` 并返回 `SCLogin`。`CSCharacterQuery`（30201）、`CSCharacterCreate`（30203）、`CSCharacterLogin`（30207）均要求已有 `activeAccountId`；角色查询按账号ID取角色，创建角色写入数据库，角色登录验证角色归属并发送初始化数据。
- 安全边界：`CSAccountReconnect`（30103）当前明确拒绝，因为旧逻辑仅凭UID/角色ID免密重连；不可恢复UID免密。若客户端在首次CSLogin之后依赖该旧重连消息，仍需实现绑定短期会话票据的安全重连，而不是放开UID重连。
- HTTP `/roleList` 当前要求 `Authorization: Bearer <短期票据>` 并返回账号角色列表；静态证据尚不能确认原客户端 HTTP 层是否自动添加此Header。因此原客户端登录→角色列表是否无修改可用，仍需继续核对请求构造/头部注入点。
- 以上为源码与自动化测试结果，不是设备实测。尚未在真机上完成网页注册、HTTP登录、选区、角色列表、创建角色、TCP角色登录及进入场景验证。

## 2026-12-19 UID 免密兼容恢复（用户明确要求）

- 恢复隔离测试服旧客户端 HTTP UID 登录入口：GET `/login?uid=<六位数字>&serviceId=...&version=...`。只查六位数字 UID 并检查账号状态启用，不要求网页账号密码；成功后仍签发服务端短期票据作为响应 token，供后续 TCP `CSLogin` 使用。
- 恢复 GET `/roleList?uid=<六位数字>&serviceId=...&version=...` 兼容路径；有效 Bearer 票据优先，否则按启用账号 UID 查角色。
- 新增 `GameDatabase.findActiveAccountByUid()`；禁用账号不能通过 UID 兼容路径登录。
- 保留 POST `/login` 的账号+密码+UID 认证路径；PBKDF2 验证未删除。
- 提交：DB `31ba0126078f2fcb56cf0b92b5272c291839e5f3`；Gateway `38fc040e4634d512a7976c0a19a674db33b65417`；回归测试 `1620118ebd6e7385cd3ea3d68e444e3b774075f1`。
- 自动化验证运行中：Android Test Server CI `50455408386`；APK build `50455408405`。尚未验收通过，也未生成包含本次改动的新 APK。
- 安全提示：UID 现在可作为登录凭据，泄露 UID 可导致账号冒用；仅限隔离测试服，不应开放公网正式服。
- TCP 首次 `CSLogin` 仍使用 UID HTTP 登录响应签发的短期票据；`CSAccountReconnect`（30103）仍禁用 UID 免密重连。

## 2026-12-19 临时关闭登录票据

- 按用户明确要求，临时关闭 HTTP 登录票据签发和 TCP CSLogin票据校验。
- GET UID登录和 POST账号密码UID登录成功响应的 token 均为空字符串；TCP CSLogin只校验字段3六位数字UID并查找启用账号，字段4不再参与认证。
- HTTP角色列表UID fallback保留；角色仍按数据库账号ID绑定。
- CSAccountReconnect（30103）仍禁用，避免在未核实字段/角色恢复流程前扩大改动。
- 本模式仅用于受控测试服；UID泄露可导致账号冒用。
- 报告：`analysis/2026-12-19-disable-auth-tickets-temporary.md`。


## 2026-12-19 免票据重连兼容

- 按用户关闭票据的测试模式要求，恢复 CSAccountReconnect（30103）UID重连。
- 使用协议已确认的 field 3 UID、field 12 HumanId/roleId；仅允许启用账号及其拥有的当前测试服角色。
- 成功绑定 accountId/roleId并返回 30104；不签发或验证票据。删除中的角色及无效账号/角色拒绝。
- 报告：`analysis/2026-12-19-ticketless-account-reconnect.md`。尚未设备实测，需继续验证客户端断线重连及场景恢复。


## 2026-12-19：账号密码登录自动解析UID

- 用户确认原版客户端登录界面只有账号密码框，没有UID输入框。
- `ClientGatewayProtocol.kt` 的POST `/login` 已调整为只强制要求username/password；UID可选兼容。验证密码成功后，登录响应中的UID始终取自数据库账号记录；若客户端传入UID则校验一致性。
- 提交：`6d54218a9ca439e5bb0b3d485c3f51b06a3757fd`。
- 分析报告：`analysis/2026-12-19-account-password-login-no-uid.md`。
- **未决**：用户实际日志是GET `/game/login`，当前GET仍按UID查询，POST修复不等于当前设备登录已修复。必须继续检查GET请求参数/ret及原版客户端账号密码到SDK/网关的调用链。
- 状态：代码已提交；CI和真实客户端回归待验证。

- 回归测试：`ClientGatewayLoginParametersTest.kt` 已改为覆盖无UID账号密码请求及可选旧UID兼容，提交 `747ad426c08916ce71b9c3c8240b3eaf59ea109a`；CI待执行/验收。

- 交叉核对既有客户端审计后确认：原版GET登录的UID由客户端登录/SDK链路自动提供并进入CSLogin field 3；UI无UID框是正常的。该UID并未证明等同于网页账号UID。用户目标为不依赖官方SDK的自建账号体系，仍需客户端侧把现有账号密码输入值接入自建网关，再复用服务端返回UID；不得要求手填UID或把密码放进GET/TCP字段。详见 `analysis/2026-12-19-account-password-login-no-uid.md`。

- CI结果：提交 `747ad426c08916ce71b9c3c8240b3eaf59ea109a` 对应 Android Test Server CI run `50456867521` 成功，APK release build run `50456867492` 成功。更新后的测试APK位于 `testserver-v0.5.21` Release，SHA-256 `a7abb8b4f35c815a9c0d8026b5311a3a1dec411135f9538e9c08adc5bb0e24c2`。CI成功不代表原版客户端网页登录实测成功；客户端仍使用GET UID流程，需补账号密码桥接。

- 为排查用户日志中的 GET `/game/login -> HTTP 200` 歧义，`ClientGatewayProtocol.kt` 增加脱敏诊断：仅记录 query key、UID长度、token是否存在及业务ret/accountFound状态，不记录UID/token值。提交 `5ea952ec5411f2a4f063e5434a5139af6e34332b`；不改变现有GET UID免票据测试行为。CI待验。

- 回归测试补充原版GET登录query（serviceId、六位UID、version、可选SDK token）解析兼容，提交 `dd10917233b0acb811da69e7b663ebdec6bcce5c`。只验证参数形状；按用户要求票据校验暂时关闭，不把SDK token当作可信凭证。


## 2026-12-19 上传源码.zip 登录链路复核

- 已重新读取用户上传的 `源码.zip`：7,044 个条目，展开约 0.52 GB。内容主要是 ZxGame/ZxGateway/ZxProtocol 服务端源码、协议消息、配置数据和运行文件；未发现 ClientPatch、ILProject、LoginMod、PatchHost、PatchExtension 或 Android 客户端工程。
- `ZxGame/GatewayHost.cs` 的旧模拟网关 GET /login 默认 UID 为 `a12580`，直接返回 ret=0 并回显 UID/模拟 token，不读取账号密码或查询账号库；/rolelist 固定返回空数组。
- `ZxGame/Login.cs` 的旧 TCP HandleCSLogin 从 CSLogin field3 取 UID、field4取token，设置 sess.Uid 后无条件返回 SCLogin.ResultCode=0，不验证UID或token。30201角色查询再按 sess.Uid 调用 RoleDb.ListByUid；因此错误/默认UID会导致角色列表为空。该静态结论仅适用于 ZIP 中这份旧桌面服务端，不可直接当作 Android Test Server 当前实现。
- CSAccountReconnect 协议字段3=UID、字段12=HumanId；旧服务端按角色记录核对 UID 所属关系，拒绝非本人角色（35005）及无效/删除保护角色（35006）。
- 压缩包内网关日志 830 行，仅脱敏统计路径/query key：/getVersion 350、/login 191、/serverMaintenanceInfo 100、/recommendserverlist 61、/rolelist 60；未将日志原文或参数值上传。
- 安全：ZIP 含 gateway.pfx 证书容器及含原始 query 的日志；未上传这些文件。若 PFX 是真实在用私钥，应按已暴露处理并轮换/撤销。
- 详细报告：`analysis/2026-12-19-uploaded-source-zip-login-chain-review.md`，提交 `655a23eb72205b89e6bc541053972713bbe9152b`。
- 同期 Android Test Server CI run `50457173738` 成功（协议回归、注册回归、全量单测、Debug APK构建及上传）；APK build run `50457173748` 成功。Release `testserver-v0.5.21` 已更新 APK，SHA-256 `1d576a3f4dcf77fbc6b519c27b660e618706c7f5371a54c6ef9771342804a5df`；下载地址 `https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.21/zx.server0.5.21.apk`。Actions artifact 因仓库配额耗尽跳过。CI通过不代表设备登录已验证。
- 客户端缺口仍是：原版账号密码输入值尚未被证明已接入自建网关；当前 ZIP 不含客户端补丁入口/运行时程序集，不能据此虚构客户端 override。保持原版账号密码UI，不增加UID输入框。


## 2026-12-19：旧版 ZxGame 服务端源码借鉴方案

- 用户要求将上传的旧服务端源码作为当前项目参考。进一步核对 GatewayHost.cs、Login.cs、RoleDb.cs 及 CSLogin/SCLogin/CSCharacterLogin/SCCharacterLogin 协议定义。
- 可迁移经验：Protobuf 解码按 wire type 安全跳过未知字段（旧客户端0.3.30新增字段曾触发旧 MergeFrom read-past-limit）；登录/角色查询/创建/角色进入世界分阶段处理；角色列表按会话UID查库；30207进入世界前校验角色存在、角色属主一致、删除保护期；数据库显式列名、参数化查询和分域持久化。
- 明确不照搬旧版缺陷：GatewayHost GET /login 默认UID a12580并直接 ret=0；/rolelist 固定空列表；TCP CSLogin缺UID时guest放行且无条件成功；模拟token不具备认证价值。
- 迁移建议报告：analysis/2026-12-19-legacy-server-source-reuse-plan.md，提交 c5365a9c490d52ed8c6edbdc9b4b91be9bf1d470。
- 以上是旧源码静态分析及实施计划；尚未声称对应改动已落入Android服务端，也未完成真机验收。后续逐项对照当前Kotlin实现并增加回归测试。


## 2026-12-19：旧版服务端与 Android 协议代码对照、未知字段兼容修复

- 当前 30101 TCP 登录实际使用 CSLoginIdentity + ProtoWireRuntime.decode，已经按 wire type 消费未知字段；LoginMessagePortTest 覆盖未知 wire type 0/1/2/5 和客户端额外 field 23。当前角色查询/创建/进入世界也已按 activeAccountId / findOwnedRole 做账号隔离。
- 对照旧版 Login.cs 的防错做法发现：可复用消息类 CSLogin、SCLogin、CSCharacterLogin、SCCharacterLogin 的 mergeFrom 未知 tag 分支仅消费 tag、不消费 value。虽然当前 TCP 30101 主入口未走这些解析器，但复用这些类时会失去 protobuf 流对齐。
- 已新增 ProtoWireRuntime.Reader.skipField(tag)，安全跳过 wire type 0/1/2/5，长度/固定宽度越界拒绝；四个登录生命周期消息类未知字段分支均调用 skipField。
- 回归测试改为验证未知 length-delimited 字段后仍能解析已知 resultCode，并验证截断未知字段被拒绝。
- 提交：ProtoWireRuntime e2b9ff1c9a65cd1a4555e41a4139e5b19360dbb5；CSLogin b6fade8ec8f77d58da4271c983bd0e0230cb1c5b；SCLogin 64ca047be4602cb1c43238db03861675574a78d1；CSCharacterLogin 1938315cc0a29e2008303a1849b6e8c7dd83f769；SCCharacterLogin e4963b28f4c7d2097521b9aed110125677d9d101；测试 854cae75f1c5543e40f399a5fc1936c989e3199d。
- 详细对照：analysis/2026-12-19-legacy-source-kotlin-protocol-diff.md，提交 265a2a5743721c86cd5f7340972a352f8a6eaf15。
- CI run 50457832369（Android Test Server CI）与 50457832389（APK build）已触发；记录时为 queued，等待结果。尚未设备实测。


## 2026-12-19：30202 角色列表响应与旧 C# 服务端字段对齐

- 对照上传源码 ZxGame/Build60001.cs Build30202、ZxGame/Login.cs ToDCharacter、ZxProtocol/Messages/DCharacter.cs。
- 旧版角色列表 DCharacter 字段：1 ID、2 Name、3/4 ProfessionSn、5 Level、14 LastLoginTime、25 FaceId默认10001、26 HairId默认10015；存在删除保护期时 field15。
- 发现当前 Kotlin scCharacterQuery 额外发送 field6=0，且 face/hair 为0时省略字段25/26。
- 已移除多余field6；脸型/发型无自定义值时回退旧版默认10001/10015，非零保存值保持优先。
- 代码提交：8b374228bfffc3e13b980aa3ca97b532688bbd55。
- 详细报告：analysis/2026-12-19-character-query-30202-legacy-field-alignment.md，提交 2e72e462dd5d0e8c2786ce3afc3666dfd2827434。
- CI run 50458153435（Android Test Server CI）和 50458153507（APK build）记录时 queued；未进行真机角色界面验收。


## 2026-12-19：30204 角色创建响应字段对齐

- 对照上传源码 `ZxGame/Login.cs` 的 `ToDCharacter` 和 `HandleCharCreate`：旧服务端成功响应仅序列化 DCharacter field 1/2/3/4/5/14；失败响应只设置 result=1。
- Kotlin `scCharacterCreate` 原先额外发送 field6=0，而旧 ToDCharacter 未设置该字段，protobuf 默认值应省略。已删除多余 field6。
- 保留已有 field25/26 非零自定义外观及 field15 删除保护扩展逻辑。
- 代码提交：`8e01a6b8819c6798765c969e528d1a4a4b59c3b1`。
- 报告：`analysis/2026-12-19-character-create-30204-field-alignment.md`。
- 本次代码修改后的 CI/签名 APK 构建待验；未进行原版客户端真机建角测试。


## 2026-12-19：30208 角色登录响应 presence 对齐

- 对照上传的 `源码/ZxGame/Login.cs`：成功时只设置 `SCCharacterLogin.Result=0` 和 `ServerTimeZone=8`，未设置 BanEndTime。
- Kotlin 原先显式发送 field2=0；现已移除，避免将 optional 字段“未设置”错误编码为“显式零值”。
- 代码提交：`5e9b615223d337bab374cbbd54d4d6b6df5ec0e4`。
- 报告：`analysis/2026-12-19-character-login-30208-presence-alignment.md`。
- CI、签名 APK 与真机客户端验证待完成。


## 2026-12-19：30209/30210 初始化复核与最新 CI/APK 验收

- Android Test Server CI run 50458516908（run #243，head 5e9b615223d337bab374cbbd54d4d6b6df5ec0e4）最终 success：协议合同回归、网页注册回归、全量单测、Debug APK、checksum 与测试 APK artifact 上传均通过。Artifact zx-server-0.5.21-ci-243，SHA-256 d2dd4f7e39342a99fd055a1403105dcd18dbc27de8a774a40b7454e65f49210c。
- APK build run 50458516842（run #573）最终 success：永久签名 APK 构建及私有 Release 发布成功；Actions artifact 因仓库额度耗尽跳过。Release testserver-v0.5.21 的 zx.server0.5.21.apk 大小 1,221,239 bytes，SHA-256 6a065dab5c46af5f2ca3bbab07d89d2f7533ffffd5382f2634d03b5012ef7f36。
- 再次逐字段对照上传源码 Build60001.cs 与 Kotlin：30209 Human/外层字段及时间语义一致；30210 背包、装备槽、功能开放、冷却组、title/pay/dress/firstLogin/vigor等字段一致。本轮未发现新字段差异，未作猜测性修改。
- 进入世界初始化仍未完整等价：C# Login.cs 在30210后重放 s2cRef 参考包序列并替换角色身份数据；Kotlin只实现部分对应包。下一步继续按客户端消费者和请求触发条件逐包核对，不盲目重放。
- 客户端桥接仍未闭环：当前 ClientPatch 只缓存网关UID并补缺失UID query；没有账号密码POST桥接、没有已确认的Bearer header注入。LoginMod CSLogin构造及Native NetMod.Send路径已知，但Functions.Net.Send委托绑定和选服后LOGIN状态迁移仍待确认。保持用户要求的免票据测试模式，不把密码放入GET/TCP字段。
- 报告：analysis/2026-12-19-role-bootstrap-ci-and-client-bridge-followup.md。仅完成静态分析、自动化测试和Release核验；未进行真机安装或登录验收。


## 2026-12-19：Gen 账号密码登录接入边界审计

- 新增报告：`analysis/2026-12-19-gen-username-password-login-integration-audit.md`。
- 确认服务端 POST /login 已支持 username/password body，并从账号记录解析 UID；原版客户端当前已知请求模板仍为 GET /login?serviceId&uid&version[&token]，两者尚未桥接。
- 确认当前 ClientPatch 只缓存登录响应 UID/补目录 UID，不包含已证实的 Gen 账号密码 UI hook 或 POST body 请求；原生反汇编中可见 WMOnePlugin.LoginCallback(userId, token)，不能将其误认作账号密码登录。
- 后续实施必须定位目标客户端 Gen 模块的真实输入回调与请求构造点，安全 POST 账号密码，再把服务端 UID 接回原版网关/选区/TCP流程；密码不进入 URL 或 TCP token。
- 状态：静态审计已提交；Gen 模块具体类型及客户端运行时桥接仍待确认，未构建客户端补丁、未做真机登录验证。


## 2026-12-19：旧版 HTTP 免密登录模式接入测试服务端

- 按用户选择，采用原版客户端已有 GET `/login` 流程，不再要求账号密码，也不依赖平台 SDK UID/token 作为身份凭据。
- 上传旧源码 `源码/ZxGame/GatewayHost.cs` 已确认：旧版 GET 登录直接返回 UID、模拟 token 和游戏服地址，默认 UID 为固定 `a12580`；本次不照搬固定 UID。
- Android DB 升级到 v15：新增 `guest_device_hash`，通过 Android `ANDROID_ID`（不可用时回退持久化安装 UUID）绑定每个本机服务端安装的 guest account，数据库只存 SHA-256 摘要；首次自动分配随机六位 UID，后续启动复用。
- GET `/login` 忽略客户端提交的 SDK UID/token，返回服务端绑定 UID；无 Bearer 的 `roleList` 与 TCP `CSLogin` 也使用同一个本机 guest account，避免平台 UID 不同导致角色查询/TCP身份错配。有效 Bearer 路径仍按原账号票据绑定。
- 新增 GET 登录/roleList 参数回归测试。相关提交：`6b270bde`、`8d2287e4`、`46d6dea0`、`7e576c65`、`38ea4fd8`、`3d87be43`、`2545fb44`。
- 实施报告：`analysis/2026-12-19-passwordless-legacy-http-guest-login-implementation.md`，提交 `75ba17b4`。
- 安全边界：该免密账号是运行 Android 测试服务端 App 的本机设备身份，适用于当前 localhost 测试配置；不能作为公网多用户生产认证。TCP CSLogin 仍处于明确的免票据测试模式。
- 最终 CI run `50461079599` 与签名 APK run `50461079603` 在记录时仍待执行；未进行设备安装、HTTP/TCP真机登录或进入游戏验证。


### 构建验证补记（2026-12-19）

- Android CI：run `50461079599`，结论 `success`。协议契约回归、网页注册回归、完整单元测试、Debug APK 构建和上传步骤均成功。
- 签名 APK workflow：run `50461079603`，结论 `success`。永久签名步骤、APK构建、版本文件命名及私有测试 Release 上传均成功。
- Release `testserver-v0.5.21` 已被本次构建更新，资产仍为 `zx.server0.5.21.apk`（1,224,011 bytes）及 `SHA256SUMS.txt`。
- CI artifact：`zx-server-0.5.21-ci-251`，ZIP SHA-256 `2b27e98072a1e79e99fd61f9e51096ffe3fd095d96e73cc9347c75f78fc126d3`。
- APK下载地址：https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.21/zx.server0.5.21.apk
- Release页：https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.21
- 仍未完成真机安装及端到端 HTTP→roleList→TCP→进入游戏验证；构建成功不等于登录实测成功。


## 2026-12-19：当前 Kotlin 功能域覆盖复核（更正与剩余范围）

- 直接检查当前 Android Git tree 及 `GameTcpProtocolServer.kt`、`GameDatabase.kt`、`GiftCodeManagerActivity.kt`、`QuestCatalog.kt`、`ProtocolReplyMap.kt`。
- 更正：礼品码并非完全未转换。GameDatabase 已实现礼品码生成、列表、禁用、单次核销；GiftCodeManagerActivity 提供本地管理界面。但这不等于旧版 AdminTool.cs 的远程管理 API 全部移植。
- GameTcpProtocolServer 当前有显式分支处理登录/角色、单场景、移动、部分物品/装备、部分技能/战斗、任务/引导和属性查询等消息。未命中消息进入通用 ProtocolReplyMap 或“暂未实现”日志；通用映射回包不能计为业务 handler 已转换。
- 主要仍属部分转换：Login.cs 角色进入世界完整初始化、Scene.cs/SpawnData.cs 多场景与实体生命周期、MoveState.cs 完整移动语义、Combat.cs 完整伤害/死亡/技能效果、物品装备效果及所有任务 GoalType 触发方式。
- 未证明完整转换：AdminTool.cs 全部管理 API、好友/邮件/帮会/宠物/交易/充值/婚姻等玩法域，以及 MessageBase.cs/ICodedStreams.cs 公共抽象层。
- 旧版 ZxGame 约 150 个顶层 C# 文件的完整逐文件清单尚未随仓库保存，因此本次不伪造 150 项完成率；本报告按当前 Kotlin 功能域证据分类。
- 详细报告：`analysis/2026-12-19-current-kotlin-coverage-reaudit.md`，报告提交 `4ce918414869c03315068b76eb1e63d374dbe7a1`。
- 本轮仅静态复核和文档更新；未修改 Kotlin 业务代码、未触发 CI、未构建 APK、未做真机验证。


## 2026-12-19：同屏角色朝向快照同步修复

- 复核 `GameTcpProtocolServer.kt` 的 61367（CS_SYNC_DIRECTION）处理：连接内 currentDirX/Y/Z 已更新，但 `onlinePeers` 快照未刷新。
- 影响：其他角色之后进入视野时，可能从在线角色快照拿到旧朝向。
- 修复：成功解析朝向后调用 `publishPeerState(roleId)`，将最新朝向同步到同屏角色快照；不改变协议字段、消息顺序或认证逻辑。
- 代码提交：`c3e8ae6f442534d7cd61ffa8f0c158ac52922d54`。
- 报告：`analysis/2026-12-19-scene-peer-facing-snapshot-fix.md`，提交 `fc2e4b100678d504f27a80adc5c4ca61637bdbf2`。
- 验证边界：尚无双客户端同屏专项测试；需等待CI并在两客户端场景验证后来者看到最新朝向。未声称真机验证通过。


## 2026-12-19：战斗状态与同屏角色快照一致性修复

- 修复 GameTcpProtocolServer.kt 中战斗状态变化未刷新 onlinePeers 的问题。
- 技能扣蓝后刷新角色快照；怪物 AI 对玩家造成伤害后刷新快照（包含死亡时的0血）；复活恢复HP/MP后刷新快照；击杀奖励可能改变等级、经验和最大HP，奖励处理后再次刷新快照。
- 不修改客户端协议字段、伤害公式、认证规则或消息ID。
- 代码提交：4b41678b0ecd69ae993065e798249e719b9420e1。
- 分析报告：analysis/2026-12-19-combat-peer-state-snapshot-consistency.md，提交 be112e914b876f4739d38396933716e3072797e0。
- 验证边界：等待Android CI；尚未完成双客户端真机同屏HP/MP刷新验证。


## 2026-12-19：怪物状态改为共享场景状态（多人同步基础）

- 将怪物HP、死亡spawn集合、重生时间和AI攻击冷却从每个TCP连接局部变量迁移到GameTcpProtocolServer实例级共享状态。
- 同一怪物的并发伤害在共享锁内结算，避免多个玩家并发攻击覆盖HP或重复完成最终击杀。
- AI攻击冷却使用共享锁原子认领，避免每个在线玩家的AI线程都对同一怪物独立触发攻击。
- 怪物HP/伤害效果、死亡离开视野、重生进入视野广播到同场景附近在线玩家。
- 服务端停止时清理共享世界状态。
- 代码提交：ff07edeaeb048fd1f8706b92f5d2816b3035ae92；并发冷却补充提交：9657b08a5c3b3495ea5a874eccf0339bbc16310d。
- 分析报告：analysis/2026-12-19-shared-scene-monster-state-port.md（提交 b883e1193b674edec216d4903760a55a125bf6a4）。
- 验证边界：等待最新CI；尚未双客户端真机验证；当前共享范围为单个服务端进程，不是多进程分布式世界状态。


## 2026-12-19：怪物AI攻击与玩家受伤状态的同屏广播

- 怪物释放攻击动作 SC_CAST_FIRE 不再只发给抢到共享AI冷却的单个TCP连接，而是同步广播给同场景附近玩家。
- 怪物对玩家造成伤害后的 SC_UPDATE_HP、SC_MAGIC_EFFECT 广播给目标附近玩家；致死时同时广播现有 SC_ROLE_DEATH。
- 新增以受击玩家位置为中心的同屏广播方法，范围130m，排除目标自身以避免重复收到包。
- 代码提交：a1659ef5aee5b6a2b78fa1525325b4ab8cd50bd2。
- 分析报告：analysis/2026-12-19-monster-ai-peer-broadcast.md（提交 afecf20ba973daebc280fdb40ba08a899db1d0ed）。
- 验证边界：等待该提交后的Android CI；尚未双客户端真机确认攻击动画、血条、受击特效和死亡UI。


## 2026-12-19：共享怪物重生100米可见范围保护

- 代码复核发现共享状态迁移时遗漏了原有的100m玩家距离判断，可能导致远处玩家的AI线程提前认领怪物重生。
- 已将距离判断放回共享锁内，与重生截止时间、死亡标记移除一起原子检查，保证只有范围内的玩家能认领重生。
- 代码提交：5a3af1b2fcea91ea6058c7fc2a70a0f1ae707a46。
- 分析报告：analysis/2026-12-19-shared-monster-respawn-radius-guard.md（提交 0a59cef65171f6ae38c8988e3632f054492f21dd）。
- 验证边界：等待当前提交CI；尚无真机多人重生测试。


## 2026-12-19：战斗公式与加权掉落证据审计

- 复核当前TCP战斗代码：伤害仍为基础攻击15 + conf_Magic.skillAttack，minDamage兜底；经验使用场景spawn exp与等级经验曲线；掉落仍是按怪物等级发放药品的简化方案。
- 当前仓库资产含equipment_attributes、item_hp_heal、magic combat、quest、scene_301等数据，但没有conf_Creature、conf_Award、conf_AwardRand表或已核实的等价提取物。
- 装备属性key 10已用于升级最大生命值；其他属性key尚未与旧Combat.cs攻击/防御公式建立可靠映射，因此未猜测攻击属性或擅自改伤害。
- 结论：目前无法安全实现真实加权掉落及旧版完整攻防公式，必须先获得Creature.drop/Award/AwardRand配置与Combat.cs公式证据。保留现有fallback并明确标记缺口。
- 报告：analysis/2026-12-19-combat-drop-evidence-audit.md（提交 d68888e61df92cdf2ecc108d0998bf9276b0e934）。


## 2026-12-19：怪物视野初始化与击杀状态原子化

- 修复玩家刷新怪物视野时的竞态：此前先读取死亡标记、再 putIfAbsent 初始化共享血量，可能在其他玩家刚完成击杀后重新创建已死亡怪物的HP。
- 现将共享死亡标记检查与HP初始化合并到 monsterWorldLock 内；只有锁内确认仍存活的怪物才进入该连接的进入视野列表。
- 代码提交：95cce8a6983c1d3c4a6375be170cad765427e8b8。
- 分析报告：analysis/2026-12-19-atomic-monster-visibility-init.md（提交 45fd87d21cf333018086cf2f6e73aff7bcc77828）。
- 验证边界：上一版 5a3af1b 的 Android CI 与签名APK构建已成功；本次修复等待新一轮CI/构建，尚无双客户端真机验证。


## 2026-12-19：同屏玩家怪物视野集合同步

- 修复怪物死亡广播只清理击杀者 sentMonsterIds、其他玩家仍保留陈旧怪物ID的问题；该问题可能导致玩家离开再进入场景范围时无法重新收到怪物进入视野包。
- 新增 onlineMonsterViews，按在线角色登记TCP连接实际使用的并发视野集合；怪物离开视野广播同步移除ID，重生进入视野广播同步添加ID。
- 角色断线只清理当前会话对应的视野注册，服务端停止时清空注册表。
- 代码提交：1a3ba8ec814fcb6b8ff8974fe1e44045bbf8626e、a411e997a1e88fcd23ce84647b9a5731b0754390。
- 报告：analysis/2026-12-19-peer-monster-visibility-membership.md。
- 验证边界：等待本次提交CI与APK构建；尚无双客户端移动离开/返回及怪物重生真机测试。


## 2026-12-19：原版客户端旧式HTTP登录链路复核

- 复核当前分支后确认，旧式 GET `/game/login` 已不再返回405：路径映射到 `/login`，校验旧式查询参数后返回安装级guest账号UID。
- GET `/game/roleList` 对应路径读取同一安装级guest账号的角色；TCP 30101 CSLogin也绑定同一GuestDeviceIdentity，不信任SDK传入的UID/token作为认证凭据。
- 因此先前“GET /game/login仍被405阻塞”的判断已过时。当前服务端链路在实现上闭合，但仍未证明原版客户端实际请求命中本地网关、解析返回JSON并连接到TCP服务端。
- 安全边界：这是本地协议测试模式，同一服务端App安装上的客户端共享guest账号，不是生产级多用户认证，不应公网开放。
- 复核报告：analysis/2026-12-19-stock-client-legacy-login-path-reconciliation.md。
- 验证：commit a411e997a1e88fcd23ce84647b9a5731b0754390 的Android CI及签名APK均成功；无原版客户端真机登录验收。

## 2026-12-19 角色登录失败响应与监听边界复核

修复 `CS_CHARACTER_LOGIN (30207)` 请求命中删除保护期角色时未返回 `SC_CHARACTER_LOGIN (30208)` 的静默分支，统一返回 result=1，避免客户端等待无响应。代码提交：`f3667ddeddfe04481db6e3b41c0dc5810777e912`。同时确认服务监听资源HTTP 8787、登录网关19011、游戏TCP 19012；当前区服IP固定127.0.0.1，仅适用于客户端与服务端同设备的本机测试。跨设备连接尚未实现/验证。审计报告：`analysis/2026-12-19-character-login-rejection-and-loopback-boundary.md`。该提交CI待验证，未进行真机测试。


## 2026-12-19：RoleDb 货币/装备/技能快照与装备主键迁移

- 原始源码：重新读取 `源码/ZxGame/RoleDb.cs`。`SaveCurrency` 删除角色全部货币行后插入Map；`SaveEquip` 删除角色全部装备槽后插入(pos,item_id,sn)；`SaveMagic` 与 `SaveShopLimit` 通过 `SaveIntMap` 实现同样的事务全量替换。
- Kotlin：`GameDatabase.kt` 新增 `replaceCurrency`、`replaceEquipment`、`replaceMagic`、`replaceShopLimits`；事务失败回滚，不残留半份快照。
- 关键结构修正：C# `role_equip` 的主键是 `(role_id,pos)`，不是全局 item_id。数据库版本18→19，重建 `role_equipment` 为 `PRIMARY KEY(role_id,slot_id)`，并同步修正新库建表结构。
- 测试：新增 `RoleSnapshotSemanticsTest.kt`，验证装备槽位唯一性、角色归属及跨角色item_id可重复。
- 边界：数据层迁移已做，业务协议读写接线和设备旧库升级验收仍未完成。
- 验证补充：v18→v19 SQLite迁移SQL已在独立SQLite环境执行，旧装备行保留、同角色重复槽位拒绝、跨角色重复item_id允许；该模拟不替代Android设备真实升级。签名APK workflow run 50468790635 已 success，发布资产为 `zx.server0.5.21.apk`；Android完整单元测试run 50468790620仍在运行。

- 读取补齐：新增 `listCurrencies` 与 `listMagicLevels`，分别对应 C# `LoadCurrency`、`LoadMagic` 的Map读取语义；不会把未保存的技能项伪造成默认等级。

## 缺口总清单维护入口

所有未完成、进行中、待验证及已关闭的移植缺口统一维护于 [`GAP_REGISTER.md`](GAP_REGISTER.md)。每轮必须先核对编号和状态，再追加新发现并保留历史编号；关闭缺口必须附代码、测试及所需端到端证据。当前清单含 GAP-001 至 GAP-019。

## 2026-12-19：RoleDb 浮点进度字段与登录恢复转换

- 原始 C#：源码/ZxGame/RoleDb.cs::SaveProgress 将 level/xp/hp/mp 一次更新到 roles；xp/hp/mp 为 float。AutoSave.cs、Combat.cs、Program.cs、AdminTool.cs 均调用该方法。
- Kotlin：GameDatabase.kt schema v17 增加 REAL xp/hp/mp，迁移旧整数XP镜像及 core_progress HP/MP；增加读取/完整保存/经验保存API。GameTcpProtocolServer.kt 登录读取新字段，奖励写回 float XP，断线仅由当前socket执行完整角色进度保存。
- 迁移限制：旧版已截断的小数XP无法从旧数据库恢复；旧HP/MP文本格式可解析时迁移，非法值保留默认值。
- 提交：cc3c6629c4fdd898f4f80c60db567d8bdb5512b8、a78f5236867b767914bb2a741395c43a3eecafba、7ca60d0e7f75043cbbde49e22e8cf436ddb930f0、3618305862e4812a518430948fcccd6426588141。
- 最新代码验证：Android CI run 50467192830、签名APK run 50467192827；等待完成。

## 2026-12-19：RoleDb 场景与位置持久化语义拆分

- C# `RoleDb.SavePosition` 只写坐标；`SaveScene` 独立写场景。登录分别调用 `GetSceneSn` 和 `GetPos`；位置有效条件严格为 x!=0 或 z!=0。
- `Scene.cs` 传送先保存坐标再保存场景；移动停止、AutoSave 和 Program 断线存档只保存坐标。
- Kotlin `GameDatabase.kt` 新增独立 `getSceneSn/saveScene`，修正 `getPosition/savePosition`；TCP 登录分别恢复场景/坐标，移动和断线写入不再覆盖场景。
- 新增 `RolePositionSemanticsTest.kt` 覆盖原点与X/Z判定。
- 提交：`75058a0c1478e03df89b67ecc5bc462f74d278ef`、`b26b56b3588ad0ba954fbd731ea0c3b7d02ccc63`、`36a2cd78b3cae4929d48e298fb569ec361b75e97`、`47258d6c10bca59b385d3a12aaa37b976a98fb66`、`746fb08c63ded3e406e9e0b16f1a4ced1b56fc3a`。
- CI：Android run `50467583669`，APK run `50467583663`；检查时前者 queued、后者 in_progress，未判定通过。


## 2026-12-19：位置/场景读异常回退补齐

- C# `RoleDb.GetSceneSn` 捕获读取异常后回退301；`GetPos` 捕获读取异常后返回 `Ok=false`。
- Kotlin `GameDatabase.getSceneSn` 和 `getPosition` 已补齐相同的异常回退。
- 提交：`d8f77928371ad17ad724ebf4530581539bf1c892`。
- 最新验证：Android CI run `50467692326` pending；签名 APK run `50467692418` in_progress。


## 2026-12-19：CSTransfer（30366）已接入已验证场景

- 原始 C#：`源码/ZxGame/Scene.cs::HandleTransfer/TransferTo`、`Program.cs case 30366`、`GameConf.cs::GetScene`、`SpawnData.cs::ForScene`。
- 协议：读取 field 1 TransferType、field 2 repeated target；校验失败返回空体 30367；成功以 60001 返回场景入口，changeType=9。
- Kotlin：`GameTcpProtocolServer.kt` 新增 30366 分支，使用 protobuf repeated-int 解码；当前只放行已随 APK 验证加载的 scene_301，先向旧场景同伴广播 60004，再清理本连接怪物视野、更新坐标/场景存档、发送 60001 changeType=9、刷新怪物并广播新场景 60003。其它目标明确返回 30367，不伪造缺失的场景数据。
- 代码提交：`fc944db756f09729cfb53c6cf9f94a7ffc2c8240`。
- 验证：Android CI run `50468018168`、签名 APK run `50468018159` 已触发，检查时均 in_progress；尚未取得编译/测试结论，也未做原版 APK 真机传送验收。
- 范围限制：已重新确认源码归档包含 conf_Scene 及 scene_301..scene_306，但当前 Android assets 仅包含 scene_301 刷新表；因此 302..306 的资源打包、场景配置解析、刷怪视野及真实传送仍未完成。GAP-004 保持进行中。


## 2026-12-19：RoleDb.LoadBag/SaveBag 背包快照语义转换

- C# 源码：`源码/ZxGame/RoleDb.cs::LoadBag/SaveBag`。读取字段为 `item_id,sn,num,bag_type`；保存采用角色范围内全量替换，`PRIMARY KEY(role_id,item_id)`，同一物品 SN 可有多个独立实例行，删除+插入在同一事务内提交。
- Kotlin 修改：`GameDatabase.kt` 数据库版本 17→18；将 `role_inventory` 从全局 item_id 主键和 `UNIQUE(role_id,bag_type,page_id,item_sn)` 改为与 C# 一致的 `PRIMARY KEY(role_id,item_id)`，移除按物品 SN 合并的表级唯一约束；升级时重建表并保留既有 item_id、数量、背包类型、页签、品质和更新时间。
- 新增 `replaceInventory(roleId, items)`：事务内删除角色旧快照、按原 item_id 插入全部行，任何主键/外键冲突均回滚；同一 item SN 可保留多个独立实例。新增物品 ID 改为角色范围内分配，消耗/更新/删除均同时限定 role_id 与 item_id，避免跨角色 ID 冲突。
- 测试：新增 `InventorySnapshotSemanticsTest.kt`，验证相同 item SN 的多行快照合法、重复实例 ID 被拒绝。
- 代码提交：`8fc8f34ace74dfe03d3c0c889c914ba19aab8306`（快照 API/迁移）；`9003a23e2211495490b71e14fd4c1fd60cbaf9ca`（语义测试）；`255f0dcc2d9fb89a09d8c227b3cdb64fb84fbad8`（复合主键及角色内 ID 修正）。
- 验证：最新 HEAD 的 Android CI run `50468437728` pending，签名 APK run `50468437737` queued；尚未取得最终结果。未进行旧数据库真机升级验收。
- 边界：这是持久化层的 C# 语义对齐；现有客户端背包增减/堆叠协议仍需逐项核对，不能据此宣称背包完整业务闭环完成。


## 2026-12-19 — Magic.cs 技能升级消耗规则回归覆盖

- C# `Magic.cs::HandleMagicLevelup` 与 Kotlin `GameTcpProtocolServer.kt` 的升级扣费规则已逐分支对照。
- 将 Kotlin 规则提取到 `MagicCostCatalog.costsForLevel`，并新增 `MagicCostSemanticsTest`：同币种多行累加、显式0消耗保持免费、等级配置缺失时才使用铜钱兜底。
- 原有 `GameDatabase.tryUpgradeMagic` 已在同一SQLite事务中完成余额校验、扣费和技能等级递增；登录/查询通过 `scGetMagicInfo` 读取数据库等级。此处未改动数据库事务实现。
- 提交：`8ddf985c171f5ccf00734d1067bc0cf7b9f4ab00`、`3afdb2dde12ce81f7d0be3eea66764fee646912c`、`8c8773f2eefeb576249ec9ae3c3dbdb4277381f4`。
- 验证：等待提交后的 Android CI；尚无原版客户端真机升级/重登验证。


## 2026-12-19：角色登录恢复全部已存货币

- 检查 `GameTcpProtocolServer.kt` 登录初始化发现：虽然数据库已提供 `listCurrencies(roleId)`，登录包仍只发送铜钱 1103；除经验 1104 外的其他已持久化货币不会恢复到客户端界面。
- 已修正 `scRefreshCurrencySnapshot`：从角色货币表读取所有已存货币、按 key 排序发送，经验 1104 仍单独以 silent 包发送；对没有货币记录的旧角色仍补发铜钱 1103（值为 0）。
- 提交：`bbbddccf378873d8a77c2652a5d80b698c58debb`。
- 边界：这是登录货币同步补齐，不代表商店购买、奖励发放等所有货币变更路径均已逐项验收；等待 CI 和客户端实测。


## 2026-12-19 源码复核：新角色初始状态与登录快照

本轮重新读取用户上传的 `源码.zip`，直接对照：
- `ZxGame/State.cs::LoadPlayerState`：加载角色背包/货币/装备/技能/商店限购；缺少铜钱1103时补100000，缺少银元宝1101时补100000；仅当货币账本为空且背包为空时发放狗皮膏药203479×5。
- `ZxGame/RoleDb.cs::LoadCurrency/LoadBag`：分别读取角色货币和背包快照。
- `ZxGame/Login.cs` 中登录爆发与 `ZxGame/State.cs::SyncFullState`：先发背包物品和已装备物品，再发37421装备槽快照、30344货币和32902技能快照。
- `ZxGame/data/all_conf/conf_Item.tsv`：203479为狗皮膏药；203480为粗制小黄丹。由此确认Kotlin旧版给新号发203480×1与原版不符。

Kotlin修正：
- `GameDatabase.ensureStarterInventory` 现在只补齐缺失货币键（1103/1101各100000，不覆盖已有余额）；只有货币账本原本为空且背包为空时才发203479×5。
- 新增 `StarterStateParityTest.kt`，覆盖新角色默认值、已有余额不覆盖、旧角色不重复发放初始药品。
- 代码提交：`98789e0ce7377fc47f7ce676f4c3d802e78a7dfc`；测试提交：`84284b36186a30ad44b954b86c3c5619306036ed`。
- 验证：相关CI已触发，提交时处于排队状态；测试通过前不标记为已验证。该修复仅对齐新角色初始化，不代表全部角色存档、商店限购或完整登录链路已验收。


## 2026-12-19：商店限购快照写入边界修复

- `GameDatabase.replaceShopLimits` 原先未执行与 `saveShopLimit` 一致的输入校验，可能接受非法 roleId、goodsSn 或负购买计数。
- 新增纯规则校验 `isValidShopLimitSnapshot` 并在事务前拒绝非法快照；空Map仍代表合法清空。
- `ShopLimitSemanticsTest` 覆盖有效、非法及清空三类边界。
- 提交：`009986b474fd6bcc00ce094cdc36e5e3b7655c72`（实现）、`85c424b953db6ebdda7fa225b21c19813f899963`（测试）。购买协议handler尚未转换，不将数据层修复计为商店功能完成。


## 2026-12-19：Shop.cs / 商店协议购买闭环（首批）

- 对照 ZxGame/Shop.cs::HandleShopBuy/PushShopLimit 和消息源码 CSShopBuy(30361)、SCShopBuy(30362)、CSQueryShopLimit(30381)、SCSyncShopLimit(30363)、DGoodsBuyRecord，转换请求/响应字段和限购记录嵌套结构。
- 原始配置从 conf_ShopGoods.tsv 取444行商品，按列映射商品SN、物品SN、货币、单次发货数、价格、绑定标记、限购数、最低等级；再从 conf_Item.tsv 读取物品堆叠上限与品质；4条商品的itemSn未出现在该配置表，沿用C# GetItem为空时的默认值overlap=999、quality=0。压缩资源新增 android-test-server/app/src/main/assets/data/shop_goods.tsv.gz.b64，解析器为 ShopGoodsCatalog.kt。
- GameTcpProtocolServer.kt 接入30361购买、30381限购查询。成功路径发30344货币更新、30001物品变化、30363限购同步，再回30362；错误码按C#映射：1无效商品/数量、2余额不足、3限购/堆叠上限、4等级不足。
- GameDatabase.purchaseShopGoods 将余额扣除、背包堆叠/新增、限购次数更新放进一个SQLite事务；避免旧式分步写入造成扣款后未发货。replaceShopLimits 输入校验已统一。
- 测试：ShopGoodsCatalogTest、ShopLimitSemanticsTest；Android Test Server CI run 50470914886 success（全量单元测试通过）；签名APK run 50470914895 success，已覆盖更新 testserver-v0.5.21 Release 的 zx.server0.5.21.apk（资产更新时间 2026-12-19 09:30:41Z）。未进行原版客户端真实购买回放。
- 未覆盖：30343 NPC出售及Shop.cs其余交易/摆摊/拍卖case未转换。原版HandleShopBuy虽读取bind列，但实际GiveItem链未消费该值，当前不作为购买逻辑缺口。本批不代表整个Shop.cs完成。


- 后续源码精度补齐：商品配置资产现包含 conf_Item.itemQuality 与 overlapNum；4个商品SN缺少 conf_Item 对应行，沿用 C# GameConf.GetItem 返回 null 后的 overlap=999/quality=0 默认。购买次数计数增加 Int.MAX_VALUE 溢出保护。相关提交：a438111f（资产品质列）、5ad2177d（Catalog品质字段）、01af92a9（字段测试）、36073a2a（购买品质持久化）、ae6a8182（handler传入品质）、3e5c616f（限购计数溢出保护）。


## 2026-12-19：NPC商店出售/出售记录/赎回协议首批转换

- 对照C#源码 ZxGame/Shop.cs::HandleNpcSale 与 ZxGame/NpcShop.cs::HandleNpcShopReal，接入CSNPCShopSale(30343)→SCNPCShopSale(30348)、CSNPCShopSaleRecords(30353)→SCNPCShopSaleRecords(30354)、CSNPCShopRestore(30336)→SCNPCShopRestore(30337)。
- 30343按field2 repeated itemIds、field3 repeated nums读取；缺少数量时默认1，非正数量按原版出售逻辑归一为1；逐项通过持久化itemId消费背包，再同步30001物品变化、30344铜钱和30348结果。
- 30354返回 repeated DItem，字段1=itemId、2=sn、3=num、11=quality。出售记录使用role_data key=npc_shop保存，NpcShopLedger.kt负责JSON读写和合并；30336根据itemId/num核对出售记录，检查铜钱和背包堆叠空间，返还物品、扣铜钱、减少出售记录并回30337。
- 原始conf_Item中recoverValue非零的ShopGoods关联物品共271条，生成shop_item_recovery.tsv.gz.b64；其余ShopGoods商品按C# recoverValue=0时的quality兜底。没有把全体conf_Item误报为已导入。
- 新增NpcShopLedgerTest与ItemRecoveryCatalogTest。CI run 50471921732/50471921784正在排队/运行，需等待最终结果。
- 后续修复：新增GameDatabase.sellNpcItems/restoreNpcSale，将背包、铜钱和role_data/npc_shop账本变更合并到单个SQLite事务；进程内stateLock仍用于协议handler串行化。当前ItemRecoveryCatalog仅覆盖ShopGoods关联itemSn中271条正recoverValue，赎回overlap仅对ShopGoods商品精确，其他物品默认999；非商店物品的全量conf_Item recoverValue/overlap仍待导入。尚未进行原版客户端真机回放。

- 原子化实现提交：`323a65be`（sellNpcItems/restoreNpcSale事务）、`19cc1d6a`（handler改为调用原子API）。



### 2026-12-19 NPC物品配置扩展补记

重新扫描归档中的 `ZxGame/data/items.tsv`，共2991条唯一物品。核对 `GameConf.cs::ItemInfo` 的映射字段后，扩展 `ItemRecoveryCatalog` 解析 overlap/recoverKey/recoverValue/quality，并让NPC赎回优先使用该目录的堆叠上限。完整资产仍未打入APK，运行时兼容旧271条恢复价资产；因此该项状态仍为部分转换，非商店物品堆叠上限仍有缺口。


## 2026-12-19：本轮重新核对 Shop.cs 转换边界

- 重新读取原始 `Shop.cs`、`NpcShop.cs`、`GameConf.cs` 并与 Kotlin handler / SQLite 数据层核对。已存在的30361、30381、30343、30353、30336处理器均有对应Kotlin接线，本轮未重复造轮子。
- 明确原始 `Shop.cs` 中30020货币兑换、327xx交易、3736x摆摊等消息仍进入C# `DomainReply` 通用应答。当前没有足够原始业务逻辑证据支持把这些case实现为真实兑换/交易/摆摊功能，故记录为缺口而非臆造。
- `GameConf.cs` 的 `ExchangeMoneyRow` 映射为 `sn/exchange/need/multiple`，源表 `ZxGame/data/exchange_money.tsv`；需进一步找到真实请求调用链和协议消息字段后再接入。
- 本轮CI验证的是HEAD `dfa897e7204ad0eb173bbff3ae067718de3b44aa`：Android CI run `50472850661` success（协议契约、Web注册回归、完整单测、debug APK均通过）；签名APK run `50472850635` success，发布 `testserver-v0.5.24` 的 `zx.server0.5.24.apk`。这不代表原版客户端业务验收。


## 2026-12-19：Exchange.cs 货币兑换业务首批转换

- 原始C#：`ZxGame/Exchange.cs::HandleExchange`，`CSExchangeMoney.cs`（30020：sn=1、times=2、sequence=3），`SCExchangeMoney.cs`（30021：result=1、sequence=2、sn=3、times=4）。
- 配置：`ZxGame/data/exchange_money.tsv`唯一行 `1 / 1101 / 1102 / 1`，对应兑换目标货币1101、支付货币1102、每次支付倍率1。
- Kotlin：新增 `ExchangeMoneyCatalog.kt`、资产 `data/exchange_money.tsv`；`GameTcpProtocolServer.kt`接入30020，按C#规则times限制1..999，配置不存在回result=1、余额不足回result=2；成功时回30344支付/获得货币快照及30021。
- 数据库：新增 `GameDatabase.exchangeCurrency`，同一SQLite事务中校验余额、扣除支付货币、增加目标货币；溢出异常回滚。
- 测试：新增 `ExchangeMoneyCatalogTest`；补充 `SourceProtocolContract` 中30020/30021字段表。待最新CI与客户端实测。
- 边界：只转换货币兑换；交易/摆摊/拍卖仍需继续逐文件追踪，不以Shop.cs通用应答代替真实业务实现。


## 2026-12-19 — SecuritiesTrade.cs 协议契约登记
- 对原始 `ZxGame/SecuritiesTrade.cs` 39101–39118 逐一核对 `ZxProtocol/Messages` 的实际类名和 `WriteTo` 字段。
- `SourceProtocolContract.kt` 增加 18 个消息与四个嵌套数据结构；新增 `SecuritiesTradeProtocolContractTest.kt`。
- 这是协议元数据转换，不是证券交易业务 handler 移植；业务仍列入 GAP-013，后续需实现和回归验证。


## 2026-12-19 — UnionAuction.cs 协议契约登记
- 对照 C# 消息 `CSUnionAuctionList`、`SCUnionAuctionList`、`CSUnionAuctionBid`、`SCUnionAuctionBid` 和 `DUnionAuctionItemInfo`，登记 31668–31671 wire schema。
- 新增 `UnionAuctionProtocolContractTest.kt`。本次仅转换协议元数据，运行时帮派拍卖功能仍未移植。


## 2026-12-19 — SecuritiesTrade 领域逻辑初步移植
- 新增 `SecuritiesTradeLedger.kt` 与对应单元测试，完成核心账本规则和JSON快照。
- 严格遵循原始服务端边界：不自动撮合、不生成虚构成交、不执行无证据的超时结算。
- 目前尚未接入 TCP dispatcher 与 SQLite/角色货币事务，后续仍需完成运行时闭环。


## 2026-12-19 — SecuritiesTrade.cs 运行时接线
- `GameTcpProtocolServer.kt` 已接入39101–39118完整请求分支及对应SC响应：存取款、密码/解锁、证券总览、挂单/撤单、盘口刷新和订单记录。
- `GameDatabase.commitSecuritiesTrade` 在单个SQLite事务中同时写入 `server_data(securities_trade)` 与角色货币余额delta，保证存款扣款/证券入账、取款证券扣减/角色入账原子提交；失败回滚。
- 通过证券专用锁保护服务端全局账本读改写，避免并发覆盖。
- 状态：运行时接线代码已提交；本轮最新HEAD CI仍需完成，且尚未完成原版APK真实协议回放。成交记录保持空，不实现无源码依据的撮合/超时结算。

## 2026-12-19 — UnionReal.cs 基础成员关系运行时
- 新增 `UnionMembershipLedger.kt` 与 `UnionMembershipLedgerTest.kt`，覆盖建帮、申请/审批、退帮、帮主交接、踢人、唯一成员关系及持久化。
- `GameDatabase.commitUnionLedger` 原子保存 `server_data(unions)` 并扣除建帮5000铜钱；单调 `union_id` 也在同一事务更新。
- `GameTcpProtocolServer.kt` 接入31601、31603、31613、31607、31609、31617、31619、31633，成员摘要按数据库真实角色信息构造。
- 兼容原 C# `UnionBookState` JSON PascalCase、数值 Members 数组、Positions 字典；保留未移植字段。
- feature分支APK编译通过；完整单元测试及客户端协议回放待验收。



## 2026-12-20：UnionAuction.cs 领域账本移植

- 从 `feature/union-auction-ledger` 审查并移入 `UnionAuctionLedger.kt` 与 `UnionAuctionLedgerTest.kt`。
- 代码提交：`b5934b1615d091dbebef50311a2730edbb39b7d1`；测试提交：`933f08ef0761d2686c8ad273be1844a8758a28fc`。
- 转换规则覆盖：价格加价档位、竞拍人版本冲突码7、自竞价码6、1106余额不足、最多同时竞拍两件、旧领先者退款指令、竞价后20分钟截止、未竞拍标的4320分钟过期、JSON快照。
- 尚未转换：数据库持久化、1106帮贡扣除/退款原子事务、31668–31671 TCP handler、到期邮件发货及幂等。当前为领域层移植，不是端到端功能。
- 本轮CI尚未运行完成；不标记测试通过。


## 2026-12-20：UnionAuction.cs 持久化与竞价协议接线（第二批）

- 本轮重新扫描 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与前轮一致。
- 新增 `GameDatabase.commitUnionAuction(ledgerJson, currencyDeltas)`：在同一个SQLite事务内提交 `server_data(union_auction)` 和任意多个角色的1106帮贡余额变更；负delta扣款、正delta退款，余额不足/溢出/SQLite异常时整体回滚。
- 接入TCP请求31668/31670，响应31669/31671。列表按当前角色帮派过滤；竞价使用当前持久化帮派和拍卖账本、验证nowBidder、价格、最多两件、帮贡余额，并将竞价扣款与上一领先者退款连同账本原子提交。在线上一领先者会收到1106余额刷新；离线退款留在数据库余额中。
- 代码提交：`e38aba24fcfdccfeff01a50dd1e3309ccc929517`（SQLite事务）；`a2b4052fed2daec4f9dfd1ff00e085419a43beb4`（TCP接线）；`af6c9c322b42ae81976f9f3cda1966a6dfd597c8`（退款在线刷新）。
- 当前仍未实现：超时惰性结算和邮件发货/幂等；无权威上架来源，未开放自动上架；列表只返回当前未过期标的，不会自行移除过期行；角色退出/入帮变化时拍卖归属策略仍待按原版客户端行为验证。
- 协议响应按原始 `UnionAuction.cs` 字段定义构造，DItem bagType暂按1；需原版APK抓包确认该字段值及整包行为。
- 验证状态：代码已提交，CI/APK构建待本轮Actions完成；没有原版APK真机验收。


## 2026-12-20：UnionAuction.cs 到期结算与发货Outbox（第三批）

- 本轮复扫 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与基线一致。
- 数据库版本升至20；新增 `union_auction_mail_outbox`，以拍卖item_id为唯一幂等键，记录赢家角色、物品SN/数量/品质、已付帮贡和创建时间。新安装与旧库迁移均创建该表。
- 新增 `commitUnionAuctionSettlement`：拍卖账本移除到期标的与赢家发货outbox写入在同一SQLite事务完成；唯一键防止同一标的重复生成发货任务。新增查询未投递任务及投递后标记接口。
- 31668列表刷新现在执行惰性超时结算；只有账本与outbox成功落库后才返回刷新列表。无出价超时标的只下架，有出价标的创建赢家交付任务。
- 加强领域测试：验证结算记录保留赢家、支付金额、物品SN和数量。
- 代码提交：`f495fa025f557f2a86c771dca25f2a5b4a78f553`（数据库版本20/outbox）；`ef6f58f0d35f33d7d244f708cb0a4a8060f70c1c`（列表惰性结算）；`9824350e4454e2a2161d4e12767337dc0a98e9f5`（结算断言）。
- 重要限制：outbox 已持久化且幂等，但当前Kotlin服务端尚无30401/30404完整邮件箱和附件领取handler，因此不能称“邮件已发到客户端”或“物品已交付”。后续需将outbox消费者接入Mail.cs邮箱协议，并将领取与背包入库做原子事务。
- 验证状态：本批提交后的CI/APK构建尚待Actions结果；无原版APK真机验收。


## 2026-12-20：拍卖发货队列接入原版邮箱查询

- 复核原始 `源码/ZxGame/Mail.cs` 与协议消息：30408请求邮件列表、30401响应；30404领取附件/30405结果；30402已读/30411；30406删除/30407。原始MailEntry字段包括Id/Date/EndTime/Copper/Type/MailType/From/Title/Content/Read/Claimed/Items，拍卖邮件标题“帮派拍卖成交”、type=1、30天有效。
- 新增 `GameDatabase.deliverUnionAuctionOutboxToMail`：在同一SQLite事务中把未投递outbox行追加到角色 `role_data(mail)` 邮箱JSON，并标记outbox完成；事务失败时两者一起回滚。邮件附件按Mail.cs Items字段保存。
- TCP新增30408处理：先将该角色拍卖outbox投递到mail，再按原版SCQueryMails/DMailInfo/DMail字段结构回30401；邮件分组、状态、附件和时间均从持久化邮箱读取。
- 代码提交：`5b57b64860a588fd85a72cf6bfe6cb6221849fb6`（原子写入邮箱）；`afad540b44b40ab6c44190fafec74a6268b37ef6`（30408/30401邮件查询）。
- 尚未完成：30404领取附件/30405回包、30402已读、30406删除；物品附件领取尚未原子写入背包，因此不能声称邮件完整功能或物品领取完成。还需对照原版GiveItem/GrantMoney的背包叠加、容量、品质与货币行为实现事务化领取。
- 源码复扫仍为7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 本轮CI/APK构建需以最新Actions结果为准，原版APK真机未验收。


## 2026-12-20：Mail.cs 邮件读/领/删链路移植（第四批）

- 本轮复扫 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与既有基线一致。
- 按 `源码/ZxGame/Mail.cs` 及 `DMail.cs`、`DMailInfo.cs`、`DEndTime.cs`、`DAward.cs`、`DAwardBean.cs`、`DMailType.cs` 的 WriteTo 字段逐项核对：30408/30401邮件查询、30402/30411已读、30404/30405领取、30406/30407删除。
- 新增 `GameDatabase.claimMailAttachments`：SQLite单事务读取邮箱、校验未领取状态、将物品按目录堆叠上限分堆写入背包、发放铜钱1103、标记邮件已读/已领取并持久化邮箱。事务任一步失败则回滚，避免双领和先标记后发奖导致丢失。
- TCP新增30402、30404、30406 handler；领取成功下发30001物品变化、30344铜钱余额刷新和30405领取结果。邮件列表30401按原始DMail字段编号序列化，删除响应按SCMailRemove的repeated DMailType结构回包。
- 拍卖outbox投递生成的邮件附件现在保留品质字段；领取邮件时按ItemRecoveryCatalog提供的堆叠上限分堆入包。
- 新增 `MailProtocolContractTest.kt`，并扩充 `SourceProtocolContract.kt`，登记8个304xx消息和DMail/DMailInfo/DEndTime/DAward字段合同。
- 本批主要代码提交：`ee1e7b33f71708bd455224749b208478e56e98fd`（领取事务）；`5e822eefc1cf7a81d9227f1b9d15fa21db1e4753`（邮件读/领/删handler）；`8494e1253db236c3f30c13eef2e24561cf89331e`（堆叠上限取值修正）；`bcc1223dbdf791d2249a7575ebea1da82dc17d3a` 与 `2644c63265e0c874934eb88bf0101cd10489c90f`（品质字段和货币刷新修正）；`964f056539de21eb26c5c98b62983d399ba0692a`、`8c86c1c636f1fe026325994cb4d6be28e97243a3`、`2ef0aba124b8df132c666337de90d29e9ad7d18d`（协议清册及测试）。
- 尚未完成：30409/30410红点邮件；31625/31626帮派邮件；MailOnLogin欢迎礼包和在线DeliverMail推送；背包容量/满包时GiveItem的原版行为需进一步对照。当前邮件读/领/删和拍卖邮件查询已接入，但不等于Mail.cs全文件及所有投递来源完整移植。
- 验证状态：最近CI/APK run需等待最终Actions结果；此前快速连续提交触发的旧run已被取消，不能将cancelled算作通过。无原版APK真机验收。


## 2026-12-20：未读红点与帮派邮件（第五批）

- 本轮重新扫描 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，未发现新增文件。
- 重新直接检查 `源码/ZxGame/Mail.cs`、`源码/ZxGame/UnionReal.cs` 及 `CSRedPointMail.cs`、`SCRedPointMail.cs`、`CSSendUnionMail.cs`、`SCSendUnionMail.cs`。确认30409请求无字段、30410 field1 repeated bool；31625 title/content分别field1/2，31626 errorCode/mailTimes分别field1/2。
- 新增30409/30410未读红点查询handler：按邮件Type分组，逐组返回是否存在未读邮件。
- 新增31625/31626帮派邮件发送handler：只允许UnionBook中LeaderId对应帮主发送；给其他成员创建Type=1、MailType=1、14天有效的普通邮件；更新UnionData.MailTimes并回包。
- 扩充 `SourceProtocolContract.kt` 与 `MailProtocolContractTest.kt`，登记30409/30410和31625/31626的原始字段合同。
- 关键限制：源代码只证明MailTimes递增，未发现每日重置/次数上限规则，本移植不擅自添加；源代码帮邮发送者排除帮主本人；当前实现为逐个成员保存邮箱，再更新帮派MailTimes，尚非跨角色单事务，若中途DB写失败可能出现部分成员收到邮件，需后续补成事务式批量投递；在线成员的即时30401推送暂未接入。
- 本批提交：`c9f3609a17e4584cff3ebe1a8206c7b39f0e1c91`（红点和帮邮handler）；`7859a74bedf421dbeea237c7b7327c58c56bb2c8`（协议清册）；`63f52f24495d078854c9ec3b02d7b044f86c011c`（协议测试）。
- 尚未完成：MailOnLogin开服贺礼及WelcomeSent持久化；在线DeliverMail的30401推送；帮派邮件历史31654；GM邮件入口；帮邮跨角色事务化；原版APK真机验收。
- 验证状态：本批提交触发CI/APK构建，等待最终结果；不能将旧run cancelled计作通过。


### 2026-12-20：登录欢迎邮件 MailOnLogin 移植

- 原始依据：`源码/ZxGame/Mail.cs` 的 `MailOnLogin`：仅当 `WelcomeSent=false` 且邮箱为空时创建欢迎邮件；设置 `WelcomeSent=true`；邮件发件人“系统”、标题“开服贺礼”、内容“欢迎来到 1区-梦起河阳，附件已备好，请及时领取。”、铜钱888、物品203479×3、有效期30天；登录收尾推送30401。
- Kotlin 新增 `GameDatabase.ensureWelcomeMail(roleId, nowSeconds)`，在SQLite事务中原子写入欢迎邮件与 `WelcomeSent`，旧邮箱JSON无该字段时默认false；邮箱非空时不发，已发标志为true时不重发。
- 新增 `sendMailList` 统一构造30401，角色登录场景初始化及同伴状态发布后执行欢迎邮件检查并推送；30408查询邮件复用同一构造器。邮件附件字段保留品质映射；铜钱领取仍由既有30404事务处理。
- 提交：`05ae4b56a7933c1640d28f732bbc444939992d6a`（数据库事务）、`ea3b513a4273730b5be1dc8d9d2fcb38d1fca45`（登录推送）。
- 验证状态：新提交已触发 Android CI 与签名 APK workflow，run 仍排队；在两条流水线成功前不标记构建通过，尚未原版APK真机验收。
- 源码复扫：`源码.zip` 7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与既有基线一致。


## 2026-12-20：帮派邮件历史31654/31655与原子投递补齐

- 本轮复扫 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，未发现新增源文件。
- 直接复核 `源码/ZxGame/UnionSearch.cs`、`源码/ZxGame/UnionReal.cs`、`CSUnionMailList.cs`、`SCUnionMailList.cs`、`DUnionMailInfo.cs`：31654请求无字段；31655 field1 repeated DUnionMailInfo、field2 sendMailToday；DUnionMailInfo字段1 senderId、2 senderName、3 timestamp、4 title、5 content。
- 31654 handler按当前角色所属帮派读取 `server_data(union_mail)`，31655按原始字段回传最近30条记录及MailTimes。30条保留上限来自UnionSearch.cs的明确实现。
- 帮派邮件发送改为一个SQLite事务同时保存所有成员邮箱、`server_data(unions)` 的MailTimes和 `server_data(union_mail)` 历史；成功提交后才推送在线成员30401。另加unionMailLock串行化同一服务进程内并发发送。
- 扩充 `SourceProtocolContract.kt` 与 `MailProtocolContractTest.kt`，登记31654/31655和DUnionMailInfo字段合同。
- 代码提交：`ccc4821a4ef93222bdaeba20738641ec773563d4`、`0ede07bbec4252f182029d442c531d4e8ac97ba1`、`9a242b1c956d9c7eee6ecf580bc7dcd9b60b8355`、`6ba7a04d`、`2c66ffbc45c23ca6927344d3c608c9436ed66bde`、`808e126450c737aec9c044d535e1a1527e9d1030`。
- 验证：`9a242b1c` 的Android CI与签名APK workflow均成功；`6ba7a04d` 的签名APK workflow成功，但对应CI被后续提交取消；最新协议合同测试提交 `808e1264` 的CI/APK run需以其自身Actions最终状态为准。无原版APK真机验收。
- 尚存边界：MailTimes原始字段注释为“今日帮邮已发次数”，源码中可见递增但未找到每日重置/次数限制实现，因此没有自行增加重置逻辑；帮派日志31646/31647事件contentId来源仍无证据；GM邮件入口仍未实现。


## 2026-12-20：全量源码归档与Kotlin树覆盖复核

- 归档完整盘点：7044条目、7044唯一路径、重复0、ZIP CRC检查通过；SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 归档C#文件2176，其中bin/obj生成文件28，非生成源码候选2148：ZxProtocol 1985、ZxGame 150、ZxUiShell 11、ZxGateway 1、ZxTools 1。归档不包含Kotlin/Java。
- 当前GitHub分支Kotlin文件120：main 75、test 45；tracked C# 0。该数量不是转换率，逐文件映射尚未覆盖全部2148个源码候选，见`SOURCE_CONVERSION_REGISTER.md`和GAP-020。
- 本轮生成7044行归档路径元数据CSV：`source_zip_inventory_2026-12-20.csv`。CSV只含路径、压缩/解压大小、扩展名、分类和处理方式，不含源码内容。
- 重新核对怪物/掉落源文件：`ZxGame/Combat.cs`、`Scene.cs`、`Program.cs`、`Party.cs`，以及`CSTeamSettings.cs`、`DDropItem.cs`。映射与缺口详见SOURCE_CONVERSION_REGISTER本轮章节及GAP-021。
- 重要更正：Party.cs 30635注释声明field11=PickFlag，但handler循环实际未应用field11；Kotlin自由/轮流拾取实现不能标记为已证明的原版服务器行为。
- 最新代码提交`bd54a956cb6999aea46709868c140b2c9a8f97b6`：轮流拾取游标改为先peek、持久化掉落、再commit游标，保存游标失败回滚内存游标；新增PartyLedgerTest覆盖。该提交的自动化CI仍在运行时，签名APK workflow已成功（run 50554257916）；CI run 50554257978的协议回归与Web注册回归已通过，全量单测尚在运行，不得提前标记CI成功。

- **最终Actions结果（提交 bd54a956）**：Android Test Server CI run `50554257978` completed/success；协议合同回归、Web注册回归、完整单测、Debug APK构建、校验和及测试APK上传全部成功。签名APK workflow run `50554257916` completed/success；永久签名构建及私有测试Release资产发布成功，artifact upload因仓库配额耗尽而跳过。

## 2026-12-20：ZxGame 150文件全量初筛与缺口推进

- 重新读取ZIP内全部150个非生成ZxGame C#文件，生成文件级方法审计CSV（150行，SHA256 `e8d67fd9e5d12c50e18d7a944a66321b8a27dc3121d513820cba8b23a22f8117`）。
- 初筛统计：1096个协议case；16个文件有DomainReply；14个域文件注释声明的通用回包缺口合计609；4个文件含TODO/待实现标记。
- 609只代表原始C#源码注释，不代表Kotlin当前缺口。后续必须按消息ID检查Kotlin分发和业务副作用。
- 新增GAP-022，P1；重点映射Combat/Scene/Party/Team/Item/Bag/Equip/Social/Role。
- 本轮代码提交`2f4c28e6562bb9e4a50fc1ff5e84a66a463a4805`：新增SQLite批量原子保存；共享掉落记录与轮流拾取游标一起提交；失败时恢复内存账本快照；新增数据库触发器回滚测试。CI与签名构建正在运行，待结果。


## 2026-12-20：原子持久化修复的Actions最终验证

- 代码提交：`2f4c28e6562bb9e4a50fc1ff5e84a66a463a4805`。
- Android CI run `50554786890`：completed/success；协议合同检查、Web注册回归、完整单元测试、Debug APK构建、校验和及测试APK上传均通过。完整单元测试已通过，包含新增`saveServerDataBatchRollsBackAllRowsWhenSecondWriteFails`故障注入测试。
- 永久签名APK run `50554786972`：completed/success；永久签名APK构建和私有测试Release资产发布成功；Actions Artifact因仓库配额耗尽跳过。
- 原子边界：共享掉落账本和轮流拾取队伍游标通过同一SQLite事务写入；写入失败时数据库回滚，内存掉落账本恢复快照、队伍游标回滚。背包奖励仍由独立事务发放，依靠`inventory_grants`稳定grantKey保证重复请求不重复入包。
- 仍未关闭：共享掉落账本单字段4MB限制；SQLite完全不可用时掉落奖励会失败并抛出异常，调用层韧性/重试策略还需继续验证；掉落记录与背包发奖不是同一事务，但现有幂等键覆盖已确认的崩溃窗口。
- ZIP本轮重新全量扫描：7044条目、唯一路径7044、CRC通过、SHA256仍为`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。新清单`source_zip_inventory_2026-12-20-r2.csv`（7044条路径元数据）及ZxGame初筛审计表`zxgame_source_method_audit_2026-12-20.csv`保存在本轮对话文件输出中。


## 2026-12-20：原始 SQLite/WAL/SHM 与运行日志实读（本轮新增证据）

- 本轮重新扫描归档：7044 entries、7044 unique paths、0 duplicates、ZIP CRC通过；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。本轮实际隔离提取并读取5个`.db`、4个`.db-wal`、4个`.db-shm`、27个`.log`；未读取`.pfx`。所有原件仅在本地分析副本中使用，未上传原始数据库、日志或身份字段。
- 5个数据库均能通过SQLite只读检查，`PRAGMA integrity_check=ok`。其中Debug服务端库`源码/ZxGame/bin/Debug/net8.0/zx.db`含177个角色、226条背包记录、366条货币记录、2162条role_data、35条server_data；Release publish库含171个角色、223条背包记录、360条货币记录、2089条role_data、35条server_data。不同构建目录数据库是不同快照，不能相互覆盖或当成同一份库。
- 原始C#数据库表结构与Android Kotlin测试服务器数据库不是同一schema。原库主要为`roles(id,uid,name,profession_sn,level,xp,hp,mp,create_time,last_login,pos_x,pos_y,pos_z,scene_sn)`、`role_bag(role_id,item_id,sn,num,bag_type)`、`role_currency(role_id,key,value)`、`role_data(role_id,key,value)`、`role_equip`、`role_magic`、`role_quest`、`role_shop_limit`、`giftcodes`、`server_data(key,value)`；Kotlin侧为`accounts/roles/role_inventory/role_currency/role_data/server_data/inventory_grants`等。必须增加显式、事务化、可重复验证的旧库导入/字段映射；不能把原始数据库忽略后只创建空数据集，也不能把两个schema名称直接等同。
- 原始`server_data`中真实存在`parties`、`groups`、`unions`、`union_mail`等状态键；`parties` JSON包含Teams数组及LeaderId、TeamType、Members等字段。当前样本没有足够证据证明原版PickFlag运行时分配规则，不能仅凭该持久化结构推断自由/轮流拾取语义。
- 原始运行日志提供了可核实的场景行为证据：多份ZxGame日志出现`60003`场景怪物进入/增量同步、`60004`移除同步、`61306/61013`击杀、`60041`掉落对象；日志样本中存在掉落物品SN `203479`，部分旧日志记录怪物移除延迟约1.5秒，另有`[AI] ... respawn`记录。该日志是构建运行日志，不能替代C#源码对25秒复活常量和100m门控的权威证据；不同日志批次也可能对应不同版本/参数，不能把1.5秒移除延迟误读为复活时间。
- 日志样本的掉落行为证明旧运行版本确实向客户端发送地面掉落对象，但不能证明完整掉落概率、队伍分配、PickFlag、拾取权限或所有物品来源。原始`Combat.cs`中的真实奖励算法仍有TODO；Kotlin配置驱动掉落是移植侧实现，不得宣称已逐字复刻原版奖励算法。
- 本轮只输出脱敏结构与统计，不输出UID、角色名、密码散列、票据或完整业务JSON。原始数据库与日志未提交GitHub。


## 2026-12-20：旧 C# SQLite 导入器实现首版

- 新增 `LegacySqliteImporter.kt` 与 `LegacySqliteImporterTest.kt`。
- 导入器在目标库单事务内迁移角色/账号映射、等级经验生命法力、场景坐标、背包物品、货币、角色JSON状态、任务、装备、技能、限购、删除保护期及server_data；源库以只读方式打开，要求数据库旁保留WAL/SHM以读取已提交页。
- 通过`legacy_csharp_sqlite_v1`标记保证一次性导入；目标已有同键数据不被覆盖。缺少必需源表或中途失败时事务回滚。
- 自动化测试覆盖真实旧表名与列名的迁移、角色/背包/货币/位置/队伍状态保存、重复导入不重复写入、缺少必需表时回滚。
- 首版不导入网关凭证/密码哈希；原始背包和装备schema没有品质与分页字段，导入目标采用默认值；旧uid映射为client_uid不等于账号认证体系已兼容。正式切换前还需针对多版本旧库和WAL快照做兼容验证。
