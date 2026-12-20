# 2026-12-19 徒手攻击协议复核（第五轮）：补齐 61001 方向与实际技能编号采样

## 重要发现

本轮直接读取上传源码包中的客户端消息类：
- `ZxProtocol/Messages/CSMagicCast.cs`
- `ZxProtocol/Messages/CSCastFire.cs`
- `ZxProtocol/Messages/SCCastFire.cs`

确认字段如下：

### CSMagicCast（61001）
- field 1：magicSn
- field 2：MagicTarget
- field 3：casterDirection（DVector3）
- field 4：actualMagicSn（int32）
- field 5：isPrepare（bool）
- field 6：casterPosition（DVector3）

### CSCastFire（61011）
- field 1：magicSn
- field 2：CastTarget
- field 3：casterPosition（DVector3）
- field 4：casterDirection（DVector3）

### SCCastFire（61012）
- field 1：id
- field 2：magicSn
- field 3：CastTarget
- field 4：casterPosition（DVector3）

因此，之前 Android 服务端日志只读取 61011 field4 方向是不完整的：61001 的方向在 field3，且 61001 field4 另有 actualMagicSn。该字段此前没有被记录。

## 本轮代码改动

提交 `3c07ca8d52c0ceff654e4244183fee941183be43` 修改：
`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

只调整诊断采样：
- 61001 从 field3 读取方向；
- 61001 从 field4 读取 actualMagicSn；
- 61011 仍从 field4 读取方向；
- 日志同时保留角色最近一次 61367 朝向、施法包方向、magicSn、actualMagicSn、targetId、casterPos；
- 不改变战斗判定、动作编号、回包结构或伤害逻辑。

## 对前几轮结论的修正

第四轮报告曾把默认技能列表嵌套消息 field4 描述为“wrapperSn”。客户端协议类 `DMagic.cs` 的属性名明确为 `RealSn`，field4 是 `realSn`。服务端默认构造的技能列表记录为：
- skillId=1
- level=1
- unlock=true
- realSn=101
- inactive=false

所以更准确的说法是：默认技能槽中的 `realSn=101`。这仍然不能单独证明每次普攻包一定发送 magicSn=101；但它比“wrapperSn”更准确，后续应将技能槽的 `skillId`、`realSn` 与战斗包的 `magicSn`、`actualMagicSn` 分别对照。

## 目前能下的结论

- 已有客户端源码证据确认 61001/61011 的方向字段位置。
- 当前服务端过去漏记 61001 的方向和 actualMagicSn；本次已补齐采样代码。
- 61012 没有方向字段，不能把方向猜测性追加到回包。
- 尚无设备端新日志，因此仍不知道用户徒手攻击时实际 magicSn、actualMagicSn 以及两个方向向量的数值。
- 本提交的 Actions 查询未返回对应 push workflow run；因此没有构建成功记录，也没有新 APK。

## 本轮未做

- 未修改 magicSn 或 actualMagicSn 的业务解释/映射。
- 未改动作资源名、动作编号、骨骼或职业配置。
- 未改变 61012 协议结构。
- 未宣称角色动作扭曲已经修复。

## 数据来源

- 用户上传的 `源码.zip`：`ZxProtocol/Messages/CSMagicCast.cs`、`CSCastFire.cs`、`SCCastFire.cs`、`DMagic.cs`。
- 当前仓库：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`。
