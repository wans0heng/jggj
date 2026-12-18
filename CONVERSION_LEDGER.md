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
| ZxProtocol/Messages/DCharacter.cs | — | 待转换 | 需先盘点并迁移其全部嵌套依赖 |