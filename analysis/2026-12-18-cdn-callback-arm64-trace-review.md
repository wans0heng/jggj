# CDN callback investigation — ARM64 trace review (2026-12-18)

## Scope and evidence

Reviewed the preserved GitHub Actions artifact `client-cdn-provider-trace` from workflow run `49681922264` (artifact ID `16945278392`). The ZIP contains the ARM64 `libil2cpp.so`, IL2CPP `dump.cs`, global metadata, and method disassemblies. This is static binary evidence; it does not establish runtime behavior on the user's phone.

## Correction to the earlier diagnosis

The earlier statement that Android `LT_GetUpdateCDNPath()` is simply an empty stub is not supported by this trace and should be withdrawn.

The managed declaration in `dump.cs` identifies:
- `LTSDKImpl_Android.GetUpdateCDNPath()` at RVA `0xDEAB10`.
- `LTSDKNative_Android.LT_GetUpdateCDNPath()` at RVA `0xDEAB68`.

The disassembly for `LTSDKImpl_Android.GetUpdateCDNPath()` is very short and branches into a separate body at `0xDEAB68`. The native bridge body at `0xDEAB68` is non-empty: it performs object/field access and eventually branches to `0x2520584` when a required object is present; null/error paths branch to an exception helper. Therefore the native bridge is not a trivial return-only stub. The exact Java method name/implementation and whether it produces a successful callback still need to be traced.

## Callback contract visible in managed declarations

The IL2CPP dump exposes these callback signatures:
- `GameSDKListener.OnSDKGetUpdateCDNPathFinish(string json)` at RVA `0x18A1300`.
- `GameSDKListener.OnSDKGetUpdateCDNPathFinish2(bool result, string domainList)` at RVA `0x1891BE0`.
- SDK listener interface callbacks `GetPathSuccess(JsonData cdnpath)` and `GetPathFail(int code)`.

These signatures establish that the managed side supports both a JSON callback and a boolean-plus-domain-list callback. They do not, by themselves, establish the exact JSON keys or prove that Android invokes either callback successfully.

## Implication for the server-side work

Do not make another speculative server route/port change based only on the previous “empty stub” theory. The next investigation should resolve the Android bridge target called from `0xDEAB68`, then trace:
1. the Java class and method name used by the bridge;
2. the Java-side implementation packaged in the original APK (or SDK DEX/JAR);
3. the callback invocation path back to `OnSDKGetUpdateCDNPathFinish` / `OnSDKGetUpdateCDNPathFinish2`;
4. the exact value ultimately stored in `PlatformSDK.CDNList` and consumed by `UpdateManager`.

Only after those are proven should the resource base URL or server response be changed. A phone-side runtime log is still needed to prove whether requests reach the server and which URL/path the client actually requests.

## Current user-reported result

The user reported that Build 136 still results in “连接失败”. No successful real-device client connection has been demonstrated. Build 136 must not be presented as a working fix.
