# 2026-12-17 — SkillCultivateMod follow-up request after role-detail initialization

Branch: `server-0.5.2-client-test-gateway`

## Request sequence

`SkillCultivateMod.OnSCInitRoleDetailData()` checks `HeroMod.CharacterSn != 0`. For the test character (CharacterSn=1), it:
1. initializes local skill config;
2. initializes Qigong config;
3. initializes union skills from UnionLoginInfo only if present;
4. unconditionally calls `CSGetMagicInfo()`.

`SkillCultivateMod.CSGetMagicInfo()` constructs an empty `GOEGame.Message.CSGetMagicInfo` and invokes `Functions.Net.Send`.

Client message IDs:
- `CSGetMagicInfo` = 32901 (0x8085), empty request.
- `SCGetMagicInfo` = 32902 (0x8086), response registered to `SkillCultivateMod.OnSCGetMagicInfo()`.

The current `GameTcpProtocolServer.kt` does not handle 32901, so it will log this as an unimplemented client message and send no response.

## SCGetMagicInfo response schema

`SCGetMagicInfo.WriteTo()`:
- field 1: repeated DMagicInfo (required non-empty by `SCGetMagicInfo.get_IsInitialized()`)
- field 2: repeated DAdditionLevel (optional)

`DMagicInfo.get_IsInitialized()` requires:
- `magicSlot` field 1 to be non-null and non-empty;
- every DMagicSlot to be initialized.

`DMagicSlot.get_IsInitialized()` requires both:
- field 1 `Loc` int32;
- field 2 `Magic` nested DMagic.

`DMagic` itself has no required fields. Its optional fields are:
- field 1 SkillId int32
- field 2 Level int32
- field 3 Unlock bool
- field 4 RealSn int32
- field 5 Inactive bool

Thus an empty 32902 response is not valid. A structurally minimal response needs one DMagicInfo with at least one DMagicSlot containing Loc and nested DMagic.

## Exact client config candidate

The bundled `conf_MagicWrapper` table contains:
- `sn=101`
- `skillId=1`
- `level=1`
- `isActive=1`
- `isInitUnlock=1`
- `isNormal=1`

`SkillCultivateMod.AddZhuXianMagic()` resolves each DMagic using `GetWrapperConfBySkillIdAndLevel(skillId, level)`, and stores the returned wrapper keyed by its skillId. Therefore DMagic fields `SkillId=1`, `Level=1` resolve to the actual bundled wrapper row 101. This is a grounded candidate for a single initial skill slot, not a runtime-verified gameplay setup.

Candidate response shape:
- SCGetMagicInfo field 1: one DMagicInfo
  - DMagicInfo field 1: one DMagicSlot
    - DMagicSlot field 1 Loc = 1
    - DMagicSlot field 2: DMagic
      - DMagic field 1 SkillId = 1
      - DMagic field 2 Level = 1
      - DMagic field 3 Unlock = true

## Significance

This is the next concrete client request after 30210 role-detail dispatch for a character whose CharacterSn is nonzero. It is likely needed to populate initial skill state, although the handler does not itself gate SceneMod.RoleReady. Implementing 32901/32902 is a follow-up protocol-coverage task after fixing the invalid empty 30210 payload.
