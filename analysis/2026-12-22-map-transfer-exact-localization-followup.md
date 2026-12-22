# 2026-12-22 — Map transfer gate: exact client popup text and source decision

Branch: `server-0.5.17-protocol-repair`

## Evidence inspected

- Full-size Android client release asset: `885431640`.
- APK SHA-256 verified by the preflight workflow: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`.
- The analysis workflow `.github/workflows/analyze-client.yml` downloads that exact release asset, extracts `lib/arm64-v8a/libil2cpp.so` and `global-metadata.dat`, then invokes Il2CppDumper.
- Decompiled client source in the existing `original-client-analysis.zip`: `decompiled/GOEGame/TransferMod.cs` and `decompiled/GOEGame/ConfScene.cs`.
- Original source archive `源码.zip`: `源码/ZxGame/data/all_conf/conf_Localize.tsv`.

## Exact client-side behavior

In `TransferMod.OnCSTransfer`:

1. `PatchHost.BlockSceneTransfer()` returns early when true.
2. The target `ConfScene.Get(sceneSn)` is checked; if present but not loaded, local message 107192 is shown and no transfer request is sent.
3. `GetIsTransfer(sceneSn)` reads `SceneMod.Inst.SceneConf.isTransfer` — the **current scene** configuration, not the target scene argument.
4. If the current scene's `isTransfer == 0`, it displays localization key 133006, logs `当前场景不允许传送`, and returns false. No 30366 request is sent.
5. Only after passing those checks is `CSTransfer` constructed and sent.

For world-map transfer, the request uses transfer type 1 and puts the target scene SN in repeated field 2.

## Exact localization text

The supplied source archive's `conf_Localize.tsv` maps:

- `133006` → `当前场景不可以传送` (English: `Cannot teleport in the current scene.`)
- `121146` → `当前场景不能传送`

Therefore the client code path that checks current-scene `isTransfer == 0` does **not** literally map to the phrase “副本内不能传送” in this source table. If the user's observed popup literally says “副本内不能传送”, that wording has not yet been tied to key 133006; it may originate from another UI/localization path or a different resource/client build. Do not treat those strings as interchangeable.

## What this establishes and what it does not

- It establishes a concrete pre-send client gate and its exact source localization.
- It does not establish the runtime `SceneConf.sn` or `isTransfer` value on the user's device at the moment of failure.
- It does not establish that the popup was produced by key 133006.
- It does not prove the target scene was loaded at the time of failure.
- The current server's scene allowlist should not be widened to mask a client-side pre-send failure.

## Next decisive evidence

For one failed tap in the same session, correlate:
- current scene SN and current `SceneConf.isTransfer`;
- whether target `ConfScene` was loaded;
- whether 30366 was emitted;
- if emitted, transfer type and target list, then server 30367 / 60001 response.

No application code, transfer policy, task system, item system, or main branch was changed by this report.
