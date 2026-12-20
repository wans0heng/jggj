# Kotlin 技能装配首轮实现记录（2026-12-18）

## 已核对的客户端协议
基于上传源码：
- `源码/ZxGame/MagicEquip.cs`
- `源码/ZxProtocol/Messages/CSMagicEquip.cs`
- `源码/ZxProtocol/Messages/SCMagicEquip.cs`
- `源码/ZxGame/Magic.cs`
- `源码/ZxGame/RoleDb.cs`
- `源码/ZxGame/data/magic.tsv`
- `源码/ZxGame/data/all_conf/conf_Param.tsv`

协议字段：
- 32907 CSMagicEquip：field1 repeated int32 magicSn（客户端读端兼容packed/unpacked）；field2 slotGroup。
- 32908 SCMagicEquip：field1 result；field2 repeated DMagicSlot；field3 slotGroup。
- 成功回包必须包含本组完整技能槽，因为客户端先清空该组再按回包重建。
- 32902仍使用field1 repeated DMagicSlot。
- DMagicSlot.field1=loc，field2=DMagic；DMagic字段为skillId/level/unlock/realSn/inactive。
- `conf_Param.Skill_slots_number=10`，来源配置实际值为10。
- 技能SN、skill_id、require_level来自magic.tsv；例如101->skill1/等级门槛0，1201..1207->skill12，1301..1307->skill13，1401..1408->skill14，1501..1507->skill15。

## Kotlin本轮改动
- 数据库版本10新增`role_magic(role_id, magic_sn, level)`及等级读写方法。
- 继续使用版本9新增的`role_data`存放`magic_equip` JSON装配账本。
- 增加32907处理：解析重复技能SN、检查重复项/等级门槛/10槽上限；通过后保存指定slotGroup完整列表。
- 增加32908成功/失败应答；成功应答返回指定组完整槽位，并随后推送32902主技能快照。
- 32901查询与角色登录时改为从持久化装配账本构建32902；无账本角色仍使用客户端参考默认槽位101和1201。
- 当前实现只包含magic.tsv中已逐条核对的首批技能SN白名单（101、1201-1207、1301-1307、1401-1408、1501-1507）。其他SN暂时拒绝，避免把未知技能ID误当合法配置。
- 技能等级表已建，但32903升级处理器尚未接入，当前等级默认1或读取已保存值。

## 构建状态
- 数据库版本9提交`d81676ce7b2ea84f25eab579d90b1095b107a2a9`的Actions Run `50214723139`已成功。
- 后续数据库版本10提交`ee1270af58a11e9d1ce3c85d6b6c42edb66dd0c4`、装配处理提交`23e200105f990aba831cf5a53cc0745f858e498f`、重复字段应答序列化提交`10d10f020e6ebfe8707748582c851a057bfbe623`的Actions构建在本记录生成时仍在运行。
- 需以最新提交对应Actions最终结果为准；尚未实机验证。
