# 32943 SCMagicWrapperLearn 响应线格式复核

日期：2026-12-24  
分支：`server-0.5.17-protocol-repair`

## 新确认的线格式

来源：客户端 ScriptLib IL dump `scriptlib-magic-treasure-il.txt`，类型 `GOEGame.Message.SCMagicWrapperLearn`。

- 消息号为 32943。
- field 1 是单个 `DMagicSlot`，不是整个技能槽列表。
- field 2 `SlotIndexList` 在 `MergeFrom` 中识别 tag 16/18，即 protobuf varint / packed-varint 形式的重复整型字段。
- **field 3 `AdditionLevelList` 在 `MergeFrom` 中识别 tag 26，即 wire type 2（length-delimited）的重复嵌套消息，不是重复 int32。**
- `WriteTo` 对 field 3 遍历元素，并调用元素自身的序列化逻辑；`OnSCMagicWrapperLearn` 则将每个元素原样交给 `HeroMod.SetAdditionLevel`。
- `SetAdditionLevel` 的响应元素处理路径从元素取两个值，再写入角色的追加等级字典；这与“field3是简单整数列表”的实现不相容。

## 对当前服务端代码的影响

当前 `MagicProtocolCodec.encodeScMagicWrapperLearn` 把 `additionLevels: List<Int>` 逐项编码为 field 3 int32，这是已被客户端 IL 的 tag 26 证据否定的错误实现。不能继续沿用，也不能仅凭字段名将 field 2 和 field 3 当作两条平行数组。

## 安全处理

在取得嵌套元素的准确类型、字段编号和字段语义之前，32943 成功响应仍不得接入真实学习事务。下一步应解析该嵌套类型的构造/WriteTo/MergeFrom 与 `SetAdditionLevel` 两个 getter 的元数据映射，再添加按真实嵌套消息编码的测试。此结论不涉及法宝数据，也不改变 ID1 的任何状态。
