# 0.5.20 源码转换批次记录

## 批次范围

本批次继续从上传的 `源码.zip` 中迁移 `ZxProtocol` 的登录与角色协议结构。根据 C# 原始类的 `MessageID` 和 `WriteTo(ICodedOutputStream)` 逐字段登记，不改动现有 TCP 处理器行为。

## 新增转换内容

目标文件：

- `android-test-server/app/src/main/java/net/zxgl/testserver/SourceProtocolContract.kt`

本批次新增以下消息定义：

| 消息ID | C# 类型 | 字段转换 |
|---:|---|---|
| 30101 | CSLogin | 1–8、10–21 为字符串；9 为 int64；22 为 int32 |
| 30102 | SCLogin | 1 int32、2 string、3/4 int64、5 int32 |
| 30201 | CSCharacterQuery | 空请求消息 |
| 30202 | SCCharacterQuery | field 1 为重复 DCharacter |
| 30207 | CSCharacterLogin | field 1 为 int64 角色ID |
| 30208 | SCCharacterLogin | field 1 int32、2 int64、3 int32 |

新增嵌套数据结构：

- `DCharacter`：按原始 `WriteTo` 登记字段 1–28 中实际出现的字段，保留字段编号空洞。
- field 9 `equips` 是 C# `WriteInt32Array`，在 Kotlin 元数据中标为 packed int32（长度限定编码），不是普通单值 varint。
- field 10、11、27 为重复嵌套消息。
- field 28 为 bool/varint。

此前登记的 61001、61011、61012、61367 继续保留。

## 原始 C# 文件 SHA-256

| C# 文件 | SHA-256 |
|---|---|
| `ZxProtocol/Messages/CSLogin.cs` | `f1cf5fa5ac38d3c80e448e398b48d7f7f594d55ad8c14ac5c3d3aabd1c7245a7` |
| `ZxProtocol/Messages/SCLogin.cs` | `24cdd81887d3e3ba24a61d339c9ac97f48acd7497f11e51997a5878b0a90214e` |
| `ZxProtocol/Messages/CSCharacterQuery.cs` | `fb7ad9cd2770fbaee1da5efb241f9a53049deb6a6b3c53e1d1703c9142db4027` |
| `ZxProtocol/Messages/SCCharacterQuery.cs` | `d8f54959f4d53be42978639192c72577cb5712063856ea6445c0a1e73b3624b0` |
| `ZxProtocol/Messages/CSCharacterLogin.cs` | `0db0f11950b67c154b92a5d75f931a83a0beaf818cf88427cc3c144c5b9ce0d0` |
| `ZxProtocol/Messages/SCCharacterLogin.cs` | `ad8f762d4489ea0db6f3a257132a02cba237eee3409cdc450bfe82fc57a5bf6c` |
| `ZxProtocol/Messages/DCharacter.cs` | `64033a402581d68bd35d775b46843b177130fd9048251348364fab7069fc3667` |

## 版本与覆盖边界

- Android versionName：`0.5.20`
- Android versionCode：`72`
- APK 目标文件名：`zx.server0.5.20.apk`
- CI artifact：`zx-server-0.5.20-ci-<run_number>`

本批次只增加协议元数据，不覆盖登录、角色查询、角色登录的既有 Kotlin handler，也不改变已实测正常的网络流程。它为下一步按源码转换登录/角色业务逻辑提供结构依据。

## 验证状态

- 已从容器解压并检查源码文件。
- 已依据 C# `MessageID` 和 `WriteTo` 核对字段编号及编码类型。
- 已更新 Actions 静态回归检查。
- GitHub Actions 尚未返回本批次成功运行记录。
- 尚未取得 APK，尚未进行设备回归。
