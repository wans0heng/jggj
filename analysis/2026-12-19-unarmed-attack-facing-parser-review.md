# 2026-12-19 徒手攻击动作异常：源码复核报告

## 范围与依据
本报告基于用户上传的 `源码.zip` 解压结果（`ZxGame/Combat.cs`、`MoveState.cs`、`Role.cs`、`Build60001.cs`、`Program.cs`、`data/all_conf/conf_Magic.tsv`）。只记录源码可证实的内容；未把客户端动画异常直接归因于单一字段。

## 已确认的实现问题

### 1. 61011 的字段解析与源码注释契约不一致（优先级最高）
`Combat.cs` 当前 `HandleCast` 的注释记载：
- 61001 CSMagicCast：field 1 magicSn、field 2 magicTarget、field 6 casterPosition。
- 旧客户端协议交叉分析记录的 61011 CSCastFire：field 1 magicSn、field 2 castTarget、field 3 casterPosition、field 4 casterDirection。

但当前解析循环对两种消息使用同一套字段规则：只把 field 2 解析为目标、field 6 解析为施法者位置；field 3/4 不处理。故当客户端走 61011 时，施法者位置和方向会丢失，默认保持为 (0,0,0)。随后构造 61012 回执时，`BuildSCCastFire` 会把该零坐标写入 response field 4。

这是代码层面可以确认的协议解析缺陷。它可能造成施法位置/朝向不正确，但是否就是当前徒手普攻变形的直接原因，仍需确认客户端普通攻击实际发的是 61001 还是 61011，以及客户端对 61012 的动作处理。

### 2. 角色转向只入账，没有看到下行同步
- `MoveState.cs` 对 61367 解析 field 1 的 Direction 向量，保存到角色 `move_state` 的 DirX/DirY/DirZ。
- `Role.cs` 将 61367 作为纯上行消息。
- 在上传源码的 C# 文件中未找到 61366 的发送/构造实现。
因此当前实现没有通过 61366 将该转向状态回传给客户端。它可能解释攻击朝向与服务器/场景状态不一致。

### 3. 61012 回执没有携带方向
`Build60001.BuildSCCastFire` 当前只写入：
- field 1 casterId
- field 2 magicSn
- field 3 castTarget
- field 4 casterPosition

没有写入 casterDirection。该回执字段契约与此前客户端协议分析记录一致；不应擅自把方向字段塞进 61012 的未知字段。

## 配置表确认
`data/all_conf/conf_Magic.tsv` 中存在：
- 101：`fqc_attack01.act.txt`
- 102：`fqc_attack02.act.txt`
- 103：`fqc_attack03.act.txt`
- 104：`fqc_d_attack01.act.txt`

这些是配置动作名；当前上传的服务端源码没有包含对应客户端动作资源文件，不能仅凭配置表确认动作资源是否存在、骨骼是否匹配，也不能确定当前客户端普通攻击实际选用了哪个 magicSn。

## 处理建议（先验证再改）
1. 先补齐并修正 61011 专属解析：field 3 读 casterPosition，field 4 读 casterDirection；61001 仍按 field 6 读取 casterPosition。保存解析结果到日志，暂不把方向写入未经确认的回包字段。
2. 对 61367 的方向向量做日志观测，记录收到的值、时间及最近一次攻击消息类型/magicSn。
3. 从客户端日志确认徒手普攻究竟发 61001 还是 61011、magicSn 是 101/102/103/104 中哪一个。
4. 只有确认客户端消费契约后，再实现有依据的 61366 同步或调整 61012 回执。不要猜动作编号，不要把 61366 的字段结构臆造出来。

## 当前结论
最明确的服务端缺陷是 61011 的 field 3/4 未解析，导致回执施法位置可能为零；其次是 61367 转向没有下行同步。二者值得优先验证。四肢扭曲仍需客户端模型/动作资源或客户端运行日志证据，现有服务端源码不足以单独定因。


## 补充复核：与当前 Android Kotlin 测试服区分
此前关于 61011 field 3 未解析的结论，适用于用户上传的独立 C# 源码包 `ZxGame/Combat.cs`，不能直接套用到仓库当前 Android Kotlin 服务端。

对仓库当前 `GameTcpProtocolServer.kt` 的复核确认：
- 61011 已通过 `if (isFire) 3 else 6` 正确读取施法者位置 field 3。
- 61001 仍读取 field 6。
- 当前 Kotlin 实现尚未读取 61011 field 4 的 casterDirection，也没有经过验证的 61012 方向回传字段。

因此本次没有擅自改变施法回包或动作逻辑，而是在 Kotlin 服务端增加了方向采样日志：记录消息类型、magicSn、targetId、casterPosition 和 61011 field 4 的 direction（如未提供则明确记录）。该变更提交为 `00342f88cd3b6bb62f7d293496b25aa96652c598`。

## 测试方法
使用包含该提交的服务端版本，徒手攻击怪物数次，导出服务端日志，查找“施法方向采样”。若方向始终缺失，需确认客户端普通攻击是否发送 61011；若方向向量与画面朝向不符，再追查客户端 61367 与移动方向来源。此提交仅增加诊断日志，不宣称已修复角色动作变形。
