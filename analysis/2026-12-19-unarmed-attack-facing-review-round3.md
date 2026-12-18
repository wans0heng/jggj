# 2026-12-19 徒手普通攻击与动作配置复核（第三轮）

## 本轮新增结论

本轮直接复查了当前分支的 `GameTcpProtocolServer.kt`，并重新读取用户上传源码包中的 `ZxGame/data/all_conf/conf_Magic.tsv`。

### 1. 当前服务端保存的角色朝向没有进入攻击回包

当前 Kotlin 服务端的 `61367` 分支只更新连接内的 `currentDirX/currentDirY/currentDirZ` 并记录日志。

当前 `handleCast` 对 `61011` 读取 field 4 的 `casterDirection`，也只记录日志。随后构造 `61012 SCCastFire` 时，实际只写入：
- field 1：roleId
- field 2：magicSn
- field 3：castTarget
- field 4：casterPos

该函数没有使用 `currentDirX/Y/Z`，也没有把 `casterDirection` 用于任何后续朝向计算。当前服务端因此是“接收/采样方向”，不是“按方向驱动攻击动作”。

注意：目前没有已验证的 `61012` 方向字段定义，不能擅自把方向塞进新字段。

### 2. 当前普通攻击候选动作在配置表中的明确记录

上传源码包的 `conf_Magic.tsv` 表头包含 `castActName`、`rideCastActName`、`isMotionMagic`、`isCMotionMagic`、`LockDir`、`weaponForceState` 等字段。

其中配置行明确记录：
- magic 101：`castActName=fqc_attack01.act.txt`，`rideCastActName=qc_attack01.act.txt`
- magic 102：`castActName=fqc_attack02.act.txt`，`rideCastActName=qc_attack02.act.txt`
- magic 103：`castActName=fqc_attack03.act.txt`，`rideCastActName=qc_attack03.act.txt`
- magic 104：`castActName=fqc_d_attack01.act.txt`，`rideCastActName=qc_d_attack01.act.txt`

这证明配置表存在这四个动作资源名称，但不能仅凭这些行断言用户当前点击徒手攻击实际发送的是 101/102/103/104 中哪一个，也不能证明这些动作资源已包含在当前客户端包、与测试角色骨骼完全匹配。上传源码包未提供对应的 `.act.txt` 资源内容。

### 3. 当前测试角色与动作资源之间仍缺少关键映射证据

当前 Android 测试服务端的测试角色配置是 `TEST_ROLE_SN=1`、`TEST_PROFESSION=1001`。但目前没有从上传源码或当前客户端反编译结果中建立“职业 1001 → 徒手普攻 magicSn → 实际 castActName → 角色模型/骨骼”的完整映射。

因此暂时不能安全地替换动作编号、强制改用某个动作资源，或把武器动作当成徒手动作。

### 4. 服务端方向缺口与客户端本地动画问题需要分开验证

客户端自己播放的本地攻击动画，可能在服务端收到攻击消息之前就已经启动；而 `61012` 是服务端回给客户端的施法事件。当前证据不足以证明角色扭曲来自服务端回包，还是客户端本地动作资源/骨骼映射。

要区分两者，最有效的下一份设备日志是同一次徒手攻击的消息顺序：`61367`、`61001`、`61011`，以及服务端回发的 `61012`。需要记录实际 `magicSn` 和方向向量。若客户端在发包前就已扭曲，优先查本地动作配置；若收到 `61012` 后才出现异常，再核对回包触发的动作与客户端资源映射。

## 本轮没有做的改动

- 未改动作编号或 `magicSn`。
- 未更改 `61012` 字段结构。
- 未把保存的朝向强行回显给客户端。
- 未宣称动作扭曲已修复。
- 本轮为代码与配置证据复核，没有生成 APK。

## 文件依据

- 当前仓库：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`，`handleCast` 与 `CS_SYNC_DIRECTION` 分支。
- 用户上传源码包：`ZxGame/data/all_conf/conf_Magic.tsv`，表头及 magic 101、102、103、104 配置行。
- 当前测试角色常量：同一 Kotlin 文件中的 `TEST_ROLE_SN`、`TEST_PROFESSION`。


## 第三轮补充：朝向采样日志与动作配置交叉核对

重新检查 `conf_Magic.tsv` 完整表头（132列）及 101–104 行，确认第 45/46 列分别是 `castActName` / `rideCastActName`：

| magicSn | castActName | rideCastActName | isMotionMagic | isCMotionMagic | LockDir |
|---|---|---|---:|---:|---:|
| 101 | fqc_attack01.act.txt | qc_attack01.act.txt | 0 | 0 | 0 |
| 102 | fqc_attack02.act.txt | qc_attack02.act.txt | 0 | 0 | 0 |
| 103 | fqc_attack03.act.txt | qc_attack03.act.txt | 0 | 0 | 0 |
| 104 | fqc_d_attack01.act.txt | qc_d_attack01.act.txt | 0 | 0 | 0 |

这进一步确认上传源码配置中有四个普通攻击动作名称，但仍不能确认设备端本次徒手攻击实际使用哪个 magicSn。源码包没有这些 `.act.txt` 文件，无法检查动作轨道和骨骼绑定。

当前 Android Kotlin 的战斗配置从 `magic.tsv.gz.b64` 加载，不包含 `castActName` / `rideCastActName`；因此服务端没有通过这张配置表选择客户端动画资源。客户端收到 magicSn 后如何选择并播放动作，仍是待确认的客户端链路。

### 日志增强提交

提交 `400c699c039934e4b6663566d3c3b9e843b8ea70`：

- 61367 朝向更新日志增加 roleId、msgId。
- 61001/61011 施法采样日志增加 roleId，并同时输出最近一次 61367 朝向和 61011 field 4 方向。
- 仅增加诊断日志，没有改变战斗行为、动作编号或协议字段。

提交后暂未发现关联的 GitHub Actions 构建记录，因此没有新 APK。该提交不是动作修复版。
