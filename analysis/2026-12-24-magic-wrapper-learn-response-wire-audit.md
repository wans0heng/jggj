# 32943 SCMagicWrapperLearn 响应线格式复核

日期：2026-12-24  
分支：`server-0.5.17-protocol-repair`

## 已确认的线格式

来源：客户端 ScriptLib IL dump `scriptlib-magic-treasure-il.txt`，类型 `GOEGame.Message.SCMagicWrapperLearn`。

- 消息号为 32943。
- field 1 是单个 `DMagicSlot`，不是整个技能槽列表。
- field 2 `SlotIndexList` 是重复整型字段，支持 unpacked tag 16 与 packed tag 18。
- field 3 `AdditionLevelList` 是重复 length-delimited 嵌套消息。
- `MergeFrom` 对 field 3 创建 entry 对象，调用 entry 的解析方法，再加入集合。
- `WriteTo` 对 field 3 逐个调用 entry 自身的序列化逻辑。
- `HeroMod.SetAdditionLevel`（`0x06007F1F`）对每个 field-3 entry 连续调用两个 getter，再调用字典 setter（`0x0A00046E`）。结合该字段生成式 map-entry 的解析/序列化路径，这两个 getter 对应 entry 的 Key、Value：按 `map<int32,int32>` 的 protobuf entry 编码，entry field 1 = key（skill ID），field 2 = value（addition level）。

## 服务端编码

`encodeScMagicWrapperLearn` 已改为接收 `Map<Int, Int>`，并将每一项编码为 field 3 的嵌套 entry 消息。不能再将追加等级编码为简单 int32 列表，也不能把 field 2 的槽索引与 field 3 当成平行数组。

## 仍未完成的部分

- 该线格式结论修复了响应编码，但尚未证明服务端已完整实现 32942 请求处理、客户端所有学习条件、技能槽更新和重登录状态同步。
- 仍需将服务端生成的 map-entry payload 与客户端完整消息解析器/实机抓包做端到端对照。
- 未完成端到端验证前，不宣称武学学习功能已修复。

此协议工作不涉及法宝数据，不改变 ID1 的任何状态。
