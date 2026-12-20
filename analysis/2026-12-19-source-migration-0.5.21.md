# 0.5.21 源码转换批次记录：场景与移动协议

## 本批次来源

容器中已解压的 `/mnt/data/server_source_unpacked/源码`。本批次直接核对 `ZxProtocol/Messages` 下各 C# 文件的 `MessageID` 与 `WriteTo` 字段写入语句。

## 新增 Kotlin 协议定义

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/SourceProtocolContract.kt`

| 消息ID | C# 类型 | 字段 |
|---:|---|---|
| 60002 | CSSceneObjectsInView | 1=id (int64) |
| 60009 | CSSynchronizePosition | 1=position (DVector3), 2=arg (int32) |
| 60102 | CSCharacterControllerMoveInput | 1=curPos, 2=velocity, 3=faceDir (DVector3), 4=moveType (enum), 5=clientTime (double/fixed64) |
| 60104 | CSCharacterControllerMoveStop | 1=stopPos, 2=faceDir (DVector3), 3=moveType (enum), 4=clientTime (double/fixed64) |

此前的 61367 原地转向、61001/61011/61012 施法协议保持不变。

## 原始 C# 文件 SHA-256

- `CSCharacterControllerMoveInput.cs`: `c53c924127c6c21ed54efa127c81203a8e51d4bd1f288ea2b95604b67a721a28`
- `CSCharacterControllerMoveStop.cs`: `97c642f95154fc0518cd4eae561a556eb5df4add016a9c791a8d72a7ce761132`
- `CSSceneObjectsInView.cs`: `66a5215a11b6df1b1a1ceb30463731d2f592b8e9506af540aad728330bce16c4`
- `CSSynchronizePosition.cs`: `8b31db02eb95b7142bcb3deb6dd952f5d010367ff3e4fd115de5d2f2134fbd62`
- `CSChangeDirection.cs`: `ebfea3e45f72531c9df22ecc30ba453e909bbe0edff979026822bd12640d1efe`

## 运行时变更边界

本批次只增加协议元数据和静态检查，不修改 60102/60104/60009/61367 的 Kotlin 运行时处理器。原因是用户设备已实测移动、场景可见正常；未经新抓包验证，不改变移动坐标与朝向处理，避免破坏现有行为。

## 版本

- versionName：`0.5.21`
- versionCode：`73`
- CI APK：`zx.server0.5.21.apk`
- Artifact：`zx-server-0.5.21-ci-<run_number>`

## 验证状态

- 已核对 C# 文件的 MessageID 和 WriteTo 字段。
- 已扩展 `.github/scripts/check_protocol_contract.py`，覆盖新增消息与 double/fixed64 时间字段。
- 尚未取得 GitHub Actions 成功运行记录。
- 尚未取得 APK，也未进行设备回归。
