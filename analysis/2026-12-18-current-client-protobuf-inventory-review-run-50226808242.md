# Current client protobuf inventory review (run 50226808242)

Date: 2026-12-18  
Branch: `server-0.5.17-protocol-repair`  
Source report: `analysis/client-protocol-message-schemas.txt` (commit `92f598542e83a59518941f2d90d2a3a5d0600bb7`)

## Run result

Workflow run [50226808242](https://github.com/wans0heng/jggj/actions/runs/50226808242) completed successfully. APK download, configuration/metadata extraction, JADX, IL2CPP dump, protocol extraction, report commit, and compact report steps succeeded. Private analysis upload was skipped; this was not a workflow failure.

## What the current APK dump establishes

The generated `GOEGame.Message` index contains 193 methods across 13 actual generated message/data types (excluding `*_TypeInfo`, `IMessage_TypeInfo`, `MessageBase`, and `MsgParser` infrastructure entries):

- `DExterior`: AwardLevel, ColorDataList, ExpiredTime, RedPoint, Sn, Wear
- `DExteriorColor`: ColorSnsList, ColorUse, Pos
- `DIntKeyFloatValue`: Key, Value
- `DIntKeyIntValue`: Key, Value
- `DIntKeyLongValue`: Key, Value
- `DIntKeyStringValue`: Key, Value
- `DLongKeyIntValue`: Key, Value
- `DLongKeyLongValue`: Key, Value
- `DMonthCard`: EndTime, LastRewardTime, Sn
- `DVector2`: X, Y
- `DVector3`: X, Y, Z
- `DWearShowPriority`: Clothes, Weapon

These are property/accessor observations from IL2CPP method metadata. They do not reveal protobuf field numbers, wire types, message IDs, or full nested schemas. The presence of `WriteTo`, `MergeFrom`, and `CalcSerializedSize` methods confirms generated protobuf-style serialization support for these types, but does not by itself recover the serialized field tags.

## Role protocol search result

The same current APK report does not find declarations or methods named:

- `SCCharacterQuery`, `CSCharacterQuery`
- `SCCharacterLogin`, `CSCharacterLogin`
- `SCCharacterCreate`, `CSCharacterCreate`
- `SCInitRoleDetailData`, `SCInitRoleBaseData` (the latter only appears as an event callback name)
- `DHuman`, `DCharacter`

This is a negative result for the extracted dump/search paths, not proof that the APK lacks role protocol messages. Names may differ, code may be stripped or moved to a hot-update assembly, or the relevant protocol layer may be outside the indexed namespace.

## Compatibility consequence

Do not change server role message IDs or payload layouts based only on this inventory. The older ILProject schema notes remain a separate-version evidence source. In particular, they cannot validate the current APK's 30201/30202, 30203/30204, 30207/30208, 30209, or 30210 payload compatibility.

## Next useful extraction

1. Trace `GOEGame.TcpClient.InitAllMsgType` and `GOEGame.Message.MsgParser.Parse` native implementations or their registration data to recover the message-ID-to-type mapping.
2. Inspect the IL2CPP native code around each generated type's `MergeFrom` and `WriteTo` implementation to recover protobuf field tags and nested message types.
3. Search for hot-update assemblies, AssetBundle-delivered code, and protocol registration tables before concluding the role protocol is absent.
4. Keep server-side role handling unchanged until the current client build's message IDs and payloads are confirmed.
