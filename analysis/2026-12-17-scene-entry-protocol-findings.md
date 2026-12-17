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


## 本轮从实际反编译源补充的精确字段与枚举

以下内容来自本轮解压的 artifact 17065253225 中对应类的 `WriteTo` 实现，而不是根据消息名称推测。

### DSceneRole

| 字段号 | 类型 | 用途 |
|---:|---|---|
| 1 | float | hp |
| 2 | float | xp |
| 3 | float | shield |
| 4 | DVector3 | position |
| 5 | bytes | stageHumanData（序列化后的 DSceneRoleStruct） |
| 6 | DMotion | motion |
| 7 | DQingGong | qingGong |
| 8 | float | hpRecoverSpeed |
| 9 | float | xpRecoverSpeed |
| 10 | float | speed |
| 11 | float | mp |
| 12 | DVector3 | direction |
| 13 | float | mountSpeed |

主角的关键是 field 5 必须是可被 `ActorFactory.ParseSceneRoleStruct` 成功解析的 Protobuf bytes；field 4/12 用于出生坐标和朝向。

### DSceneRoleStruct

| 字段号 | 类型 | 用途 |
|---:|---|---|
| 1 | DSceneObject | Base |
| 2 | int64 | teamId |
| 3 | DUnionSceneInfo | unionInfo |
| 5 | int32 | peculiarTitleLevel |
| 6 | DHumanModel | model |
| 7 | int32 | headFrame |
| 8 | int32 | headIcon |
| 9 | int64 | power |
| 10 | int32 | rewardOwnerSign |
| 13 | EPKMode | pkMode |
| 14 | int32 | evil |
| 16 | int32 | professionSn |
| 17 | repeated int64 | dropOwnerUnits |
| 18 | int32 | supplies |
| 21 | bool | signinLabel |
| 22 | int32 | privilegeLevel |
| 23 | int64 | monthCard |
| 24 | int32 | pkModeSelected |
| 25 | bool | isServerHosting |

### DSceneObject（DSceneRoleStruct.Base）

| 字段号 | 类型 | 用途 |
|---:|---|---|
| 1 | int64 | id |
| 2 | int32 | sn |
| 3 | string | name |
| 4 | DVector3 | direction |
| 5 | DVector3 | position |
| 6 | int32 | level |
| 7 | DMotion | motion |
| 8 | EWorldObjectType | sceneObjectType |
| 10 | float | hp |
| 11 | float | maxHp |
| 12 | int32 | faction |
| 13 | repeated DAura | aura |
| 14 | float | xp |
| 15 | float | maxXp |
| 16 | float | speed |
| 17 | float | shield |
| 18 | int64 | ownerId |
| 19 | DOwnerAbstract | owner |
| 20 | bool | inCombat |
| 21 | repeated DDynamicBlock | blocks |
| 22 | float | mp |
| 23 | float | maxMp |
| 24 | int32 | vigor |

`EWorldObjectType.HUMAN = 1`，可作为主角 Base.SceneObjectType 的枚举值。该值是代码中明确定义的枚举，不是服务端测试时臆造的常量。

### 场景变更类型

`EChangeSceneType.LOGIN = 1`。`SCRoleEnterScene.ChangeType` 可使用此枚举值表达登录进入场景；`NORMAL=0`。实际服务端选值仍需与当前登录路径运行验证。

### 60003 与 60026 的准确职责边界

- 60003 的 `SCSceneObjectEnterView` field 1 是 repeated `DSceneRole`，field 2 是 repeated `DSceneUnit`。ActorMgr 只遍历并创建其中的其他 HUMAN/NPC/怪物/采集物；主角本身由 Unity 场景进入回调 `ActorMgr.OnEnterScene` 从 60001 的 `SceneRole.Roles` 创建。
- 60026 的 `SCAfterRoleEnter` 可选字段：field 2 `inBoss` bool、field 3 `unionWar` DUnionWarInfo、field 4 repeated int32 `disableNavBlocks`。处理器会设置 `IsAfterRoleEnter=true`、调用分线查询和 `PatchHost.RoleReady()`。
- 因此最小单人测试阶段，60003 可以先返回空的合法消息（不表示完整场景内容）；但 60001 的主角 `Roles` 和其 `StageHumanData` 不能省略。60026 也应明确回包，才能触发后续 RoleReady 路径。

## ConfData 现状复核

已从 parsed-client-bundles artifact 17066020107 提取 `config_ConfData`，确认文件本身有 SQLite 3 header，大小 37,871,616 字节；但 Python SQLite 在读取 sqlite_master、quick_check 时均报 `database disk image is malformed`。直接字符串区可定位到 `INITIAL_SCENE`、`INITIAL_SCENE301`、`MAIN_SCENE301`，并且附近还出现大量场景 SN 301 相关资源名；这些只证明配置资源中包含相关参数名和场景相关文本，**不能证明 INITIAL_SCENE 的实际参数值等于 301**。

本轮不把 301 写死到服务端。需要先恢复 ConfData 的 SQLite 页/表，或从另一份完整客户端的配置资源和资源索引中交叉验证参数值及 ConfScene 301 的 asset 名称。


## 后续复核：INITIAL_SCENE 的实际参数值已定位

对 artifact 17066020107 提取的 `config_ConfData` 做原始页内容扫描后，定位到 `conf_Param` 表的文本数据片段。该表 schema 明确为 `conf_Param(sn TEXT PRIMARY KEY, value TEXT)`；原始记录区连续出现：
- `MAIN_SCENE301`
- `INITIAL_SCENE301`

结合该表的两列结构，`INITIAL_SCENE` 对应的 value 为字符串 `301`。因此本轮将 `INITIAL_SCENE=301` 从“仅候选”更正为“配置数据已确认”。

但数据库页结构仍被 SQLite 报告 malformed，暂时无法可靠执行 `SELECT * FROM conf_Scene WHERE sn=301`。`conf_Scene` 表结构已从数据库 schema 字符串恢复，字段包括 `asset`、`enterPoint`、`enterDirection`；数据区能找到多个资源名（例如 `Scene_01_HYC_Final`、`Scene_06_MHSD_Final`、`Scene_05_SWZZ_Final`、`Scene_04_LBS_Final`、`Scene_03_TYS_Final`、`Scene_02_QY_Final`），但目前无法把其中某个资源名可靠地绑定到 SN=301，也无法可靠解出 301 的出生点和方向。不要把这些资源名直接写入 60001。

## 服务端 0.5.6 编译状态

- 代码提交：`ffb80f17c05170ecf01802dc6a45dfcc601bf437`（60002 处理器）
- 版本提交：`b1f814d559d5ab1723f34b13f029cecadd614a55`（0.5.6 / versionCode 39）
- GitHub Actions run `49976673030`：`success`
- Release: `testserver-v0.5.6`，APK `zx-test-server-app-0.5.6.apk`
- 下载地址：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.6/zx-test-server-app-0.5.6.apk`

注意：0.5.6 的编译通过不等于游戏进入场景。当前仍没有 60001 的发送实现，也没有 DVector3 的字段定义和可验证的主角 StageHumanData。


## AOT 结构补充：DVector3 已从 ARM64 dump.cs 恢复

本轮重新下载并检查 artifact `17069961919`（`original-arm64-initallmsgtype-trace`），其中包含该 ARM64 客户端的 `il2cpp/dump.cs` 与 `il2cpp/il2cpp.h`。

`GOEGame.Message.DVector3` 是值类型 `struct`，TypeDefIndex 10743，字段布局：
- `hasX: bool`，`x_: float`
- `hasY: bool`，`y_: float`
- `hasZ: bool`，`z_: float`
- `memoizedSerializedSize: int`

公开属性为 `X/Y/Z: float`。AOT dump 给出：
- `WriteTo(ICodedOutputStream)` RVA `0x1487EF8`
- `MergeFrom(ICodedInputStream)` RVA `0x1488250`

因此 DVector3 的数据结构已确认是三个 float 分量；但 dump.cs 不包含 WriteTo 的具体 protobuf field tag，当前尚不能把字段号 1/2/3 当成已经反汇编验证的事实。下一步应从对应版本的 `libil2cpp.so` 对 RVA 0x1487EF8 做反汇编，确认 X/Y/Z 的 field number 和 wire type。


## 进一步提取：河阳城场景资源与出生坐标候选

从 `conf_Scene` 原始数据区定位到名为“河阳城”和“河阳城副本”的记录片段，两者均指向：
- scene asset: `Scene_01_HYC_Final`
- navmesh: `navmesh_Scene_01_HYC_Final.bytes`
- wall: `Scene_01_HYC_Wall.prefab`

对应记录中可读出一组相同的进入坐标：
- X = 764.984375
- Y = 51.3000488
- Z = 765.5

以及一组复活坐标约为：
- X = 764.9865
- Y = 51.51384
- Z = 764.9911

由于 SQLite 页损坏，仍不能通过正式 SQL 查询把“河阳城”记录的主键直接与 SN=301 对照。由于 `INITIAL_SCENE=301`、`MAIN_SCENE=301` 均已定位，且河阳城记录指向 `Scene_01_HYC_Final`，0.5.7 将此作为单人测试场景候选配置使用；这属于基于配置关联的实现假设，不是已完成数据库主键校验的事实。

## 服务端 0.5.7 场景入口实现

0.5.7 增量：
- 在 30207 角色登录成功后，按顺序发送 30208、30209、30210，然后发送 60001。
- 60001 携带 StageInfo.Sn=301、主角 DSceneRole，以及序列化的 DSceneRoleStruct / DSceneObject。
- DSceneObject 的 Base.Sn 有意省略为 0，让客户端 `ActorHero.InitHeroData` 按代码逻辑回填 `HeroMod.CharacterSn`，避免场景角色 SN 与 30209 Human.CharacterSn 不一致。
- 60002 仍由服务端回空 60003，随后回 60026。
- DVector3 AOT 结构已确认包含 X/Y/Z 三个 float；其 protobuf tag 暂按字段 1/2/3 编码，尚未对 WriteTo RVA 做机器码反汇编确认。
- 角色出生方向暂用 (0,0,1) 测试值，仍需客户端运行验证。

构建：
- 代码提交 `8b059dd8ba18bcce562bff89a3233b9a49719252`
- 版本提交 `6f54c078027a6723dc00ed5bdb7e0a1bd7ca6294`
- 版本名 `0.5.7` / versionCode `40`
- Actions run `49977630859`：构建排队中（以最终 run 结果为准）。

## 交付与验证边界

0.5.6 APK 已构建成功，但没有 60001。0.5.7 才首次加入 60001 场景入口数据。即使 0.5.7 编译成功，也只证明 APK 可构建；仍需真实客户端验证 ConfScene.Get(301)、场景资源加载、角色模型加载及 60002/60003/60026 链路。未完成这些验证前，不称为“已经进入游戏”。


### 0.5.7 首次编译失败与修复记录

- 首次 0.5.7 构建 run `49977630859` 在 Kotlin 编译阶段失败：`DSceneRole.Position` 是嵌套 DVector3 消息，误用了 `float32(4, spawn)`。
- 已修正为 `bytes(4, spawn)`，修复提交 `360ec92c2b98dfc24ace4b0bc5f0292d7fa86837`。
- 修复后的构建 run `49977799974` 已启动，等待 Kotlin 编译和 APK 发布结果。


### 0.5.7 修复后构建结果

- 修复后 Actions run `49977799974`：`success`
- 代码构建提交：`360ec92c2b98dfc24ace4b0bc5f0292d7fa86837`
- APK 已发布：`zx-test-server-app-0.5.7.apk`
- 文件大小：898,550 bytes
- Release: `https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.7`
- APK: `https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.7/zx-test-server-app-0.5.7.apk`

这表示 Android/Kotlin 编译和 APK 发布成功；不表示真实客户端已成功加载 301 场景或显示主角。运行时验证仍是下一关。


## 0.5.7 角色 SN / 模型配置核查（新增）

本轮检查 0.5.7 当前服务端代码与客户端 ARM64 AOT dump：

- 服务端测试常量 `TEST_ROLE_SN = 1001`，同时被用于角色查询、角色创建响应和 30209 的 Human.CharacterSn。
- AOT dump 确认客户端存在 `ConfCharacter` 配置类，其配置表名为 `conf_Character`，字段包含 `sn`、`classSN`、`sex`、`chooseSN`、`modelSN` 等；`ConfCharacter.Get(int)` 用于按 SN 查找。
- `HeroMod.InitRoleBaseData` 在收到 Human.CharacterSn 后调用 `ConfCharacter.Get`。若返回 null，客户端会记录“无效的SN”错误，且不会设置角色的 ModelSn、Sex、ClassSn。
- `ActorHuman.InitSceneRole` 再次按场景对象 SN 调用 `ConfCharacter.Get`；仅在配置存在时才设置 ModelConf、Sex、ClassSn。因此 1001 是否存在，直接影响主角模型初始化。
- 当前恢复的 `config_ConfData` 虽包含 `conf_Character` 的建表 SQL，但 SQLite B-tree 页指针/页结构异常，无法可靠查询该表的实际记录；本轮没有找到足够证据证明 SN=1001 有效，也没有依据擅自替换为其他编号。

结论：**0.5.7 的角色 SN=1001 是未验证测试值，不是已确认的客户端有效角色 SN。** 这是当前静态分析中优先级最高的角色初始化风险之一，但代码路径显示无效 SN 会先产生配置缺失/模型数据缺失，不应直接夸大为必然崩溃。下一步需要从同版本完整客户端配置表恢复一条 `canCreate` 为真的角色记录，并同步校正 30202、30204、30209 与 60001 的角色/职业字段。


## 配置库原始页进一步检查：conf_Character 记录仍不可安全恢复

本轮对 `config_ConfData` 做了原始 SQLite 页头检查，而不只依赖 SQLite 查询报错：

- 文件头标记为 SQLite 3，页大小字段为 4096，文件长度 37,871,616 bytes（对应 9,246 个 4096-byte 页）。
- `conf_Character` 的 CREATE TABLE SQL 可从原始字节区读出，字段顺序与 AOT `ConfCharacter` 类型一致；其中明确有 `sn`、`classSN`、`canCreate`、`sex`、`chooseSN`、`modelSN`、`CreateModelSN` 等列。
- 但 sqlite_master 根页的 B-tree 指针/子页关系无法按标准 SQLite 页结构可靠遍历：页 1 的内页子指针解析会落到文件页数范围之外。故不能将原始字节中偶然出现的 `1001` 或其他 SN 数字认作 `conf_Character.sn` 的记录。
- 这也解释了为什么 `sqlite3` 的 `integrity_check`、`sqlite_master` 和普通 SELECT 均失败。当前没有证据证明数据库只是缺少索引或单个记录损坏，不能通过猜测页偏移恢复角色表。

因此继续保持结论：`TEST_ROLE_SN=1001` 尚未证实有效；不改成未经证实的 SN，也不发布基于猜测的 APK。要取得有效角色记录，需获得同版本可正常解析的 `config_ConfData` 或完整客户端导出的 `conf_Character` 表数据。`DVector3.WriteTo` 的 protobuf tag 同样仍需原始 ARM64 `libil2cpp.so` 才能按 RVA 0x1487EF8 进行机器码确认。

## 关键突破：恢复到可正常查询的原始 ConfData SQLite（角色与场景配置已实证）

本轮重新检查 GitHub Actions artifact 17066791692（parsed-unity-client-script-bundles）。此前使用的是 config_ConfData_decoded-view，它虽然以 SQLite header 开头，但页结构损坏；本次发现同一归档中的 exports/config_ConfData_raw-script.bin 是可正常读取的原始 SQLite 数据库：PRAGMA integrity_check 返回 ok。此前“配置库无法恢复”的判断仅适用于 decoded-view 文件，不适用于 raw-script 文件，现予以更正。

### conf_Character：有效可创建角色编号

查询 conf_Character 得到 10 条记录，其中 canCreate=1 的记录恰好为：

| sn | classSN | canCreate | sex | chooseSN | modelSN | classstr |
|---:|---:|---:|---:|---:|---:|---|
| 1 | 0 | 1 | 1 | 101031 | 101001 | blade |
| 2 | 0 | 1 | 0 | 101032 | 101002 | blade |

其余 SN 3–10 的 canCreate=0，对应具体职业角色配置，不应作为新建角色选择项。故 0.5.7 的 TEST_ROLE_SN=1001 确认错误；服务端至少应选用 SN=1（男性）或 SN=2（女性）。角色创建测试建议先统一使用 SN=1，并在 30202、30204、30209、60001 中保持一致。classSN=0 是该两条可创建记录的真实配置值；DSceneRoleStruct.professionSn 与客户端 Human 其他职业字段仍应依据对应协议类型继续核对，不应简单将职业字符串/模型编号混为一谈。

### conf_Scene：301 场景映射和出生点已实证

直接执行 SELECT * FROM conf_Scene WHERE sn=301，得到：
- name：河阳城
- asset：Scene_01_HYC_Final
- navMeshData：navmesh_Scene_01_HYC_Final.bytes
- wallData：Scene_01_HYC_Wall.prefab
- enterDirection：0
- enterPoint BLOB 解码（little-endian float32）：(1188.5, 51.300048828125, 1155.0)
- revivePoint BLOB 解码：(1194.4169921875, 51.30548858642578, 1097.6209716796875)

这纠正了 0.5.7 之前采用的 (764.984375, 51.3000488, 765.5) 候选出生坐标：该坐标并非 conf_Scene.sn=301 的 enterPoint。后续 60001 的 StageInfo.Position、DSceneRole.Position 和 DSceneObject.Position 应统一改用上述已确认的 enterPoint；方向应进一步确认 enterDirection=0 在客户端中的角度/枚举解释，暂不自行换算成方向向量。

### conf_Param：初始场景再次确认

原始 SQLite 查询确认 INITIAL_SCENE=301、MAIN_SCENE=301；角色选择/创建场景参数分别为 CHOOSEROLE_SCENE=Scene_001_CX_Final 和 CREATEROLE_SCENE1=Scene_001_CX_Final。

### 对 0.5.7 的影响

- 必须将测试角色 SN 从 1001 修正为真实可创建的 1（或 2）；建议先用 1。
- 必须将 301 场景出生坐标从旧候选值修正为 (1188.5, 51.300048828125, 1155.0)。
- ConfScene.Get(301) 与 asset Scene_01_HYC_Final 的映射已从有效 SQLite 查询直接确认，不再是候选关联。
- 本轮只完成配置恢复和证据记录，尚未修改服务端常量、尚未构建新 APK，也未进行真实客户端运行测试。
## 0.5.8 修正已提交并触发构建

基于上面的有效 raw-script SQLite 查询，本轮已修改服务端测试代码：
- TEST_ROLE_SN 从无效/未证实的 1001 改为 conf_Character 中 canCreate=1 的男性角色 SN=1。
- 场景 301 的统一出生坐标改为 enterPoint=(1188.5, 51.300048828125, 1155.0)。该 spawn 对象同时用于 StageInfo.Position、DSceneRole.Position、DSceneObject.Position，避免三处位置不一致。
- DVector3 的 protobuf 字段号 1/2/3 仍是基于 AOT 属性顺序的推断；enterDirection=0 的方向转换也未臆测更改。TEST_PROFESSION=1 暂时保留，待 Human / DSceneRoleStruct 对应字段与配置映射进一步核实。

版本更新为 0.5.8 / versionCode 41。代码提交：434c94e63dee058b01d986d2157d43514c91586b；版本提交：9e8037810dc3a1eeba73287718c908678ebe8095。

GitHub Actions 自动构建已触发：
- run 49978950895：由服务端代码变更触发，checkout 阶段仍在运行；
- run 49978957056：由版本号变更触发，Gradle setup 阶段运行中。

由于两次连续 push 触发了两个工作流，最终只以版本提交 9e8037810dc3a1eeba73287718c908678ebe8095 对应的 run 49978957056 的 APK 版本为 0.5.8。构建尚未结束，本报告不宣称 APK 已发布或客户端已运行通过。
## 0.5.9 职业编号纠正：DCharacter.Profession / DHuman.Profession 不是 classSN

继续沿着客户端实际调用链检查后，确认 0.5.8 的 TEST_PROFESSION=1 仍不合适。协议反编译源码显示：
- DCharacter.Profession 是 DCharacter 的 field 4；SCCharacterQuery 的 field 1 是 repeated DCharacter。
- DHuman.Profession 同样是 field 4；HeroMod.InitRoleBaseData 将它赋给 HeroMod.ProfessionSn，并立即调用 ConfTransJob.Get(ProfessionSn)。
- DSceneRoleStruct.ProfessionSn 是场景角色结构中的职业编号；ActorHuman.SetProfessionSn 同样调用 ConfTransJob.Get(professionSn)。因此这些职业字段应使用 conf_TransJob.sn，而不是 conf_Character.classSN。

有效 ConfData 中 conf_Character.sn=1 的 transJob BLOB 解码为 3 个职业 SN：[1001, 1102, 1103]。客户端 UI_CreateCharacter.OnRefreshTrans 明确按 conf.transJob 数组创建选项，并默认 SelectByIndex(0)，也就是第一个职业 1001。conf_TransJob 中 sn=1001 的记录存在，basicJob=1、transNum=1、camp=0。因此新建 SN=1 角色后，首选职业应为 1001；这比 1 更符合客户端的角色创建默认路径。

已将服务端 TEST_PROFESSION 从 1 改为 1001。此常量同时用于 SCCharacterQuery 的 DCharacter field4、SCCharacterCreate 的 DCharacter field4、SCInitRoleBaseData 的 DHuman field4，以及 SCRoleEnterScene 的 DSceneRoleStruct.ProfessionSn。角色 SN 仍为 1，模型/性别由 conf_Character.sn=1 解析。

版本更新为 0.5.9 / versionCode 42。提交：fb8d3aeda8cef0cfccfb033553a377c054429145（职业修正）、506573f111c1f20d4b477f55d11311cc3169eb93（版本号）、781d7461cbcc191613c1aa17aaebc327bbe9961a（触发最终构建）。最终构建 run 49979355679，目标 head SHA 506573f111c1f20d4b477f55d11311cc3169eb93；当前仍在运行。

注意：这次职业值 1001 是由角色配置 transJob[0] 与客户端默认选项逻辑共同支持的强证据，但尚未在真实客户端运行中验证服务端返回后最终人物模型/职业 UI 表现。

## 0.5.9 构建发布完成与场景握手代码复核

### 构建与发布结果

- Actions run：49979355679，目标提交 `506573f111c1f20d4b477f55d11311cc3169eb93`，结论 `success`。
- APK 签名构建、版本文件名处理、私有 Release 上传均成功；Actions artifact 因仓库配额耗尽跳过，不影响 Release APK。
- Release：`testserver-v0.5.9`。
- APK：`zx-test-server-app-0.5.9.apk`，898,526 bytes。
- SHA-256：`cf62bce88b29bc2294928cc397e640d100277b7f817c1bbf2cffa13e823f01a5`。
- 下载地址：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.9/zx-test-server-app-0.5.9.apk`。

该结果只验证构建、签名与发布，不等于真实客户端登录或进入游戏成功。

### 60003 空响应是否会阻止主角创建：静态调用链核对

复核当前客户端反编译代码：
- `ActorMgr.OnEnterScene` 在 GameState 5 且 `SceneMod.SceneRole != null` 时，直接创建 `ActorHero`，并调用 `Hero.InitHeroData(SceneMod.Inst.SceneRole.Roles)`、`Hero.Create()` 和 `GOERoot.Scene.SetHero`。因此主角对象来自 60001 的 `SCRoleEnterScene.Roles`，不是必须依赖 60003 再创建一次。
- `ActorMgr.OnSCSceneObjectEnter`（60003）只遍历 `RolesList` 和 `UnitsList` 创建其他可见角色/NPC/怪物/采集物；列表为空时不会创建额外对象，但不会撤销已由 OnEnterScene 创建的主角。
- `SceneMod.AfterRoleEnter`（60026）设置 `IsAfterRoleEnter=true`，按 loadingType 触发场景可见逻辑，随后请求子线路信息并调用 `PatchHost.RoleReady()`。

所以当前 60003 空消息在“仅让本地测试角色出现”的最小链路上有代码依据，不能单独认定为阻塞点；它的明确限制是不会生成其他玩家/NPC/怪物等场景对象。

### 60026 后仍未实现的后续消息

客户端 `SceneMod.AfterRoleEnter` 会调用 `OnCSQuerySubLineLoad()`，发送 `CSQuerySubLineLoad`；而当前服务端 `GameTcpProtocolServer.handle` 只处理 30101、30201、30203、30207、60002，其他消息仅记录“暂未实现”。另外，SceneMod 也注册了 60044（`SCQuerySceneSubLine`）与 60100（`SCRefreshSubLineLoad`）响应。

这意味着 0.5.9 的场景入口后续子线路/线路状态同步尚未闭环。它是否影响基础单人场景停留，需结合对应消息的客户端调用条件和实机日志验证；目前不应为了补齐而猜测 Protobuf 字段。下一步优先从协议源码定位 `CSQuerySubLineLoad`、`SCQuerySceneSubLine`、`SCRefreshSubLineLoad` 的字段定义及客户端消费条件，再决定最小合法响应。

### 当前阻塞/风险清单

1. `DVector3` X/Y/Z 的 protobuf field tag 1/2/3 仍是属性顺序推断，尚未对同版本 ARM64 `libil2cpp.so` 的 `WriteTo` 做机器码确认。
2. 60026 后的子线路请求（CSQuerySubLineLoad）未处理，60044/60100 也未响应。
3. 尚无真实客户端运行日志，无法证明 30208/30209/30210 后客户端接受 60001、成功加载 Scene_01_HYC_Final、显示主角。
4. 60003 返回空列表仅适用于最小单人测试，不包含任何场景 NPC/怪物/其他角色。

本次只更新分析记录，没有对已发布的 0.5.9 APK 作未经验证的代码改动，也没有生成猜测性的 0.5.10。


## 0.5.10：补齐客户端子线路握手（构建中）

根据反编译协议源码，本轮确认并实现了两个客户端主动请求：

- `CSQuerySceneSubLine`，消息 ID 60043：请求字段为 sceneSn=1、page=2、pageSize=3。服务端回 `SCQuerySceneSubLine`（60044），字段为 sceneSn=1、subLine repeated=2、lineCount=3、page=4。测试响应固定返回 sceneSn=301、单条线路摘要、lineCount=1、page=0。
- `CSQuerySubLineLoad`，消息 ID 60099：客户端消息没有任何字段（WriteTo 为空）。服务端回 `SCRefreshSubLineLoad`（60100），field 1 为 DSceneSummary。
- `DSceneSummary` 字段已从客户端源码确认：lineNum=1、load=2（枚举 ESceneLoad.LIGHT_LOAD=1）、isPkLine=3。测试响应设置 lineNum=1、load=1、isPkLine 默认 false。该线路号与 60001 的 StageInfo.LineNum=1 保持一致。

上述消息号、字段号、枚举值均来自协议类的 WriteTo/MergeFrom 实现，不是按字段顺序猜测。服务端代码已更新：
- TCP 协议实现提交：`fa59c61ed47bc43a83feabf674f1d59cd1fb7607`
- 版本号提交：`2fca906dd38f6a7b17abfb8b28b8dcf2cc53c419`
- versionName：`0.5.10`；versionCode：`43`
- 对应 Actions run：`49979854408`，当前 queued；另一个只包含协议代码、未包含版本号更新的 run `49979845057` 不作为最终 0.5.10 构建依据。

本次更新已 fetch 回读确认 GitHub 文件 SHA。等待 versionCode 43 / versionName 0.5.10 对应的 Actions run 完成后，再核对 Release 资产和 APK SHA-256。当前尚未发布 0.5.10，也没有声称客户端已实机进入场景。
