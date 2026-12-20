# 2026-12-18 DHumanModel 装备槽位兼容修复

## 依据
- 用户上传客户端源码包：`源码/ZxGame/Build60001.cs`
- 参考实现：`HumanModelBytes(IReadOnlyDictionary<int, (long ItemId, int Sn)> equips)`
- 服务端：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`
- 分支：`server-0.5.17-protocol-repair`

## 源码确认
客户端参考实现明确：
1. `DHumanModel.f1` 是重复 `DEquipSlotInfo`。
2. `DEquipSlotInfo` 字段为 slotId、stateBits、itemId、itemSn、refineLv、slotSettingType（field 1..6）。
3. 装备配置 `pos` 转模型槽位 ID 的规则为 `pos * 10 + 1`。
4. 模型包含固定22个槽位；未穿戴槽位也显式序列化六个零值字段。
5. HumanModel 还包含 titleAvatar(field 6)、wearShowPriority(field 9)、backSkin/aureole/aureoleWeapon(field 13..15)、faceId(field 16)、hairId(field 17)等模板元数据。

## 原 Kotlin 缺口
旧 `scHumanModel` 只序列化数据库中已穿戴的槽位，直接把数据库 `slotId` 写入模型；未转换 `pos * 10 + 1`，未发送空槽，也缺少 DEquipSlotInfo.field 6 和模型尾部元数据。这与上传源码的 `Build60001.HumanModelBytes` 不一致，可能导致场景角色模型装备部件无法正确对槽。

## 修复
提交 `139931444335f6624ad2a30c555946534539a540`：
- 模型槽位按客户端的22个槽位清单输出。
- 数据库装备位置转换为模型槽位 ID（`slotId * 10 + 1`）。
- 每个槽位完整写出6个字段；空槽显式全零。
- 补齐来源模板中的 titleAvatar、wearShowPriority、外观 ID 字段。
- 37401/37421 的装备栏快照协议未改动；本次只修复 60001/60025 使用的 DHumanModel。

## Actions 状态
Run `50212688893` 已由 GitHub Actions 创建，检查时状态为 queued；尚不能声称构建成功。待完成后需检查 job 日志和 Release asset。

## 验证边界
本次是逐字段静态对照并提交代码；尚未进行 Android 客户端实机穿脱装备、场景模型渲染验证。装备属性全量表导入仍未完成。

## 后续发现：60001 场景进入消息字段对齐

继续逐字段比较 `源码/ZxGame/Build60001.cs` 的 `BuildEnterScene` 与 Kotlin `scRoleEnterScene`，发现此前 Kotlin 消息还存在独立于装备模型的问题：
- DStage.field1 应为 `(1L << 32) | sceneSn`，而不是固定实例 ID 1。
- DSceneObject 应携带角色实际 HP/maxHP、阵营、Aura、XP/maxXP、速度、护盾、owner/inCombat、MP/maxMP、vigor；旧 Kotlin 省略多项并把若干属性固定为100。
- DSceneRole 应携带实际 HP/XP/MP 与恢复速度等字段；旧 Kotlin 缺少若干源字段。
- SCRoleEnterScene.field6 是 hostingServerMsg，源实现写 1；旧 Kotlin 写成 bool false。
- 源实现不发送外层 field3/field5，旧 Kotlin 的 field3 spawn、field5 false 不符合该参考序列化实现。

修复提交：`29f8c5069b93792c2d4862b758acad20663e111e`。
Kotlin 登录入口现在把当前 HP/maxHP、MP/maxMP、XP 和当前等级经验阈值传入 60001 构造函数；场景消息字段按 C# 参考实现重建。

## 新提交的 Actions 状态
- DHumanModel 修复：Run `50212688893`，检查时 in_progress。
- 60001 场景消息修复：Run `50212770050`，检查时 queued。
- 两个提交都尚未取得最终构建结论；不得提前发布“构建成功”。

## 验证边界
这两项修复均来自上传客户端源码的序列化字段逐项对照。尚未通过 Android 客户端实机验证场景进入、装备部件渲染和血蓝经验显示。

### 构建复核更新
- Run `50212688893` 已完成 success；Job `build` 的 Gradle APK 构建与 Release asset 上传步骤均 success。该 run 上传并覆盖了 Release `testserver-v0.5.17-r19` 的 APK。
- Run `50212770050`（包含后续 60001 场景消息字段修复）检查时仍为 in_progress，尚未确认发布结果。

## 第二轮客户端源码核对：60001、60002、60026 顺序

### 60001 HumanModel 字节级核对
使用上传源码 `Build60001.cs` 中的 `MODEL_BLOCK_HEX`（353 bytes）作为基准，按 Kotlin `Proto.message` 的 protobuf wire 编码规则重建 22 个空装备槽及尾部元数据，得到 353 bytes，逐字节完全相同（first-diff=None）。这验证了本次 Kotlin `scHumanModel` 在无装备状态下与 C# 空模型模板一致；有装备时再按客户端 `HumanModelBytes` 的 pos*10+1 规则映射。

### 60002 / 60026 生命周期
上传客户端源码 `CSSceneObjectsInView.cs` 确认 60002 的 field 1 是必填 int64 role ID。
上传服务端参考源码 `Program.cs` 确认：
- 收到 60002 后补发视野内场景对象/怪物/同伴。
- 随后发送空体 60026。
- C# 注释明确 60026 不可在 60001 后立即发送；必须等客户端完成场景加载并发出 60002，否则客户端 OnLeaveScene 会重置 IsAfterRoleEnter，任务导航和 NPC 交互会失效。

当前 Kotlin 已实现 60002 field1 roleId 校验；在成功分支先刷新怪物、执行一次任务状态初始化，再发送空体 60026。时序与参考服务端一致。Kotlin 当前没有多人会话的同伴视野广播实现，这属于多人场景后续工作，不影响单角色基础进入链。

### 60001 位置恢复差异待验证
C# 参考服务端先用场景出生点构造 60001，完成初始场景对象同步后再用 60010 恢复精确下线坐标；当前 Kotlin 将保存坐标直接写入 60001。该差异需要实机验证加载和坐标恢复效果后再决定是否改成两阶段，暂不冒险更改。

## 最新 Actions
Run `50212770050`（提交 `29f8c5069b93792c2d4862b758acad20663e111e`）已完成 success。Job 的 APK 构建、版本命名、Release 上传均成功，上传覆盖 `testserver-v0.5.17-r19` 的 APK。该 APK包含 60001 场景字段修复；此前 Run `50212688893` 成功上传的 r19 APK包含 DHumanModel 槽位修复。由于第二个 run 基于包含第一个提交的分支头，最终 r19 应同时包含两项修复。

## 尚未完成
- 真实客户端实机进入场景与坐标恢复验证。
- 装备穿戴/脱下后的实际模型部件渲染验证。
- 5,634 条装备属性映射的全量数据接入（服务端仍只有20条属性记录）。
- 多人场景会话注册与60003/60004视野广播。


## 第三轮登录初始化核对：经验条与 HUD 等级

依据上传客户端源码 `源码/ZxGame/Login.cs`、`源码/ZxGame/Build60001.cs` 与协议消息定义：
- 登录经验条由 30344 `SCRefreshCurrency` 初始化，货币 key=1104，且登录初始化应设置 field 4 `silent=true`；客户端源码注释说明 61307 不是经验条更新消息。
- HUD 等级由 30301 `SCLevelup` field 1 初始化；60001 中的场景角色等级不能替代它。
- 60010 `SCChangePosition` 字段为 field1=id、field2=direction、field3=position；Kotlin结构吻合。
- C# 参考登录流程在 60001 后先同步全量玩家状态、注册场景会话、发送场景对象/怪物/同伴，再发 60010；60026 仍必须等待客户端 60002 后发送。

Kotlin 已增加 30301 登录同步（提交 `04e4d73`），并在登录 30344 快照中补 field4=true 静默初始化（提交 `63cf360`）。Kotlin当前把货币1103和经验1104放在同一30344快照中；C#参考代码将经验静默包与通用货币同步分开发送，仍需实机验证合并快照是否无副作用。Kotlin的完整进世界初始化burst仍未逐项复刻C# SyncFullState/OnRoleEnter，不能宣称初始化包序列完全一致。

### 构建状态
- `94f8e90` 两阶段坐标恢复修正版 Run `50213569237` 已成功构建并上传 Release APK。
- `04e4d73` 添加30301的 Run `50213702286` 检查时仍在Gradle APK构建阶段。
- `63cf360` 静默经验初始化修复刚提交，等待对应Actions结果。


## 第四轮登录状态恢复核对：背包、货币与技能

依据上传源码 `源码/ZxGame/State.cs` 的 `SyncFullState`：
- 登录时发送所有普通背包物品（30001）。
- 已装备物品另以 bagType=3 发送，随后用 37421 恢复装备槽绑定。
- 发送普通货币快照（30344）。
- 发送技能快照（32902），参考实现的技能数据来自角色技能状态。
- 经验条初始化是独立的 30344 包，key=1104，field4 silent=true；之后单独发送30301等级。

Kotlin修复提交 `df853b30d9d9a8363b7cde4c8b216ac74853a08c`：
- 先发送数据库普通背包快照，再发送已装备物品与37421。
- 把经验1104静默包和普通货币1103包拆开。
- 登录时主动发送现有最小技能快照32902；该快照仍是单技能测试配置，并非完整角色技能树持久化。

构建 Run `50214098415` 创建后处于 queued，尚未确认 APK 构建与发布结果。

验证边界：
- 普通背包恢复、货币恢复、技能快照需要客户端实机登录确认。
- 32902当前为测试服单技能配置，不代表完整技能进度已持久化。
- 仍未完成C# `OnRoleEnter` 中邮件、好友、组队、宠物、活动、经脉、成就、坐骑、时装、副本、仓库等域的全量登录同步；这些不应误报为已实现。


## 第五轮技能快照协议纠错：32902

重新直接检查上传源码 `源码/ZxProtocol/Messages/SCGetMagicInfo.cs`、`DMagicSlot.cs`、`DMagic.cs` 和 `源码/ZxGame/Magic.cs` 后发现：
- 32902 的 field 1 是 repeated `DMagicSlot`，不是 `DMagicInfo` 包装。
- 每个 `DMagicSlot`：field1 loc、field2 DMagic。
- DMagic：field1 skillId、field2 level、field3 unlock、field4 realSn、field5 inactive。
- 参考服务端默认技能快照有两个槽位：loc0 -> skill1/wrapper101；loc1 -> skill12/wrapper1201。
- 之前 Kotlin 的 32902 多包了一层 `info`，且只发送一个槽位，wire结构不匹配。

已修复提交 `659394cc6fb97c544acb441554731f56ef519ffe`：
- 直接在 SCGetMagicInfo.field1 写两个 DMagicSlot。
- 两个槽位字段与客户端消息定义/参考 Magic.cs 默认快照对齐。

构建 Run `50214409883` 创建后 queued，待确认 APK 构建与发布。

另：`df853b3` 对应 Run `50214098415` 已完成 success，APK构建、版本命名和 Release 上传均成功。该APK包含背包/货币/经验/技能快照登录同步的第一版，但尚未包含本轮 32902 wire结构修正。
