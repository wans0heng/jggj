# 2026-12-17 — Character query/create/login and SCInitRoleBaseData compatibility audit

Branch: `server-0.5.2-client-test-gateway`

## Character list and create response

Client IL confirms:
- `SCCharacterQuery` = 30202; field 1 is a repeated `DCharacter`.
- `SCCharacterCreate` = 30204; field 1 Result int32, field 2 nested DCharacter.
- `CSCharacterLogin` = 30207; field 1 Id int64.
- `SCCharacterLogin` = 30208; field 1 Result int32, field 2 BanEndTime int64, field 3 ServerTimeZone int32.

`DCharacter.WriteTo()` confirms the test server's fields:
- 1 Id int64
- 2 Name string
- 3 CharacterSn int32
- 4 Profession int32
- 5 Level int32
- 6 SurviveTime int64
- 7 DIY nested message
- 8 CombatPoint int64
- 9 repeated Equip SNs
- 10 repeated Exterior nested messages
- 11 repeated ExteriorPriority nested messages
- 12 DressSelect nested message
- 14 LastLoginTime int64
- 15 DeleteOverTime int64
- 19 WearShowPriority nested message
- 20 WeaponRefineLv int32
- 21 BackSkinSn int32
- 22 AureoleSn int32
- 23 MagicTitleSn int32
- 24 AureoleWeaponSn int32
- 25 FaceId int32
- 26 HairId int32
- 27 repeated EquipInfos
- 28 FashionVisible bool

The current server's DCharacter uses fields 1–6 and 14, matching the corresponding client types. Optional appearance/equipment fields are omitted. The server's SCCharacterQuery outer field 1 and SCCharacterCreate outer fields 1–2 are correct.

## Character configuration IDs

The bundled `config_ConfData` database confirms:
- `conf_Character.sn = 1` exists and `canCreate = 1`; its sex value is 1.
- `conf_TransJob.sn = 1001` exists and is a valid profession/transfer-job record.

Therefore the server's test values `TEST_ROLE_SN=1` and `TEST_PROFESSION=1001` are backed by the exact client config, not guessed constants.

## SCInitRoleBaseData (30209)

Client `SCInitRoleBaseData.WriteTo()` confirms:
- field 1 Human (nested DHuman)
- field 2 ServerOpenTime int64
- field 3 ServerCurrTime int64
- field 4 ServerTimeZone int32
- field 5 WorldLevel int32
- field 6 CenterServerWorldLevel int32
- field 7 DownloadAward int32
- field 8 WorldCreatureLevel int32
- field 9 CenterWorldCreatureLevel int32
- field 10 ResourceDownloadAward repeated int32
- field 11 PayBackUrl string

The current server emits fields 1–9 with matching wire types. It omits optional fields 10–11.

`DHuman.WriteTo()` confirms:
- field 1 Id int64
- field 2 Name string
- field 3 CharacterSn int32
- field 4 Profession int32
- field 5 Level int32
- field 6 MagicInfo nested
- field 7 Aura repeated nested
- field 8 CreateTime int64
- field 9 DressSelect nested
- field 11 HP float
- field 12 MP float
- field 13 XP float
- field 14 Equip repeated nested

DHuman's generated IsInitialized only checks MagicInfo if its presence flag is set; it does not require the other optional fields. The current server includes fields 1–5, 8, 11–13. This covers the fields consumed by `HeroMod.InitRoleBaseData()`: it sets IsInitData, HumanID, Name, Level, CharacterSn, Profession, model/class data from the corresponding configs, and calls the role-base-data event.

## Current primary blocker

The character query/create/login response shapes and the 30209 base-data schema are statically compatible at the outer-field level. The unresolved major blocker remains 30210: current server sends an empty payload, while client IsInitialized requires non-empty BagList and UseInfoList and ItemMod consumes them. Do not equate 30209 compatibility with full role initialization or scene entry.
