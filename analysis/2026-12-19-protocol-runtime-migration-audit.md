# ZxProtocol 协议运行时迁移审计（2026-12-19）

## 本轮范围

本轮只审计原始 C# 协议运行时与 Android Kotlin 当前实现，并修复协议回归脚本的消息定位错误。未修改游戏业务处理逻辑，未修改已验证的登录、角色、场景或移动行为；未递增 Android 应用版本号。

## 原始 C# 源码证据

源码来自本项目已上传的 `源码.zip`，本地解压目录为 `ZxProtocol`。

| 文件 | SHA-256 |
|---|---|
| `ZxProtocol/MessageBase.cs` | `9d25d63fdbc677d4ecf23b2cec6c3525df3a14bf7dc23d95afba03f5b8b1063a` |
| `ZxProtocol/ProtoRuntime/ICodedStreams.cs` | `171b4b932d8a657510400cc7cbefe6edf74b3d90c5289573c96bae44968ab6f0` |
| `ZxProtocol/ProtoRuntime/CodedInputStream.cs` | `8c1624897760c70e1afb42c568bc53814b4db2dbe5cedb6480cff3e22439ad80` |
| `ZxProtocol/ProtoRuntime/CodedOutputStream.cs` | `2e5a1ecb5b04cc71eb7183d8a49f1714b7a97c623ed2a7ee0c035d60b03958b4` |
| `ZxProtocol/ProtoRuntime/ByteString.cs` | `0d26809f1601424c0ea8a53301413edfb516d91cc18059992a739c7c521a7764` |

原始消息目录中：
- 1942 个 C# 文件；
- 1872 个文件包含 `MessageID`；
- 1872 个文件包含 `WriteTo(ICodedOutputStream)`；
- 1872 个文件包含 `MergeFrom(ICodedInputStream)`。

这几个统计口径不同，不能简单将文件总数视为消息数量；仍需对类定义、继承关系和生成代码逐项去重。

## C# 运行时结构

- `MessageBase.cs` 定义 `IMessage` 与 `MessageBase`，每个消息提供 `MessageID`、`WriteTo`、`MergeFrom`、`Reset`。
- `ICodedStreams.cs` 暴露 bool、bytes、double、enum、float、int32、int64、string、嵌套消息长度头，以及各类重复字段读写接口。
- `CodedOutputStream.cs` 实现 protobuf wire type 0、1、2、5 的标量写入；float 使用 fixed32，double 使用 fixed64；嵌套消息使用 length-delimited；重复字段写出采用逐项 unpacked 编码。
- `CodedInputStream.cs` 包含 varint、float、double、bytes、string、嵌套消息 limit，以及重复字段 packed/unpacked 读取逻辑。
- `MessageBase` 本身不负责消息 ID 分发；注册表/网络帧层仍需从其他服务端源码目录继续追查。

## Kotlin 当前实现差异

当前 `GameTcpProtocolServer.kt` 内部的 `Proto` 是服务端处理器使用的局部辅助实现，不等同于完整迁移了 C# 的 `ICodedInputStream/ICodedOutputStream` 运行时。

已观察到：
- Writer 已支持 varint、bool、int32/int64、string、bytes、float32、float64。
- 字段读取函数是按目标字段扫描的辅助函数，包含 length-delimited、varint、fixed32/fixed64 的跳过逻辑。
- 已有重复 int32/int64 字段 packed/unpacked 读取。
- 目前未形成与 C# 接口一一对应的独立 Kotlin 协议运行时模块。
- 目前没有与 C# 接口对应的通用 enum/float/double/string/bytes 重复字段 API，也没有统一的消息读写接口、消息工厂或消息注册分发层。
- 当前局部 `readVarint` 实现尚未形成经过边界测试的完整 wire-format 解码器；不能据此宣称协议运行时迁移完成。

以上是迁移覆盖差异，不代表当前客户端已使用路径存在故障。不得据此直接改动线上行为。

## 本轮已修复

文件：`.github/scripts/check_protocol_contract.py`

原脚本用 `id = 61001` 等文本查找 Kotlin 消息，但真实目录采用 `Message(61001, ...)`，导致消息检查无法命中；61012 字段检查也使用了失效的切片边界。

已改为：
- 按实际 `Message(<id>, ...)` 声明匹配 61001、61011、61012、61367；
- 通过消息声明边界提取 61012 区块，再确认仅包含源码定义的四个字段且不混入方向字段；
- 修正 Python 正则转义。

提交：
- `4e3cd536b94071747d418dee956faa94b2e0554c`：首次修正定位方式；
- `f94b01c1272a31d3429d2770204f081bae2f7300`：修正正则转义。

## 验证状态

- 已通过 GitHub 读取回写后的脚本，确认最终正则为 `Message\(<id>,\s*"..."` 与按下一条 `Message(` 声明切片。
- 最新提交查询未返回可确认的 GitHub Actions 运行记录（workflow_runs 为空）。
- 因此本轮**没有声称 CI、APK 构建或 Android 设备验证成功**。
- 当前容器没有 .NET SDK，不能在此直接编译原始 C# 项目。

## 下一批工作

1. 继续检查原始服务端源码中的消息工厂、消息 ID 注册/分发、帧封包/拆包和连接生命周期。
2. 以 C# 的输入/输出接口为基准，建立独立 Kotlin 协议运行时，不将处理器里的局部字段读取函数冒充完整运行时。
3. 为 wire type 0/1/2/5、负数 int32、长度越界、嵌套 limit、packed/unpacked 重复字段、未知字段和畸形 varint 建立自动化测试。
4. 只有运行时实现和测试实际落地后，才登记相应迁移批次并考虑版本 0.5.22。
