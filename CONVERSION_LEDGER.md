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
