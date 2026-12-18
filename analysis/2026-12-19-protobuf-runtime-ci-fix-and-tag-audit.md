# Protobuf Reader/Writer 编译修正与 Tag 无符号修正

日期：2026-12-19  
分支：`server-0.5.17-protocol-repair`

## CI 反馈

输出端迁移批次 3 的提交 `d308291f61d0823d5f8e98a85d122cfe000c9fae` 触发的 Android Test Server CI #22 和签名 APK 构建 #350 均失败在 Kotlin 编译阶段。日志指出：

- `companion object` 不允许嵌套在顶层 `object ProtoWireRuntime` 中。
- `MAX_FIELD_NUMBER` 的报错是伴随上述作用域结构错误出现的解析/解析作用域问题；该常量实际已定义在 `ProtoWireRuntime` 顶层。

## 修正提交

1. `78fc18e42a7ab016f2766eb6a60fccb0a12c029c`：移除不合法的 companion 包装，将 size helper 改为 `ProtoWireRuntime` 直接成员函数。
2. `5580ec3e2d53db3c011c3db707acbe54c9a5b8e8`：将 Reader 的 tag 表示从 Kotlin 有符号 Int 改为 Long，保留 C# `uint` tag 的完整无符号范围；repeated-array tag 参数同步改为 Long，并用 Long wire mask 判断。

## 源码对照依据

`ZxProtocol/ProtoRuntime/CodedInputStream.cs`：

- `ReadRawVarint32()` 返回 `uint`。
- `ReadTag(ref uint fieldTag, ref string fieldName)` 将 tag 作为 `uint` 输出。
- 字段号从 tag 右移 3 位得到。
- 源实现的 `ReadRawVarint32` 对超过 32 位的值抛出溢出异常。

Kotlin 使用 Long 承载无符号 32 位 tag，避免最大合法字段号对应的 tag 在转成 Int 时变成负数。Long 在这里是无符号 uint32 的容器，不意味着 protobuf tag 被扩展为 64 位协议字段。

## 当前验证状态

- #22：静态协议回归检查通过；Kotlin 编译失败，原因已定位。
- #350：同一 Kotlin 编译失败，尚未进入 APK 签名阶段。
- #23 / #351：被后续提交触发的并发组取消。
- #24 / #352：由修正提交触发，记录时处于 queued；必须等待最终结果，不能视为通过。
- 尚未添加 Reader/Writer 自动化单元测试，也尚未做设备端验证。
