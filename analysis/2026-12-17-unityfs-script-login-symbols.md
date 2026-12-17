# 2026-12-17 UnityFS script bundle extraction findings

## Extraction status
- Original APK resource extraction workflow: run `49940255538`, completed successfully.
- Artifact: `original-client-gateway-protocol-flow`, artifact ID `17064522744`.
- UnityFS parser workflow: run `49941187838`, completed successfully.
- Artifact: `parsed-unity-client-script-bundles`, artifact ID `17066020107`.
- The UnityFS bundles were parsed with UnityPy. All three targeted bundles yielded an AssetBundle object and a TextAsset object.

## Exact extracted objects
| Source bundle | TextAsset name | Exported size | SHA-256 |
|---|---|---:|---|
| `script_lib.bundle` | `ILProject` | 12,888,064 | `57819cb00849b88267c52544f3ed7366e0b8ad0fc8cd62f1fb1aa3fbe5db4067` |
| `a9902510919229aa1a20578c3c96d037.bundle` | `ILProject` | 12,850,688 | `b9f122a41e0c7bcae453b79ecdacc1ab04b990d4d2d8c1342f286112fb2be345` |
| `config.bundle` | `ConfData` | 37,871,616 | `c8dba0ac11b1d8d0b33e457a4ec2ac9cce37520c8033602b6d1e14d3e7fe82c2` |

Both `ILProject` exports begin with an MZ/PE-like header and contain a CLR metadata signature `BSJB`, runtime version string `v4.0.30319`, and extensive .NET symbol strings. They are managed-code payloads, not plain text. The PE locator fields appear masked/modified, so ordinary local PE parsing has not yet been confirmed. A GitHub Actions diagnostic ILSpy recovery/decompilation attempt has been queued separately; its result is not yet known.

## Confirmed login and gateway symbol inventory
The `script_lib.bundle` ILProject export contains these exact symbols:
- `GOEGame.Login`
- `StartSDKLogin`
- `OnSCLogin`
- `OnCSLogin`
- `OnSCCharacterLogin`
- `OnCSCharacterLogin`
- `OnGatewayLogin`
- `LoginGateWay`
- `OnSCLoginGateway`
- `OnCSLoginGateway`
- `ResetGatewayLogin`
- `OnCSAccountReconnect`
- `OnAccountReconnect`
- `OnSCAccountReconnectResult`
- `OnNetworkReconnect`
- `InitAllMsgType`
- `MsgHandler`
- `GetMessageStruct`
- `ignoreOutputType`

It also contains a large protocol-name string pool: approximately 1,992 unique names matching the broad `CS...`, `SC...`, `OnCS...`, or `OnSC...` naming pattern. Examples include `CSAcceptQuest`, `CSCharacter...`/character handlers, `OnCSCharacterLogin`, `OnSCCharacterLogin`, and `OnCSAccountReconnect`. This is evidence that the dynamic assembly includes message/handler names. It is not yet evidence of their numeric message IDs or Protobuf field numbers.

## Important distinction in the login flow
The dynamic assembly symbol pool separates several concepts:
1. SDK login initiation: `StartSDKLogin`.
2. Account/gateway login callbacks: `OnSCLogin`, `OnCSLogin`, `LoginGateWay`, `OnGatewayLogin`, `OnSCLoginGateway`, `OnCSLoginGateway`.
3. Character stage: `OnSCCharacterLogin`, `OnCSCharacterLogin`.
4. Reconnect stage: `OnCSAccountReconnect`, `OnAccountReconnect`, `OnSCAccountReconnectResult`, `OnNetworkReconnect`.

This provides a more specific map for decompilation and protocol reconstruction. It does not by itself establish the exact call order, message IDs, request/response field layouts, or authentication algorithm.

## Config bundle note
The extracted `ConfData` TextAsset starts with the SQLite 3 signature, but the local SQLite reader reports `database disk image is malformed`. No table schema or rows have been verified. Treat this as a protected or otherwise nonstandard database until its page encoding/container is understood; do not infer its schema from the file signature alone.

## Next steps
1. Finish the queued ILSpy diagnostic attempt against a patched copy of the `ILProject` PE locator fields.
2. If decompilation succeeds, extract exact implementations for `StartSDKLogin`, `OnSCLogin`, `LoginGateWay`, `OnSCLoginGateway`, `OnSCCharacterLogin`, `OnCSCharacterLogin`, and `InitAllMsgType`.
3. Resolve message ID static fields and concrete message classes; then recover serialized field definitions.
4. Decode the `ConfData` container only after establishing its actual page/storage encoding.
