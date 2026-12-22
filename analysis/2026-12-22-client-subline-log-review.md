# 2026-12-22 — Historical client line-protocol log review

## Source log

Reviewed Library file `日志1(1).txt`, captured 2026-12-18 around 22:57 +0800. This is historical evidence from an earlier server build, not a fresh run of commit `900a3a5dc937377dc28ebfaccd9a2fcf89d0258d`.

## What the client actually sent

- The client completed TCP login and character login for role 1.
- Scene entry/bootstrap messages were sent, followed by scene-object visibility request 60002.
- The client then sent `CSQuerySubLineLoad` 60099 with an empty payload.
- The server replied with `SCRefreshSubLineLoad` 60100, payload length 6 bytes.
- There is no 60043 request or 60044 response anywhere in this captured session.
- The client continued sending movement and heartbeat messages after 60100; the log does not show a disconnect immediately after the line-load response.

## Payload interpretation

The known 60100 contract wraps one `DSceneSummary` in field 1. The current single-line summary encodes lineNum=1 and LIGHT_LOAD=1. That nested message is 4 bytes, and the outer field-1 length-delimited wrapper is 6 bytes total (`0A 04 08 01 10 01`). Therefore the historical 60100 payload length is consistent with a single line summary containing those two fields.

The log does not include response hex, so this is a length/schema consistency check, not a byte-for-byte proof. The historical server log text also calls it a "test line"; do not treat that label as evidence that the current server should expose a test line.

## Findings and next test

1. 60099 is demonstrably part of the client's normal scene-entry flow in this captured build.
2. 60043 is not part of this captured automatic entry sequence. It may be triggered only when the player opens a line-selection UI or requests a line list; that interaction was not captured.
3. 60100's payload size is consistent with the current one-line summary, but current-build response bytes still need a fresh log with payload hex to prove exact encoding.
4. For the next device test, capture the current APK from release `testserver-v0.5.48`, enter scene 301, then explicitly open the line-selection UI if available. Preserve both incoming and outgoing message IDs and payload hex for 60043/60044/60099/60100.
5. Do not activate line 2 or synthesize a successful line switch from this historical log.

## Scope

This review makes no source-code changes and does not modify task, item, or equipment logic.
