# IL2CPP exact ServerData layout (2026-12-30)

Source: successful GitHub Actions run 52658267933, artifact 18202468090, extracted from the original Android APK using Il2CppDumper 6.7.46 (metadata version 27.1). The artifact contains `il2cpp-dump/dump.cs` and `script.json`.

## Exact object layout

`GOEGame.ServerDataMgr` (TypeDefIndex 10616):
- `Recommends`: List<int>, offset 0x10
- `MyServerDatas`: List<MyServerData>, offset 0x18
- `serverMap`: Dictionary<int, ServerData>, offset 0x20
- `loadPageList`: Dictionary<int, float>, offset 0x28
- `curServerData`: ServerData, offset 0x30
- `LastRequestMyServerTime`: float, offset 0x38
- `MaxServerCount`: int, offset 0x3C
- `page2IdList`: Dictionary<int, List<int>>, offset 0x40

`GOEGame.ServerData` (TypeDefIndex 10613):
- `id`: int, offset 0x10
- `name`: string, offset 0x18
- `ip`: string, offset 0x20
- `port`: int, offset 0x28
- `recommend`: int, offset 0x2C
- `status`: int, offset 0x30
- `platform`: string, offset 0x38
- `whiteliststatus`: int, offset 0x40
- `maintenanceNotice`: string, offset 0x48
- `type`: int, offset 0x50
- `isDebug`: bool, offset 0x54

`GOEGame.MyServerData` (TypeDefIndex 10614):
- `RoleId`: long, offset 0x10
- `AccountId`: long, offset 0x18
- `Profession`: int, offset 0x20
- `HeadId`: int, offset 0x24
- `HeadFrameId`: int, offset 0x28
- `Level`: int, offset 0x2C
- `ActorName`: string, offset 0x30
- `LastLoginTime`: long, offset 0x38
- `IsForbid`: bool, offset 0x40
- `ForbidTime`: long, offset 0x48
- `ForbidReason`: string, offset 0x50
- `ServerData`: ServerData, offset 0x58

## Native method RVAs from script.json

Addresses below are the Il2CppDumper ScriptMethod addresses (hex):
- ServerDataMgr.parseServerJson: 0xE79200
- ServerDataMgr.parseServerData: 0xE79670
- ServerDataMgr.ParseServerConfig: 0xE797D0
- ServerDataMgr.ParseRecommendConfig: 0xE79BA8
- ServerDataMgr.ParseMyServerConfig: 0xE79DCC
- ServerDataMgr.GetSelectServerData: 0xE7A7C4
- ServerDataMgr.SetSelectServerData(JsonData): 0xE7A7CC
- ServerDataMgr.SetSelectServerJson: 0xE7AB44
- ServerDataMgr.SetSelectServerData(ServerData): 0xE7AB68
- ServerDataMgr.IsHaveMyServer: 0xE7AB70
- ServerDataMgr.IsLoadPage: 0xE7ABC4
- ServerDataMgr.AddLoadPage: 0xE7AC5C
- ServerDataMgr.GetIdListByPage: 0xE7AD94
- ServerDataMgr.Clear: 0xE7AE54

## Selection implications

- The true current selection is the ServerDataMgr.curServerData field at 0x30.
- MyServerDatas contains MyServerData objects, each carrying its own ServerData at 0x58 and LastLoginTime at 0x38.
- Recommends is a List<int>, not a List<ServerData>; resolve recommended IDs through serverMap/GetServerData rather than treating Recommends as ServerData objects.
- The original ILProject CIL inspection already established that status == 0 is rejected by UI_LoginServer.OnClickEnterBtn. Do not infer that every nonzero status is available; maintenance and connection checks still apply.
- The safe selection design remains: prefer a valid recent MyServerData.ServerData, otherwise resolve recommendation IDs to valid ServerData, call the original SetSelectServerData(ServerData), then refresh the original UI. Do not auto-trigger enter or bypass the original state machine.

## Remaining work

This layout is static metadata, not a working patch. Next inspect the native implementations and the patch runtime's supported hook mechanism. The follow-up diagnostic workflow uploads the ARM64 libil2cpp.so so the exact methods can be disassembled before implementing a hook.
