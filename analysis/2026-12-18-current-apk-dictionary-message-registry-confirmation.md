# Current APK message registry: generic Dictionary operations identified

Date: 2026-12-18
Branch: `server-0.5.17-protocol-repair`
Evidence:
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- `analysis/client-protocol-message-schemas.txt`

## Key new identification

The previously anonymous helper calls in the current APK's message registration and parser paths match IL2CPP-generated generic `Dictionary<int, T>` operations in the method metadata.

### 1. Registration uses ContainsKey and set_Item-shaped calls

In `GOEGame.TcpClient$$InitAllMsgType` (RVA `0xFAAA9C`):

- The routine iterates the supplied `FieldInfo[]`.
- It obtains an integer value from each reflected field.
- It checks the integer key against the dictionary-like object stored at `TcpClient + 0x10`.
- At `0xFAABC4`, it calls the helper body at `0x229A394`. The method metadata maps this body/entry family to `Dictionary<int, T>.ContainsKey` (metadata entry RVA `0x229A394` in the extracted helper map).
- When the key is eligible and not already present, it obtains the reflected field value and calls the helper body at `0x229A120`, passing the dictionary object, integer key, and object value. The corresponding generic method metadata is `Dictionary<int, T>.set_Item` (metadata entry `0x229A0F8`, body reached at `0x229A120`).

This materially strengthens the interpretation: the registry is not merely list-like; the visible registration code follows integer-keyed dictionary insertion semantics.

### 2. Parser performs TryGetValue with the incoming message ID

In `GOEGame.Message.MsgParser$$Parse` (metadata entry `0x12BF13C`, executable body begins at `0x12BF144`):

- The parser saves the incoming `msgid`.
- It obtains the same global registry-like object path.
- At `0x12BF298`, it calls helper body `0x229C100`.
- The call arguments include the incoming integer message ID and a stack output slot.
- The extracted method metadata maps `0x229C100` to the generic `Dictionary<int, T>.TryGetValue` family (metadata entry RVA `0x229C100`).

Together, registration's `ContainsKey`/indexer assignment pattern and parser's `TryGetValue` establish an integer-keyed dictionary dispatch design for inbound message parsing.

## What is established versus still unknown

Established by current static evidence:
- Registry key type is integer-shaped.
- Registration inserts reflected field values under integer keys.
- Parser looks up the incoming frame message ID in that registry.
- The value is an object/type-related value obtained from the reflected field.
- The parser's lookup result is passed into later parsing logic.

Still unresolved:
- The exact constructed generic value type used by this specific registry (the shared generic helper metadata lists multiple `Dictionary<int, T>` instantiations).
- The class and static/instance field that construct the `FieldInfo[]`.
- The actual registered field names and numeric login/role message IDs.
- The later parser factory/deserialization sequence and complete concrete message type mapping.
- Runtime behavior on a device.

## Server impact

This is enough to describe the current APK's transport dispatch mechanism, but not enough to safely implement login/role handlers. Do not import the legacy C# IDs as confirmed current-APK IDs. Keep protocol changes blocked until the registry's reflected field source and concrete message definitions are recovered.
