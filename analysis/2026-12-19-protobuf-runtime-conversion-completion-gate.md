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
