# Protobuf Runtime 已复制代码的转换清理记录

日期：2026-12-19  
分支：`server-0.5.17-protocol-repair`  
本记录只处理此前已经加入 Android 项目的 protobuf runtime，不开启下一批业务模块。

## 本轮实际对照的 C# 原始文件

来源目录：`ZxProtocol/ProtoRuntime`

- `ICodedStreams.cs`
- `CodedInputStream.cs`
- `CodedOutputStream.cs`
- `ByteString.cs`

## 已完成的 Kotlin 对照修正

### 1. Reader 嵌套 limit 边界

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/ProtoWireRuntime.kt`

- `readRawVarint32()` 每次读取前检查当前 `currentLimit`，不再只检查底层数组结尾。
- `readRawVarint64()` 改为 Reader 自身的逐字节读取，不再先调用不知晓嵌套 limit 的全局解析函数。
- 对越过嵌套 limit 的 varint 抛出 ParseException。
- 这是对 C# 原实现边界缺陷的安全收紧：C# 的 ReadRawVarint32/64 循环只检查 endPos，可能读过 currentLimit；Kotlin 不保留这个越界行为。

### 2. Writer 的 null 语义

- C# `WriteString(null)` 会按空字符串写出；Kotlin `string` 已接受 nullable String 并映射为空字符串。
- C# `WriteBytes(null)` 会写出零长度 length-delimited 字段；Kotlin `bytes` 已接受 nullable ByteArray 并映射为空数组。
- 对应数组写入方法也接受可空元素。

### 3. ByteString 类型转换

新增 `ProtoByteString.kt`，对应 C# `ByteString.cs`：

- Empty 单例；
- CopyFrom 全量复制与 offset/count 子区间复制；
- ToByteArray 防御性复制；
- Length、IsEmpty、索引器；
- 内容相等比较；
- 按 C# 算法计算 hash code（byte 按无符号值参与）。

## 新增回归测试

新增 JUnit 4 测试依赖与 `ProtoWireRuntimeTest.kt`，覆盖：

- varint32/varint64 不得越过嵌套 limit；
- 完整位于嵌套 limit 内的 varint 正常读取；
- 负 int32 十字节编码往返；
- repeated int32 默认逐项 unpacked 写入；
- null string/bytes 输出为空 length-delimited 字段；
- ByteString 输入/输出防御性复制、内容相等/hash、Empty 单例。

## CI 状态

- 修正前最近一次 CI #24（run `50346089167`）成功，包含 Kotlin 编译与 debug APK 打包；它不包含本轮新增的测试与 ByteString 修正。
- 正式签名 APK #352（run `50346089106`）失败在永久签名步骤，历史日志为 keystore password incorrect；没有更换或重置签名密钥。
- 本轮最新提交 `3a47f98e20786bf92a1e1a3bfcbc2c52c22cf0bb` 对应 Android Test Server CI #31（run `50347486182`）在记录时为 queued；正式 APK workflow #355 尚未返回 job。不得将本轮测试或构建描述为通过。

## 当前转换门禁

**尚不能标记 protobuf runtime 整批完成，也不进入下一批。**

仍需完成：

1. 等待本轮 CI，修复所有编译/测试失败。
2. 对照 C# 的边界行为与 Kotlin 的安全收紧逐项确认；尤其是 ReadBytes、PushLimit/PopLimit、错误 wire type 的行为差异。
3. 补齐剩余边界测试：tag/field number 上限、varint 截断/溢出、fixed32/fixed64、小端浮点、packed/unpacked、UTF-8/length 截断、嵌套 limit 恢复、Writer size 计算全套。
4. 审核 Kotlin Reader/Writer 所有公开方法与 `ICodedStreams.cs`、两个 Coded* 实现的逐方法映射。
5. 明确 ByteString 与消息字段的类型适配方式；当前 ProtoWireRuntime 仍以 ByteArray 为字段承载，不可宣称已与全部 C# 消息类集成。
6. 当前仓库没有任何 `ProtoWireRuntime` 业务调用点；它仍未接入 `GameTcpProtocolServer`。接入前需先确认不会替换已实测正常的旧 handler 路径，并做协议回归。

## 状态定义

- C# 原文件已读取并对照：是（上述 4 个文件）。
- Kotlin 基础实现已存在：是。
- 本轮转换修正：已提交。
- 单元测试：已新增，等待 CI 实际执行。
- Kotlin 编译：本轮待 CI。
- 设备验证：未做。
- TCP handler 集成：未做。
- 整批完成：否。
- 下一批：未开始。

## 追加对照与回归覆盖（第二轮）

本轮进一步逐方法核对了 C# 的 `ICodedStreams.cs`、`CodedInputStream.cs`、`CodedOutputStream.cs` 与 Kotlin `ProtoWireRuntime.kt`：

| C# 源接口/方法 | Kotlin 对应 | 对照结论 |
|---|---|---|
| ReadTag(ref uint, ref string) | Reader.readTag(): Long? | 语义对应；Kotlin 额外验证 field number 范围 |
| ReadBool/Enum/Int32/Int64 | readBool/readEnum/readInt32/readInt64 | 对应；int32 使用 raw varint64，与 C# 一致 |
| ReadBytes/ReadString | readBytes/readString | 对应；Kotlin 对长度与 limit 做严格边界检查 |
| ReadFloat/ReadDouble | readFloat/readDouble | 对应；明确使用 little-endian |
| PushLimit/PopLimit | pushLimit/popLimit | 对应；Kotlin 额外验证负长度、外层边界和 limit 栈配对 |
| ReadBool/Enum/Int32/Int64Array | read*Array | packed/unpacked 对应 |
| ReadBytes/Double/Float/StringArray | read*Array | 保留 C# ReadLengthDelimArray 只消费一个元素的实现 |
| WriteBool/Bytes/Double/Enum/Float/Int32/Int64/String | Writer 同名字段写入 | 对应；负 int32/enum 使用 10 字节符号扩展 varint |
| WriteMessageHeader | messageHeader | 对应 |
| Write*Array | *Array | 保留 C# 逐元素 unpacked 输出 |
| Position/ToByteArray/WriteTo | position/toByteArray/writeTo | 对应；WriteTo 保留 C# Flush 行为 |
| Compute*Size/NoTag/Message/Tag | compute*Size | 已覆盖源文件全部现存 size 方法 |

### 新增第二轮测试

新增：
- fixed32/fixed64 小端读写；
- packed 与 unpacked repeated int32 混合读取；
- 截断与超过 10 字节的 varint 拒绝；
- 最大 protobuf field number 与 field zero；
- 标量字段 size 计算总和与 Writer.position 一致；
- 高字段号 tag size 计算。

### 本轮 CI

最新提交：`317214a9fe64931bca8577cd846252f079273341`  
Android Test Server CI #32：run `50347784336`，记录时仍在运行；Actions 还未完成 Gradle 设置与测试构建步骤。  
正式 APK workflow #360：pending。  
此前 #31 使用的是更早提交 `3a47f98e20786bf92a1e1a3bfcbc2c52c22cf0bb`，不能代表本轮新增测试的结果。

### 仍未解除的门禁

- CI #32 必须通过，不能以之前旧提交的成功结果代替。
- 需补测/审查嵌套 limit 恢复、长度字段超限、错误 wire type、offset/count Reader 范围、UTF-8 非法序列处理。
- 当前仍未接入 GameTcpProtocolServer，未做设备验证。
- `ProtoByteString` 已转换为独立不可变类型，但消息字段仍以 ByteArray 承载，完整消息类集成尚未开始。
- 因此本批仍未完成，下一批仍未开始。


## CI #37 实际结果与正式签名包问题（2026-12-19 追加）

最新代码提交：`7809e8b4283b636f740d004f2e8431743cfd68e3`

Android Test Server CI #37（run `50348395386`）最终结论：**success**。

逐步结果：
- Check protocol contract regression：success
- Run protobuf runtime unit tests：success
- Build debug APK：success
- Prepare APK and checksum：success
- Upload test APK：success

因此，本批新增 JUnit 测试已由 GitHub Actions 实际执行并通过；这不等于设备端验证，也不代表 runtime 已接入 TCP handler。

正式 APK workflow #364（run `50348395434`）结论：**failure**。日志确认：
- Kotlin 编译阶段成功；
- 失败发生在 `:app:packageDebug`；
- 错误为 `KeytoolException: keystore password was incorrect`；
- 不是 Protobuf Runtime 代码编译或测试错误。
- 未生成替代签名密钥，未更换签名配置。

## 基于重新解压源码的复核

本次重新解压的 `源码.zip` 可正常读取以下四个原始文件：
- `ZxProtocol/ProtoRuntime/ICodedStreams.cs`
- `ZxProtocol/ProtoRuntime/CodedInputStream.cs`
- `ZxProtocol/ProtoRuntime/CodedOutputStream.cs`
- `ZxProtocol/ProtoRuntime/ByteString.cs`

复核确认以下行为仍需在后续集成时保留关注：
- C# `ReadArray` 只有 wire type 2 使用 packed，其他 wire type 均走单值读取；Kotlin 已按此匹配。
- C# `ReadLengthDelimArray` 实际只读取一个元素，Kotlin 保留该实现，不将它擅自改成循环读取。
- C# 输出重复字段逐项写 tag（unpacked），Kotlin对应数组方法保持逐项输出。
- C# 的 `ReadRawVarint32/64` 循环可能越过嵌套 currentLimit；Kotlin逐字节检查当前 limit，属于明确的安全收紧。
- C# `PushLimit/PopLimit` 对负数、limit栈配对检查较宽松；Kotlin增加边界与栈顺序检查。
- C# `ReadBytes` 边界检查不足；Kotlin在当前 limit 和底层数组范围内检查长度。
- C# EnumArray依赖泛型枚举装箱转换；Kotlin目前数组接口以 Int 表示枚举值，具体消息枚举类型适配仍需在消息类迁移时完成。
- C# 消息字段使用 ByteString；Kotlin ProtoWireRuntime 当前 Reader/Writer字段承载仍主要是 ByteArray。独立 ProtoByteString 已实现，但尚未与消息类完整集成。

## 当前门禁状态更新

- 原始 C# 四文件已读取并对照：完成。
- Kotlin基础实现及本批修正：已提交。
- 自动化单元测试：CI #37 全部通过。
- Kotlin编译与 Debug APK：CI #37 通过。
- 正式签名 APK：失败，原 keystore 密码不正确；不更换密钥。
- 设备端回归：未做。
- TCP handler 集成：未做。
- ByteString 与消息字段集成：未做。
- Protobuf Runtime 整批完成：否。
- 下一批迁移：未开始。


## 新增兼容性测试失败与修复（CI #38）

提交 `1c047451e05cd6a3f70f251b3984c202539a0afb` 对应 Android Test Server CI #38（run `50350190028`）：
- 协议静态检查通过；
- Kotlin 主代码与测试代码编译通过；
- JUnit 发现 `ProtoWireRuntimeTestKt > initializationError`；
- 22 tests completed, 1 failed；
- Debug APK 构建因测试失败被跳过。

根因已通过检查测试源文件定位：新增的 4 个测试方法被追加到了 `ProtoWireRuntimeTest` 类结束大括号之外，导致 JUnit 将文件 facade 当作测试类扫描并报 `InvalidTestClassError`。这不是 protobuf 运行时逻辑失败，而是测试类结构错误。

修复提交：`7da2ba005a794b919df85c3a0319c8231b80b6f5`
- 将四个新增测试方法放回 `ProtoWireRuntimeTest` 类内部；
- 未修改运行时业务代码；
- 需要等待新 CI 再次执行，不能预先认定测试通过。


## CI #39 失败复核与修正（2026-12-19）

- CI #39（run 50350631174）静态协议回归检查通过；Kotlin 主代码与测试代码均编译成功。
- JUnit 执行 25 个测试，1 个失败：`messageHeaderAndNoTagSizeCalculationsMatchSourceWriter`，失败位置为测试文件第243行。
- 根因是测试错误地把 `Writer.messageHeader(field, contentSize)` 写出的“tag + length prefix”与 `computeMessageSize(field, contentSize)` 的“tag + length prefix + payload size”比较。源码语义中 messageHeader 只写头部，payload 由调用方随后写入；不是运行时编码器错误。
- 已修正测试断言：将 messageHeader 实际长度与 tag size + length-prefix size 比较；保留 `computeMessageSize` 对完整消息（包含payload）的独立含义。修复提交：`2ee716135a6e7e45d49c38f91d6a5527391f58dc`。
- APK workflow #366（run 50350631205）仍失败于 `:app:packageDebug`，日志明确为 keystore password incorrect。编译阶段成功；签名密钥/密码未更换，正式 APK 尚未产出。
- 下一步：等待修正后的 CI 重跑，确认 25 项测试全通过；签名问题另行处理，不与代码测试混为一谈。


## ByteString 消息字段调用点审计（2026-12-19）

已直接检查重新解压的原始 C# `ByteString.cs`、`ICodedStreams.cs`、`CodedInputStream.cs`、`CodedOutputStream.cs`，并搜索整个 `ZxProtocol`：

- 原始接口的 `ReadBytes(ref ByteString)` 与 `WriteBytes(..., ByteString)` 使用不可变 ByteString，不是通用 byte[] 字段。
- 重复字段 `ReadBytesArray` / `WriteBytesArray` 的元素同样为 ByteString。
- 已定位到多类真实消息字段使用，包括 `SCResponseRankListByType`（重复 RankData 与 SelfRankData/FirstData）、`DFriendInvite.Icon`、`DTransactionRecord.Item`、`DPassenger.HumanData`、`DSceneRole.StageHumanData`、`DPlaybackMsg.Msg`、`DStaticObject.BelongRole` 等。
- Kotlin `ProtoByteString` 已覆盖不可变复制、空值单例、相等/hash、索引访问；但 `ProtoWireRuntime.Reader/Writer` 目前仍以 ByteArray 作为 bytes API 类型，尚未提供 ByteString 读写重载，因此还不能宣称 ByteString 运行时迁移完成。
- 下一阶段应先为 Reader/Writer 增加与 C# 同语义的 ByteString 标量/重复字段适配层，并用 C#真实消息字段样本验证；不要全局替换现有 ByteArray API，因为当前游戏服务端处理路径已有 ByteArray 调用。


## CI #40 通过与 ByteString 适配实现（2026-12-19）

- CI #40（run 50351273644）已成功：静态协议检查、`:app:testDebugUnitTest`、Debug APK 编译、测试 APK artifact 上传全部成功。
- 在此基础上，按 C# `ICodedInputStream.ReadBytes(ref ByteString)`、`ReadBytesArray(... ICollection<ByteString>)`、`ICodedOutputStream.WriteBytes(... ByteString)`、`WriteBytesArray(... IEnumerable<ByteString>)` 的实际签名，为 Kotlin Reader/Writer 增加独立适配方法：`readByteString()`、`readByteStringArray(tag)`、`byteString(field, value)`、`byteStringArray(field, values)`。
- 保留原有 ByteArray 方法，不做全局替换，避免破坏现有游戏服务端 handler 的 ByteArray 使用方式。
- 新增测试覆盖 ByteString 标量字段、重复字段逐项 unpacked、null/Empty 编码为空 length-delimited 字段，以及读写防御性复制。实现提交：`a0ea82231a3da7a81bcc85838f832cd343043df3`；测试提交：`c9f3fee0750b6117cf556d87af678757d40f9f5d`。
- 注意：新增适配已提交但尚未经过下一轮 CI；也尚未把真实 C# 消息类整体迁移或接入 TCP handler。当前仍属于 protobuf runtime API 迁移阶段，不得标记整批协议消息迁移完成。
- APK workflow #367 仍因永久签名 keystore 密码错误失败；CI #40 的 Debug APK 构建成功，不能混淆两种构建结果。


## CI #42 通过与首个 ByteString 消息类迁移（2026-12-19）

### Runtime ByteString 适配验证
- CI #42（run `50351715256`，提交 `c9f3fee0750b6117cf556d87af678757d40f9f5d`）最终 success。
- 静态协议检查、`:app:testDebugUnitTest`、Debug APK 构建、测试 APK artifact 上传全部成功。
- 因此 `readByteString/readByteStringArray/byteString/byteStringArray` 适配及对应 JUnit 测试已通过自动化验证；尚无设备端验证。

### 首个真实消息类：DFriendInvite
已直接对照原始文件 `ZxProtocol/Messages/DFriendInvite.cs`，将该嵌套数据对象迁移到：
`android-test-server/app/src/main/java/net/zxgl/testserver/DFriendInvite.kt`

源字段与 Kotlin 对应关系：
| C# 字段 | tag | wire type | 默认值 | Kotlin |
|---|---:|---|---|---|
| Icon | 1 | length-delimited | ByteString.Empty | ProtoByteString.Empty |
| RoleName | 2 | length-delimited UTF-8 | "" | String |
| RoleId | 3 | varint int64 | 0 | Long |
| ServerName | 4 | length-delimited UTF-8 | "" | String |
| UnionName | 5 | length-delimited UTF-8 | "" | String |
| Power | 6 | varint int64 | 0 | Long |
| BindTime | 7 | varint int32 | 0 | Int |

已迁移的实际行为：
- 字段 presence 标志与默认值分离；显式写入空字符串/空 ByteString仍保留 presence。
- WriteTo按源代码字段编号顺序写入。
- MergeFrom按原始精确 tag 解析，重复标量字段后值覆盖前值。
- Reset清空presence并恢复源默认值。
- SerializedSize按字段presence逐项计算，并与实际Writer.position对照测试。
- 原始 C# 类没有 MessageID；本次没有伪造消息ID，也没有把它注册为独立TCP消息。

新增测试文件：
`android-test-server/app/src/test/java/net/zxgl/testserver/DFriendInviteTest.kt`
覆盖七个字段的读写往返、ByteString内容、默认值/presence、Reset、重复标量字段覆盖和序列化长度一致性。

提交：
- Kotlin消息类：`9246b295d59c3f5c0d70cfd9ac3b72645af4ca20`
- JUnit测试：`c57b95b4fcc655cfd97f26abce8f1dd0e8a5d084`

### 当前验证状态
- CI #42：ByteString runtime适配测试通过。
- DFriendInvite新消息类测试：随CI #371运行中，尚未取得最终结论。
- DFriendInvite尚未接入任何现有业务路径，也未做设备验证。
- 未知字段/错误 wire type 当前由Kotlin迁移类显式拒绝；原始C#输入接口本身没有通用SkipField方法，未知字段兼容性尚需结合真实协议样本进一步验证。
- 下一步必须先确认CI #371结果并修复其发现的问题；在此之前不开始第二个消息类。


## DFriendInvite Reset 语义复核与修正（2026-12-19）

在准备下一个消息类前，重新逐行比对原始 `DFriendInvite.cs`，发现首次 Kotlin 版本的 `reset()` 除清除 presence 外还重置了 backing values；原始 C# 的 `Reset()` 实际只清除七个 `has*` 标志，不清空字段存储值。该差异会影响 Reset 后直接读取属性的行为。

已修正：
- Kotlin `reset()` 现在只清除 presence flags，保留原字段值；
- 更新测试，明确验证 Reset 后 `hasRoleName=false`、但 `roleName` 仍保留旧值；
- 修正提交：`563642abea974795b753e8aa70979379044b8991`；
- 测试提交：`2d5dce016d27a0d40d498e1e8c2a094e2019f52a`；
- 修正后CI #46（run `50352459371`）排队中，尚未验证通过。

正式APK workflow #371（run `50352164426`）已失败：Kotlin编译成功，失败仍在 `:app:packageDebug`，根因为原有正式 keystore 密码不正确。签名密钥未更换。此失败与CI #44成功的测试/Debug构建流程分开记录。

在CI #46确认修正通过前，第二个消息类迁移暂不开始。
