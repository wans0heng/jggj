# 2026-12-22 — Paid map transfer: client gold-leaf gate and server charge gap

Branch: `server-0.5.17-protocol-repair`

## User clarification

The user confirms the backpack does not contain a teleport talisman. When using map transfer, the client prompts that gold leaves are required. Do not describe this as an existing 203310 item-use attempt.

## Confirmed client path from recovered original-client analysis

The recovered source review records:
- `NPCMod.TransferImmediatly()` invokes `Transfer(..., PaidTransfer, ...)` for the world-map immediate-flight path.
- `NPCMod.Transfer()` checks swimming, same-scene walkability, and `CanFreeFly()` before forwarding to `TransferMod.GoToTaregtScene()`.
- `TransferMod.OnCSTransfer()` maps `PaidTransfer` to `PAID_TRANSFER=11` and sends message 30366 only after its pre-send gates pass.

The user's “requires gold leaves” prompt is consistent with the client taking the paid/free-flight eligibility branch when no teleport talisman is available. The exact currency key, amount, and whether the prompt is a shortage message or a generic payment prompt have **not** yet been confirmed from the original `CanFreeFly()` implementation.

## Confirmed server-side gap in current branch

Inspected `GameTcpProtocolServer.kt` at the `CS_TRANSFER=30366` handler (lines 1119–1190):
- It parses transfer type and target list.
- It validates current scene, target scene, spawn data, role and entry point.
- For accepted requests, it changes and saves scene/position and sends `SC_ROLE_ENTER_SCENE`.
- There is no currency balance lookup, payment validation, atomic currency deduction, or currency refresh in this handler.

`MapTransferPolicy` accepts `PAID_TRANSFER=11`, but that only makes the protocol type parseable. It does not implement the payment contract.

## Safety conclusion

Do not add an arbitrary currency key or amount. The current test-server code has starter currencies 1103 and 1101, but that does not establish which one represents “gold leaves”; currency names/IDs must be mapped from the original source/configuration. Also do not infer that 203310 should be granted: the user explicitly has no teleport talisman and the automatic role-1 grant was removed by request.

## Required implementation evidence

Before changing runtime behavior, recover the exact original `CanFreeFly()` logic and its referenced currency constants/config:
1. Identify the currency key representing gold leaves.
2. Identify the exact paid-transfer cost and any free-flight quota/talisman precedence.
3. Confirm whether the client sends 30366/type 11 only after local payment eligibility succeeds.
4. Implement server-side balance validation and atomic deduction in the same transaction as the scene transfer; send the currency refresh only after successful commit.
5. Add tests for insufficient balance (no transfer/no deduction), exact balance (transfer/deduct), and free/talisman path (no gold-leaf charge).

No runtime code, currency values, inventory, task, or main branch was changed in this audit.
