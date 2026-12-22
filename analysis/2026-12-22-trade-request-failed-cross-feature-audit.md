# 2026-12-22 — “交易请求失败” clue: Kotlin server-path audit

Branch: `server-0.5.17-protocol-repair`

## Why this clue matters

The same client-visible “交易请求失败” text appearing during both item use and equipment operations may be a shared client-side failure presentation, rather than proof that the player entered an actual player-to-player trade flow. The message alone does not identify which protocol request failed.

## Confirmed Kotlin server behavior

- Item use request is `CS_ITEM_USE=30002`. The handler reads item ID and count, checks the inventory and supported effect catalogs, logs a specific rejection reason, then always sends response `SC_ITEM_USE=30003` with field 2 set to 1 on success or 0 on failure.
- Equipment put-on request is `CS_PUT_ON_EQUIPMENT=37402`. The handler checks parallel item/slot fields, inventory ownership/state, equipment metadata, level, profession, and slot mapping.
- For a successful equipment operation, the server sends inventory changes, equipment snapshot `37401`, refreshed attributes and scene state.
- For a rejected equipment operation, the current handler writes a detailed server log, but the rejection path does not send a dedicated failure response in the inspected block. If no item succeeds, it only logs `CSPutOnEquipment：没有装备成功`.
- Unhandled request IDs fall through to `ProtocolReplyMap`; if a mapping exists and generic replies are enabled, the server sends that mapped default response. The log records the request ID and reply mapping metadata.

## Diagnostic implications

1. If the client displays “交易请求失败” after item use and equipment attempts, first correlate the exact inbound request IDs and outbound response IDs around each click. Do not assume the UI string names the underlying protocol.
2. For item use, check `30002` followed by `30003`; correlate the response result and the server's `物品使用拒绝` reason.
3. For equipment put-on, check `37402`; correlate validation logs and whether `37401` plus item/attribute updates were sent. A rejected put-on currently has no explicit negative response in the inspected handler, which is a concrete protocol-response gap worth testing.
4. If a different request ID appears, inspect whether it is handled directly or falls through to the generic protocol map. Do not patch the generic map blindly.

## What is not established

- The exact client code path that chooses the Chinese error text.
- Whether the text comes from a server response, timeout, malformed response, or client-side request wrapper.
- Whether item use and equipment put-on actually emit the same request family on the user's installed client.
- The correct protocol response body for a rejected equipment operation.

## Change boundary

Audit/report only. No runtime code, protocol mapping, currency, inventory, equipment rules, item behavior, task code, APK, or release asset changed. No main-branch change.
