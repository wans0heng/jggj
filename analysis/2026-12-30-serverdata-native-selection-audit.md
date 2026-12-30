# Native ARM64 audit of ServerDataMgr selection primitives

Source artifact: GitHub Actions run 52658671764, artifact 18203545248.
Input: original APK's `lib/arm64-v8a/libil2cpp.so`, ELF64 AArch64.
Tool: LLVM objdump, disassembly addresses are the Il2CppDumper ScriptMethod RVAs.

## Selection getter/setter: directly verified

`ServerDataMgr.GetSelectServerData()`, RVA `0xE7A7C4`:
```asm
ldr x0, [x0, #0x30]
ret
```
Returns the `curServerData` reference.

`ServerDataMgr.SetSelectServerData(ServerData)`, RVA `0xE7AB68`:
```asm
str x1, [x0, #0x30]
ret
```
This method does exactly one operation: assign the supplied ServerData reference to `curServerData`. It does not connect, refresh UI, validate availability, or invoke login callbacks.

`ServerDataMgr.SetSelectServerJson(JsonData)`, RVA `0xE7AB44`:
- calls `parseServerJson` at `0xE79200`;
- stores the returned object at manager offset `0x30`;
- returns.
It also does not perform UI refresh or network connection.

## ParseMyServerConfig structure

Native method RVA `0xE79DCC` parses the recent/my-server response. The native code:
- iterates the JSON array;
- creates MyServerData objects;
- writes parsed role/account/profile fields to the offsets in the class layout;
- parses the nested ServerData and stores it at MyServerData offset `0x58`;
- stores the resulting list in ServerDataMgr.MyServerDatas (offset `0x18`);
- invokes a comparison delegate when arranging the resulting list;
- invokes the supplied callback after parsing.

The compiler-generated comparison method is at RVA `0x10BF54C`. Its ARM64 code reads:
- RoleId at MyServerData offset `0x10`;
- Level at offset `0x2C`;
- LastLoginTime at offset `0x38`.
It compares these fields in that order. This is evidence that list ordering is not a simple LastLoginTime-only sort. Do not reimplement or assume a different ordering without tracing the full comparison helper and sort call.

## Implications for a safe automatic selection

- The correct selection field is `ServerDataMgr.curServerData` at offset `0x30`.
- Recent-server entries contain their concrete `ServerData` object at offset `0x58`.
- The recommended list is `List<int>`; resolve IDs via `GetServerData(int)` (RVA `0xE795F4`), not by casting list items to ServerData.
- The already recovered original UI enter path rejects `ServerData.status == 0`; nonzero alone is not sufficient proof of connectability.
- Calling the native setter alone cannot make the UI display a selected server. The original UI refresh path must still run.
- A hook must execute after the relevant server-list parsing callbacks have populated the collections, and must not overwrite a user's subsequent manual selection.

## Current blocker

The native methods and data layout are now directly verified. The existing ClientPatch extension's visible override set does not include server-list parsed/selected or login-enter callbacks. This audit does not invent a hook point. Next work is to identify an actual supported PatchHost dispatch/reflection mechanism or implement the behavior in the correct ILProject/UI layer, then build and test it.

No client runtime code or server runtime code was changed by this audit. This document is analysis evidence, not an installable patch.
