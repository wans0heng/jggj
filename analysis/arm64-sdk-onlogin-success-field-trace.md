# ARM64 GameSDKListener.onLoginSuccess field trace

Date: 2026-12-17
Binary: `sjkwj/lib/arm64-v8a/libil2cpp.so`
Build ID: `bae1389691c47de697b63f1f1108ba7e33892ecc`

## Method identity

`GameSDKListener.onLoginSuccess(string msg)` is at RVA `0x18A774C`. It is a distinct entry point from `GameSDKListener.OnSDKLoginFinish(string json)` at RVA `0x1897464`.

## Confirmed execution pattern

- Parses the input string through helpers at `0x1EB391C` and `0x18910F8`.
- Sets `GameSDKListener.LoginSuccess` to true at `0x18A78B8` by writing `1` to `[this+0x19]`.
- Checks a sequence of JSON keys with helper `0x1EC22A4`; retrieves values through `0x23E7578`; converts object values through a virtual method at vtable offset `0x168`.
- Writes four string-like values into the `PlatformSDK` singleton returned by helper `0x16CCB94`. Cross-checking the same-build class layout identifies `+0x90` as `PlatformSDK.Uid`, `+0x80` as `PlatformSDK.UserName`, and `+0x98` as `PlatformSDK.Token`. The fourth string destination `+0x170` is `PlatformSDK.LoginType`.
- Converts another JSON value to a 32-bit integer through `0x15B25A0` and writes it at `+0xF8`, which the same-build `PlatformSDK` field layout identifies as `qkChannelType`.
- Uses the value at `+0xF8` in a later helper call at `0x1185CEC`.

## Unresolved key/object mapping

The seven JSON property-key references used in this path are loaded through GOT slots `0x32A9D78`, `0x3267DC8`, `0x32AAE60`, `0x32709D8`, `0x3247E78`, `0x3253738`, and `0x3284490`. `0x3276020` is not a JSON key: it supplies the singleton/manager receiver passed to helper `0x16CCB94`. The object returned from `0x16CCB94` is identified as the `PlatformSDK` singleton by its use in this callback and the matching `PlatformSDK : Singleton<PlatformSDK>` class layout. The exact JSON key strings corresponding to each setter/store are still unresolved; the destination fields themselves are now identified by offset.

## Important distinction

`onLoginSuccess` sets the listener's `LoginSuccess` flag before its property extraction loop. `OnSDKLoginFinish` at `0x1897464` instead parses the SDK result and sets the same flag from the parsed success value. The two paths are separate and must not be merged when reconstructing the account login chain.

## Field-layout cross-check (same Build ID)

The `PlatformSDK` declaration in the matching metadata dump (`TypeDefIndex 10696`) gives `UserName` at `0x80`, `Uid` at `0x90`, `Token` at `0x98`, `qkChannelType` at `0xF8`, and `LoginType` at `0x170`. These offsets exactly match the stores in `onLoginSuccess`. This resolves the destination object fields without guessing the JSON property names. The fourth string store at `+0x170` is `PlatformSDK.LoginType`.
