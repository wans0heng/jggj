# ZxProtocol source bundle prepared

Date: 2026-12-18
Branch: zx-android-server-standalone

## Prepared source-only bundle

A clean, source-only ZxProtocol archive was generated from the uploaded `源码.zip` and validated locally.

- Download bundle: `ZxProtocol-source-only.zip`
- ZIP size: 1,858,027 bytes
- SHA-256: `c3c5d6fc56fee7a21b82a9437afb8e78fccf23cf2b6653d81c62e334973641c5`
- ZIP entries: 1,950 (includes import README)
- C# source files: 1,948
  - Messages: 1,942
  - ProtoRuntime: 4
  - Root support: MessageBase.cs and AotDataTypes.cs
- Original project file included.

The bundle excludes Excluded/**, Class1.cs, bin/obj/publish output, compiled binaries, PDBs, logs, databases, certificates, and unrelated projects. No `.pfx`, database, DLL, PDB, or log files were found in the resulting ZIP.

## Source-level checks

- The four custom runtime files all use namespace `Google.ProtocolBuffers`.
- Message source classes use `GOEGame.Message`.
- `CSLogin.MessageID` is 30101.
- `SCLogin.MessageID` is 30102.
- `CSCharacterLogin.MessageID` is 30207 and its `Id` is required; `WriteTo` throws when it is unset.
- `SCCharacterQuery` serializes repeated `DCharacter` messages in field 1.
- `CSCharacterCreate` serializes nested `DCharacterDiy` in field 3.
- The protocol project contains no P/Invoke, unsafe code, filesystem access, or AppContext.BaseDirectory references in the selected source scan. This is a static scan, not a build/runtime proof.

## Correction to prior inventory

A more exact second inventory shows 1,948 selected C# source files (not 1,954): 1,942 message files + 4 ProtoRuntime files + 2 root support files. The original project file makes the exclusions explicit.

## Import and validation status

- A clean import bundle has been prepared and SHA-256 verified.
- The bundle has not yet been committed into GitHub. The available GitHub connector exposes Git object/content operations but does not provide a way for this execution environment to pass the locally generated ZIP bytes directly to those operations. No source commit is claimed.
- No .NET SDK is installed in this execution environment; compilation and tests have not run.
- Next step after the bundle is placed in a build-capable environment: add it as a project to the integration branch, run `dotnet build`, then add golden-byte tests. Do not claim Android compatibility until arm64 Android build and device smoke tests pass.
