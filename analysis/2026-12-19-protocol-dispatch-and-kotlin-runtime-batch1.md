# 消息分发与 Kotlin 协议运行时迁移批次 1（2026-12-19）

## 本批结论

本批完成了原始服务端消息处理链路的源码定位，并新增独立 Kotlin protobuf wire-format 运行时基础文件。该运行时目前**尚未接入 GameTcpProtocolServer 的现有处理路径**，也尚未完成设备验证，因此不宣称完整协议运行时迁移完成。

## 原始 C# 服务端处理链

源代码根目录：`ZxGame`、`ZxProtocol`。

| 文件 | SHA-256 | 本批确认职责 |
|---|---|---|
| `ZxGame/Program.cs` | `e77d284076ce725bd1a70ac1ba5818172a85ba7e143f7b836787b34be0380ca8` | Socket 接收、累积 TCP 字节、帧提取、消息 ID 分发、连接清理 |
| `ZxGame/Net.cs` | `29cbde0693c374354dfacc580b7e00860e1ac93a4c03cde7dee5bc9ab93fd14f` | CodedOutputStream 消息序列化、8 字节帧头发送、同连接发送串行化 |
| `ZxGame/ProtocolMap.cs` | `1603b05f3a8dcc0a7101cbed55b47978af8ac9ccdebf981e6a42681ad044bb62` | 协议默认应答映射，不是 MessageBase 实例工厂 |
| `ZxProtocol/MessageBase.cs` | `9d25d63fdbc677d4ecf23b2cec6c3525df3a14bf7dc23d95afba03f5b8b1063a` | IMessage/MessageBase 契约：MessageID、WriteTo、MergeFrom、Reset |
| `ZxProtocol/ProtoRuntime/ICodedStreams.cs` | `171b4b932d8a657510400cc7cbefe6edf74b3d90c5289573c96bae44968ab6f0` | 输入/输出接口与重复字段 API |
| `ZxProtocol/ProtoRuntime/CodedInputStream.cs` | `8c1624897760c70e1afb42c568bc53814b4db2dbe5cedb6480cff3e22439ad80` | 字段读取、嵌套消息 limit、packed/unpacked 重复字段读取 |
| `ZxProtocol/ProtoRuntime/CodedOutputStream.cs` | `2e5a1ecb5b04cc71eb7183d8a49f1714b7a97c623ed2a7ee0c035d60b03958b4` | wire 编码、标量/重复字段写入和 Size 计算 |

### 分发与帧结构

- C# TCP 帧头固定 8 字节：前 4 字节大端总帧长度，后 4 字节大端消息 ID；余下为 protobuf body。
- `HandleClient` 从 Socket.Receive 读取任意分块数据，追加到累积缓冲，再由 `ProcessBuffer` 循环拆出完整帧；不完整帧保留等待下一次接收。
- C# 当前允许 body 最大 16 MiB；帧长度小于 8 或超过上限时清空累积缓冲并返回。
- `HandleMessage` 用消息 ID 的 switch 先处理核心流程，再按顺序尝试各业务域 handler，最后走通用协议映射。
- `SendFrame` 也使用 8 字节大端帧头，并对同一 socket 的发送加锁、循环处理部分发送。
- `ProtocolMap` 只是 C2S 到 S2C 的默认应答体映射，不是根据 MessageID 创建强类型 C# Message 对象的 factory。当前已定位的服务端主处理入口是 `HandleMessage(uint msgId, byte[] body, ...)`。
- 因而当前不应虚构一个不存在的 MessageFactory 作为 C# 必须逐行照搬的组件；后续应继续搜索其他工程/生成器是否存在客户端侧消息注册工厂，但服务端当前实际路由方式是 ID 分发。

## Kotlin 新增文件

路径：`android-test-server/app/src/main/java/net/zxgl/testserver/ProtoWireRuntime.kt`

提交：`c37d3cbabd925f2fd3c3f552bf56de2edf286e8b`

当前包含：
- protobuf wire type 0/1/2/5 解码为通用 Field 列表；
- varint、fixed64、length-delimited、fixed32；
- 字段号、长度和 varint 10 字节上限检查；
- 标量 varint/bytes/string/float/double 字段读取；
- packed 与 unpacked 两种形式的重复 int32/int64 读取；
- 标量与 packed 整数写入；
- int32 负值按符号扩展后的 varint 编码，符合 C# 输出实现的转换方式。

重要边界：
- 不支持 protobuf group wire type 3/4；当前已检查的 C# 接口/写入器主要实现 wire type 0/1/2/5。仍需确认 C# 输入端未知字段跳过逻辑是否处理 group。
- 此批未实现 C# ICodedInputStream 的全部 API（如 ReadTag/PushLimit/PopLimit 的完全等价行为及所有类型重复数组），未实现强类型 MessageBase 自动工厂。
- 新文件尚未接入现有业务处理器，避免对当前设备已验证功能造成影响。
- 尚未添加 Kotlin 单元测试，也没有可确认的 CI 构建结果；因此当前状态为“运行时基础代码新增，未验证”。

## 下一步

1. 给 ProtoWireRuntime 增加可自动执行的测试：空消息、字段号边界、varint 1/5/10 字节、负 int32、fixed32/fixed64、UTF-8、嵌套消息、packed/unpacked、截断长度、非法 tag/wire type。
2. 对照 CodedInputStream 的 PushLimit/PopLimit、未知字段跳过、重复 bool/bytes/double/enum/float/string 等行为补齐 API。
3. 审核 Kotlin 的 8 字节帧读写与 C# 的帧长定义、上限、拆包粘包和部分发送处理，补独立帧层测试。
4. 通过 CI 编译与自动测试后，再逐条把已验证的 handler 迁移到通用运行时；本批不修改现有处理器。
5. 只有测试与 CI 结果确实成功后，才更新版本号和迁移状态。

## 版本状态

本批没有改 Android `versionCode=73` / `versionName=0.5.21`。新增的运行时基础文件尚未被主流程调用，故不提前宣告 0.5.22 可交付。
