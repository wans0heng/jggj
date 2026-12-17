# ZX Android protocol integration checkpoint

Date: 2026-12-17
Branch: zx-android-server-standalone

## Source archive inventory (verified from the uploaded 源码.zip)

The archive contains the original `源码/ZxProtocol` project targeting `.NET 8.0`. After excluding `Excluded/`, `obj/`, and `bin/`, the protocol source set contains:

- 1,942 message model files under `Messages/`
- 4 protocol runtime files under `ProtoRuntime/`
- `MessageBase.cs`
- `AotDataTypes.cs`
- `Class1.cs` (template placeholder; do not include)
- 1,949 C# files total, approximately 5.57 MB

The original project has no external PackageReference in its project file. Its messages depend on the in-tree `Google.ProtocolBuffers` interfaces/runtime. The namespace used by the protocol models is `GOEGame.Message`.

This is archive inspection only. These files have **not** yet been imported into GitHub. Do not treat the inventory as an import commit.

## Login / character message identifiers verified in source

| Type | Message ID | Source |
|---|---:|---|
| CSLogin | 30101 | Messages/CSLogin.cs |
| SCLogin | 30102 | Messages/SCLogin.cs |
| CSCharacterQuery | 30201 | Messages/CSCharacterQuery.cs |
| SCCharacterQuery | 30202 | Messages/SCCharacterQuery.cs |
| CSCharacterCreate | 30203 | Messages/CSCharacterCreate.cs |
| CSCharacterLogin | 30207 | Messages/CSCharacterLogin.cs |
| SCCharacterLogin | 30208 | Messages/SCCharacterLogin.cs |

`CSLogin` source exposes UID and Token properties among its fields. `CSCharacterLogin` requires the role ID field. These are useful typed models for replacing ad-hoc message serialization after the source is integrated.

## Integration constraints

1. Keep this as a separate protocol library; do not modify the original Windows solution project.
2. The Android app targets `net10.0-android`; validate a `net8.0` protocol library reference before selecting the final target framework. Prefer a separate `net10.0` protocol project or a deliberate multi-target project if compatibility requires it.
3. Exclude `Excluded/`, `obj/`, `bin/`, generated build artifacts, certificates, databases, logs, and user data.
4. Add deterministic tests for protobuf encode/decode, message IDs, field presence, and round trips for the seven login/character messages above.
5. Do not connect the server runtime to the protocol layer until framing and message dispatch are verified against the existing TCP transport.

## Current Android host build state

The standalone host project is still a shell; it does not yet run the game server. The previous build failed on an Android permission enum reference. That source fix has been committed separately and its new CI run is pending. A successful APK build will prove packaging only, not login or in-game functionality.
