# Login protocol field map — verified against uploaded source

Date: 2026-12-17
Branch: zx-android-server-standalone

This document records the actual field numbers and message IDs from the uploaded `源码.zip` source. It is source inspection, not a claim that the source files have already been imported or that wire framing has been validated.

## Client login request

`GOEGame.Message.CSLogin`, message ID **30101**:

| Protobuf field | Property | Wire type | Notes |
|---:|---|---|---|
| 1 | SnId | string | server/channel namespace |
| 2 | ServerId | string | selected server |
| 3 | Uid | string | account UID |
| 4 | Token | string | login token |
| 5 | Version | string | client version |
| 6 | Os | string | OS label |
| 7 | ServiceCode | string | service code |
| 8 | Mac | string | device metadata |
| 9 | Seed | int64 | seed |
| 10 | DeviceId | string | device metadata |
| 11 | ServiceId | string | service metadata |
| 12 | Ip | string | client-reported IP |
| 13 | ChannelUid | string | channel account |
| 14 | DeviceUuid | string | device metadata |
| 15 | Platform | string | platform |
| 16 | Mediaid | string | media/channel |
| 17 | Language | string | language |
| 18 | Udid | string | device metadata |
| 19 | DeviceModel | string | device metadata |
| 20 | DeviceSys | string | device metadata |
| 21 | DeviceRam | string | device metadata |
| 22 | PlatformOS | int32 | platform OS code |

The generated model writes these fields only when their corresponding `has*` flag is set. Do not serialize absent optional fields as default values without matching client behavior.

## Login response

`GOEGame.Message.SCLogin`, message ID **30102**:

| Protobuf field | Property | Wire type |
|---:|---|---|
| 1 | ResultCode | int32 |
| 2 | ResultReason | string |
| 3 | BanEndTime | int64 |
| 4 | ServerTime | int64 |
| 5 | TimeZone | int32 |

## Character selection / entry

| Message | ID | Fields |
|---|---:|---|
| CSCharacterQuery | 30201 | empty request |
| SCCharacterQuery | 30202 | repeated DCharacter field 1 |
| CSCharacterCreate | 30203 | Name, CharacterSn, CharacterDiy, FaceId, HairId |
| CSCharacterLogin | 30207 | Id int64, field 1 |
| SCCharacterLogin | 30208 | Result int32 field 1; BanEndTime int64 field 2; ServerTimeZone int32 field 3 |

The character list response depends on `DCharacter` and its nested types. It must be imported with the complete referenced message graph, not copied as an isolated source file. Character creation depends on `DCharacterDiy`.

## Implementation implications

- Account identity and token belong in fields 3 and 4 of CSLogin; the selected server ID is field 2.
- Character login uses the character's numeric ID in field 1. It is not the account UID.
- The model-level `MessageID` is separate from protobuf payload bytes. TCP frame/header encoding and message dispatch must be confirmed independently.
- The server should validate token-to-account binding server-side. Never trust the client-reported IP/MAC/device fields as authentication.
- Add golden-byte tests for the 30101 and 30207 payloads and decode tests for 30102 and 30208 before connecting the Android TCP listener.

## Build state

The standalone Android build run for commit `2e5441c5da7b396e40600e66c699770f99706d8f` passed workload installation and NuGet restore previously but failed compilation due to a namespace-shadowed Android permission enum. The fix was committed as `2e5441c5da7b396e40600e66c699770f99706d8f`? No — this note intentionally distinguishes the later fix commit; check the linked Actions run for final result. No APK is confirmed by this document.
