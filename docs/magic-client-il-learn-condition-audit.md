# Client IL audit: martial-skill learn conditions

Source evidence: the original client IL dump `scriptlib-magic-treasure-il.txt` and the original client SQLite resource (SHA-256 `beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092`).

This note records behavior recovered from client methods, not a guessed server-side rule. The server must continue reading the original client SQLite tables rather than introducing a second hand-authored skill configuration.

## Confirmed method flow

`HeroMod.IsMeetUpGradeCondition` (0x06007F9A) evaluates, in order:

1. `IsCanUpGrade` (0x06007F86)
2. `IsMeetLevelCondition` (0x06007F93)
3. `IsMagicCond` (0x06007F94)
4. `IsPointCond` (0x06007F95)
5. target wrapper `jobLevel <= HeroMod.TransJobNum`

The profession stage is obtained by the client through `ConfTransJob.Get(ProfessionSn).transNum` (the setter/getter path includes 0x06006710). The server-side stage resolver therefore must use the matching `conf_TransJob.transNum` value, not the raw profession identifier.

## Point accounting: GetMagicUpPoint

`HeroMod.GetMagicUpPoint` (0x06007F24) initializes three output integers to zero, then reads the character's current-level `ConfLevelup` row:

- skill type 1 adds `skillPoint` to the available-point accumulator;
- skill type 2 adds `bookPoint` to the available-point accumulator.

It then iterates the character's learned magic-wrapper collection. For each learned wrapper it resolves the client wrapper configuration using the learned skill ID and level (`GetWrapperConfBySkillIdAndLevel`, 0x06007F21). Only wrappers whose configured `skillType` equals the requested skill type contribute.

For each matching learned wrapper, the IL subtracts the not-yet-accounted cost delta from available points and adds that same delta to total invested points. If that wrapper's configured `jobLevel` equals the requested job-stage argument, that delta is also added to the stage-specific invested-point output.

Consequently, reading `conf_Levelup.skillPoint/bookPoint` alone is insufficient: the server must replay the learned-wrapper investment accounting using the original wrapper and cost data. The three outputs are available points, total invested points, and invested points for the requested job stage.

## Stage point gate: IsPointCond

`HeroMod.IsPointCond` (0x06007F95):

- returns false if the target wrapper config is unavailable;
- returns true immediately when target `needLastJobLevelTotalPoint` is zero;
- otherwise calls `GetMagicUpPoint(target.skillType, target.jobLevel - 1, ...)`;
- accepts only when the target `needLastJobLevelTotalPoint` is less than or equal to the returned stage-specific invested-point total.

The client SQLite schema confirms these columns in `conf_MagicWrapper`: `skillType`, `job`, `jobLevel`, `requireLevel`, `requireSkill`, and `needLastJobLevelTotalPoint`. Cross-checking the IL call sites against the actual SQLite schema establishes: 0x04002DE5 = `skillType`; 0x04002DED = `jobLevel`; 0x04002DEC = `job`; 0x04002DF4 = `requireSkill`; 0x04002DF5 = `needLastJobLevelTotalPoint`; 0x04002DDE = `requireLevel`. In particular, `IsPointCond` passes `target.jobLevel - 1` as the requested stage to `GetMagicUpPoint`, while `GetMagicUpPoint` compares each learned wrapper's `jobLevel` against that stage argument. `IsMeetUpGradeCondition` independently requires target `jobLevel <= TransJobNum`.

## Prerequisite skill gate: IsMagicCond

`HeroMod.IsMagicCond` (0x06007F94):

- returns false if the target config is unavailable;
- returns true when target `requireSkill` is zero;
- otherwise resolves the prerequisite wrapper config and the character's learned-wrapper entry;
- computes `prerequisite learned level - prerequisite required level + requested target level`;
- requires that value to be greater than or equal to the target config's `requireLevel`.

This is not equivalent to a simple “prerequisite skill is learned” boolean. The server must resolve the prerequisite and its level from the same original client wrapper configuration and learned-state representation. The IL resolves the prerequisite learned entry by the prerequisite wrapper's `skillId` (the dictionary lookup key), then reads its learned level. The target wrapper's `requireLevel` is the comparison threshold. The wrapper's `requireSkill` identifies the prerequisite skill. The lookup must still preserve the client's missing-entry behavior rather than treating an absent record as a learned level.

## Remaining implementation and validation

- Finish identifying the wrapper cost collection accessors used inside `GetMagicUpPoint` (the IL calls generic collection methods around tokens 0x0A003A7E–0x0A003A83 and wrapper accessors 0x0600E0C8 / 0x0600E079).
- Verify exact `job` and `jobLevel` field-token mapping from metadata; do not infer it solely from adjacent field order.
- Implement the accounting with original client `conf_Levelup`, `conf_MagicWrapper`, and the client cost tables.
- Implement and test the single-learn request/response and persistence transaction before batch learning.
- Do not claim functional repair until protocol tests, unit tests, APK build, and in-game verification pass.

The latest CI run at commit `5dc835ebe2006958d8751753a5b07f2ea506aa87` failed in the web-registration regression step before the full unit suite or test APK build ran. A separate validation workflow also failed during its combined unit-test/build step. The APK-only workflow succeeded, but it does not prove the latest server-side skill flow works.


## Additional IL details confirmed in the follow-up pass

- `GetWrapperConfBySkillIdAndLevel` (0x06007F21) formats a lookup using the pair `(skillId, level)`; this confirms the 32942 request's skill ID is not the persisted wrapper SN.
- `GetZhuXianMagicByMagicId` (0x06007F20) queries the learned-wrapper collection using the magic/skill ID and returns the learned wrapper record.
- The learned wrapper record exposes an `AdditionLevels` collection. The client reads the stored addition level for the wrapper SN, then resolves the original wrapper config for the learned skill ID and learned level. The investment delta is the wrapper's configured cost value minus its stored addition-level value; that delta is what gets subtracted from available points and added to invested totals.
- The IL path for the point gate passes `target.jobLevel - 1` to the third output accumulator, and compares that output against `target.needLastJobLevelTotalPoint`.
- The exact internals of the wrapper cost accessors (0x0600E0C8, 0x0600E076, 0x0600E079, 0x0600E07A) still need metadata/type resolution before implementing cost arithmetic. Do not substitute an assumed linear cost formula.


## Exact follow-up from IL control flow

The full `IsPointCond` body (0x06007F95) confirms the gate precisely: if the target wrapper is missing, return false; if `needLastJobLevelTotalPoint == 0`, return true; otherwise call `GetMagicUpPoint(target.skillType, target.jobLevel - 1, ...)` and return true only when the stage-invested output is at least the target threshold.

The full `IsMagicCond` body (0x06007F94) resolves the prerequisite in two stages: it looks up the prerequisite wrapper configuration using target `requireSkill`, then uses that configuration's `skillId` to locate the learned-wrapper record. It obtains the learned wrapper's current configured level and looks up the stored addition level keyed by that prerequisite skill ID. The comparison is:
`learned prerequisite wrapper level - stored addition level + requested target level >= prerequisite config.requireLevel`.
A missing prerequisite config fails the condition; a missing learned record does not satisfy it. This is a level-sensitive prerequisite, not a boolean learned check.

The point accumulator starts from the current character level's `conf_Levelup.skillPoint` (type 1) or `bookPoint` (type 2). It enumerates the learned-wrapper map, resolves each entry's config by its skill ID and learned level, filters by matching `skillType`, and applies the configured wrapper cost minus the stored addition level. The same delta is subtracted from available points and added to total invested points; it is also added to the stage-specific total when the learned wrapper's `jobLevel` matches the requested stage. The exact cost accessor implementation remains dependent on resolving the generated metadata behind 0x0600E0C8 and 0x0600E079; do not replace it with a guessed formula.

Correction to the earlier note: the prerequisite configuration lookup is by the configured `requireSkill` value; the learned record lookup then uses the resolved prerequisite config's `skillId`. The stored addition-level map is keyed by skill ID. This sequence is directly visible in the `IsMagicCond` IL and should be preserved by the server implementation.


## 32943 client state application (additional IL confirmation)

`OnSCMagicWrapperLearn` (0x06007F14) applies the response in this order:

1. It enumerates `SlotIndexList` and passes each entry to `HeroMod.SetAdditionLevel` (0x06007F1F). The companion overload at 0x06007F1E locates an existing learned-wrapper entry by its skill ID and increments its stored addition level by the supplied delta. This confirms that the response list represents updates to existing learned skills, not new slot indices to append blindly.
2. It passes `MagicSlot` to `HeroMod.AddZhuXianMagic` (0x06007F1D). That method resolves the slot's skill ID and configured level, finds the matching original wrapper config by `(skillId, level)`, then adds the learned-wrapper entry to the character's learned collection.
3. It refreshes character-derived state and UI notifications after both operations.

The response's `MagicSlot` is consumed as one slot object, whereas `SlotIndexList` and `AdditionLevelList` are repeated parallel updates. Do not reuse the entire 32908 equipped-slot list as field 1 of 32943. The server must construct one DMagicSlot payload for field 1 and preserve the two repeated lists as aligned pairs.

The server persistence model now stores `AdditionLevels` separately by `skillId`; the 32942 handler is still not wired. The exact generated protobuf field layout for the single `MagicSlot` and the exact metadata-backed cost accessor remain gates before enabling successful learning responses.


## Errata — 2026-12-25: 32943 repeated-field handling

This correction supersedes the earlier paragraph above that attributed the
`SetAdditionLevel` call to `SlotIndexList`.

The separate wire-format audit of `SCMagicWrapperLearn` establishes that
field 3 (`AdditionLevelList`) contains generated map-entry messages. The
client's `SetAdditionLevel` path reads the entry's key and value and writes
the addition-level dictionary. Therefore the server's field-3
`map<int32,int32>` encoding is the supported path for synchronizing
addition levels.

Field 2 (`SlotIndexList`) is a repeated int32 field, but its runtime meaning
has not been established by the available audit evidence. Do not describe it
as the source of addition-level map updates, do not treat it as a parallel
array with field 3, and do not populate it with guessed skill IDs or slot
indices. Keeping it empty is the current conservative behavior until its
consumer is independently resolved.

The point-accounting audit also remains incomplete: the client subtracts a
configured wrapper-cost delta minus the stored addition level. The exact
metadata-backed accessors for that configured cost have not yet been
resolved. The current server expression based on wrapper `level` is not
proven equivalent to the client cost accessor. Do not claim exact point
accounting parity or replace the expression with a guessed formula.


## 2026-12-25 IL 复核：32902 重建已学武学字典与点数累计

本轮重新下载并检查 GitHub Actions artifact `original-scriptlib-martial-skill-il`（run `51576043392`，artifact `17763437366`），补齐此前未展开的客户端消费者逻辑：

1. `GOEGame.SkillCultivate::OnSCGetMagicInfo`（`0x06007ECB`）读取 `SCGetMagicInfo.MagicListList`（field 1），先调用 `ClearZhuXianSkill`（`0x06007F28`），随后遍历 field 1 的每个 `DMagicSlot` 并调用 `AddZhuXianMagic`（`0x06007F1D`）。之后遍历 field 2 的 `AdditionLevelList` 并调用 `SetAdditionLevel`（`0x06007F1F`）。
2. `ClearZhuXianSkill` 清空字段 `0x040053D2`；`AddZhuXianMagic` 从 `DMagicSlot.Magic` 读取 skillId/level，查 `ConfMagicWrapper`，并把 wrapper 加回该字典。因此 32902.field1 不能只发已装备武学：未装备但已学习的 wrapper 若被省略，会在这次清空重建后从客户端已学字典消失。客户端的 `DMagicSlot` 构造函数将 Loc 初始化为 -1；Loc 是可选字段，未设置时不会凭空占用战斗栏槽位。
3. 服务端旧实现把 32902.field1 限制为当前装备栏选中的武学，这与上述客户端重建流程不兼容。本次改为发送所有等级大于等于1的普通武学/书籍/初始武学（skillType 1/2/3）；只有当前战斗栏中实际装备的 wrapper 才写 Loc，其他已学习 wrapper 省略 Loc，保留默认 -1。法宝 skillType=5 仍走独立协议，不混入此列表。
4. `HeroMod.GetMagicUpPoint`（`0x06007F24`）逐个遍历客户端已学 wrapper，按 wrapper 的 skillId 读取追加等级字典；在 skillType 匹配时，使用 `DMagic.Level - additionLevel` 从可用点数中扣除，并把同一差值累计到总投入点数；当 wrapper.jobLevel 与请求阶段匹配时，也将该差值累计到阶段投入点数。服务端 `MagicProgressionCatalog.clientInvestedPoints` 的 `definition.level - additionLevelsBySkillId[skillId]` 与该 IL 算术一致；此前关于“成本 accessor 未解析”的风险已解除。基础点数仍来自 `conf_Levelup.skillPoint/bookPoint`。
5. 本次改动没有触碰 ID1 法宝数据，也没有改变任何角色的武学等级或装备栏持久化状态。需要 CI/build/validation 通过后，才能确认该协议修复进入新 APK；尚未实机验证。

