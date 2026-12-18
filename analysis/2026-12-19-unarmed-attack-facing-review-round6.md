# 2026-12-19 徒手攻击协议复核（第六轮）：技能槽 realSn 与战斗包双编号

## 本轮核对的原始资料

直接检查用户上传的 `源码.zip`：
- `ZxProtocol/Messages/CSMagicCast.cs`
- `ZxProtocol/Messages/CSCastFire.cs`
- `ZxProtocol/Messages/DMagic.cs`
- `ZxGame/Magic.cs`
- `ZxGame/MagicEquip.cs`
- `ZxGame/MagicWrapper.cs`
- `ZxGame/data/all_conf/conf_Magic.tsv`
- `ZxGame/data/all_conf/conf_MagicWrapper.tsv`
- `ZxGame/data/magic.tsv`

## 源码可确认的字段

`CSMagicCast(61001)`：
- field 1 = magicSn
- field 2 = magicTarget
- field 3 = casterDirection
- field 4 = actualMagicSn
- field 5 = isPrepare
- field 6 = casterPosition

`CSCastFire(61011)`：
- field 1 = magicSn
- field 2 = castTarget
- field 3 = casterPosition
- field 4 = casterDirection

`SCCastFire(61012)`：
- field 1 = id
- field 2 = magicSn
- field 3 = castTarget
- field 4 = casterPosition

## 技能表中的双层编号

`DMagic` 的字段为：
- field 1 skillId
- field 2 level
- field 3 unlock
- field 4 realSn
- field 5 inactive

`conf_MagicWrapper.tsv` 中 sn=101 的记录：
- skillId=1
- level=1
- skillType=3
- isInitUnlock=1
- isNormal=1
- passiveSkills 列表包含 101–115

`conf_Magic.tsv` 中 sn=101–104 的记录：
- 101: castActName=`fqc_attack01.act.txt`
- 102: castActName=`fqc_attack02.act.txt`
- 103: castActName=`fqc_attack03.act.txt`
- 104: castActName=`fqc_d_attack01.act.txt`
- 四条记录均为 skillType=2、castRange=2.5、battleState=1、isMotionMagic=0、isCMotionMagic=0、LockDir=0。

注意：`conf_MagicWrapper` 中的 sn=101 与 `conf_Magic` 中的 sn=101 是不同配置表的键，不能因为数字相同就认定二者是同一概念。DMagic.realSn 是技能槽携带的真实技能编号；战斗包的 magicSn 与 actualMagicSn 是另一对字段，尚需客户端调用点确认映射。

## 当前 Android Kotlin 服务端的具体缺口

当前 `GameTcpProtocolServer.kt` 的 `handleCast`：
1. 从 field 1 读取 `magicSn`；
2. 对 61001 采样 field 4 的 `actualMagicSn`，但不把它传入后续战斗处理；
3. `magicCombatConfigs[magicSn]` 仍只按 field 1 查找；
4. `SCCastFire(61012)` field 2 仍回传 field 1 的 `magicSn`；
5. 伤害、冷却、MP消耗也继续以 field 1 对应的配置为准。

这是一个明确的实现差异/待核协议点：服务端完整接收了两个编号，却只使用其中一个。当前证据不足以确定应当以 field 1 还是 field 4 驱动动作、伤害和回包；不能直接将两者互换，也不能将 `actualMagicSn` 无条件当作动作编号。

## 对动作扭曲问题的意义

- 配置表确实存在 101–104 四个徒手动作名称，但尚未找到客户端普攻调用点证明设备端实际发送了哪个编号。
- 没有找到 `.act.txt` 动作资源正文，不能检查骨骼轨道、骨骼名称或动作绑定。
- 因此，当前最值得追踪的是客户端生成 61001 的代码：field1 与 field4 分别由哪个技能对象/动作配置赋值；以及客户端收到 61012 后是否再次触发动作。
- 如果客户端在发包前已经本地播放了错误动作，单纯改服务端回包不会修复它。

## 本轮处理结果

- 只完成源码和配置交叉核对；没有改动战斗业务逻辑。
- 第五轮提交的诊断日志仍保留 61001 的 direction 与 actualMagicSn。
- 没有设备端新日志，没有成功构建记录，没有新 APK。
- 未宣称动作扭曲已修复。

## 下一步

优先从客户端静态分析中找到 61001 的构造/赋值调用点，并追踪 field1 与 field4 的来源；随后再对照客户端处理 61012 的动作触发逻辑。只有证据确认映射后，才改 Kotlin 服务端的伤害配置键或回包字段。
