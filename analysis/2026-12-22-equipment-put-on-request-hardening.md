# 装备穿戴请求校验修复

## 本轮发现
37402 客户端协议定义（此前已从客户端 MergeFrom 交叉确认）：
- field 1: repeated int64 itemId
- field 2: repeated int32 pos
- field 3: optional curEquipSlot enum

现有处理曾先对 field 1 过滤非法ID、去重和截断，再用新索引读取 field 2。两组重复字段是平行数组，单独压缩其中一组会导致物品ID与槽位错配。

## 修复
- 新增 `EquipmentPutOnRequest` 严格解析器：ID必须为正数且唯一，最多32件；位置字段要么整体省略，要么数量必须与ID完全一致。
- 保留每个itemId与原始requestedSlot的配对，不再先过滤/去重。
- 处理器现在只允许主背包bag_type=1/page_id=0且count=1的装备。
- 当装备配置存在有效pos，若客户端同时提供pos则必须一致；不一致拒绝穿戴并记录日志，不默默装备到其他槽位。
- 数据库层另有同一itemId不可重复占槽、唯一slot和唯一itemId快照约束；装备移动继续使用SQLite事务。

## 测试
新增 `EquipmentPutOnRequestTest`：
- 正确保留两组平行字段配对。
- field2省略时保留null位置。
- 两组数量不匹配时拒绝。
- 空ID、非正ID、重复ID、超过32项时拒绝。

## 边界
- 没有把有问题的原版Equipment.cs业务实现作为依据；本轮只使用客户端协议字段定义和项目自身装备配置作为校验。
- CI正在运行；真机客户端穿戴、外观与重登仍待实测。
