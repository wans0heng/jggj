# Original ARM64 client: protocol symbols and TCP dispatch

Target build is the original APK's ARM64 `libil2cpp.so`, Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`, paired with metadata v27. The metadata SHA-256 is `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`. Native addresses from the newer Build ID `2dcf30505fbe6a451a9abe1a580797f535fd9d2b` are not mixed into this target's native analysis.

## TcpClient metadata: registry and method signatures

The original metadata identifies `GOEGame.TcpClient` as TypeDef index 10690. Its instance/static field list contains the following network-registry and transport state:

| Field | Metadata type index | Interpretation supported by name |
|---|---:|---|
| `msgTypeMap` | 5037 | Message-type registry/map |
| `ignoreMsgId` | 6825 | Ignored message-ID collection |
| `sendLogList` | 5063 | Send log collection |
| `recvLogList` | 5063 | Receive log collection |
| `mSocket` | 24806 | Socket state |
| `MSG_LEN_BIT_COUNT` | 20169 | Frame-length header width constant |
| `MSG_ID_BIT_COUNT` | 20169 | Message-ID header width constant |
| `MSG_HEAD_BIT_COUNT` | 20169 | Header width constant |
| `mSocketRecvBuffer` | 13373 | Receive buffer |
| `mRecvStream` | 30781 | Receive stream |
| `ENCRYPT` | 15518 | Encryption switch/state |
| `bRC4KeyReaded` | 15496 | RC4 key-read state |
| `mRC4` | 22712 | RC4 state |
| `mObjectsQueue` | 11645 | Object queue |
| `mSocketSendBufferQueue` | 11643 | Send-buffer queue |
| `mReceivePackageIL` | 11641 | Receive-package list |
| `SessionIndex` | 20150 | Session index |
| `mIP` | 24417 | Remote IP |
| `mPort` | 20146 | Remote port |

The method parameter table (12-byte ParameterDefinition records) resolves these signatures/names:

| Method | Metadata index | Token | Parameters |
|---|---:|---|---|
| `InitAllMsgType` | 79552 | `0x060028C7` | `fields`, `ignoreOutputType` |
| `Connect` | 79562 | `0x060028D1` | `ip`, `port` |
| `WriteBuffer` | 79563 | `0x060028D2` | `msg` |
| `Send` | 79564 | `0x060028D3` | `msg` |
| `Reconnect` | 79566 | `0x060028D5` | none |
| `BeginWrite` | 79576 | `0x060028DF` | `buf`, `start`, `end` |
| `DealMessage` | 79578 | `0x060028E1` | none |
| `PushPackage` | 79579 | `0x060028E2` | `msgid`, `msg` |
| `ReceivePayload` | 79580 | `0x060028E3` | `data`, `length` |

This establishes the registry's data-structure names and the method-level interface, but not the contents of the registry. In particular, the exact message ID → message type entries still require native method-body recovery. `InitAllMsgType(fields, ignoreOutputType)` strongly indicates that registration is driven by a supplied reflection field collection and a filter/ignore type parameter; the exact filtering and insertion logic must be confirmed from its body.

## Protocol callback fields

The fields are declared by `GOEGame.Events.Net` (TypeDef index 10782), whose FieldDefinition range is 45645–45655:

| Field index | Field name | Metadata type index |
|---:|---|---:|
| 45645 | `OnStopHttp` | 14605 |
| 45646 | `OnConnectFailed` | 23479 |
| 45647 | `OnSendMsg` | 11099 |
| 45648 | `CSLogin` | 23479 |
| 45649 | `CSAccountReconnect` | 23479 |
| 45650 | `CSPing` | 23479 |
| 45651 | `CSClientWakeUp` | 23479 |
| 45652 | `OnConnectWebFailed` | 11087 |
| 45653 | `OnNetworkReconnect` | 11097 |
| 45654 | `ShowLoading` | 11124 |
| 45655 | `HideLoading` | 23479 |

These are event/callback fields, not MethodDefinition entries. The four `CS*` fields share metadata type index 23479, consistent with a shared callback/delegate type. Its full signature and invocation sites remain unresolved.

## Existing native TCP framing findings

The client sends a frame with:
- bytes 0–3: total frame length, big-endian 32-bit;
- bytes 4–7: message ID, big-endian 32-bit;
- bytes 8 onward: serialized message body.

The send path serializes the message body through the `MessageBase.WriteTo` virtual slot (vtable offset `0x1B8`), obtains the ID through `MessageBase.get_MessageID` (vtable offset `0x1A8`), writes the length and ID into the frame header, then passes the assembled buffer to the network send path.

The receive path reads the same big-endian header, rejects lengths below 8 and above `0x40000` (262144), extracts the body at offset 8, and dispatches message ID plus body to the message parser.

The parser dispatch routine previously mapped at RVA `0x12BF144` performs registry/dictionary lookup and invokes the registered parser/constructor for the message ID. The complete registry and numeric message IDs remain unresolved.

## Evidence boundaries

Confirmed:
- Exact original-build `TcpClient` registry, socket, buffer, RC4, and logging field names.
- Exact metadata parameter names for `InitAllMsgType`, `Connect`, `WriteBuffer`, `Send`, `Reconnect`, `BeginWrite`, `DealMessage`, `PushPackage`, and `ReceivePayload`.
- `GOEGame.Events.Net` callback field ownership and names.
- Original build TCP frame layout, byte order, size checks, serializer/ID virtual slots, and parser dispatch.

Not yet confirmed:
- Native RVA/body of `InitAllMsgType` in Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`.
- Actual `msgTypeMap` contents and numeric IDs for login, reconnect, ping, or wake-up.
- Delegate signature and call sites for `GOEGame.Events.Net` callback fields.
- Exact login handshake order, ping interval, reconnect policy, and payload fields.

Newer-build native addresses and symbols are deliberately excluded from conclusions for this target.


## Newly recovered: InitAllMsgType native body

The method body is now located in the original ARM64 image at RVA `0xFAAA9C` (metadata method index 79552, token `0x060028C7`). This address was cross-checked against the original-build IL2CPP dump and the full ARM64 disassembly; it is not borrowed from the newer 32-bit build.

The original dump resolves the two registry fields to concrete generic types and object offsets:

| Field | Runtime type | Object offset |
|---|---|---:|
| `msgTypeMap` | `Dictionary<int, string>` | `0x10` |
| `ignoreMsgId` | `HashSet<int>` | `0x18` |

The method body confirms the following control flow:
1. It clears the existing `ignoreMsgId` HashSet before rebuilding registration state.
2. It iterates the supplied `FieldInfo[] fields` array (array length at offset `+0x18`, element storage beginning at `+0x20`).
3. For each non-null FieldInfo it invokes reflection accessors against the static field (null target), obtains/inspects the field value and its integer message identifier, and consults `msgTypeMap.ContainsKey(id)`.
4. It uses the reflected field metadata/name while populating the integer-keyed string registry, and calls the `HashSet<int>.Add` path for identifiers routed to the ignore set. The second argument `ignoreOutputType` is passed through a string-list membership check in this registration path.
5. The native body therefore proves this is reflection-driven registration from a caller-supplied field list; it is not a hard-coded numeric switch table.

Important boundary: this function body establishes how the registry is built, but this pass has not yet extracted the caller's exact `FieldInfo[]` contents or enumerated the resulting ID-to-name map. Numeric IDs for `CSLogin`, reconnect, ping, and wake-up remain unresolved. Do not treat the callback field names as message IDs.

Additional corroboration from the same original-build dump: `TcpClient.ENCRYPT` is a compile-time constant `False`. The presence of `mRC4` and `bRC4KeyReaded` fields alone does not mean this build encrypts the TCP stream; the constant says the transport encryption switch is disabled in this build.

Evidence pointers:
- `TcpClient.InitAllMsgType`: RVA `0xFAAA9C`, disassembly range `0xFAAA9C–0xFAACB0`.
- `HashSet<int>.Clear`: RVA `0x22B4584`.
- `Dictionary<int,string>.Add`: RVA `0x229A120`.
- `Dictionary<int,string>.ContainsKey`: RVA `0x229A394`.
- `HashSet<int>.Add`: RVA `0x22B50E4`.


## Refined InitAllMsgType semantics from instruction-level ARM64

A second pass over the exact function range `0xFAAA9C–0xFAACB0` refines the earlier high-level description:

- The function receives `FieldInfo[] fields` in x1 and `List<string> ignoreOutputType` in x2; the `TcpClient` instance is x0.
- It clears `ignoreMsgId` before iterating the FieldInfo array.
- For each non-null FieldInfo it calls the reflected static-value accessor with a null target. It then compares the returned boxed value's runtime type against the runtime `System.Int32` type. Non-Int32 static fields are not registered by this loop.
- It reads the boxed Int32 value as the message ID. It skips the sentinel ID `-1` and avoids replacing an ID already present in `msgTypeMap`.
- For a new ID it obtains the reflected field's name and inserts the pair `messageId -> fieldName` into `Dictionary<int,string>`.
- It tests that same field name against `ignoreOutputType`; when the name is present, the corresponding numeric ID is added to `ignoreMsgId`.

This makes the registry semantics materially clearer: **the map's string values are reflected static field names, not protobuf type names obtained from the message object**. The ignore list is likewise matched against those field names. The supplied `FieldInfo[]` and `ignoreOutputType` contents are still the missing inputs; without them the numeric IDs and exact registration set cannot yet be enumerated.

Evidence: instruction sequence at `0xFAAB20–0xFAAC80`; boxed Int32 type check at `0xFAAB90–0xFAABA4`; dictionary lookup at `0xFAABC4`; field-name retrieval and dictionary insertion at `0xFAABE8–0xFAAC18`; ignore-name membership and HashSet insertion at `0xFAAC44–0xFAAC70`.


## New caller-side tracing: NetMod and TcpClient lifecycle

The original ARM64 disassembly and matching IL2CPP dump expose the network module lifecycle:

- `NetMod` is TypeDef 10657. Its instance field `_client` is at offset `0x18`; `reconnectTimes`, `recordReconnectTimes`, `RECONNECT_STEP`, and `DELAY_TIME` occupy `0x20` through `0x30`.
- `NetMod..ctor` is RVA `0x12CD7A8`. It creates a `TcpClient` by calling `TcpClient..ctor` at `0xFABAC8`, then stores the instance at `NetMod+0x18`. It initializes reconnect defaults, including a retry-step value of 10.
- `NetMod.Init` is RVA `0x12CD8C8`; `NetMod.Start` is RVA `0x12CD954`; `NetMod.Connect(ip,port)` is `0x12CE18C`; `NetMod.Reconnect` is `0x12CE1A8`; `NetMod.Send(MessageBase)` is `0x12CE380`; `onTcpClientConnected` is `0x12CE70C`; `onTcpClientConnectFailed` is `0x12CE798`.
- The `TcpClient` constructor allocates the message-name dictionary and ignore-ID set, plus send/receive log dictionaries, buffers and queues. Its body at `0xFABAC8–0xFABD30` contains no direct branch-and-link to `InitAllMsgType`; registration is a separate initialization step, not a side effect of constructing the socket client.
- In `NetMod.Send`, the code obtains the client from `NetMod+0x18`, reads its network status at client offset `0xAC`, and only enters the ordinary send path when the status equals 4. It then invokes `TcpClient.Send` at `0xFAD044`. There is an additional offline-server check on the status-4 path before the send.
- `GOEGame.Events.Net` is TypeDef 10782. Its `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp` members are static `SafeAction` delegate fields at offsets `0x18`, `0x20`, `0x28`, and `0x30`; these are lifecycle/event hooks, not message-ID constants.

Evidence:
- IL2CPP dump: `NetMod` TypeDef 10657 and `TcpClient` TypeDef 10690.
- Native `NetMod..ctor`: `0x12CD7A8–0x12CD858`; `NetMod.Init`: `0x12CD8C8–0x12CD950`; `NetMod.Start`: `0x12CD954–0x12CE154`.
- Native `TcpClient..ctor`: `0xFABAC8–0xFABD30`.
- Native `NetMod.Send`: `0x12CE380–0x12CE708`; normal send call at `0x12CE45C` to `0xFAD044`.

Remaining unknown: which bootstrap path supplies the `FieldInfo[]` and ignore-name list to `InitAllMsgType`, and which event subscribers instantiate/send the concrete login/reconnect/ping/wake-up messages. The callback names must not be substituted for protocol message IDs.


## Connect/reconnect delegation

Instruction-level review of the adjacent `NetMod` methods adds the following concrete call behavior:

- `NetMod.Connect(ip, port)` at `0x12CE18C` loads `_client` from `this+0x18`, checks it for null, and tail-branches to `TcpClient.Connect` at `0xFACC74`, forwarding the supplied IP and port.
- `NetMod.Reconnect()` at `0x12CE1A8` reads the underlying client's status at `client+0xAC`. When the status is 5 it takes a special reconnect-related path through the network-state object; otherwise it delegates to `TcpClient.Reconnect` at `0xFAD864`.
- This confirms that the IP/port selected by the HTTP server-selection stage is passed directly into the same `TcpClient` instance owned by `NetMod`; no separate gateway transport object is created at this call boundary.

Evidence: `0x12CE18C–0x12CE1A4` and `0x12CE1A8–0x12CE22C`; matching dump method signatures in TypeDef 10657.


## AOT message-type inventory: concrete protocol classes are not in the recovered dump

A focused inventory of the original-build IL2CPP dump changes the direction of the message-ID investigation:

- In namespace `GOEGame.Message`, the recovered AOT type list contains helper/data messages such as `DVector2`, `DVector3`, `DIntKeyIntValue`, `DExterior`, and `DMonthCard`, all implementing `IMessage`. It contains the abstract `MessageBase`, an empty `MsgDef` static class, and `MsgParser`.
- A full dump scan finds no concrete AOT class deriving from `GOEGame.Message.MessageBase`. The only textual `MessageBase` subclasses elsewhere in the dump are the unrelated Mono NTLM `Type1Message`, `Type2Message`, and `Type3Message`.
- The native body for `GOEGame.Message.MessageBase.get_MessageID` at RVA `0x10D6B0C` is exactly `mov w0, wzr; ret`: the base implementation returns zero. A usable network message must therefore supply a concrete override or another runtime implementation; the base method cannot provide the protocol ID.
- `MsgParser.Parse` has a short stub at `0x12BF13C` that returns null; the actual parser implementation begins at `0x12BF144`. The implementation performs a dictionary lookup using the incoming integer message ID and then continues through the registered parser/constructor path.
- The AOT API bridge `GOEGame.Functions.Net` (TypeDef 10761) exposes static delegates `Connect(string,int)`, `ReConnect`, `ReturnToLogin`, `ReturnToServerList`, `CloseConnect`, `RemoveConnect`, `Send(MessageBase)`, and `CheckSendOfflineServer(MessageBase)`. These are the boundary through which higher-level game logic calls the native `NetMod` transport.

Interpretation and boundary:
The protocol message implementations and their ID-bearing static fields are not present as ordinary concrete AOT subclasses in this dump. This is consistent with message definitions being supplied by a separately loaded/runtime component, but this pass does not yet prove which loader or asset contains them. Consequently, searching only AOT `GOEGame.Message` class declarations will not recover `CSLogin` IDs. The next trace needs to follow the registration caller's reflection inputs and the runtime component that populates `GOEGame.Functions.Net.Send` / `GOEGame.Events.Net` delegates.

Evidence:
- Dump TypeDefs 10742–10757: `GOEGame.Message` helper types, abstract `MessageBase`, empty `MsgDef`, and `MsgParser`.
- Dump TypeDef 10761: `GOEGame.Functions.Net` delegate bridge.
- Native `MessageBase.get_MessageID`: RVA `0x10D6B0C–0x10D6B10`.
- Native `MsgParser.Parse`: actual body begins RVA `0x12BF144`; preceding stub at `0x12BF13C–0x12BF140`.


## Newly inspected upload: `sjkwj.zip` source inventory and local endpoint configuration

The newly supplied `sjkwj.zip` was opened and inventoried directly. It contains 143 ZIP entries, including the original ARM64 native image, metadata, Android manifest, configuration, SDK version markers, and native libraries. It does **not** contain an `assets/` directory, a standalone game `.dll`, a `.bytes` message payload, or a separately packaged hot-update/managed assembly. Therefore this upload alone does not expose a concrete message-definition assembly or its static message-ID fields.

The extracted target files were independently hashed:

| File | Size | SHA-256 / Build ID |
|---|---:|---|
| `lib/arm64-v8a/libil2cpp.so` | 55,188,186 bytes | SHA-256 `62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`; Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc` |
| `Metadata/global-metadata.dat` | 9,068,280 bytes | SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd` |
| `lib/arm64-v8a/libclient.so` | 8,101,072 bytes | Build ID `1ecf5c4d87badd1760e4f799d0374fad32ce3a5f`; ELF includes debug information and symbol table |
| `lib/arm64-v8a/libtcpcore-master.so` | 2,528,016 bytes | Build ID `54896ecdd1737ee3bc17f5181c5d8902019e07a9` |

The metadata SHA-256 and `libil2cpp.so` Build ID exactly match the previously analyzed original target. This confirms the existing IL2CPP RVA findings apply to this upload; no cross-build address translation is needed. The package also contains `armeabi-v7a` libraries, but this analysis remains restricted to `arm64-v8a` as the target architecture.

The supplied `sjkwj/config.txt` contains this local routing configuration:

```ini
SERVER_LIST_HOST = http://127.0.0.1:8787/game/
SERVER_FOLDER = test
PHOTOURL = http://127.0.0.1:8787/game/uploadFile?
VERSION_CODE = 0.1.251
DEF_LOG = true
LOW = false
SERVER_LIST_FROM_LOCAL = false
ZONE = 1
CHANNEL = intl
PlatformPath = android
CDN_LIST = http://127.0.0.1:8787/test/
SERVICE_ID = 4001
GM = true
```

This is direct evidence that this uploaded client configuration points the game-list/API base and CDN base at loopback port 8787, with the CDN folder `test`. It is configuration evidence only: it does not prove that the local HTTP service is implemented, that every API path is handled, or that a successful account/session response is available. In particular, `SERVER_LIST_FROM_LOCAL = false` must be preserved as written rather than interpreted as proof that the server list itself is loaded from a local static file.

### Consequence for the protocol investigation

1. The upload confirms the exact same ARM64 IL2CPP build and metadata already used for the TCP frame, `NetMod`, `TcpClient`, and parser findings.
2. It adds a concrete local HTTP/CDN endpoint configuration (`127.0.0.1:8787`) suitable as the intended local service target.
3. It does not add the missing message-definition payload. The current evidence still leaves the `FieldInfo[]` passed to `TcpClient.InitAllMsgType`, its caller/bootstrap, and the concrete login/reconnect/ping message types unresolved.
4. The next useful client-side target is therefore the bootstrap/reflection path in the matching ARM64 IL2CPP image and the source of the runtime message definitions, not another speculative message-ID list.



### Classification of two additional ARM64 shared libraries

The same upload's additional native libraries were checked to avoid treating every socket/packet string as the game's gateway protocol:

- `libclient.so` Build ID `1ecf5c4d87badd1760e4f799d0374fad32ce3a5f` exposes Crashpad crash-handler symbols and source strings such as `crashpad_client_linux.cc`, `exception_handler_protocol.cc`, and `socket.cc`. Its visible protocol/socket terms belong to crash reporting, not the GOEGame TCP message layer. It is not evidence for game login packet definitions.
- `libtcpcore-master.so` Build ID `54896ecdd1737ee3bc17f5181c5d8902019e07a9` exposes Tencent LiteAV/TPPlayer media packet and player-connection symbols (for example `TPPlayerConnectionMgr`, `TPDemuxerPacketQueue`, and `liteav_av_packet_*`). The inspected strings are media-streaming/player internals, not the game's `GOEGame.TcpClient` message protocol.

These libraries are therefore excluded from the login-message-ID analysis unless a later cross-reference demonstrates a direct call path from the game transport into them.


## Critical discovery: ILRuntime dynamic assembly loader and startup callback chain

A direct scan of the matching `dump.cs`, its string-literal table, and original ARM64 native code identifies the runtime component missing from the AOT-only message search.

### ILRuntimeHelper and its payload

`ILRuntimeHelper` is TypeDef 9682. Its fields include:
- `dllStream` at `+0x18`, `pdbStream` at `+0x20`;
- `mDllBytes` at `+0x28`, `mPdbBytes` at `+0x30`;
- `assembly` at `+0x38`;
- `mLoadFinishAction` at `+0x40`;
- `dllLoader` at `+0x48`, `pdbLoader` at `+0x50`;
- constant `ILName = "ILProject"`.

Its associated string-literal table contains these exact resource names/paths:
- `ILProject.bytes`
- `/../Bin/Res/ILProject.bytes`
- `/Res/ScriptLib/ILProject.bytes`
- `资源加载失败 ILProject`

The supplied ZIP does not include these payload files or an `assets/` directory, so the actual bytes of `ILProject.bytes` are still missing.

### Native loading path

The original ARM64 bodies confirm this call chain:

1. `ILRuntimeHelper.LoadILRuntimeDll(Action callback)`, RVA `0xF084A0`, stores the completion callback at `this+0x40`, invokes `LoadMetaDataForAotAssemblies` at `0xF07DE4`, and branches to `LoadFromBundle` at `0xF08514`.
2. `LoadFromBundle()`, RVA `0xF08514`, obtains `IProjectResource` through `get_ResMgr` at `0x17D7E14` and issues an asynchronous resource load through `IProjectResource.LoadAssetAsync(name, type, callback, priority)`. The callback `<LoadFromBundle>b__15_0(string name, Object obj)` at `0xF08E10` handles the returned asset and stores the loaded DLL bytes in the helper's `mDllBytes` field.
3. `FinishLoadDynamicDLL()`, RVA `0xF08768`, consumes the loaded bytes and completes the dynamic assembly/runtime setup path. The helper also exposes `CreateDllInstance(string fullname)`, `GetMethod(typeName, methodName, paramCount)`, and `Start()`.
4. The engine startup path calls the loader: `OnEngineReady()` is RVA `0x10CABD8` and tail-branches to `ILRuntimeHelper.LoadILRuntimeDll` at `0xF084A0`.
5. The completion callback `OnILAssemblyLoadFinish()`, RVA `0x10CB3F4`, calls `ILRuntimeHelper.Start()` at `0xF08B58`. The dynamic IL project is therefore part of the ordinary engine startup sequence, not merely an unused helper class.

### Why this changes the protocol search

The AOT image contains abstract `GOEGame.Message.MessageBase` and the parser/transport bridge, but no concrete AOT subclasses. It also contains an active startup path that loads `ILProject.bytes` as a resource and starts the ILRuntime project after loading. This makes `ILProject.bytes` the primary missing artifact to inspect for concrete message definitions, static message-ID fields, and the caller that supplies `FieldInfo[]` to `TcpClient.InitAllMsgType`.

Evidence boundary: the loader and startup callback chain are directly confirmed. The conclusion that the concrete GOEGame login messages and the `InitAllMsgType` reflection inputs are inside `ILProject.bytes` is the strongest current hypothesis, but it is not proven until that payload is examined. The two resource-path strings are confirmed literals; the exact runtime branch choosing between them has not yet been resolved.

Evidence pointers:
- `ILRuntimeHelper` TypeDef 9682; `ILRuntimeHelper.<LoadDllCorroutine>d__14` TypeDef 9681.
- `LoadILRuntimeDll`: RVA `0xF084A0`; `LoadFromBundle`: `0xF08514`; `FinishLoadDynamicDLL`: `0xF08768`; asset callback: `0xF08E10`; `Start`: `0xF08B58`.
- `OnEngineReady`: RVA `0x10CABD8`; `OnILAssemblyLoadFinish`: `0x10CB3F4`; callback-to-start call at `0x10CB578`.
- `IProjectResource.LoadAssetAsync`: TypeDef 8434, interface method slot 6.
- String literals at `0x3380690`, `0x3380740`, `0x33878D8`, and `0x339BD10`.


## APK runtime asset inventory: protocol-bearing IL project evidence

The completed original-APK scan (GitHub Actions run `49936856035`, artifact `original-client-gateway-protocol-flow`) adds an important lead beyond the AOT dump:

- The APK contains opaque Unity data files under `assets/bin/Data/`, including `64957174a03a84346ad19ce977aa9572` (1,780,752 bytes), `78bcab141370e438198d6c504e3c1bd8` (733,200 bytes), `838be495485574e10a60fdd2d7c7906e` (1,124,372 bytes), and `globalgamemanagers.assets.split0` (1,048,576 bytes). These are candidates for Unity serialized/runtime payloads; the inventory alone does not establish their exact asset type.
- String extraction from the 1.78 MB opaque data file at `assets/bin/Data/64957174a03a84346ad19ce977aa9572` finds the runtime identifiers `InitAllMsgType`, `MessageBase`, `ignoreOutputType`, `msgTypeMap`, `ignoreMsgId`, `MSG_LEN_BIT_COUNT`, `MSG_ID_BIT_COUNT`, `MSG_HEAD_BIT_COUNT`, `ENCRYPT`, and `bRC4KeyReaded`. The same file's extracted names include `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp`.
- Extracted serialized type/assembly records from `globalgamemanagers.assets.split0` include `SRJ.ILCode.dll`, `SRJ.Game.dll`, namespace `GOEGame.Message`, type `MessageBase`, interface `IMessageBase`, and `Google.ProtocolBuffers`. These records are consistent with the previously confirmed ILRuntime loader and the game's protobuf message layer.
- Other opaque data files also contain reflection-related identifiers such as `GetFields`, `GetField`, and `GetValue`, but these strings alone do not identify the exact loader callsite or prove that a particular file is the `ILProject.bytes` payload.

### Updated conclusion and next extraction target

The APK itself now contains protocol-specific identifiers in Unity data assets, so the earlier conclusion that the required protocol material was simply absent from the APK must be narrowed: it is absent from the AOT type hierarchy, but protocol/runtime metadata is present in opaque Unity data files. The leading candidates are the 1.78 MB `64957174...` data file and the serialized assembly/type records in `globalgamemanagers.assets.split0`.

This is not yet a recovered message catalogue: no concrete message-ID values or full protobuf field schemas have been extracted from these strings. The next step is to identify the Unity asset/container format and extract the embedded `ILProject.bytes` / `SRJ.ILCode.dll` and `SRJ.Game.dll` payloads, then inspect their message classes and static integer fields. Do not assign IDs based on the event names or AOT symbols.

Evidence source: successful APK inventory and protocol-string scan, Actions run `49936856035`, artifact ID `17063281453`; files `apk-runtime-entry-inventory.txt` and `runtime-protocol-string-hits.txt`.


## Re-uploaded partial client package verification (2026-12-17)

The newly uploaded `sjkwj.zip` was inspected directly. It contains 143 archive entries and is a partial extracted package tree, not a complete APK: there is no `sjkwj/assets/` directory and no `.bytes`, `.bundle`, or game hot-update DLL payload in the archive. It does contain `Metadata/global-metadata.dat`, both ABI library directories, the app config, DEX files, and SDK/resource support files.

Build identity checks for the target ARM64 build:
- `sjkwj/Metadata/global-metadata.dat`: 9,068,280 bytes; SHA-256 `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`.
- `sjkwj/lib/arm64-v8a/libil2cpp.so`: 55,188,186 bytes; ELF Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`; SHA-256 `62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`.

The metadata hash and ARM64 ELF Build ID exactly match the previously analyzed target. Thus this re-upload does not represent a new client build and all prior ARM64 RVA analysis remains applicable. The metadata itself contains the strings `ILProject.bytes`, `/Res/ScriptLib/ILProject.bytes`, `InitAllMsgType`, `CSLogin`, and `GOEGame.Message`; however, these are metadata references only, not the dynamic assembly payload bytes.

The supplied `sjkwj/config.txt` confirms:
```ini
SERVER_LIST_HOST = http://127.0.0.1:8787/game/
SERVER_FOLDER = test
PHOTOURL = http://127.0.0.1:8787/game/uploadFile?
VERSION_CODE = 0.1.251
SERVER_LIST_FROM_LOCAL = false
ZONE = 1
CHANNEL = intl
PlatformPath = android
CDN_LIST = http://127.0.0.1:8787/test/
SERVICE_ID = 4001
GM = true
```

This confirms the intended local HTTP/CDN routing configuration in this partial package. It does not establish that the local service is running or that the listed endpoints have working responses. Because this archive omits Unity `assets/bin/Data`, it cannot be used to extract the opaque asset candidates identified by the complete-APK scan. The next protocol-recovery step remains extraction of those Unity data assets (especially the file containing `InitAllMsgType` and `CSLogin`) from a package that actually includes `assets/bin/Data`; no need to re-analyze the identical AOT binary.


## Follow-up triage of all protocol-string scan sections

The saved scan artifact was re-parsed by source-file section rather than treating all string hits as one undifferentiated result:

- `assets/bin/Data/64957174a03a84346ad19ce977aa9572` is the only opaque Unity data file in this scan that contains the complete cluster `InitAllMsgType`, `msgTypeMap`, `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp`. These are names/symbol strings; the scan does not expose associated static integer values or class bodies.
- `assets/bin/Data/globalgamemanagers.assets.split0` contains repeated serialized records for `SRJ.ILCode.dll`, `SRJ.GOEngine.dll`, `SRJ.Game.dll`, `GOEGame.Message`, `IMessageBase`, and `Google.ProtocolBuffers`. This is the strongest corroboration that the Unity data carries assembly/type metadata for the dynamic game layer, but it is not itself proof that the split file contains executable IL bytes.
- `assets/a9902510919229aa1a20578c3c96d037.bundle` (6,433,532 bytes) contains a small set of game-like identifiers including `qSyncPos` and `csPingS`. These are only isolated strings in the scan output; capitalization and surrounding bytes do not justify mapping `csPingS` to the `CSPing` event or treating it as a message ID.
- Other opaque data files show only generic reflection/runtime terms such as `GetFields`, `GetField`, `GetValue`, `MessageBase`, or `IMessageBase`; they are lower-priority until a structural reference links them to the ILRuntime resource.

The scan therefore narrows the next target to extracting the object/container structure and embedded payloads from `64957174...` plus the assembly/type records associated with `globalgamemanagers.assets.split0`. It still does not yield concrete message IDs, protobuf field numbers, or serialized login request layouts.


## Login-handler symbol neighborhood recovered from the 1.78 MB Unity data file

A second pass over the exact string-hit offsets in `assets/bin/Data/64957174a03a84346ad19ce977aa9572` exposes a useful login-related symbol cluster:

- At file offset `0x162FD6`, the extracted symbol neighborhood contains `OnSCLogin`, `CSLogin`, `WM_Login`, `LT_Login`, `UseThirdLogin`, `bReLogin`, `LT_SwitchLogin`, and `ReturnToLogin`.
- At `0x17259B`, the same file contains `CSAccountReconnect` and nearby network-reconnect/UI symbols including `OnNetworkReconnect`, `UI_NetworkReconnect`, and `ErrorBeginConnect`.
- At `0x15BA80`, the symbol neighborhood includes `CSPing`; the earlier `0x1DCD86) metadata/string neighborhood contains the event names `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp`.

These names suggest distinct layers that must not be conflated:
1. `CSLogin` / `CSAccountReconnect` / `CSPing` appear as network event/message identifiers.
2. `OnSCLogin` appears to name a server-login response handler.
3. `WM_Login` and `LT_Login` are separate login-related symbols and are not established as wire message IDs.
4. `ReturnToLogin`, `UseThirdLogin`, and `LT_SwitchLogin` are client flow/control symbols.

The scan is a strings-only view of the opaque file. It does not show class ownership, method bodies, static field values, or Protobuf field numbers. In particular, the spelling `OnSCLogin` is a strong search anchor for the next structural extraction, not proof of the response message's concrete class name or numeric ID.

### Updated extraction priority

Prioritize recovering the managed type/method metadata or embedded IL payload surrounding offsets `0x162FD6` and `0x17259B` in the 1.78 MB data file. Resolve declaring types and method bodies for `OnSCLogin`, `CSLogin`, and `CSAccountReconnect`, then trace their message classes to the `InitAllMsgType(FieldInfo[])` registration input. Keep all message IDs and payload schemas marked unresolved until those field values and serializers are extracted.


## Original APK runtime-resource inventory (Actions run 49936856035)

The APK inventory workflow completed successfully. Its artifact `original-client-gateway-protocol-flow` (77,529 bytes; artifact ID `17063281453`) contains the runtime-entry inventory and protocol-string scan. The artifact was downloaded and inspected locally.

### Files and candidate resources

The inventory identifies the IL2CPP metadata file at `assets/bin/Data/Managed/Metadata/global-metadata.dat` (9,068,280 bytes), the Unity `assets/bin/Data/ScriptingAssemblies.json` (4,112 bytes), and several standard Mono resource payloads (for example `mscorlib.dll-resources.dat`). The targeted inventory did **not** report a conventional game assembly such as `Assembly-CSharp.dll` or a standalone protocol DLL under the scanned Managed paths. The `.dll-resources.dat` files are resource payloads, not evidence of executable assemblies.

The protocol-string scanner found relevant symbols in these hashed Unity data resources:
- `assets/bin/Data/2bbb1732176484a01b83b9aef1d83769` (99,352 bytes): contains `MessageBase` and generic parser/reflection-related names.
- `assets/bin/Data/64957174a03a84346ad19ce977aa9572` (1,780,752 bytes): contains `InitAllMsgType`, `MessageBase`, `CSPing`, `CSLogin`, `CSClientWakeUp`, `msgTypeMap`, and related game symbols.
- `assets/bin/Data/78bcab141370e438198d6c504e3c1bd8` (733,200 bytes): contains `MessageBase` and general runtime/reflection symbols.
- Other hashed Unity data files also contain general reflection/runtime strings; the presence of a string alone does not establish that the file is a hot-update assembly or contains concrete protocol classes.
- `assets/a9902510919229aa1a20578c3c96d037.bundle` (6,433,532 bytes) contains a compact binary fragment including a token resembling `csPingS`; this is not sufficient to identify a message ID or schema.

The native-library scan found protobuf implementation strings in `lib/arm64-v8a/libgmesdk.so`, including a Google protobuf source-path string. This is native SDK evidence of protobuf code in that library; it does not prove that the game's TCP message payloads are serialized by this SDK library. The independently recovered `MessageBase.WriteTo` / parser path remains the stronger evidence for the game TCP message serialization pipeline.

### What this narrows down

1. The absence of a conventional game DLL in the targeted Managed inventory makes a simple `Assembly-CSharp.dll` search an unlikely way to recover the message classes for this IL2CPP build.
2. The hashed files under `assets/bin/Data/` are now concrete candidates for deeper Unity serialized-file/asset-bundle inspection. Their names are opaque hashes, so they must be classified by file headers, Unity serialized-file metadata, and object type tables before attributing them to code or configuration.
3. `ScriptingAssemblies.json` is present but its contents were not included in this artifact. Its exact assembly-name list still needs extraction from the APK.
4. The current string scan did not recover the `FieldInfo[]` passed to `TcpClient.InitAllMsgType`, any concrete `MessageBase` subclasses, numeric message IDs, or login/reconnect/ping payload schemas.

### Next trace targets

- Extract and parse `ScriptingAssemblies.json` from the original APK.
- Classify the hashed Unity data files and inspect object tables / serialized type trees for embedded managed or script-related data.
- Search the original-build native references and metadata usages for the caller that constructs the `FieldInfo[]` and invokes `InitAllMsgType`.
- Continue the server-selection trace from the selected server record to the exact `NetMod.Connect(ip, port)` arguments; do not infer host/port fields from display labels.

Evidence: GitHub Actions run `49936856035`, successful job `153914482443`, artifact `17063281453`; files `apk-runtime-entry-inventory.txt` and `runtime-protocol-string-hits.txt`.


## Confirmed embedded ClientPatch assemblies and login/role-selection hooks

A later successful run of the same workflow, `49946731206` (job `153948197317`), completed the Unity TextAsset extraction and ILSpy decompilation stages. Its artifact is `original-client-gateway-protocol-flow` (artifact ID `17066214615`, 55,870,771 bytes).

### Runtime assembly recovery

The Unity asset scan found TextAssets named `ClientPatch` in seven bundle candidates. They contain PE assemblies (raw-script magic `MZ 90 00`), with six distinct SHA-256 values after deduplication:

| SHA-256 prefix | Size | Decompiled `PatchExtension.ApiVersion` |
|---|---:|---:|
| `55bc628ba1fc` | 266,752 | 9 |
| `37220fb8b0dd` | 348,160 | 11 |
| `17893e0dca17` | 387,584 | 17 |
| `30655febe978` | 393,728 | 18 |
| `fc9fd32cb108` | 394,240 | 18 |
| `17b1635fb6fa` | 395,264 | 18 |

The two bundle candidates `803e501e6f47_patch_lib.bundle` and `d855f7238381_5d6a376f57d42c8f0c156de04665f858.bundle` contain identical ClientPatch payload bytes (same SHA-256), so they are not separate assembly versions.

This corrects the earlier narrow inventory statement: there is no conventional executable game DLL listed under the APK's Managed directory, **but executable ClientPatch assemblies are embedded as Unity TextAsset payloads in asset bundles**. The project also has `HybridCLR.Runtime.dll` in its IL2CPP DummyDll set and an `ILProject` TextAsset with `SRJ.ILCode`/login symbols. This is strong evidence for an embedded managed-patch path, although the exact loader/bootstrap call chain has not yet been recovered.

### Directly recovered login and directory behavior

The decompiled `ClientPatch.Login.AccountDirectoryClient` implements:

- `OnGatewayLogin(json)`: resets its cached UID, parses JSON, and stores `uid` only when the JSON contains `ret` equal to `0` and contains the `uid` key.
- `RewriteUrl(url)`: if a gateway UID has been cached, scans the query string for the `uid` parameter. If that parameter is empty, it inserts the URL-escaped cached gateway UID; if a non-empty UID is already present, it leaves the URL unchanged.
- `DiagnosticPatch.OnGatewayLogin` delegates to this method; `DiagnosticPatch.RewriteDirectoryUrl` delegates to `RewriteUrl`; `ResetGatewayLogin` clears the cached UID.

This is a confirmed bridge between the gateway-login JSON response and subsequent account-directory HTTP requests. It does not by itself reveal the gateway login endpoint or the TCP login message ID.

### Directly recovered role-selection behavior

The decompiled `ClientPatch.Login.CharacterSelectionClient` implements:

- `PrepareQuery(message, roleID)` accepts only an object that is `GOEGame.Message.SCCharacterQuery`; it caches the supplied role ID and returns true.
- `ResolveIndex(param)` reads and clears that cached role ID, then examines `LoginMod.Inst.CharacterList`.
- If the supplied parameter is already a valid list index, it is retained.
- Otherwise, it searches the character list for the cached role ID and returns that role's list index.
- If no cached role ID matches, it falls back to the first non-deleted character with the latest `LastLoginTime`; if none qualifies, it returns index 0.
- `DiagnosticPatch.PrepareCharacterQuery` and `ResolveCharacterSelection` expose these helpers through the patch-host hook API.

This recovers the role-ID-to-character-list-index translation used by the patch hook. It does not establish the core `SCCharacterQuery` numeric message ID or the full character-entry protocol.

### ClientPatch protocol IDs are separate from core login IDs

The decompiled ClientPatch assembly defines its own concrete `MessageBase` subclasses and a custom parser switch. The recovered extension message pairs are:

| Feature | Client → server | Server → client |
|---|---:|---:|
| ClientPatch diagnostic test | 65001 | 65002 |
| Player trade | 65010 | 65011 |
| Potion bottle | 65020 | 65021 |
| Dungeon room | 65030 | 65031 |
| Treasure box | 65040 | 65041 |
| Equipment salvage | 65050 | 65051 |
| Market | 65060 | 65061 |
| Equipment blood | 65070 | 65071 |
| Shop exchange | 65080 | 65081 |
| Union notice | 65090 | 65091 |
| Equipment upgrade | 65100 | 65101 |

The server-response classes expose protobuf fields through `MergeFrom(ICodedInputStream)` and `WriteTo(ICodedOutputStream)`. For example, `SCClientPatchTest` has message ID 65002 and fields `Sequence`, `Text`, and `ServerTime`. The diagnostic patch's `Parse` override handles the response IDs above; it also registers handler ID 65002 through `MsgHandler.RegIL`.

**Important distinction:** these 65001–65101 IDs are confirmed for the embedded ClientPatch feature protocol. They are not the missing core game login/reconnect/ping IDs and must not be used as substitutes.

### Updated conclusion

The runtime message-definition picture is now split into two proven layers:

1. **Embedded ClientPatch layer:** recovered and decompiled; contains working `PatchExtension` hooks, account UID propagation, role-selection index resolution, and a separate set of concrete protobuf message classes/IDs.
2. **Core game login layer:** still unresolved; `CSLogin`, `CSAccountReconnect`, `CSPing`, and `CSClientWakeUp` remain event/callback names, not recovered message classes or numeric IDs. The AOT dump still has no concrete core `MessageBase` subclasses.

Next, trace the native/managed patch bootstrap that loads the `ClientPatch` TextAsset and invokes `PatchHost.Install`, then recover the core `CSLogin` / `SCLogin` and `SCCharacterQuery` message definitions and the server-selection-to-`NetMod.Connect` handoff.

Evidence: Actions run `49946731206`; artifact `17066214615`; `clientpatch-scan/clientpatch-candidates.json`; `clientpatch-decompiled/unique-assemblies.json`; decompiled `ClientPatch.Login.AccountDirectoryClient`, `CharacterSelectionClient`, `DiagnosticPatch`, and `ClientPatch.Protocol.*`.


## AOT runtime-loader entry discovered: ILRuntimeHelper

The recovered original-build `dump.cs` contains a concrete runtime loader, `ILRuntimeHelper` (TypeDef 9682). This is a stronger lead than inferring a loader from the presence of embedded PE files.

Its declared state and methods are:

| Member | RVA | Relevance |
|---|---:|---|
| `ILName` constant | — | Exact runtime asset name: `ILProject` |
| `LoadMetaDataForAotAssemblies` | `0xF07DE4` | Prepares AOT metadata for the runtime |
| `LoadILRuntimeDll(Action)` | `0xF084A0` | Main dynamic-IL load entry |
| `LoadFromBundle` | `0xF08514` | Loads the named script asset from a bundle |
| `FinishLoadDynamicDLL` | `0xF08768` | Finishes the dynamic-assembly load |
| `LoadDllCorroutine` | `0xF088A4` | Coroutine-based load path |
| `CreateDllInstance(string fullname)` | `0xF089AC` | Creates an instance from a named runtime type |
| `InitRuntime` | `0xF08B54` | Initializes the runtime |
| `Start` | `0xF08B58` | Starts the loader/runtime |
| `GetMethod(typeName, methodName, paramCount)` | `0xF08BD0` | Resolves a named static runtime method |

The class stores `dllStream`, `pdbStream`, `mDllBytes`, `mPdbBytes`, an `Assembly` reference, and resource loaders for DLL/PDB. The same dump declares `IsILRuntime` and the literal `ILName = "ILProject"`. The extracted Unity bundle's `ILProject` TextAsset is a 12.8 MB binary beginning with an `MZ` marker and containing runtime symbols such as `SRJ.ILCode`, `InitAllMsgType`, `OnCSLogin`, `OnSCLogin`, `OnCSLoginGateway`, `OnSCLoginGateway`, and `OnSCCharacterQuery`.

This establishes that the client has a separate IL runtime path and a named `ILProject` payload. It does **not** yet prove that the `ILProject` payload is the same assembly as the extracted `ClientPatch` PE files, nor that it contains the core protobuf message class definitions; the binary format and bootstrap relationship still need to be resolved.

A new Actions run (`49954660547`) was triggered to disassemble the loader's native methods at `0xF07DE4–0xF09224`. Its output should reveal whether `LoadFromBundle` resolves the `ILProject` TextAsset, how the assembly/runtime is initialized, and where the loaded code enters the patch/bootstrap path.

Evidence: original-build IL2CPP dump, TypeDef 9682; Unity bundle inventory and exported `ILProject` TextAsset; Actions run `49954660547` (in progress at report update).


## ILProject payload comparison and next decompilation

The two exported Unity TextAssets named `ILProject` are both PE/MZ binaries, but they are not byte-identical:
- `a9902510919229aa1a20578c3c96d037_ILProject`: 12,850,688 bytes; SHA-256 `b9f122a41e0c7bcae453b79ecdacc1ab04b990d4d2d8c1342f286112fb2be345`.
- `script_lib_ILProject`: 12,888,064 bytes; SHA-256 `57819cb00849b88267c52544f3ed7366e0b8ad0fc8cd62f1fb1aa3fbe5db4067`.

Both contain the distinctive runtime symbols `InitAllMsgType`, `OnCSLogin`, `OnSCLogin`, `OnCSLoginGateway`, `OnSCLoginGateway`, and `OnSCCharacterQuery`. The two binaries therefore represent distinct ILProject builds/variants with overlapping login-path symbols; they must not be silently treated as identical.

The workflow has been extended to run ILSpy against both exported `ILProject` PE files and extract class/type listings plus source hits for the core login, gateway-login, character-query, and message-registration methods. This is the next direct path to recover core message IDs and field schemas, rather than infer them from the AOT dump or ClientPatch extension protocol.


## ILProject decompilation workflow correction (2026-12-17)

The first targeted decompilation workflow revision moved core ILProject processing ahead of the slower ClientPatch per-type extraction. It enumerates classes with ILSpy, selects names matching login, character, message, parser, TCP, network-module, server, or gateway terms, and exports each selected type separately. A follow-up correction ensures that each ILProject variant is passed to ILSpy using its own input path (rather than accidentally reusing the first assembly path).

Workflow commits:
- `ec99c8db5724f2eb555f18d6d1e7a737922adb7d` — prioritize ILProject type/source extraction before ClientPatch extraction.
- `bdb9832c0c6643143e2df33a7307c9d5fd6c38e9` — correct per-assembly input-path handling.

Validation status at report update: run `49955537160` (the corrected workflow revision) had completed tool installation and was processing the original APK download/metadata extraction; no ILProject source output or artifact was yet available. The immediately preceding run `49955514488` had completed APK download and IL2CPP dump generation and was still in native disassembly. Consequently, no new core login message ID, protobuf field number, or login call sequence is claimed in this update.


## ILProject login-string evidence extracted locally (2026-12-17)

A direct string-table pass over the two already-exported PE/MZ `ILProject` payloads found additional login-path symbols and diagnostic strings. In `script_lib_ILProject` these include:

- `LoginMod_CSLogin`, `LoginMod_SCLogin`, and `OnCSLogin Uid :`.
- `OnSCLoginGateway`, `OnCSLoginGateway`, `LoginGateway Token:`, and `ReLoginGateway Token:`.
- `<LoginMod>.OnSCLoginGatwWay Json` (the spelling is preserved as present in the binary), plus `<LoginMod>.OnSCGetServerMaintenanceInfo Json` and `<LoginMod>.OnSCGetServerInfo Json`.
- `OnSCCharacterQuery`, `Type:SCCharacterQuery has uninitialized fields`, and the `CharacterList` backing-field/property symbols.
- Server-selection symbols including `GetSelectServerData`, `SetSelectServerData`, `TryGetServerData`, `GetOpenServerData`, and `LoginMod_ConnectServer`.

These are string-table findings, not decompiled method bodies: they confirm that the dynamic assembly contains distinct account-login, gateway-login/relogin, server-selection, and character-query paths, but do not yet establish message IDs, protobuf field numbers, or the exact request/response sequence. The targeted ILSpy decompilation in Actions run `49955537160` remains the required next step for those details.

Evidence: local `script_lib_ILProject` export (12,888,064 bytes; SHA-256 `57819cb00849b88267c52544f3ed7366e0b8ad0fc8cd62f1fb1aa3fbe5db4067`); ASCII/UTF-16 string-table extraction. No protocol IDs or schemas are inferred from these strings.

Workflow status at this update: run `49955537160` completed APK extraction, IL2CPP dump, native gateway/server-selection disassembly, runtime inventory, candidate-payload preservation, and UnityFS bundle parsing; its Unity asset scan for embedded ClientPatch/login resources was still in progress. No artifact was available yet.


## Expanded ILProject login-to-scene symbol inventory (2026-12-17)

A second focused string-table pass over `script_lib_ILProject` identified the following additional symbols, preserving their exact names as stored in the assembly:

- Login/server-list UI and flow: `OnClickEnterGameBtn`, `LoginPanel_ClickEnterGame`, `LoginPanel_OpenServerList`, `OnRefreshServerList`, `OnRefreshServerListResult`, `Request_ServerList`, `Recv_ServerList`, `Request_MyServerList`, `Recv_MyServerList`, `Request_RecommendServerList`, `Recv_RecommendServerList`, `ServerList_SelectServer`, and `SetSelectServerJson`.
- Login and gateway callbacks: `StartSDKLogin`, `OnSDKLoginResult`, `OnCSLogin`, `OnSCLogin`, `OnCSLoginGateway`, `OnSCLoginGateway`, `LoginGateWay`, `LoginMod_ConnectServer`, and `TryRuturnToServerList`.
- Character flow: `OnCSCharacterQuery`, `OnSCCharacterQuery`, `OnCSCharacterLogin`, `OnSCCharacterLogin`, `OnSCQueryRoleInfo`, and `OnSCCharacterCreate`.
- Post-login initialization and scene transition: `OnSCInitRole`, `OnSCInitRoleBaseData`, `OnSCInitRoleDetailData`, `OnSCAfterRoleEnter`, `OnCSEnterScene`, `OnSCRoleEnterScene`, `StartEnterScene`, `OnRoleAfterEnterScene`, and `AfterEnterSceneActions`.

This expands the trace beyond the earlier login/gateway symbols: the assembly's own symbol inventory explicitly contains server-list request/receive handlers, server selection, character query/login, role initialization, and scene-entry callbacks. These are names recovered from the binary string table, not proof of call order or wire format. Exact class ownership, method bodies, message IDs, protobuf fields, and required server responses remain pending ILSpy output.

Evidence: `script_lib_ILProject` string-table extraction; SHA-256 `57819cb00849b88267c52544f3ed7366e0b8ad0fc8cd62f1fb1aa3fbe5db4067`. Actions run `49955537160` has completed its ClientPatch decompilation stage and is currently executing the subsequent extraction stage; no artifact was yet published when this section was written.


## Core login/character protobuf type names found in ILProject (2026-12-17)

A focused scan of the generated-message diagnostic strings in `script_lib_ILProject` recovered explicit core protocol type names. The binary contains the following exact `Type:<name> has uninitialized fields` strings:

- Account login: `CSLogin`, `SCLogin`.
- Character list: `CSCharacterQuery`, `SCCharacterQuery`.
- Character entry: `CSCharacterLogin`, `SCCharacterLogin`.
- Role initialization: `SCInitRoleBaseData`, `SCInitRoleDetailData`.
- Scene entry: `SCRoleEnterScene`, `SCAfterRoleEnter`.

This is stronger than callback-name evidence: these are concrete generated-message type names referenced by the assembly's own uninitialized-field diagnostics. It establishes that the dynamic assembly includes message types for the account-login, character-query, character-login, role-init, and scene-entry stages. It still does not recover their numeric message IDs, field tags/types, required-field defaults, or server-side response contents. Gateway login types are also present as method/callback names (`CSLoginGateway`/`SCLoginGateway`), but their concrete generated message definitions must be confirmed from ILSpy output rather than inferred from the callback names.

Evidence: `script_lib_ILProject` string-table offsets for `Type:CSLogin has uninitialized fields` (12000128), `Type:SCLogin has uninitialized fields` (12000204), character query/login types (12073611–12074277), role init types (12074371, 12074561), and scene-entry types (12133793, 12136229); SHA-256 `57819cb00849b88267c52544f3ed7366e0b8ad0fc8cd62f1fb1aa3fbe5db4067`.


## ILProject PE-header repair and renewed decompilation (2026-12-17)

The first Actions attempt to decompile the embedded ILRuntime assemblies did not actually produce source: its per-assembly ILSpy logs contain `System.BadImageFormatException: Invalid PE signature`, and the corresponding `.cs`, type-list, and login-hit outputs are empty. Inspection of the extracted PE bytes explains the failure: the DOS header's `e_lfanew` field is 63, while the actual `PE\\0\\0` signature is at offset 128. A local validation copy with `e_lfanew=128` confirms the corrected header points at the PE signature.

The workflow now patches this offset in the extracted ILProject files only when exactly one `PE\\0\\0` signature is found in the first 4 KiB, before invoking ILSpy. This is a narrowly scoped header repair; it does not modify the original APK or claim that decompilation has succeeded. Workflow change commit: `58b9f0ace68697856e3e29522201a176fbcdc3da`. The follow-up Actions run is `49956938863`; at the time of this update it has passed tool installation and is progressing through the IL2CPP dump stage. The ILProject decompilation and non-empty source outputs remain pending.


## Follow-up Actions result: PE structure is more broadly damaged (2026-12-17)

Actions run `49956938863` completed with success and published artifact `original-client-gateway-protocol-flow` (artifact ID `17071708711`; 55,889,795 bytes). However, inspection of the actual artifact shows that the ILProject decompilation did not succeed: both files under `ilproject-decompiled/` have zero-byte `.cs`, `.types.txt`, `.selected-types.txt`, and `.login-hits.txt` outputs. Their ILSpy logs report `System.BadImageFormatException: Missing data directory`. The workflow currently masks these ILSpy failures with `|| true`, so the Actions run's green conclusion is not evidence of successful ILProject decompilation.

The previous repair only corrected `e_lfanew` from 63 to the actual PE signature at offset 128. Parsing the COFF header in the same artifact reveals another damaged field: `SizeOfOptionalHeader=63` (for both extracted ILProject payloads), whereas the PE32 optional header/data-directory layout requires the full standard header. Interpreting the optional-header size as 224 makes the section table begin at offset 376 and exposes section names `.text`, `.rsrc`, and `.reloc`, but several section fields still contain conspicuous `0x3f3f` placeholder-like values (including raw-data pointers), so changing the size field alone is not a verified repair and is not being treated as one.

This means the earlier diagnosis was incomplete: the malformed DOS offset was one defect, not the only defect. The dynamic ILProject payloads appear to have additional PE-header/section-table corruption or an unpacking/decryption stage that has not yet been reproduced. No ILProject source was recovered by run `49956938863`; all protocol IDs, protobuf field tags, and exact login call order remain unverified. The next investigation must trace the ILRuntime bundle extraction/loading transformation or recover the original assembly bytes before attempting another ILSpy pass.

Artifact verification performed locally against `original-client-gateway-protocol-flow.zip`: both exports are 12,850,688 and 12,888,064 bytes respectively; each has `MZ`, actual `PE\\0\\0` at offset 128, COFF optional-header size 63, and three section headers when the standard 224-byte PE32 optional-header boundary is used. This section supersedes any implication that the e_lfanew-only patch made the assemblies decompilable.


## ILProject PE32 optional-header diagnosis and guarded repair (2026-12-17)

A fresh byte-level inspection of both exported TextAssets found a second independently malformed PE header field. The actual `PE\\0\\0` signature is at file offset 128, but the COFF `SizeOfOptionalHeader` field at PE+20 is `63` (0x003f) in both files. The section-header names begin at file offset 0x178; with the PE32 optional-header start at 0x98, this corresponds to the standard 224-byte optional header. The PE optional-header magic is 0x010b (PE32). This is consistent with ILSpy's `Missing data directory` exception after the earlier e_lfanew-only repair.

The Actions workflow was updated to preserve the original Unity TextAsset exports and create separate validation copies under `output/ilproject-pe-repaired/`. In those copies it repairs the unique PE signature offset and, only when PE32 magic is present and the optional-header size is exactly 63, sets the size to 224. Both targeted and full ILSpy passes now consume these repaired copies. Workflow commit: `b6b7a4346aead4b283e860c9b6f62111286aa2fa`; workflow file SHA after read-back: `ec2d313afedcfd6055fb8381fb1ecd4c3a30355a`.

This is a testable header repair, not yet a confirmed decompilation success. The files also contain many literal 0x3f bytes in other PE/metadata structures, and the metadata root includes nonstandard-looking stream/table bytes; those may indicate additional byte masking or custom IL protection. Therefore no claim is made that changing the optional-header size alone restores valid CLR metadata. The next Actions artifact must be checked for non-empty type lists and source files, and for absence of `Missing data directory`/metadata parse errors before any source-derived protocol details are accepted.

Additional observation: both payloads contain the CLR metadata signature `BSJB`, the runtime version string `v4.0.30319`, and the custom marker string `SRJ.ILCode`; the latter is located in the metadata string area. These markers confirm a managed/ILRuntime-oriented payload but do not by themselves define a decryption algorithm. The native ILRuntime helper's bundle-loading path was inspected at RVA 0xF08514 and callback RVA 0xF08E10; the available disassembly is not sufficient to assert that this path decrypts or reconstructs the PE. Recovery of the exact transformation remains open.


## New extraction hypothesis: preserve TextAsset bytes without UTF-8 round-trip (2026-12-17)

A byte-pattern review of the exported ILProject headers suggests that many malformed fields contain repeated literal 0x3f bytes ('?'). This pattern may be caused by a lossy text conversion during UnityPy TextAsset extraction rather than by the original assembly itself: the current export path obtains TextAsset.m_Script and, when UnityPy exposes it as a Python string, re-encodes it with UTF-8 replacement behavior. Binary data that is not valid UTF-8 can therefore be irreversibly changed before ILSpy sees it. This is a plausible explanation, not yet proven; the exact raw serialized object bytes must be compared.

The UnityFS parsing step was changed to read each TextAsset's raw serialized object via `obj.get_raw_data()`, parse the aligned name length and following int32 script length, and write the exact script byte slice directly. The old decoded m_Script route remains only as an explicitly marked fallback. The inventory now records `raw_source` and the first eight bytes (`magic`) for every TextAsset. The PE header repair remains as a later validation-copy step, but should become unnecessary if raw extraction restores the original PE headers.

Workflow commit: `57391f25adc3f8d7c0967f459223083abc203eaf`; workflow file SHA after read-back: `eb1e3796bb7c234500f6d1026f55320a83cf3819`. New Actions run: `49958495295` (run number 22), currently in the install/setup phase; no artifact has been published yet. This extraction hypothesis will be accepted only if the resulting raw TextAsset hashes/headers are internally consistent and ILSpy produces non-empty type/source output without PE or metadata errors.


## ClientPatch login hooks and extraction findings (2026-12-17)

A completed earlier artifact (run 19, artifact 17071708711) contains six unique embedded ClientPatch assemblies and usable ILSpy output. This artifact predates the new raw TextAsset extraction change, so it is evidence for ClientPatch logic only, not for the repaired ILProject DLLs.

Verified from decompiled `DiagnosticPatch`:
- `PatchEntry.Initialize()` installs `new DiagnosticPatch()` through `PatchHost.Install`.
- `DiagnosticPatch.Initialize()` registers extension reply handling and initializes feature modules.
- `OnGatewayLogin(json)` delegates to `AccountDirectoryClient.OnGatewayLogin(json)`.
- `ResetGatewayLogin()` resets both account-directory UID state and character-selection state.
- `RewriteDirectoryUrl(url)` delegates to `AccountDirectoryClient.RewriteUrl(url)`.
- `PrepareCharacterQuery(message, selectedRoleID)` delegates to `CharacterSelectionClient.PrepareQuery`.
- `ResolveCharacterSelection(param)` delegates to `CharacterSelectionClient.ResolveIndex`.
- `OnRoleReady()` is a post-role-ready extension callback, not proof of the complete scene-entry sequence.

Verified from `AccountDirectoryClient`:
- It reads gateway-login JSON and caches `uid` only when `ret` stringifies to `0` and the JSON has a `uid` key.
- It rewrites only an empty `uid` query parameter; it preserves a non-empty UID and URL-escapes the cached UID.
- It does not itself perform HTTP login or issue a login request.

Verified from `CharacterSelectionClient`:
- It only captures the selected role ID when the message object is an `SCCharacterQuery`.
- It later maps the selected role ID to the matching index in `LoginMod.Inst.CharacterList`.
- If there is no matching selected ID, it chooses the most recently logged-in non-deleted character; if none exists, it falls back to index 0.
- This is a UI selection compatibility hook, not the character-login wire protocol.

Important limitation:
- The run-19 ILProject exports still fail ILSpy with `BadImageFormatException: Missing data directory`; they are not valid evidence for message IDs or Protobuf field tags.
- The run-19 Unity bundle inventory predates the serialized raw-object extraction change and therefore does not validate the current ILProject extraction fix.

Workflow performance correction:
- The decompilation step previously repeated a full ILProject decompilation after already listing and extracting targeted types, and walked every ClientPatch class in six assemblies.
- Updated the workflow to focus ClientPatch extraction on `PatchEntry`, `DiagnosticPatch`, `AccountDirectoryClient`, `CharacterSelectionClient`, and `ClientPatch.Login.*`, and removed the duplicate full-assembly ILProject pass.
- Workflow update commit: `197913cb8aa0ec2e26261bbc6f8f921e5d9c8275`.


## Correction: authoritative login message IDs (2026-12-17)

The previous appended section titled "Verified login-to-scene message sequence and minimum fields" contains incorrect IDs for CSLogin/SCLogin and CSCharacterQuery/SCCharacterQuery. Do not implement from that table. The authoritative recovered definitions in `analysis/2026-12-17-login-server-selection-protocol.md` establish:

| Direction | Message | ID |
|---|---|---:|
| C→S | CSLogin | 30101 |
| S→C | SCLogin | 30102 |
| C→S | CSCharacterQuery | 30201 |
| S→C | SCCharacterQuery | 30202 |
| C→S | CSCharacterCreate | 30203 |
| S→C | SCCharacterCreate | 30204 |
| C→S | CSCharacterLogin | 30207 |
| S→C | SCCharacterLogin | 30208 |
| S→C | SCInitRoleBaseData | 30209 |
| S→C | SCInitRoleDetailData | 30210 |

The incorrect table is retained only as historical audit context and is explicitly superseded by this correction. Use the focused login/server-selection report as the source of truth for IDs and field tags. In particular, 30201 is CSCharacterQuery, not CSLogin.

## Verified login-to-scene message sequence and minimum fields (2026-12-17)

Cross-checked against the managed LoginMod, MsgILDef and MsgILParser decompilation in `analysis/2026-12-17-login-server-selection-protocol.md`. These recovered IDs supersede the earlier AOT-only note that numeric IDs were unknown.

| Direction | Message | ID | Confirmed client-side constraint |
|---|---|---:|---|
| C→S | CSLogin | 30201 | Current non-SDK path fills channel, account UID, HTTP login ticket, service ID, server ID, version, OS, seed and device UUID. |
| S→C | SCCharacterQuery | 30202 | Repeated field 1 `characters` of DCharacter. Empty list sends the UI to character creation. |
| C→S | CSCharacterCreate | 30203 | Fields 1 name string, 2 characterSn int32, 3 characterDiy message, 4 faceId int32, 5 hairId int32. |
| S→C | SCCharacterCreate | 30204 | Field 1 result int32 required; success also needs field 2 character with usable id/name/level and valid characterSn/profession. |
| C→S | CSCharacterLogin | 30207 | Field 1 id int64 required. |
| S→C | SCCharacterLogin | 30208 | Field 1 result int32 required; normal success is result=0. |
| S→C | SCInitRoleBaseData | 30209 | Human must be present; id/name/level are read unconditionally. characterSn/profession and server-time fields support correct initialization. |
| S→C | SCInitRoleDetailData | 30210 | Empty detail message passes the outer protobuf initialization check and sets IsInitRole, but does not guarantee all gameplay modules have sufficient data. |

Additional verified constraints:
- DCharacter fields 1 id int64, 2 name string, 3 characterSn int32, 4 profession int32, 5 level int32 and 14 lastLoginTime int64 are key list/selection fields.
- After 30208 success, the client waits for 30209 and 30210; 30209 initializes base role data and advances login state; 30210 sets `LoginMod.IsInitRole=true`.
- CSResetRegistrationId=30231 may follow 30210 when a push registration ID exists; it is not a game-entry prerequisite.
- The script message directory has 1,561 constants (681 CS, 880 SC), and the base parser has 879 SC branches. SCClientPatchTest=65002 is the only SC constant outside that parser and is handled by ClientPatch.
- ClientPatch extension IDs 65001/65002 are distinct from the ordinary login protocol IDs above.

Shortest existing-character server path: HTTP bootstrap/login → server selection → TCP connect → 30201 login exchange → 30202 character query → 30207/30208 character login → 30209/30210 role initialization. For accounts without a pre-created character, implement 30203/30204 creation before character login.

Evidence boundary: these IDs and listed fields come from managed script definitions and handlers. The exact SCLogin response schema, full nested role initialization data, and server-side acceptance rules still require further audit; this table is not a complete production server schema.
