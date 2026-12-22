# 2026-12-22 — Actions client APK source confirmed

Branch: `server-0.5.17-protocol-repair`

## Confirmed repository workflow source

Inspected `.github/workflows/analyze-client.yml` on the active branch. It downloads the original game client from private release asset ID `885431640`, extracts the APK, then inspects the APK's ARM64 `libil2cpp.so`, Unity `global-metadata.dat`, DEX and runtime payload index.

The corresponding recovered Actions analysis artifact `original-client-analysis.zip` (artifact ID `17065253225`) was downloaded and unpacked for this recheck. It contains decompiled client source and Unity bundle exports, including:
- `decompiled/GOEGame/TransferMod.cs`
- `decompiled/GOEGame.Patching/PatchHost.cs`
- `decompiled/GOEGame.Patching/PatchExtension.cs`

It does not contain the original APK bytes or a dumped `ClientPatch.bytes` assembly. The current workflow's final upload-artifact step is explicitly disabled (`if: false`), so this analysis ZIP cannot be treated as a copy of the APK itself.

## New confirmation from the Actions-derived source

`PatchHost.Start()` loads a Unity TextAsset named `ClientPatch.bytes` through `GOERoot.ResMgr.LoadAssetAsync`. On load, the bytes are passed to `Assembly.Load`; the expected assembly identity is `ClientPatch`, entry type `ClientPatch.PatchEntry`, method `Initialize`. The extension must install itself through `PatchHost.Install` with API version 18.

Thus `ClientPatch.bytes` is a runtime resource, not an ordinary file that this workflow extracts from the APK. The workflow's APK inventory only records candidate runtime payloads and the Unity bundle inspection step is disabled. The current artifact therefore does not prove which extension assembly/resource was actually delivered by the live resource CDN.

The exact phrase `副本内不能传送` was not found in the recovered decompiled source text. The built-in transfer gate still maps to localization 133006 and logs `当前场景不允许传送`; it is not the user's reported wording.

## Build workflow distinction

`.github/workflows/build-local-client-patch.yml` also downloads the same original APK asset ID `885431640`, but its output only changes `assets/config.txt` key `SERVER_LIST_HOST` to `http://127.0.0.1:8787/game/`, then re-signs the APK. It does not patch transfer logic or replace `ClientPatch.bytes`.

## Result / next step

The source APK in Actions has been identified; no user upload is needed. However, the available decompiled artifact is not sufficient to inspect the actual runtime `ClientPatch.bytes` assembly or resolve the custom popup. The next investigation must retrieve the matching live Unity resource bundle/resource version from the game's CDN (or enable a narrowly scoped static extraction in the Actions workflow) and inspect the TextAsset named `ClientPatch.bytes`. Do not modify server transfer behavior or publish another APK before that inspection.

No game/server runtime code, transfer policy, currency, items, tasks, equipment, or APK was modified or built.
