# 2026-12-22：310601 称号道具原始 C# / Kotlin 协议对照

## 输入源码
- 用户本轮上传 `源码.zip`，容器成功打开。
- 压缩包共 7,044 个条目。
- 本次只读取原始源代码与配置，不把 bin 目录中的旧编译产物当作源码实现依据。

## 已核实的原始协议

### SCUnlockTitle 31421
原始文件：`ZxProtocol/Messages/SCUnlockTitle.cs`
- MessageID = 31421。
- 外层 field 1 是嵌套 DTitle（WriteMessageHeader(1, ...)）。
- 这与 Kotlin 当前 `Proto.message { bytes(1, titleBody) }` 的外层封装一致。

原始文件：`ZxProtocol/Messages/DTitle.cs`
- field 1：int32 Sn。
- field 2：int32 ExpiredTime。
- field 3：bool RedPoint。
- Kotlin 当前内层 int32(1,titleSn)、int32(2,0)、bool(3,true) 的字段号和 wire type 一致。
- 永久称号的 ExpiredTime=0 与原始 C# `Title.cs:DTitleBody` 的默认值规则一致。

### SCItemUse 30003
原始文件：`ZxProtocol/Messages/SCItemUse.cs`
- field 1：可选 DAward。
- field 2：bool Success。
- field 3：repeated int32 SnList。
- 原始 `Item.cs:HandleItemUse` 只发 field 2 的成功标志。
- Kotlin 当前 int32 field 2 写入 0/1；protobuf bool 与 int32 在 wire type 上均为 varint，因此当前字节层编码兼容，但建议后续改成 bool helper 以保持语义清晰，并增加字节级测试。

### 310601 配置
原始 `conf_Item.tsv` 的 310601：
- 名称：初入江湖。
- useEffect：[`addTitle`, `1001`, `-1`]。
- 描述含激活属性和穿戴属性，意味着解锁称号与佩戴称号是两个阶段。

## 重要发现：原始 C# 业务实现缺口
原始 `ZxGame/Item.cs:HandleItemUse` 当前只执行：
1. 根据 itemId 定位物品；
2. 扣除物品；
3. 处理 HpHeal；
4. 发送 30003 field 2 Success。

该方法没有读取 `addTitle` useEffect，也没有发送 31421。原始 `ZxGame/Title.cs` 有独立称号状态和 31421/31424 处理，但没有把 310601 的使用动作接到称号解锁上。

因此：
- 不能把原始 C# 的 Item.cs 当作 310601 完整可用流程直接照搬。
- Kotlin 增加 310601 -> 1001 并发送 31421 是补齐原始配置效果，不是对现有 C# item handler 的逐行移植。
- 当前证据不支持“31421 字段结构错误”这一判断；不应为了卡住现象随意改 DTitle 字段。

## 对卡住现象的判断
- 已提供的 v0.5.48 日志显示 30002 请求后服务端依次发出 30001、31421、30003，之后仍处理 30311、61350、60099；TCP 没有断开。
- 31421 与 30003 的已核实字段结构均与原始 C# message classes 一致。
- 现阶段仍未从源码证明客户端收到 31421 后的具体 UI 回调/异常，也未证明客户端必须先收到 30003 再处理 31421。
- 下一步应检查客户端消息注册/处理回调或捕获客户端异常；在缺少这项证据前，不调整 31421 字段和消息顺序。

## 当前状态
- 仅完成源代码/协议核对与报告。
- 本轮没有修改 Kotlin 业务代码，没有构建 APK，没有宣称真机修复。
- 任务系统保持冻结。
