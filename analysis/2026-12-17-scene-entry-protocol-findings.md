# 2026-12-17 场景进入协议与角色场景数据分析

## 范围与证据来源

- 客户端动态程序集导出：GitHub Actions artifact `17065253225`（ILSpy 逐类型反编译产物）。
- 目标代码：`GOEGame.LoginMod`、`GOEGame.SceneMod`、`GOEGame.ActorMgr`、`GOEGame.ActorFactory`、`GOEGame.ActorHero`。
- 协议类：`SCRoleEnterScene`、`DStage`、`DSceneRole`、`DSceneRoleStruct`、`DSceneObject`、`CSSceneObjectsInView`、`SCSceneObjectEnterView`、`SCAfterRoleEnter`。
- 本报告只记录反编译代码能直接支持的结论；没有真实服务端抓包或客户端运行成功证据。

## 关键更正：30210 不是已证明的唯一阻塞点

`SCInitRoleDetailData (30210)` 的 `WriteTo` 中可选字段包括：
- 1 bag（repeated DItemBag）
- 2 relogin bool
- 3 gameFlag int32
- 4 useInfo（repeated DItemUseInfo）
- 5 equipComm
- 7 qigongInfo
- 10 unionLoginInfo
- 12 petBattleInfo
- 13 activitys（repeated）
- 15 functionOpen
- 16 activityTimes（repeated）
- 17 goodsBuyRecord（repeated）
- 18 potionAutoHpPer int32
- 19 power int64
- 20 modulePower（repeated）
- 22 allTitleInfo
- 24 payInfo
- 25 carnival（repeated）
- 27 redPoint
- 28 currencies（repeated）
- 35 activityPreviewAwards（repeated）
- 36 dressSelect
- 37 firstLogin bool
- 38 closeFunctionCode（repeated int32）
- 39 connectedCenterServer bool
- 42 relationProtect bool
- 43 uWarAttrRecord bool
- 46 paidTransferFreeTimes int32
- 47 vigor int32
- 48 wuXun int64
- 49 booth
- 50 potionAutoMpPer int32
- 51 potionAutoPetHpPer int32
- 52 potionAutoPetMpPer int32
- 53 heroMissionCompleteGroup int32
- 54 transactionUseSellCount int32
- 55 firstRecharge bool
- 56 dailyCurrencies（repeated）
- 57 reviveExp int32
- 58 openedPushType（repeated int32）
- 59 demonTowerPassed bool
- 60 fundBuy（repeated）
- 61 openSetting（repeated int32）
- 62 valueSetting（repeated DIntKeyIntValue）
- 63 promptEvilBattle bool
- 64 married bool
- 65 weddingDone bool
- 66 waitReplayDivorce bool

该类 `IsInitialized => true`，字段均按 has-flag / repeated-list 条件写出，没有必填字段。因此空 30210 在 Protobuf 类层面是合法消息。客户端 `LoginMod.OnSCInitRoleDetailData` 会处理可选字段并最终设置 `IsInitRole=true`。这不代表空消息能初始化完整玩法数据，但不能再把“30210 空消息”直接等同于必然无法继续。

## 30209 的作用

`LoginMod.OnSCInitRoleBaseData` 收到 30209 后：
1. 若尚未处于状态 5，则调用 `GameState.EnterState(5)`。
2. 初始化服务器时间。
3. 若包含 Human，则调用 `HeroMod.InitRoleBaseData`。
4. 随后无条件访问 `Human.Id`、`Human.Name`、`Human.Level` 等字段。

因此 30209 必须携带 field 1 `human`，且至少要有有效的 id/name/level；只有空 30209 会导致角色初始化数据不完整。服务端 0.5.5 当前实现包含 Human 的基本字段，但没有经过真实客户端验证。

## 场景进入消息：SCRoleEnterScene (60001)

`SceneMod.RegisterProto` 明确注册：
- 60001 -> `OnSCRoleEnterScene`
- 60026 -> `AfterRoleEnter`
- 60044 -> `OnSCQuerySceneSubLine`
- 60100 -> `OnSCRefreshSubLineLoad`

收到 60001 后，`SceneMod.OnSCRoleEnterScene` 保存消息并调用 `OnLoadScene()`。该方法直接读取 `SceneRole.StageInfo.Sn`，然后执行 `ConfScene.Get(stageInfo.Sn)`：
- 若本地没有该 ConfScene，记录无效 SN 并返回。
- 若目标场景不是 INITIAL_SCENE 且本地场景资源未加载，则提示资源未加载并发送 `CSForceSwitchScene`。
- 若场景资源可用，则启动对应 Unity 场景加载。

`SCRoleEnterScene` 的 Protobuf 字段：
| 字段号 | 内容 | 类型 |
|---:|---|---|
| 1 | stageInfo | DStage |
| 2 | roles | DSceneRole |
| 3 | destPos | DVector3 |
| 4 | changeType | EChangeSceneType |
| 5 | sceneType | int32 |
| 6 | hostingServerMsg | bool |

`DStage` 字段：
| 字段号 | 内容 | 类型 |
|---:|---|---|
| 1 | id | int64 |
| 2 | sn | int32 |
| 3 | position | DVector3 |
| 4 | direction | DVector3 |
| 5 | lineNum | int32 |

## 主角出生数据是场景进入的关键

`ActorMgr.OnEnterScene` 在游戏状态 5 且 `SceneMod.SceneRole != null` 时创建 `ActorHero`，并调用：
`Hero.InitHeroData(SceneMod.Inst.SceneRole.Roles)`

`ActorHero.InitHeroData` 会读取 `DSceneRole.StageHumanData`，并调用：
`ActorFactory.ParseSceneRoleStruct(stageHumanData)`

`DSceneRoleStruct` 的 field 1 是 `DSceneObject Base`。主角初始化进一步使用 Base 对象；若 Base.Sn 为 0，会用 `HeroMod.CharacterSn` 补上。之后 `InitSceneRole` 根据 Base.Sn 查找本地 `ConfCharacter`，并尝试从角色配置获得模型/职业信息。

因此服务端不能只发送一个带 StageInfo 的空 60001。至少需要：
- StageInfo.Sn：必须对应客户端本地存在的 ConfScene。
- Roles：必须有主角 DSceneRole。
- DSceneRole.Position / Direction：供主角设置出生坐标与朝向。
- DSceneRole.StageHumanData：序列化的 DSceneRoleStruct。
- DSceneRoleStruct.Base：至少含主角 ID、角色 SN、名称、等级、方向、位置和 HUMAN 类型等可用数据；模型/外观信息可能还需要根据本地 ConfCharacter 和 HumanModel 数据补足。

## 60002 -> 60003 -> 60026 的后续链

场景加载完成后，`SceneMod.OnLoadSceneObject` 会调用 `OnCSSceneObjectsInView()`。它构造并发送：
- `CSSceneObjectsInView (60002)`
- field 1 `id` = `HeroMod.Inst.HumanID`

`ActorMgr` 注册 `SCSceneObjectEnterView (60003)`。处理器遍历其：
- field 1 repeated `DSceneRole`，逐个创建 HUMAN actor；
- field 2 repeated `DSceneUnit`，创建 NPC、怪物、采集物等对象。

`SceneMod` 注册 `SCAfterRoleEnter (60026)`。收到后设置 `IsAfterRoleEnter=true`，按加载类型调用场景入视逻辑，查询分线信息，并调用 `PatchHost.RoleReady()`。

这表明要让客户端从角色初始化继续到实际场景，至少还要实现 60001 的场景加载数据、60002 的请求处理、60003 的主角/场景对象回包，以及 60026 的进入完成通知。60003 的角色数据不能凭空构造：其 DSceneRole.StageHumanData 需要有效的 DSceneRoleStruct 序列化内容。

## 场景编号与资源的未决项

`config_ConfData` 的字符串区能看到 `INITIAL_SCENE` 和 `INITIAL_SCENE301` 邻近文本，提示初始场景很可能是 301；但该 SQLite TextAsset 当前由 SQLite 报告 malformed，尚未成功读取 conf_Param / conf_Scene 的实际行，也没有验证 `ConfScene.Get(301)` 是否存在及其 asset 名称。

因此 301 目前只是高价值候选，不应写入服务端作为已验证的正式值。必须先修复/恢复 ConfData 的行数据，或从本地资源索引中独立验证 ConfScene 301 与场景 bundle。

## 对服务端 0.5.5 的影响

0.5.5 已有：
- 30101 -> 30102
- 30201 -> 30202
- 30203 -> 30204
- 30207 -> 30208、30209、30210

0.5.5 尚无：
- 60001 SCRoleEnterScene
- 60002 CSSceneObjectsInView 的处理
- 60003 SCSceneObjectEnterView
- 60026 SCAfterRoleEnter

下一阶段优先级：
1. 从 ConfData /资源清单验证 INITIAL_SCENE 和 ConfScene 的场景资源。
2. 从客户端消息类进一步确认 DVector3、DSceneObject、DSceneRoleStruct 的最小字段序列化。
3. 生成与 30209 的 Human/Character 一致的 DSceneRoleStruct.StageHumanData。
4. 实现 60001、60002、60003、60026 的测试处理器。
5. 用单次客户端运行的服务端日志 + logcat 验证是否真正完成场景加载；不得把仅收到 60001 或发送 60003 宣称为进入游戏。

## 交付边界

当前没有创建新的 APK，也没有完成真实客户端场景测试。本报告是基于已下载的原始反编译 artifact 完成的协议分析记录。
