# Client reflection-based message registration review

## Evidence checked

- `analysis/client-il2cpp-network-helper-index.txt`
- `analysis/client-il2cpp-network-helper-disassembly.txt`
- Original ARM64 IL2CPP method `GOEGame.TcpClient.InitAllMsgType`, RVA `0xfaaa9c`.

## Verified method signature

`TcpClient.InitAllMsgType(FieldInfo[] fields, List<string> ignoreOutputType)`

This is not a simple hard-coded list of message names in the method signature. The implementation iterates the supplied reflection `FieldInfo[]` and uses reflection/runtime metadata to inspect field values and their associated message identifiers. It also receives an explicit list of output types to ignore.

The native body contains a loop over the FieldInfo array and a lookup against an internal collection keyed using an integer extracted from the inspected message object. This is strong evidence that the client populates its message-type registry dynamically from reflected fields, rather than requiring every request/response class to be referenced by a direct call from the TCP parser.

## Consequence for protocol discovery

A narrow text search for names such as `CSCharacterQuery` or a namespace-only scan can miss message types that are discovered through reflection, especially if generated message classes have different names or reside outside the small namespace allowlist previously used.

The correct next pass is to identify the actual `fields` array supplied to `InitAllMsgType`, enumerate every candidate static message field in that array, and correlate each field's runtime message ID with the generated type/schema. The `ignoreOutputType` list must also be captured because it may intentionally exclude response/output types from part of the registry.

## What is not yet proven

- The complete set of fields passed to `InitAllMsgType`.
- A full numeric message-ID-to-concrete-type table.
- Which specific message types implement character query/create/login.
- Which client message is sent first after TCP connect.

No server protocol constants or handlers were changed based on this partial native-code finding.
