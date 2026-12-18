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
| ZxProtocol/Messages/SCCharacterQuery.cs | — | 待转换 | 依赖完整DCharacter嵌套类，不以元数据代替 |
| ZxProtocol/Messages/DCharacter.cs | — | 待转换/依赖阻塞 | 引用了DExterior、DWearShowPriority、DIntKeyIntValue；在当前已解压的原始源码目录中未找到这3个定义文件，不能凭空补写 |
| ZxProtocol/Messages/DCharacterDiy.cs | — | 待转换 | DCharacter嵌套依赖 |
| ZxProtocol/Messages/DDressSelect.cs | — | 待转换 | DCharacter嵌套依赖 |
| ZxProtocol/Messages/DEquipInfo.cs | — | 待转换 | 还依赖DIntKeyIntValue（当前源码目录缺失） |
| ZxProtocol/Messages/DExteriorPrioriry.cs | — | 待转换 | DCharacter嵌套依赖；原始类名拼写为Prioriry |
| ZxProtocol/Messages/SCCharacterQuery.cs | — | 待转换/依赖阻塞 | 依赖DCharacter完整实现 |

## 本轮迁移批次

本轮新增了CSLogin、SCLogin、CSCharacterQuery、CSCharacterLogin、SCCharacterLogin五个独立Kotlin类，并添加LoginMessagePortTest。类实现包含MessageID、字段访问器与Has标志、默认值、Reset保留backing value、wire读写和必填字段规则。C#原始MergeFrom的switch无default行为按原样保留（未知tag只消费tag，不主动skip payload）。

验证状态：Android Test Server CI run 68（50355763222）正在执行；尚未报告通过，因此上述五项仍标记为待CI验证。APK构建工作流不是本轮迁移的验收依据。
