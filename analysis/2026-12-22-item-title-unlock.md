# 称号道具解锁接入记录

## 原版配置核对
- `conf_Item.tsv` 中 310601「初入江湖」的 `useEffect` 为 `["addTitle","1001","-1"]`。
- `conf_TitleContent.tsv` 中存在称号 1001，名称资源 ID 为 148101，装备属性类型为 `[71,11,711,91]`，数值为 `[2,6,6,1]`。
- 原版协议定义：`SCUnlockTitle=31421`，外层字段 1 为 DTitle；DTitle 字段 1=sn、2=expiredTime、3=redPoint。

## 本次实现
- 新增 `data/item_title_unlock.tsv`，只映射经原版配置确认的 310601 -> 1001。
- `ItemEffectCatalog` 读取该映射，不对其他未知 addTitle 道具做猜测。
- 数据库在同一事务中扣除称号道具并更新 `role_data(data_key='title')` 的 Unlocked/RedPoint。
- 已经解锁的称号再次使用道具时拒绝，不扣除重复道具。
- 状态保存失败时事务回滚，道具不扣除。
- 使用成功后发送背包变更和原版 31421 SCUnlockTitle 消息。

## 测试
- 验证 310601 只映射称号 1001。
- 验证称号状态和道具扣除同时提交。
- 验证重复解锁不会扣除道具。
- 通过 SQLite trigger 模拟 title 状态写入失败，验证道具扣除回滚。

## 后续补齐：称号穿戴与特效
- 接入 CSWearTitle 31424 -> SCWearTitle 31425；仅允许已解锁且未过期的 source-verified title 1001 穿戴/卸下。
- 穿戴状态写回 role_data(title)，穿戴时清除此称号红点。
- 角色登录进入场景后，如果持久化称号仍有效，补发 31425 恢复佩戴状态；过期称号会清理 Wearing/Unlocked/RedPoint/ExpireAt。
- 接入 CSMagicTitle 31435 -> SCMagicTitle 31436，校验称号已解锁后持久化 Magic 开关。
- 新增测试覆盖穿戴/卸下、未解锁拒绝、过期清理、登录恢复和特效开关。

## 尚未覆盖
目前只启用原版配置已核实的 310601 -> title 1001，不代表全部 46 个 addTitle 道具或完整称号系统已移植。称号其他道具、称号属性参与战斗计算、限时称号全量规则、红点清理协议仍需独立核对后实现。任务系统未修改。
