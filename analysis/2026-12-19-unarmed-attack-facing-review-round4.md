# 2026-12-19 徒手攻击动作映射与职业配置复核（第四轮）

## 新发现：测试角色模型/职业信息已能与动作配置表交叉核对

本轮直接读取用户上传的 `源码.zip` 中的原始配置表，不依赖文件名猜测。

### 1. 测试角色实际是男性 Blade 基础职业

`conf_Character.tsv` 的 `sn=1` 行明确记录：
- `sex=1`（配置同时以 `sexstr=male` 标注）
- `classstr=blade`
- `modelSN=101001`
- `transJob=[1001,1102,1103]`
- `magicGroup=1`

`conf_TransJob.tsv` 的 `sn=1001` 行明确记录：
- `basicJob=1`
- `transNum=1`
- `jobModel=[101001,101002]`

当前 Android 测试服务端设置 `TEST_ROLE_SN=1`、`TEST_PROFESSION=1001`，所以当前测试角色确实对应这组 Blade 男性基础角色/职业配置。这个映射本身没有发现错配。

### 2. magic 101-104 是四段普通攻击动作配置，但表中没有证明它们全部属于该职业

`conf_Magic.tsv` 对 101-104 的配置一致具有：
- `skillType=2`
- `castRange=2.5`
- `castTarget=1`
- `battleState=1`
- `isMotionMagic=0`
- `isCMotionMagic=0`
- `LockDir=0`

对应动作：
- 101 → `fqc_attack01.act.txt`
- 102 → `fqc_attack02.act.txt`
- 103 → `fqc_attack03.act.txt`
- 104 → `fqc_d_attack01.act.txt`

这些数据说明它们是配置表中的动作技能记录；但 `conf_Magic.tsv` 这四行没有职业字段，不能据此把 101-104 直接绑定到职业1001，也不能断定客户端徒手攻击序列就是按101→102→103→104循环。

### 3. 当前服务端默认技能快照存在需要继续核对的映射点

上传源码 `ZxGame/Magic.cs` 的 `BuildMagicInfo` 在没有技能装备账本时，默认构造两条技能槽数据，其中一条的嵌套字段包含 skillId=1、level=1、wrapperSn=101。

这条数据是默认技能槽/技能列表快照，不等同于攻击时客户端必定发送 `magicSn=101`。必须继续核对客户端技能槽解释和实际攻击包，不能把 wrapperSn 直接当成战斗 magicSn。

### 4. 方向字段并非这轮能证明的动作扭曲根因

动作表 101-104 的 `LockDir=0`，而 61367 和 61011 field4 是不同方向输入路径。当前服务端没有把保存的 61367 朝向写入 `61012`，但目前也没有协议证据证明 `61012` 应有方向字段。不能为了修动作而擅自追加 protobuf 字段。

## 下一步技术路线

1. 优先从客户端实际攻击包确认 `magicSn`，并对照 `conf_Magic.tsv` 的 `castActName`。
2. 检查客户端是否在发出 `61001/61011` 前已经本地播放动作；若是，服务端无法通过改回包修正本地骨骼动作。
3. 若动作异常由服务端 `61012` 触发，再对照客户端 `SCCastFire` 消息类和动画事件消费点核验回包字段。
4. 继续检查客户端资源包是否实际包含这些 `.act.txt` 文件及其引用骨骼/模型。用户上传的 C# 服务端源码包没有包含动作资源正文。

## 本轮没有做的改动

- 没有改职业、角色模型、magicSn 或动作编号。
- 没有改 `61012` 协议字段。
- 没有声称已经修复动作扭曲。
- 本轮仅为配置和代码交叉核对，没有生成 APK。

## 数据来源

- `ZxGame/data/all_conf/conf_Character.tsv`
- `ZxGame/data/all_conf/conf_TransJob.tsv`
- `ZxGame/data/all_conf/conf_Magic.tsv`
- `ZxGame/Magic.cs`
- 仓库当前分支 `android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
