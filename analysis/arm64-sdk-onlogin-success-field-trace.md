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
- Writes four string-like values into the object returned by helper `0x16CCB94`, at offsets `+0x90`, `+0x80`, `+0x98`, and `+0x170`.
- Converts another JSON value to a 32-bit integer through `0x15B25A0` and writes it at offset `+0xF8`.
- Uses the value at `+0xF8` in a later helper call at `0x1185CEC`.

## Unresolved key/object mapping

The seven JSON property-key references used in this path are loaded through GOT slots `0x32A9D78`, `0x3267DC8`, `0x32AAE60`, `0x32709D8`, `0x3247E78`, `0x3253738`, and `0x3284490`. `0x3276020` is not a JSON key: it supplies the singleton/manager receiver passed to helper `0x16CCB94`. The exact seven key strings and the runtime class represented by the object returned from `0x16CCB94` are not yet mapped. Therefore no destination offset is labeled UID or token yet.

## Important distinction

`onLoginSuccess` sets the listener's `LoginSuccess` flag before its property extraction loop. `OnSDKLoginFinish` at `0x1897464` instead parses the SDK result and sets the same flag from the parsed success value. The two paths are separate and must not be merged when reconstructing the account login chain.