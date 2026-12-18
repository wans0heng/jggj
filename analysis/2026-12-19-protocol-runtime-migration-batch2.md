# Protobuf 运行时迁移记录（批次 2）

日期：2026-12-19  
分支：`server-0.5.17-protocol-repair`  
提交：`a246a295b9d07bab944c7bae566304618733e2c8`

## 本批次依据

直接对照上传源码：

- `ZxProtocol/ProtoRuntime/ICodedStreams.cs`
- `ZxProtocol/ProtoRuntime/CodedInputStream.cs`
- `ZxProtocol/ProtoRuntime/CodedOutputStream.cs`

本次不是根据 protobuf 通用规范猜测接口，而是按上述 C# 实现的公开接口和行为补充 Kotlin 代码。

## 已增加

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/ProtoWireRuntime.kt`

1. 新增有状态 `Reader`：
   - tag 读取与字段号检查；
   - 当前读取位置、结束状态；
   - 嵌套 `pushLimit/popLimit`；
   - bool、bytes、double、enum、float、int32、int64、string 标量读取；
   - bool、bytes、double、enum、float、int32、int64、string 重复字段读取；
   - varint 重复字段支持 packed 和 unpacked；
   - double/float 重复字段按源 C# 的 `ReadLengthDelimArray` 实现仅读取一个值（不擅自扩展为 packed 数组）；
   - length-delimited 字符串/字节数组读取。
2. Writer 增加源 C# 的逐元素 unpacked 重复字段写入方法：
   - boolArray、bytesArray、doubleArray、enumArray、floatArray；
   - int32Array、int64Array、stringArray。
3. 增加 `messageHeader`，写入 length-delimited 嵌套消息头。

## 与原 C# 的语义对应

- C# `PushLimit` 建立嵌套消息边界；`PopLimit` 会跳过未消费的嵌套尾部。Kotlin Reader 保留该行为。
- C# 重复 varint 字段读取同时接受 wire type 0 和 packed wire type 2；Kotlin Reader 同样处理。\n- C# 的 `ReadLengthDelimArray` 对 bytes/string/float/double 都只消费一个元素；Kotlin 已按源代码行为保持，不把 float/double 自行扩展为 packed。
- C# 重复字段写入是逐元素 unpacked（每个元素各自带 tag），Kotlin Writer 新增对应方法。原先的 packedInt32/packedInt64 辅助方法仍保留，但不能代替源接口的默认写法。
- C# 源实现没有通用未知字段 skip API，也没有实现 protobuf group wire type 3/4；本批次不擅自声称支持这些功能。

## 尚未完成 / 风险

- 新 Reader/Writer 尚未接入现有 TCP 业务处理器，当前只作为独立迁移运行时。
- 尚无 Kotlin 单元测试与 C# 对照测试；本次提交不等于协议运行时已验证。
- C# 的 `ReadBytes` 对长度边界检查不完整；Kotlin 实现采用严格边界检查，属于安全性收紧，需用真实客户端报文回归。
- C# `ReadEnumArray<T>` 通过强制转换支持其调用方类型；Kotlin 当前提供 Int 枚举值列表，业务层枚举映射仍需逐消息转换。
- 尚未迁移 C# `CodedOutputStream` 的静态 `Compute*Size` 全套接口及 `WriteTo(Stream)`；后续单独补齐。
- 当前提交未更改已实测正常的 TCP handler、登录、角色、移动逻辑。

## 构建状态

前一提交 `c37d3cbabd925f2fd3c3f552bf56de2edf286e8b` 的 Android Test Server CI 检查成功；APK 工作流中的 Kotlin 编译也成功，但 `packageDebug` 在签名阶段失败，日志报告 keystore password incorrect。不得将其描述为 APK 构建成功，也不得擅自生成或替换签名密钥。

本批次提交触发的新 CI 结果需另行查询。即使 CI 成功，也只代表编译/静态检查通过，不代表设备协议验证完成。
