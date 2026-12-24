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

For each matching learned wrapper, the IL subtracts the not-yet-accounted cost delta from available points and adds that same delta to total invested points. If that wrapper's configured `job` equals the requested job-stage argument, that delta is also added to the stage-specific invested-point output.

Consequently, reading `conf_Levelup.skillPoint/bookPoint` alone is insufficient: the server must replay the learned-wrapper investment accounting using the original wrapper and cost data. The three outputs are available points, total invested points, and invested points for the requested job stage.

## Stage point gate: IsPointCond

`HeroMod.IsPointCond` (0x06007F95):

- returns false if the target wrapper config is unavailable;
- returns true immediately when target `needLastJobLevelTotalPoint` is zero;
- otherwise calls `GetMagicUpPoint(target.skillType, target.jobLevel - 1, ...)`;
- accepts only when the target `needLastJobLevelTotalPoint` is less than or equal to the returned stage-specific invested-point total.

The client SQLite schema confirms these names and columns in `conf_MagicWrapper`: `skillType`, `job`, `jobLevel`, `requireLevel`, `requireSkill`, and `needLastJobLevelTotalPoint`. The IL field access order maps the relevant tokens as follows: 0x04002DE5 = `skillType`; 0x04002DED = `jobLevel` in the target-condition path / configured job-stage field in the point accumulator; 0x04002DF4 = `requireSkill`; 0x04002DF5 = `needLastJobLevelTotalPoint`; 0x04002DDE = `requireLevel`. Confirm the `job` versus `jobLevel` field token mapping against the generated model metadata before implementing any code that depends on that distinction.

## Prerequisite skill gate: IsMagicCond

`HeroMod.IsMagicCond` (0x06007F94):

- returns false if the target config is unavailable;
- returns true when target `requireSkill` is zero;
- otherwise resolves the prerequisite wrapper config and the character's learned-wrapper entry;
- computes `prerequisite learned level - prerequisite required level + requested target level`;
- requires that value to be greater than or equal to the target config's `requireLevel`.

This is not equivalent to a simple “prerequisite skill is learned” boolean. The server must resolve the prerequisite and its level from the same original client wrapper configuration and learned-state representation. The exact lookup key/field mapping must be validated against the client metadata before coding the handler.

## Remaining implementation and validation

- Finish identifying the wrapper cost collection accessors used inside `GetMagicUpPoint` (the IL calls generic collection methods around tokens 0x0A003A7E–0x0A003A83 and wrapper accessors 0x0600E0C8 / 0x0600E079).
- Verify exact `job` and `jobLevel` field-token mapping from metadata; do not infer it solely from adjacent field order.
- Implement the accounting with original client `conf_Levelup`, `conf_MagicWrapper`, and the client cost tables.
- Implement and test the single-learn request/response and persistence transaction before batch learning.
- Do not claim functional repair until protocol tests, unit tests, APK build, and in-game verification pass.

The latest CI run at commit `5dc835ebe2006958d8751753a5b07f2ea506aa87` failed in the web-registration regression step before the full unit suite or test APK build ran. A separate validation workflow also failed during its combined unit-test/build step. The APK-only workflow succeeded, but it does not prove the latest server-side skill flow works.
