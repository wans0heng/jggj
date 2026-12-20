# 技能装配与等级持久化审计（2026-12-18）

## 直接核对的客户端源码

本轮重新读取上传包中的：
- `源码/ZxGame/Magic.cs`
- `源码/ZxGame/MagicEquip.cs`
- `源码/ZxGame/RoleDb.cs`
- `源码/ZxProtocol/Messages/CSMagicEquip.cs`
- `源码/ZxProtocol/Messages/SCMagicEquip.cs`

## 协议事实

### 32907 CSMagicEquip
- field 1：repeated int32 `magicSn`。
- field 2：int32 `slotGroup`（可选）。
- 客户端序列化为 repeated int32；解析端需兼容protobuf packed/unpacked两种形式。

### 32908 SCMagicEquip
- field 1：result，0表示成功。
- field 2：repeated `DMagicSlot`。
- field 3：slotGroup。
- 客户端成功回包后先清空对应技能组，再按回包列表重建，因此成功回包必须包含该技能组完整装配列表，不能只回变更项。

### DMagicSlot / DMagic
- DMagicSlot.field1 = loc，field2 = DMagic。
- DMagic.field1 = skillId，field2 = level，field3 = unlock，field4 = realSn，field5 = inactive。
- 32902的列表字段为field1；32908的列表字段为field2。

## 参考服务端实现所揭示的持久化模型

- 技能等级保存在 `role_magic(role_id, magic_sn, level)`，由 `RoleDb.LoadMagic/SaveMagic` 读写。
- 技能装配保存在通用 `role_data` JSON键值表，键名为 `magic_equip`，状态对象包含按slotGroup分组的有序技能SN列表。
- `MagicEquipList` 优先读取组0；组0为空时才按组键排序选择第一个非空组，用于32902主技能快照。
- 槽位上限来自 `conf_Param` 的 `Skill_slots_number`，参考配置值为10；缺失真实配置时拒绝装配，不应自行硬编码猜测。
- 装配校验包括技能配置存在、角色等级满足RequireLevel、列表不超过槽位上限、技能SN不重复。
- 成功后保存该slotGroup完整列表，回32908该组全量槽位，并额外推送32902主快照。

## 本轮服务端改动

Kotlin SQLite原先没有通用角色域状态表。已提交数据库版本9迁移：
- 新增 `role_data(role_id, data_key, value, updated_at)`，外键随角色删除级联。
- 新增 `loadRoleData` / `saveRoleData`，为技能装配等JSON域状态提供持久化入口。
- 保留已有角色、背包、装备、货币、任务数据；迁移只新增表，不删除或重写旧数据。

代码提交：`d81676ce7b2ea84f25eab579d90b1095b107a2a9`。
Actions Run：`50214723139`，提交记录时仍在运行，需以Actions最终结果确认APK构建与发布。

## 尚未完成

- Kotlin尚未实现32907/32908技能装配处理器。
- Kotlin尚未实现32903技能升级及`role_magic`等级表/读写。
- 当前32902两个默认技能槽位已修复wire结构，但尚未接入真实装配账本。
- 需要先把客户端`magic.tsv`、`conf_Magic`、`conf_Param`、`conf_MagicUpgradeGroup`等相关配置可靠导入Android资产，再实现校验与升级消耗；不可仅凭默认技能ID放行任意装配。
- 所有功能仍需客户端实机验证。
