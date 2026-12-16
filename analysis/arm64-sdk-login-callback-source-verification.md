# ARM64 SDK login callback — source-binary verification

## Source and build identity
- Source: the newly attached `sjkwj.zip`.
- Binary: `sjkwj/lib/arm64-v8a/libil2cpp.so`.
- Size: 55,188,186 bytes.
- ELF: 64-bit, little-endian, AArch64 (machine 183), Android NDK r19.
- GNU Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- This report uses only the ARM64 binary. The sibling `armeabi-v7a/libil2cpp.so` is ELF32 ARM and is excluded.

## Function verification
The function entry for `GameSDKListener.OnSDKLoginFinish` is at disassembly address `0x1897464`. The current ZIP's ARM64 binary was disassembled directly with LLVM objdump.

The instruction words in the current binary's range `0x1897464..0x1898494` match the earlier `original-client-sdk-login-flow` ARM64 disassembly for every address present in both extracts (1,036 matching instructions). This verifies that the earlier callback analysis applies to this uploaded ARM64 binary; the new ELF Build ID is recorded above as the primary source identity.

## Confirmed callback behavior
1. The callback receives the SDK result as a string/object argument and enters JSON/object-processing logic.
2. It accesses properties through the JSON object's internal property/dictionary structures and calls property accessors. The complete mapping from each accessor to the literal JSON key is not yet resolved.
3. At `0x1897F54`, the callback derives a one-bit result with `and w20, w23, #0x1`.
4. At `0x1897F58`, it stores that bit at `[x24, #0x19]`.
5. The IL2CPP class layout identifies `GameSDKListener.<LoginSuccess>k__BackingField` at instance offset `0x19`; therefore this store is the `LoginSuccess` field.
6. At `0x1898374`, it reloads the field and at `0x1898378` branches on zero/nonzero. This is the explicit success/failure fork.
7. At `0x189845C`, it masks the callback result again and passes it as argument `w1` to the downstream call at `0x16B6EC8`, consistent with propagating the login-success boolean to later event handling.

## SDK result field evidence
The metadata contains these exact diagnostic format strings:
- `OnSDKLoginFinish:result = {0},code = {1},MSG = {2},UID = {3},token = {4},userName = {5}`
- `OnSDKLoginFinish:service_Id =`

This confirms that the callback's diagnostic/result contract names `result`, `code`, `MSG`, `UID`, `token`, and `userName`. It does **not**, by itself, prove which JSON lookup instruction reads each key or where each value is stored.

## Not yet proven
- The exact JSON property lookup instruction/key mapping for `UID`, `token`, and `userName`.
- The destination fields/properties receiving those three values.
- The exact successful callback-to-`GameConfig.GetLoginUrl(uid, serviceId, token)` dataflow.
- The server-side acceptance rules for the platform token.

Do not infer UID/token extraction solely from the diagnostic format string. Next analysis should resolve the JSON property-name objects and follow the resulting string references into the game-login URL construction.

## Reproduction
```sh
llvm-objdump -d --start-address=0x1897464 --stop-address=0x1898494 sjkwj/lib/arm64-v8a/libil2cpp.so
readelf -n sjkwj/lib/arm64-v8a/libil2cpp.so
```


## SDK JSON keys and UID/token storage targets recovered from metadata (2026-12-17)
Source: the same v27 metadata paired with ARM64 Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`.

- `GameSDKListener` is TypeDef `9401`; `OnSDKLoginFinish` is method index `70183`, token `0x0600042E`. This anchors the previously disassembled callback RVA `0x1897464` to its managed method.
- `GOEGame.SDKConfig` is TypeDef `10700`. Its JSON-key fields include `JSON_KEY_RESULT`, `JSON_KEY_CODE`, `JSON_KEY_MSG`, `JSON_KEY_UID`, `JSON_KEY_CHANNEL_ID`, `JSON_KEY_TOKEN`, `JSON_KEY_SERVICE_ID`, `JSON_KEY_USERNAME`, `JSON_KEY_SERVICE_CODE`, `JSON_KEY_SNID`, and `JSON_KEY_DEVICE_ID`. This matches the callback's logged result/code/MSG/UID/token/userName schema.
- `GOEGame.PlatformSDK` is TypeDef `10696`. It owns backing fields for `ChannelId`, `ServiceId`, `ServiceCode`, `DeviceID`, `SNID`, `UserName`, `Uid`, and `Token` (field indices `44974..44983`).
- The relevant storage accessors are `PlatformSDK.set_UserName` method `79638` token `0x0600291D`; `set_Uid` method `79641` token `0x06002920`; and `set_Token` method `79643` token `0x06002922`. Getter methods are adjacent (`get_UserName` `79637`, `get_Uid` `79642`, `get_Token` `79644`). These are the next concrete code targets for tracing the callback's values into the game account state.
- Separate OneSDK model: `WMOnePlugin.WMOneLoginSuccessResult` (TypeDef `8202`) contains `userId`, `token`, `isNewUser`, and `prevLoginTime`; it is not the same schema as `GameSDKListener.OnSDKLoginFinish`'s logged `UID`/`token`/`userName` JSON. Keep these two representations distinct until the callback bridge is traced.

Status: the JSON-key field catalogue and destination storage properties are confirmed from metadata. The exact callback instructions that assign `UID` and `token` into `PlatformSDK` setters are not yet proven; the method bodies/RVAs must be mapped next.

### Exact SDKConfig JSON-key constant values recovered from field defaults
The `SDKConfig` constants are literal string fields; their values were read from the metadata field-default table (not inferred from the log format):

| Constant | Exact value |
|---|---|
| `JSON_KEY_RESULT` | `Result` |
| `JSON_KEY_CODE` | `Code` |
| `JSON_KEY_MSG` | `MSG` |
| `JSON_KEY_UID` | `UID` |
| `JSON_KEY_CHANNEL_ID` | `ChannelID` |
| `JSON_KEY_TOKEN` | `Token` |
| `JSON_KEY_SERVICE_ID` | `ServiceID` |
| `JSON_KEY_USERNAME` | `UserName` |
| `JSON_KEY_SERVICE_CODE` | `ServiceCode` |
| `JSON_KEY_SNID` | `SNID` |
| `JSON_KEY_DEVICE_ID` | `DeviceGroupID` |

Important distinction: the callback's diagnostic format prints labels such as `token` and `userName`, but the actual `SDKConfig` constant values are case-sensitive `Token` and `UserName`. Do not normalize these names or substitute the diagnostic labels for the JSON key constants.

This confirms the exact key strings available to the callback path. It still does not, by itself, prove which of these constants are read at each instruction in `OnSDKLoginFinish`; that use-site mapping remains the next disassembly task.

## Separate `onLoginSuccess(string msg)` bridge path — direct ARM64 trace (2026-12-17)
The original ARM64 binary was re-disassembled at RVA `0x18A774C`. The method is listed in the same `GameSDKListener` class declaration as `onLoginSuccess(string msg)` (metadata method body address agrees with the class method map). It is distinct from `OnSDKLoginFinish(string json)` at `0x1897464`; these two callback entry points must not be conflated.

Observed control/data flow in `onLoginSuccess`:

- The input string (`x1`) is parsed through the JSON conversion path beginning at `0x1EB391C` and `0x18910F8`.
- At `0x18A78B8`, it writes byte value `1` to `[x22+0x19]`, which is `GameSDKListener.LoginSuccess`. In this bridge method, that flag is set once the callback's JSON has been parsed, before the later per-key extraction loop. This differs from `OnSDKLoginFinish`, which derives the flag from the parsed SDK result and branches on it.
- The method repeatedly checks JSON key presence via helper `0x1EC22A4`, retrieves the value through `0x23E7578`, and calls a virtual conversion method at object vtable offset `0x168`.
- Extracted string-like values are written into the object returned by helper `0x16CCB94` at offsets `+0x90`, `+0x80`, `+0x98`, and `+0x170` (stores at `0x18A7AB0`, `0x18A7AFC`, `0x18A7B48`, and `0x18A7B9C`).
- A further JSON value is converted to a 32-bit integer by helper `0x15B25A0` and stored at object offset `+0xF8` (`0x18A7C4C`). Subsequent code reads that field and passes it into helper `0x1185CEC`.
- The seven JSON property-key references are loaded from static/GOT slots `0x32A9D78`, `0x3267DC8`, `0x32AAE60`, `0x32709D8`, `0x3247E78`, `0x3253738`, and `0x3284490`. Slot `0x3276020` is instead the singleton/manager receiver used with helper `0x16CCB94`, not a JSON key. The exact key-to-slot mapping remains unresolved, so destination fields are documented by offset rather than guessed as UID/token.

Interpretation and confidence:
- Confirmed: this is a second login-success callback path, it sets the listener's `LoginSuccess` flag, performs JSON property lookups, and stores several parsed values into a user/account object.
- Not yet confirmed: which exact JSON keys map to offsets `+0x90`, `+0x80`, `+0x98`, `+0x170`, and `+0xF8`; whether any of these offsets correspond to `PlatformSDK.Uid` or `PlatformSDK.Token`.
- Do not treat the method name alone as proof that the `+0x90` or `+0x80` field is UID or token. The next step is to resolve the static key slots and the runtime class layout for the object returned by `0x16CCB94`.


## Follow-up: `onLoginSuccess` destination fields resolved against PlatformSDK layout

The separate `GameSDKListener.onLoginSuccess(string msg)` callback at RVA `0x18A774C` writes into the singleton returned by helper `0x16CCB94`. Cross-checking the same-build `PlatformSDK : Singleton<PlatformSDK>` declaration (TypeDefIndex `10696`) resolves these stores:

- `[object+0x90]` = `PlatformSDK.Uid`
- `[object+0x80]` = `PlatformSDK.UserName`
- `[object+0x98]` = `PlatformSDK.Token`
- `[object+0xF8]` = `PlatformSDK.qkChannelType` (32-bit integer)
- `[object+0x170]` = string field not yet identified

This confirms the callback populates the actual UID, username, and token fields used by the game. The JSON key literals and exact key-to-field pairing remain unresolved; the destination fields are confirmed from their offsets. Do not confuse this second bridge callback with `OnSDKLoginFinish(string json)` at RVA `0x1897464`.
