# Protobuf 输出运行时迁移记录（批次 3）

日期：2026-12-19  
分支：`server-0.5.17-protocol-repair`  
代码提交：`d308291f61d0823d5f8e98a85d122cfe000c9fae`

## 本批次源码依据

- `ZxProtocol/ProtoRuntime/ICodedStreams.cs`
- `ZxProtocol/ProtoRuntime/CodedOutputStream.cs`

## 本批次迁移内容

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/ProtoWireRuntime.kt`

1. Writer 新增 `position`，对应 C# 输出流当前位置。
2. 新增 `writeTo(OutputStream)`：写出当前缓冲区并 flush，对应 C# `WriteTo(Stream)`。
3. 增加 C# 静态 size 计算接口的 Kotlin 对应：
   - `computeBoolSize`、`computeDoubleSize`、`computeEnumSize`、`computeEnumSizeNoTag`
   - `computeFloatSize`、`computeInt32Size`、`computeInt32SizeNoTag`
   - `computeInt64Size`、`computeInt64SizeNoTag`
   - `computeStringSize`、`computeStringSizeNoTag`
   - `computeBytesSize`、`computeBytesSizeNoTag`
   - `computeMessageSize`、`computeMessageSizeNoTag`
   - `computeTagSize`
4. 负数 int32/enum 按 C# 的符号扩展 64 位 varint 长度计算（10 字节数值体）。

## 对照结论与边界

- C# Writer 的重复字段默认逐元素 unpacked；Kotlin 对应方法已在批次 2 增加。
- C# bool 写入 tag 后直接写一个字节；Kotlin bool 以 varint 方式编码，0/1 的 wire 字节相同。
- C# float/double 使用平台 BitConverter；Android 目标为 little-endian，Kotlin 显式使用 LITTLE_ENDIAN。
- `Compute*Size` 只计算字段自身的 wire 编码大小，不包含外层消息其他字段。
- 本次未修改 TCP 业务处理器、协议分发和已验证的登录/角色/移动逻辑。

## 尚未完成

- 尚未在 Android Gradle 环境编译本次最新提交；之前的 CI 运行记录显示 Kotlin 编译通过，但 APK packaging 因签名密码错误失败。该历史结果不能代替本次提交的 CI。
- 尚未增加自动化测试，特别是负数 int32/enum、空字符串/空 bytes、字段号边界、嵌套 limit、packed/unpacked 组合。
- 尚未实现源项目之外的 MessageBase 自动工厂或未知字段 group 处理；不得将这些列为原 C# 接口要求。
- Reader/Writer 尚未接入 TCP handler，完整协议迁移与设备验证仍未完成。

## 签名构建问题

`build-test-server-app.yml` 的 APK 签名步骤使用仓库内的 `release-keystore.b64` 和 GitHub Secrets。历史失败日志明确报告 keystore password incorrect。不得自动生成新 keystore 或更改签名配置，以免破坏既有 APK 的升级签名连续性。

独立的 `android-test-server-ci.yml` 使用 Android 默认 debug key，适合验证 Kotlin 编译和协议静态检查；其 workflow 仅在 `android-test-server/**` 等指定路径变更时触发。最新提交的运行结果需另行查询。
