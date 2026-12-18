# 装备职业校验：Session 职业编号追踪补充

日期：2026-12-18

## 追踪结果

继续沿原版源码追踪后，确认在线 Session 的 `ProfessionSn` 在转职流程中保存的是 `conf_TransJob.sn`，而装备配置的 `profession` 是基础职业编号。二者不能直接比较。

证据：

1. `源码/ZxGame/Profession.cs`
   - `ProfState.ProfessionSn` 注释明确为“当前职业 sn(conf_TransJob)”。
   - 转职成功时执行 `sess.ProfessionSn = target.Sn`，其中 `target.Sn` 来自 `conf_TransJob.sn`。
   - 同时调用 `RoleDb.SaveProfessionSn(sess.RoleId, target.Sn)`。
2. `源码/ZxGame/Login.cs`
   - 角色登录时执行 `sess.ProfessionSn = row.ProfessionSn`。
   - 角色创建时初始值来自客户端 `CSCharacterCreate.characterSn`，因此初始角色阶段需单独核实该字段取值。
3. `源码/ZxGame/data/all_conf/conf_TransJob.tsv`
   - SN=1001 的 `basicJob=1`。
   - SN=2001 的 `basicJob=2`。
   - SN=1 是初始/占位行，`basicJob=0`，不可把它误当成基础职业 1。
4. `源码/ZxGame/data/all_conf/conf_Character.tsv`
   - 角色模板行 1 的 transJob 列为 `[1001,1102,1103]`，模板行 2 为 `[1001,1202,1203]`。
5. `源码/ZxGame/data/all_conf/conf_Equipment.tsv`
   - 装备职业限制字段为 `profession`，同时另有独立的 `transJob` 字段。
   - 例如样本装备配置 profession=1，transJob=0；这说明 profession 是基础职业限制，而不是转职 SN。

## 对 Kotlin 实现的影响

- 角色当前职业 SN=1001 时，应通过 transJob 配置映射到 basicJob=1，再与装备 profession=1 比较。
- profession=0 表示不限制职业。
- 不能对未知 transJob SN 默认为任意职业；若找不到映射，应拒绝受职业限制的装备，避免错误放行。
- 初始职业 SN=1 对应 conf_TransJob.basicJob=0，映射并不完整；在角色创建阶段应使用角色模板/选择职业信息建立基础职业映射，而不能凭猜测将其设为 1。
- 原版 Equip.cs 的直接比较 `eq.Profession != sess.ProfessionSn` 与其转职配置模型存在口径不一致；Kotlin 实现应按配置语义做映射，并记录为与原版实现的兼容性修正。

## 尚未完成

本轮只完成源代码证据追踪和记录，尚未改动 Kotlin 穿戴处理、尚未导入装备资产、尚未构建 APK。下一步需要检查 Kotlin 角色创建/登录数据模型，确认初始职业基础职业字段是否可用，再实现明确的职业映射及装备配置目录。
