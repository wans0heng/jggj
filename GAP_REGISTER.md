# Android 服务端移植缺口总清单

最后更新：2026-12-21（GAP-020 完整装备属性 TSV 已通过CI与APK ZIP验收）
- **2026-12-20 商店购买重启持久化回归**：新增 SQLite 关闭并重新打开后的购买恢复测试，核对货币余额、库存和限购账本一致；重启后重复购买必须仍被限购拒绝，不能重复扣款或发货。

分支：`server-0.5.17-protocol-repair`

## 维护规则

- 缺口编号一经分配永久保留，不因重排或拆分而复用。
- 每轮开始核对本清单；每轮结束更新状态、证据和新增项。
- 只有代码提交、自动化测试通过且所需端到端验证完成，才允许关闭缺口。CI 通过不等于真机验收。
- “部分完成”不计为关闭；“待验证”不能写成已完成。
- 源码证据必须标明原始 C# 文件/方法；Kotlin 对应路径也必须列出。
- 历史报告、转换台账与本清单冲突时，先重新检查源码和当前分支代码，再修正清单并保留更正记录。

## 状态定义

- **未完成**：缺少实现或覆盖范围不足。
- **进行中**：已有实现，仍在补齐。
- **待验证**：代码已提交，缺少对应测试或真机证据。
- **已关闭**：代码、回归测试及必要的端到端验收均有证据。
- **暂缓**：有明确原因，仍保留追踪。

## 总览

| 编号 | 缺口 | 当前状态 | 优先级 |
|---|---|---|---|
| GAP-001 | 角色进入世界完整初始化/参考包重放 | 进行中 | P0 |
| GAP-002 | 原版客户端 HTTP 登录→选区→TCP 身份链路真机闭环 | 待验证 | P0 |
| GAP-003 | 角色数据持久化与重启恢复完整性 | 进行中 | P0 |
| GAP-004 | 多场景、出生点、实体刷新与切场景 | 未完成 | P0 |
| GAP-005 | 移动协议完整语义与服务端校验 | 进行中 | P1 |
| GAP-006 | 战斗伤害、技能效果、死亡/复活全量规则（场景级共享怪物状态） | 进行中 | P1 |
| GAP-007 | 怪物真实掉落与奖励配置链 | 未完成 | P1 |
| GAP-008 | 任务系统全量数据与所有目标触发类型 | 进行中 | P1 |
| GAP-009 | 装备/物品完整属性、使用效果及状态同步 | 进行中 | P1 |
| GAP-010 | 击杀奖励链：图鉴、日常活跃、奖励/经验细节 | 未完成 | P1 |
| GAP-011 | 协议显式业务 handler 覆盖及通用映射边界 | 进行中 | P1 |
| GAP-012 | AdminTool 远程管理 API | 未完成 | P2 |
| GAP-013 | 好友、邮件、帮会、宠物、交易、充值、婚姻等玩法域 | 未完成 | P2 |
| GAP-014 | MessageBase/ICodedStreams 等公共协议抽象层 | 未完成 | P2 |
| GAP-015 | 双客户端同屏、场景级共享怪物状态及重连专项验收 | 待验证 | P1 |
| GAP-016 | 跨设备网络连接与部署配置 | 暂缓 | P2 |
| GAP-017 | 真实客户端安装、登录、选区、建角、进场景端到端验收 | 待验证 | P0 |
| GAP-018 | 原始 ZxGame 逐文件迁移覆盖清册 | 进行中 | P1 |
| GAP-019 | TCP 会话待处理掉落跨角色/断线隔离 | 已关闭（CI） | P1 |\n| GAP-020 | 完整装备属性 TSV 打包与运行时回退资源验收 | 已关闭（CI + APK ZIP验收） | P1 |\n| GAP-021 | 普通场景线路切换与副本实例系统 | 未实现（原版C#仅有配置；没有完整切线/副本场景实例运行时） | P0 |
| GAP-022 | 物品配置可选完整表缺失时的功能表回退 | 待真机（CI与正式APK内资源验收通过） | P0 |


- **2026-12-20 服务端商店事务回归补强**：新增 SQLite 集成测试覆盖 30361 底层购买事务：成功时扣币/发货/限购计数一致；余额不足、背包堆叠上限和单商品限购超限均不得扣币或发货；限购账本写入触发数据库异常时，必须回滚此前货币与背包变更。该测试只验证服务端持久化原子性，不代表客户端验收或完整商店功能关闭。

- **2026-12-20 商店并发限购回归**：增加双线程同时购买同一限购商品的数据库测试；限购为 1 时必须恰好一次成功、一次以限购拒绝，货币仅扣一次、物品仅发一份、账本只记一次。覆盖服务端事务竞争，不代表客户端兼容验收。

### GAP-022 — 物品配置可选完整表缺失时的功能表回退
- **C#依据**：`ZxGame/Item.cs`、`ZxGame/GameConf.cs` 的物品配置读取与属性使用。
- **Kotlin对应**：`ItemRecoveryCatalog.kt::readCompressedAsset/loadConfigs`，`GameTcpProtocolServer.kt::start`。
- **现状（2026-12-21）**：设备日志显示 `data/items_full.tsv.gz.b64` 不存在。仓库确实没有该可选完整表，但有 `data/items_functional.tsv.gz.b64`（2991条功能物品投影）。根因已定位：`readCompressedAsset` 将 `FileNotFoundException` 包装成 `IllegalStateException`，导致 `loadConfigs` 的缺失文件回退分支无法捕获。修复为原样重抛缺失文件异常；其他 Base64/GZIP/解析错误仍然失败，不静默降级。新增缺失资源异常回归测试，并将 APK 版本提升至 0.5.45/code 97，同时启动日志打印构建版本以识别设备实际安装包。
- **状态**：功能资源已从用户补充文件重新压缩并提交到目标分支；源数据逐字段核验通过，当前等待新CI与APK ZIP验收；尚未完成设备真实启动验收。
- **验收**：单测证明缺少可选 `items_full` 时保留 `FileNotFoundException`；完整 CI 和 APK 构建通过；设备日志显示 0.5.45(97)，TCP 服务启动成功。

## 缺口明细

### GAP-001 — 角色进入世界完整初始化/参考包重放
- **C#依据**：`ZxGame/Login.cs`，角色登录/进入世界、30210 初始化及 `s2cRef` 参考包序列。
- **Kotlin对应**：`GameTcpProtocolServer.kt`、`GameDatabase.kt`、各协议消息类。
- **现状**：30208/30209/30210及场景初始化已有部分实现；旧版登录流程中参考包序列和角色身份替换尚未完整等价。
- **验收**：逐包对照原始客户端消费者、字段presence和顺序；客户端进入世界后无缺失初始化请求。

### GAP-002 — 原版客户端 HTTP 登录→选区→TCP 身份链路
- **C#依据**：`ZxGame/GatewayHost.cs`、`ZxGateway` 登录/roleList、`ZxGame/Login.cs`。
- **Kotlin对应**：`RegistrationWeb.kt`、`WebAccountAuth.kt`、`ClientGatewayProtocol.kt`、`GameTcpProtocolServer.kt`。
- **现状**：本机 guest GET 登录、roleList 和 TCP 账号绑定已有实现；客户端补丁目前没有已证实的密码POST桥接，当前测试模式也不依赖密码。尚未确认原版客户端实际命中本机网关并解析响应。
- **验收**：原版客户端真实发起HTTP请求，正确收到区服/UID，随后连接19012并进入角色流程；不能只以接口单测关闭。

### GAP-003 — 角色数据持久化与重启恢复
- **C#依据**：`ZxGame/RoleDb.cs` 的角色保存/读取、背包、装备、任务、位置、技能及角色属性相关方法。
- **Kotlin对应**：`GameDatabase.kt`、`GameTcpProtocolServer.kt`、各 Catalog。
- **现状**：已有账号/角色、背包、装备、货币、任务、技能、位置等存储。已转换 role_shop_limit 与 server_data CRUD（DB v16）。C# RoleDb.SaveProgress 已转换为 REAL 类型 xp/hp/mp（DB v17），登录恢复、经验奖励与断线存档已接线。C# RoleDb.LoadBag/SaveBag 本轮进一步对齐：DB v18 将 role_inventory 改为 `PRIMARY KEY(role_id,item_id)`，移除会错误合并同 SN 物品的唯一约束；新增事务式 replaceInventory 全量快照替换，保留 item_id、sn、num、bag_type，并兼容 Kotlin 的 page_id/quality 扩展字段。旧版本已把小数XP转成整数的部分无法从历史数据库恢复。仍未关闭：商店购买与限购查询已按 Shop.cs 接入 30361/30381：加载原始 conf_ShopGoods.tsv（444行）和 conf_Item.tsv 堆叠上限，30362返回购买结果、30363同步限购；SQLite 单事务扣币/发物品/更新限购账本。replaceShopLimits 输入校验也已补齐。尚缺原版客户端实测、购买事务集成测试；C#购买handler虽读取bind配置列，但当前HandleShopBuy/GiveItem调用链并未使用该字段。背包增减/堆叠协议、装备/任务完整恢复和端到端重启验收仍待核对。
- **本轮源码复核补充**：重新读取用户上传的 `源码.zip`，对照 `ZxGame/State.cs::LoadPlayerState/SavePlayerState`、`ZxGame/RoleDb.cs::LoadCurrency/LoadBag` 与 `ZxGame/Login.cs::SyncFullState`。确认原版新角色缺少货币记录时补入铜钱1103=100000、银元宝1101=100000；仅当货币账本为空且背包为空时发放狗皮膏药203479×5。Kotlin 原先错误发放粗制小黄丹203480×1，且没有按源逻辑初始化两种货币。本轮已修正 `GameDatabase.ensureStarterInventory` 并新增 `StarterStateParityTest`；提交后等待CI，不能提前标记验证通过。登录流程当前确实发送普通背包、已装备物品、装备槽快照、货币快照和32902技能快照；商店限购虽有数据库读写接口，但登录/购买协议闭环仍未核验。
- **验收**：逐字段映射表 + 写入/断线/进程重启后恢复测试；检查旧连接不能覆盖新会话数据。

### GAP-004 — 多场景、出生点、实体刷新与切场景
- **C#依据**：`ZxGame/Scene.cs`、`SpawnData.cs`、`GameConf.cs`。
- **Kotlin对应**：`GameTcpProtocolServer.kt`、`ResourceCatalog.kt`、场景数据 assets。
- **现状（2026-12-20复核）**：301–306 六个场景的全量怪物刷新表均已进入 Android assets；场景加载器按 manifest 校验完整行数，期望数量分别为465、458、522、435、383、425（合计2688）。`SceneMonsterSpawnAssetTest`覆盖六场景资产结构、唯一spawn ID及关键数值。最近旧测试预期已修正，CI run 50568146443 success。仍需持续核验进场切换、实体创建、视野广播和运行时重生的场景级闭环，不能仅凭资源测试关闭GAP-004。
- **验收**：加载多个场景配置，切场景后实体、玩家位置、视野、AI和重生正确。

### GAP-005 — 移动协议完整语义
- **C#依据**：`ZxGame/MoveState.cs`、`Scene.cs`。
- **Kotlin对应**：`MoveSyncProtocol.kt`、`ScenePeerProtocol.kt`、`GameTcpProtocolServer.kt`。
- **现状**：位置/方向/移动输入/停止和同屏同步已有部分实现；完整状态机、边界、服务端权威校验与特殊移动行为尚未逐项验收。
- **验收**：按原始方法和客户端请求类型逐项回归，包含异常速度/坐标和场景边界。

### GAP-006 — 战斗伤害、技能效果、死亡/复活规则
- **C#依据**：`ZxGame/Combat.cs`、`Scene.cs`、`Equip.cs`、`GameConf.cs`。
- **Kotlin对应**：`GameTcpProtocolServer.kt`、`MagicCatalog.kt`、`MagicCostCatalog.kt`、`EquipmentAttributeCatalog.kt`。
- **现状**：基础施法、每TCP会话独立的怪物HP/死亡/重生/AI、部分技能攻击、玩家受伤/死亡/复活已有实现。原版 C# 注释与实际伤害语句存在差异；当前配置防御映射属于额外配置驱动实现，不得误称为原版实际公式。技能效果、职业/状态修正、完整装备攻防仍未验收。
- **验收**：按 C# 执行代码而非注释建立公式对照；每类技能、怪物攻击、死亡/复活分别测试。

### GAP-007 — 怪物真实掉落与奖励配置链
- **产品目标（按用户 2026-12-20 确认）**：掉落归击杀者所在队伍共享；非队伍玩家无权看见、拾取或领取该队伍掉落。单人击杀的掉落仅归该玩家。掉落归属/可见权限必须服务端校验，不能只依赖客户端隐藏。
- **分配规则待实现前细化**：当前先定义“仅队伍成员可访问”，不擅自决定队内自由拾取、队长分配、轮流拾取或每人独立奖励。需要等组队协议和队伍持久化/在线成员关系接入后确定。
- **C#依据**：`Combat.cs::GrantKillRewards`、`BoxPrize.cs`、`GameConf.cs`、怪物/奖励配置表。
- **Kotlin对应**：`GameTcpProtocolServer.kt`、`GameDatabase.kt`、掉落配置 Catalog（待实现）。
- **现状**：Kotlin仍有按怪物等级发药的简化掉落；C# Combat.cs 中真实怪物掉落链存在 TODO 证据；`BoxPrize.cs` 的奖励组处理不能直接等同怪物掉落，且 `RandBestRow` 选择最大 `baseWeight`，不是权重随机。当前仓库尚缺已验证的 Creature.drop/Award/AwardRand 等价数据。
- **验收**：先找到实际引用链和完整原始配置，再实现相同选择语义；禁止凭表名猜测随机算法。

### GAP-008 — 任务全量数据与目标触发类型
- **C#依据**：`Quest.cs`、`QuestData.cs`、`QuestChain.cs`、`Combat.cs`。
- **Kotlin对应**：`QuestCatalog.kt`、`GameTcpProtocolServer.kt`、`GameDatabase.kt`。
- **现状**：完整 quests/rewards 配置资源和部分任务流程已接入；历史检查记录 392 条任务、659 条奖励。击杀任务进行中状态保护已补；NPC对话/提交/延迟完成时序有实现。所有 GoalType、所有 NPC/场景触发入口、完整主支线链仍未全量验收。
- **验收**：统计原始表记录与导入记录一致；逐个 GoalType 建立调用来源和测试，不以配置已加载代表逻辑完成。

### GAP-009 — 装备/物品完整属性及使用效果
- **C#依据**：`ZxGame/Equip.cs`、`EquipGrow.cs`、`EquipRandom.cs`、`Item.cs`、`GameConf.cs`；重点方法为`HandleEquip`、`HandleEquipGrow`、`HandleEquipRandom`、`HandleItemUse`。
- **Kotlin对应**：`EquipmentCatalog.kt`、`EquipmentAttributeCatalog.kt`、`ItemEffectCatalog.kt`、`ItemRecoveryCatalog.kt`、`GameTcpProtocolServer.kt`、`GameDatabase.kt`。
- **现状（本轮重新对照）**：Kotlin已接入穿戴/脱下、部分装备属性、NPC回收和按`items.tsv` hp_heal列恢复生命；本轮已从原始`ZxGame/bin/Debug/net8.0/data/all_conf/conf_Equipment.tsv`（20,068行、82列）提取C# `Equip.cs`实际使用的`sn/baseAttr/baseAttrSectionMin`，按原版六个已确认属性键映射生成APK压缩回退资源；共有16,693个装备SN具有面板属性映射，3,375行不含这六类面板属性而无需写入该映射目录。外部完整TSV仍优先。其余原始`equipment.tsv`、`items.tsv`、`equip_refine.tsv`、`equip_slot.tsv`及其他配置字段覆盖仍需分别核验。
- **明确未完成协议**：`EquipGrow.cs`中的37408精炼、37404分解、37406精炼历史仍需继续核对；37411/37413已接入装备宝石镶嵌/拆卸。`EquipRandom.cs`中的37415/37422宝石合成因缺少权威升阶目标而按源逻辑拒绝/回空；37426/37428/37429/37431随机属性及37433装备继承已有实现，但仍需逐项完善边界和真机验收。
- **物品边界**：C# `Item.cs::HandleItemUse`按物品实例ID扣除背包数量，当前确认的直接效果为`GameConf.GetItem(...).HpHeal`；Kotlin已对应实现HP恢复，但完整2991条items表未随APK打包，不能把11条回血投影说成全物品效果覆盖。
- **验收**：按原始配置字段与 C# handler 建立逐类型矩阵，覆盖穿脱前后属性和存档恢复。

### GAP-010 — 击杀奖励链完整性
- **C#依据**：`Combat.cs::GrantKillRewards`、`AddExp` 及图鉴/活跃相关依赖文件。
- **Kotlin对应**：`GameTcpProtocolServer.kt`、`GameDatabase.kt`。
- **现状**：经验、等级提升和部分任务进度已有实现；图鉴、日常活跃、所有击杀奖励副作用仍未完整迁移。
- **验收**：逐个调用依赖和数据库写入点核对；奖励重复/并发击杀测试。

### GAP-011 — 显式业务 handler 覆盖
- **C#依据**：`ZxGame/Program.cs`、`Net.cs`、`ProtocolMap.cs` 及各协议域文件。
- **Kotlin对应**：`GameTcpProtocolServer.kt`、`ProtocolReplyMap.kt`、`SourceProtocolContract.kt`。
- **现状**：登录、角色、部分场景/移动/战斗/任务/装备/物品请求有显式分支；未知消息的通用默认应答不是业务实现。其余协议需要按客户端实际请求和 C# 分发逐项归类。
- **验收**：协议清单中每个请求标记显式handler/有意忽略/通用回复/未实现，并附测试。

### GAP-012 — AdminTool 远程管理 API
- **C#依据**：`AdminTool.cs`、其 API/数据库依赖。
- **Kotlin对应**：当前本地管理 Activity 有礼品码等管理功能，但远程 API 未完整移植。
- **现状**：未完成。
- **验收**：逐端点清单、权限模型和管理端回归；不把本地 Activity 当成远程 API 等价实现。

### GAP-013 — 其他玩法域
- **C#依据**：ZxGame 对应好友、邮件、帮会、宠物、交易、充值、婚姻等 C# 文件及配置。
- **Kotlin对应**：当前没有证据表明这些玩法域已完整移植。
- **现状**：未完成；按登录进游戏主路径优先级暂列 P2。
- **验收**：为每个玩法域分配独立子缺口，找到源码入口、数据表、协议及测试后再实施。

### GAP-014 — 公共协议抽象层
- **C#依据**：`MessageBase.cs`、`ICodedStreams.cs`、`CodedInputStream.cs`、`CodedOutputStream.cs`。
- **Kotlin对应**：`ProtoWireRuntime.kt` 及各独立消息类。
- **现状**：主要 protobuf 读写能力已有实现；C# 公共抽象层契约并未逐项等价迁移，需确认是否为功能路径所必需。
- **验收**：按公共方法和边界行为测试，不要求为形式一致而复制无用抽象。

### GAP-015 — 双客户端同屏与共享世界专项验收
- **C#依据**：`Scene.cs`、`MoveState.cs`、`Combat.cs`。
- **Kotlin对应**：`ScenePeerProtocol.kt`、`MoveSyncProtocol.kt`、`GameTcpProtocolServer.kt`。
- **现状**：玩家角色同屏广播、在线玩家/怪物视野登记已有实现；怪物HP/死亡/重生/AI按原版C# Session.Mon/Session.Hp语义隔离于每个TCP会话，不是共享世界怪物。仍缺两台客户端或双实例专项验证，部分竞态风险需持续审计。
- **验收**：双角色移动、进入/离开视野、怪物死亡/重生、受击/复活、断线重连测试。

### GAP-016 — 跨设备网络连接
- **C#依据**：部署/监听配置及客户端连接配置。
- **Kotlin对应**：`TestServerService.kt`、客户端补丁配置。
- **现状**：当前客户端地址固定127.0.0.1，服务端监听0.0.0.0；仅同设备 localhost 测试闭环。跨设备发现、IP配置、防火墙和安全边界未实现/验证。
- **状态说明**：暂缓，当前优先保持同设备本地测试；不可把测试 guest 模式暴露到公网。

### GAP-017 — 真机端到端验收
- **范围**：原版 APK 安装后，HTTP登录、区服/选区、角色列表、建角、角色登录、进入场景、移动、战斗、拾取和重启恢复。
- **现状**：自动化协议测试和 APK 构建已多次成功，但这些不能替代真实客户端验收。
- **验收**：记录客户端版本、服务端APK版本、设备环境、每一步请求/响应和日志；所有关键流程成功后才关闭。

### GAP-018 — 原始 C# 逐文件清册
- **范围**：原始解决方案各项目、尤其 ZxGame 的 C# 文件、辅助类、继承/调用依赖、配置表和协议消息。
- **现状**：已有功能域审计和转换台账；历史报告记录 ZxGame 有约150个顶层 C# 文件，但尚未形成每个文件/每个关键方法的可追踪状态表。本轮已通过容器直接读取 /mnt/data/源码.zip 并重新检查 源码/ZxGame/RoleDb.cs 的 SaveProgress/SavePosition/SaveScene/GetSceneSn/GetPos/ReadRow，及其在 AutoSave.cs、Scene.cs、Program.cs 的位置/场景写入调用点；逐文件清册仍未完成。
- **验收**：建立源文件路径、类型/方法、依赖、Kotlin位置、迁移状态、测试证据列；每轮逐项更新。

### GAP-019 — TCP 待处理掉落会话隔离
- **C#依据**：TCP 连接/角色会话生命周期与掉落拾取请求处理。
- **Kotlin对应**：`GameTcpProtocolServer.kt` 的 `pendingDrops`。
- **修复**：提交 `0e2cc0e25930f21af58aec1b7e534f6d8cef622b`，在账号登录、重连、角色登录、登出和连接 finally 清理连接本地待处理掉落 ID。
- **验证**：Android Test Server CI run `50466129659` success；签名 APK workflow run `50466129590` success。
- **限制**：这关闭的是跨角色/断线残留隔离，不代表掉落经济、背包满载、真实掉落表或多人地面掉落实体已完成；这些仍由 GAP-007/GAP-015 追踪。

## 最近代码转换记录（2026-12-19）

### RoleDb.cs → GameDatabase.kt（部分完成）
- **C# 源码检查**：`源码/ZxGame/RoleDb.cs`，重点检查 `Init`、`LoadServerData`、`SaveServerData`、`LoadShopLimit`、`SaveShopLimit`、`SaveProgress`、`SavePosition`、`SaveScene`、`LoadQuest`、`SaveQuest`、`LoadBag`、`SaveBag`、`LoadCurrency`、`SaveCurrency`、`LoadEquip`、`SaveEquip`、`LoadMagic`、`SaveMagic`、`PurgeExpiredDeletes`。
- **Kotlin 修改**：`android-test-server/app/src/main/java/net/zxgl/testserver/GameDatabase.kt`。
- **本轮转换**：C# 的 `role_shop_limit` 和 `server_data` 表结构与 CRUD 接口；SQLite schema version 15→16；新增显式升级迁移；限购批量覆写采用事务，避免先删后插失败造成部分账本。
- **对应缺口**：GAP-003 部分推进；GAP-018 增加 RoleDb 方法级转换证据。
- **尚未转换/接线**：商店业务协议/handler 对限购表的实际读写；全局 server_data 具体业务消费者；RoleDb其余写入时序与Kotlin会话状态对照。
- **代码提交**：`aa1d3919fb56d23fdd0b66ce25e55f7d961e029f`。
- **验证**：Android Test Server CI run `50466777151`、APK workflow run `50466777159` 已排队；本清单更新时尚未取得最终结果。
- **源码覆盖边界**：本轮只检查并转换上述 RoleDb 数据层方法，不代表 RoleDb.cs 全文件迁移完成。

## 2026-12-19：RoleDb 货币/装备/技能快照迁移（数据层）

- 本轮重新读取上传的 `源码/ZxGame/RoleDb.cs`，核对 `LoadCurrency/SaveCurrency`、`LoadEquip/SaveEquip`、`LoadMagic/SaveMagic`、`LoadShopLimit/SaveShopLimit`。
- C# 语义：货币、装备、技能、商店限购均按角色全量替换；货币主键为(role_id,key)，装备主键为(role_id,pos)，技能/限购分别以角色+业务SN为复合主键；写入均在事务中删除旧快照后插入新快照。
- Kotlin：`GameDatabase.kt` 新增 `replaceCurrency`、`replaceEquipment`、`replaceMagic`、`replaceShopLimits`，统一事务式全量替换；装备快照验证角色归属和槽位唯一性。
- 数据库版本18→19：`role_equipment` 从全局 `item_id PRIMARY KEY` 调整为 C# 对应的 `PRIMARY KEY(role_id,slot_id)`，迁移保留原有装备ID、槽位、SN、品质、强化、背包类型和页签。新建数据库也采用复合主键。
- 新增 `RoleSnapshotSemanticsTest.kt`，覆盖装备槽位唯一、目标角色归属及跨角色可复用相同 item_id 的语义。
- 尚未完成：以上是数据层快照API；TCP装备/技能/货币业务消息尚未全部接入这些完整快照接口；未进行真实旧库设备升级验收。

## 本轮新增检查/状态记录

- 当前分支 HEAD：`94a35c5e0577683ff917e9c43c39b45791afc829`（仅分析记录提交）。
- 本轮代码修复提交：`0e2cc0e25930f21af58aec1b7e534f6d8cef622b`。
- 本轮核对 C# 依据：本轮未能重新打开上传的源码 ZIP；沿用仓库已有源码审计记录，不将其冒充为本轮重新扫描。下一轮优先恢复 ZIP 逐文件审计，并检查 `RoleDb.cs` 与 `GameDatabase.kt` 的持久化字段。

## 2026-12-19：RoleDb 角色浮点进度保存转换（代码优先）

- 原始源码：源码/ZxGame/RoleDb.cs 的 SaveProgress(id, level, xp, hp, mp) 更新 roles.level/xp/hp/mp，xp/hp/mp 均为 REAL/float；SavePosition 写 pos_x/y/z；SaveScene/GetSceneSn 写读 scene_sn；GetPos 在 x/z 非零时返回有效位置；ReadRow 按固定列序读取 float xp/hp/mp。调用点还包括 AutoSave.cs、Combat.cs、Program.cs、AdminTool.cs。
- Kotlin转换：GameDatabase.kt DB版本16→17，roles新增 REAL xp/hp/mp；升级时从旧 currency key 1104 和 role_data.core_progress 迁移可用数据；新增 RoleProgress/getRoleProgress/saveRoleProgress/saveRoleExperience。GameTcpProtocolServer.kt 登录读取浮点进度，经验奖励保存浮点XP，当前会话断线时原子保存 level/xp/hp/mp；currency 1104 继续作为兼容镜像。
- 代码提交：cc3c6629c4fdd898f4f80c60db567d8bdb5512b8（DB/API）；a78f5236867b767914bb2a741395c43a3eecafba（TCP接线）；7ca60d0e7f75043cbbde49e22e8cf436ddb930f0（修正旧列名）；3618305862e4812a518430948fcccd6426588141（迁移游标安全性）。
- 验证状态：当前最新代码提交 3618305862e4812a518430948fcccd6426588141 对应 Android CI run 50467192830、签名 APK run 50467192827；CI尚在排队/运行中，未宣称通过。未做真机重启恢复验收。
- 剩余边界：旧版本将XP转成整数后已丢失的小数部分无法恢复；SavePosition/SaveScene 在 Kotlin 由 role_position(scene_sn,x,y,z) 合并保存，仍需继续对照切场景时序与位置落库入口。

## 2026-12-19：RoleDb 场景与位置持久化语义拆分

- 原始 C#：`RoleDb.SavePosition(id,x,y,z)` 仅写 pos_x/y/z；`SaveScene(id,sceneSn)` 单独写 scene_sn；`GetSceneSn` 无记录或异常时回退301；`GetPos` 仅当 x!=0 或 z!=0 时返回 Ok=true，Y 单独非零不算有效位置。
- 调用链：`Scene.cs` 传送时先 `SavePosition` 再 `SaveScene`；`Scene.cs` 移动停止和 `Program.cs` 断线保存只写位置；`AutoSave.cs` 定时保存也只写位置。登录 `Login.cs` 先独立恢复场景，再独立判断位置是否有效。
- Kotlin修改：`GameDatabase.kt` 增加 `getSceneSn/saveScene`，调整 `getPosition/savePosition` 与 C# 一致；位置无效判断沿用 x/z 条件；`GameTcpProtocolServer.kt` 登录分别读取场景和位置，所有移动/复活/断线坐标写入移除 scene 参数。
- 回归测试：新增 `RolePositionSemanticsTest.kt`，覆盖原点无效、X/Z 单独非零有效。
- 代码提交：`75058a0c1478e03df89b67ecc5bc462f74d278ef`（DB API）、`b26b56b3588ad0ba954fbd731ea0c3b7d02ccc63`（TCP接线）、`36a2cd78b3cae4929d48e298fb569ec361b75e97`（测试）、`47258d6c10bca59b385d3a12aaa37b976a98fb66`（测试断言修正）、`746fb08c63ded3e406e9e0b16f1a4ced1b56fc3a`（修正全部 SavePosition 调用签名）、`d8f77928371ad17ad724ebf4530581539bf1c892`（补齐 C# 读取异常默认值回退）。
- 验证：早期 Android CI run `50467583669`、签名 APK run `50467583663` 被后续 push 的新运行取代；当前 HEAD `d8f77928371ad17ad724ebf4530581539bf1c892` 对应 Android CI run `50467692326`（pending）、签名 APK run `50467692418`（in_progress），尚未通过。无真机切场景/重启验证。
- 剩余：Kotlin场景切换业务入口仍未完整移植；`saveScene` 数据层API已就位，待切场景handler接线。GAP-003/GAP-004保持进行中。


## 2026-12-19：CSTransfer（30366）已接入已验证场景

- 原始 C#：`源码/ZxGame/Scene.cs::HandleTransfer/TransferTo`、`Program.cs case 30366`、`GameConf.cs::GetScene`、`SpawnData.cs::ForScene`。
- 协议：读取 field 1 TransferType、field 2 repeated target；校验失败返回空体 30367；成功以 60001 返回场景入口，changeType=9。
- Kotlin：`GameTcpProtocolServer.kt` 新增 30366 分支，使用 protobuf repeated-int 解码；当前只放行已随 APK 验证加载的 scene_301，先向旧场景同伴广播 60004，再清理本连接怪物视野、更新坐标/场景存档、发送 60001 changeType=9、刷新怪物并广播新场景 60003。其它目标明确返回 30367，不伪造缺失的场景数据。
- 代码提交：`fc944db756f09729cfb53c6cf9f94a7ffc2c8240`。
- 验证：Android CI run `50468018168`、签名 APK run `50468018159` 已触发，检查时均 in_progress；尚未取得编译/测试结论，也未做原版 APK 真机传送验收。
- 范围限制：已重新确认源码归档包含 conf_Scene 及 scene_301..scene_306，但当前 Android assets 仅包含 scene_301 刷新表；因此 302..306 的资源打包、场景配置解析、刷怪视野及真实传送仍未完成。GAP-004 保持进行中。


## 2026-12-19：RoleDb.LoadBag/SaveBag 背包快照语义转换

- C# 源码：`源码/ZxGame/RoleDb.cs::LoadBag/SaveBag`。读取字段为 `item_id,sn,num,bag_type`；保存采用角色范围内全量替换，`PRIMARY KEY(role_id,item_id)`，同一物品 SN 可有多个独立实例行，删除+插入在同一事务内提交。
- Kotlin 修改：`GameDatabase.kt` 数据库版本 17→18；将 `role_inventory` 从全局 item_id 主键和 `UNIQUE(role_id,bag_type,page_id,item_sn)` 改为与 C# 一致的 `PRIMARY KEY(role_id,item_id)`，移除按物品 SN 合并的表级唯一约束；升级时重建表并保留既有 item_id、数量、背包类型、页签、品质和更新时间。
- 新增 `replaceInventory(roleId, items)`：事务内删除角色旧快照、按原 item_id 插入全部行，任何主键/外键冲突均回滚；同一 item SN 可保留多个独立实例。新增物品 ID 改为角色范围内分配，消耗/更新/删除均同时限定 role_id 与 item_id，避免跨角色 ID 冲突。
- 测试：新增 `InventorySnapshotSemanticsTest.kt`，验证相同 item SN 的多行快照合法、重复实例 ID 被拒绝。
- 代码提交：`8fc8f34ace74dfe03d3c0c889c914ba19aab8306`（快照 API/迁移）；`9003a23e2211495490b71e14fd4c1fd60cbaf9ca`（语义测试）；`255f0dcc2d9fb89a09d8c227b3cdb64fb84fbad8`（复合主键及角色内 ID 修正）。
- 验证：最新 HEAD 的 Android CI run `50468437728` pending，签名 APK run `50468437737` queued；尚未取得最终结果。未进行旧数据库真机升级验收。
- 边界：这是持久化层的 C# 语义对齐；现有客户端背包增减/堆叠协议仍需逐项核对，不能据此宣称背包完整业务闭环完成。


## 2026-12-19：技能升级消耗规则逐项对齐

- **C#依据**：重新读取上传归档中的 `源码/ZxGame/Magic.cs::HandleMagicLevelup`。规则是：按当前技能等级筛选消耗行；只扣正数；同一货币 key 的多行先求和；如果该等级存在配置行但全部为 0，则免费升级；只有该等级完全没有配置行时，才回退为 `1103 铜钱 × 100 × 当前等级`。
- **此前 Kotlin 状态**：`GameTcpProtocolServer.kt` 内联实现了上述分支，但没有独立的语义测试，规则容易在后续调整时被误改。
- **本轮修改**：抽取 `MagicCostCatalog.costsForLevel`，技能升级 handler 统一调用；新增 `MagicCostSemanticsTest.kt` 覆盖同 key 累加、显式零消耗免费、缺失等级铜钱兜底三种边界。
- **数据库闭环**：现有 `GameDatabase.tryUpgradeMagic` 在单个 SQLite 事务中校验预期等级和余额、扣款并写入新等级；成功后 handler 同步30344货币和32902技能信息。登录时 `scGetMagicInfo` 从 `role_magic` 读取技能等级。
- **提交**：`8ddf985c`（规则抽取）、`3afdb2dd`（handler接线）、`8c8773f2`（回归测试）。
- **状态**：代码已提交，等待最新 Android CI；未进行原版客户端真机技能升级回归，不关闭 GAP-003/GAP-017。


## 2026-12-19：角色登录恢复全部已存货币

- 检查 `GameTcpProtocolServer.kt` 登录初始化发现：虽然数据库已提供 `listCurrencies(roleId)`，登录包仍只发送铜钱 1103；除经验 1104 外的其他已持久化货币不会恢复到客户端界面。
- 已修正 `scRefreshCurrencySnapshot`：从角色货币表读取所有已存货币、按 key 排序发送，经验 1104 仍单独以 silent 包发送；对没有货币记录的旧角色仍补发铜钱 1103（值为 0）。
- 提交：`bbbddccf378873d8a77c2652a5d80b698c58debb`。
- 边界：这是登录货币同步补齐，不代表商店购买、奖励发放等所有货币变更路径均已逐项验收；等待 CI 和客户端实测。


## 2026-12-19：商店限购快照输入校验补齐

- 复核 Kotlin `GameDatabase.replaceShopLimits` 时发现：该全量替换入口直接调用通用Map事务函数，未像 `saveShopLimit` 一样校验 roleId、goodsSn 和 bought；负数记录可被写入。
- 修复：新增 `isValidShopLimitSnapshot`，统一要求 roleId>0、goodsSn>0、bought>=0；非法快照在开启事务前返回 false。空Map仍允许，用于清空账本。
- 新增 `ShopLimitSemanticsTest` 覆盖合法记录、非法角色/商品SN/负数购买数及空快照。
- 边界：只修复数据层输入约束；未发现可直接核实的商店请求/响应协议字段，因此没有臆造购买handler。GAP-003/GAP-011继续进行中。
- 代码提交：`009986b474fd6bcc00ce094cdc36e5e3b7655c72`；测试提交：`85c424b953db6ebdda7fa225b21c19813f899963`。等待CI验证。


## 2026-12-19：Shop.cs 商店购买与限购查询协议转换

- 源码清点：本轮重新扫描 /mnt/data/源码.zip：归档共 7044 个条目、2176 个唯一 .cs 文件；其中 ZxProtocol 1991、ZxGame 160、ZxUiShell 17、ZxGateway 4、ZxTools 4。GitHub 当前分支未跟踪原始 .cs 文件（0个），因此源码映射清册仍需逐批建立，不能把仓库里没有原始文件误判为已转换。
- C#依据：ZxGame/Shop.cs::HandleShopBuy/PushShopLimit；ZxProtocol/Messages/CSShopBuy.cs（30361，goodsSn/num/silent）；SCShopBuy.cs（30362，goodsSn/num/result/silent）；CSQueryShopLimit.cs（30381空请求）；SCSyncShopLimit.cs（30363 repeated DGoodsBuyRecord）；DGoodsBuyRecord.cs（goodsSn/times）；GameConf.cs::GetGoods。
- 配置映射：从 conf_ShopGoods.tsv 提取444条商品记录，字段按源列号映射 goodsSn/itemSn/currency/onePointNum/price/bind/biggestNumber/minLevel；再按 conf_Item.tsv 的 overlapNum/itemQuality 补充物品堆叠上限与品质；4条商品未找到对应conf_Item行，沿用C# GetItem为空时的默认overlap=999、quality=0，压缩存入 assets/data/shop_goods.tsv.gz.b64。
- Kotlin转换：新增 ShopGoodsCatalog.kt；GameTcpProtocolServer.kt 接入30361购买和30381限购查询，成功返回30362并同步30344货币、30001物品变化及30363限购账本；GameDatabase.purchaseShopGoods 在单个SQLite事务内校验限购/背包堆叠/余额，扣币、发货、递增限购次数，避免部分成功或并发重复购买。
- 数据层修复：replaceShopLimits 统一拒绝非法角色ID、商品SN和负购买数；空Map仍可清空账本。
- 测试：新增 ShopGoodsCatalogTest、ShopLimitSemanticsTest；Android Test Server CI run 50470914886 已 success（全量单测及debug APK步骤均通过）；签名APK run 50470914895 已 success。
- 边界：购买handler缺少设备端协议回放/真机验证；NPC出售30343、30353记录查询和30336赎回已接入，背包/货币/role_data三者现由单个SQLite事务提交；仍缺全量RecoverValue/Overlap配置及真机验收；交易/摆摊/拍卖协议仍未转换。GAP-003/GAP-009/GAP-011继续进行中。
- 代码提交链：96d45ae8（配置资源）、e6d27e88（Catalog）、42088dcc（解析测试）、31706866（堆叠上限配置）、8c92e5a6（Catalog字段）、1861ac10（测试修正）、9ed2a38f（原子购买存储）、bd3e87d7（协议接线）。


## 2026-12-19：NPC商店出售记录与赎回首批接线

- 源码复核：本轮重新读取源码.zip，7044个归档条目、2176个唯一C#文件；SHA-256仍为 d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf，目录分布未变化。
- C#依据：ZxGame/Shop.cs::HandleNpcSale（30343→30348）；ZxGame/NpcShop.cs::HandleNpcShopReal（30353→30354出售记录查询、30336→30337赎回）；消息字段来自 CSNPCShopSale.cs（bagType=1、repeated itemIds=2、repeated nums=3）、SCNPCShopSale.cs（success=1、award=2）、CSNPCShopRestore.cs（itemId=1、num=2）、SCNPCShopSaleRecords.cs（repeated DItem field1）。
- Kotlin接线：GameTcpProtocolServer.kt新增30343出售、30353记录查询、30336赎回；出售按持久化itemId扣背包，发30001物品变化、30344铜钱变化及30348结果；出售记录存role_data/npc_shop并按DItem字段1/2/3/11回30354；赎回验证账本数量与铜钱余额，返还物品、扣铜钱并回30337。出售和赎回流程在服务进程内使用stateLock串行化。
- 新增NpcShopLedger.kt：出售记录JSON持久化、按itemId合并、赎回数量校验、回收单价规则；新增NpcShopLedgerTest。
- 新增ItemRecoveryCatalog.kt和shop_item_recovery.tsv.gz.b64：本批从conf_Item对应到conf_ShopGoods的381个唯一itemSn中导入271条正recoverValue；其余recoverValue=0按C#质量兜底。未覆盖非商店商品的完整conf_Item recoverValue/overlap配置。
- 未完成差异：NPC出售/赎回出售和赎回已改为单个SQLite事务提交背包、货币和role_data，服务进程内stateLock串行化；赎回overlap仅对已导入ShopGoods商品精确，其他物品临时默认999；RecoverValue配置仅覆盖ShopGoods关联商品。仍需原版客户端验收。客户端实际卖出、30354记录列表及赎回流程未真机验收。
- 其他Shop.cs域（交易、摆摊、拍卖、兑换货币、NPC商店恢复等）仍未全量转换，不得标记Shop.cs整体完成。
- 本批测试新增：NpcShopLedgerTest、ItemRecoveryCatalogTest；当前CI待结果。



### 2026-12-19 NPC物品配置全量源数据复核（进行中）

- 重新读取用户上传的 `源码.zip`，确认 `ZxGame/data/items.tsv` 表头为 `sn/name/overlap/recover_key/recover_value/type/quality/hp_heal/direct_use`，共 **2991 条唯一物品记录**；与 `GameConf.cs` 的 `ItemInfo` 映射一致：`Overlap/RecoverKey/RecoverValue/Quality`。
- Kotlin `ItemRecoveryCatalog` 已扩展为支持完整五列规则（itemSn、overlap、recoverKey、recoverValue、quality），NPC赎回优先从该Catalog取堆叠上限，NPC出售价格表改为使用源 `RecoverValue`，无正回收价时按 `max(1, Quality)` 计算；出售账本品质优先使用源配置。
- **重要边界**：本次提交尚未把完整 2991 条规则资产写入 APK。运行时仍兼容旧的 `shop_item_recovery.tsv.gz.b64`，因此目前实际加载仍是旧的271条正回收价子集；非商店物品 overlap 暂时回退到 ShopGoods配置或999。全量配置导入未完成，不能关闭相关缺口。
- 自动化测试覆盖完整五列解析和出售价格回退规则；CI结果以本次提交的Actions为准。


## 2026-12-19：本轮 Shop 域源码复核与缺口边界

- 本轮重新扫描上传归档：7044 个条目、2176 个唯一 C# 文件，SHA-256 与此前基线一致；并重新读取 `ZxGame/Shop.cs`、`NpcShop.cs`、`GameConf.cs`。
- Kotlin 当前已接入 30361购买、30381限购查询、30343 NPC出售、30353出售记录、30336赎回；本轮没有重复实现已存在的handler。
- 原始 `Shop.cs` 的 30020货币兑换、327xx交易、3736x摆摊等仍是 `DomainReply` 通用应答分支。原始文件本身没有这些功能的真实业务逻辑；`GameConf.cs`虽读取 `exchange_money.tsv`，仍不足以推导完整30020请求/响应和扣币发币行为。
- 当前仍开放：全量2991条物品目录资源未打包；Shop域交易/摆摊/拍卖/兑换真实业务缺口；NPC链路原版客户端验收；不因Actions通过关闭GAP-017。


## 2026-12-19：货币兑换协议真实转换（30020/30021）

- 纠正此前仅根据 `Shop.cs` 判断兑换逻辑的遗漏：实际业务在独立 `ZxGame/Exchange.cs::HandleExchange`。
- 已接入源配置 `exchange_money.tsv`（sn=1，1102付出、1101换入、multiple=1）、30020请求和30021响应；数据库扣款/入账为同一SQLite事务，成功后同步30344货币。
- 当前待验证：本轮CI、签名APK、原版客户端兑换回放；未关闭327xx交易、3736x摆摊/拍卖及全量物品目录缺口。


### GAP-013 补充：钱庄/证券交易域
- **C#依据**：`ZxGame/SecuritiesTrade.cs::HandleSecuritiesTrade`，协议 39101–39118。
- **Kotlin对应**：`SourceProtocolContract.kt`（仅登记 wire contract）；`SecuritiesTradeProtocolContractTest.kt`。
- **现状**：18 个协议消息与4个嵌套数据结构已登记并有测试；运行时业务处理尚未移植。账户余额持久化、存取款、密码/解锁、挂单冻结、撤单解冻、盘口、订单记录仍为未完成。
- **边界**：原始 C# 文件明确说明无权威撮合/成交价优先级，不应擅自自动撮合；订单超时亦缺服务端定时结算证据。

- **帮派拍卖补充**：C# `ZxGame/UnionAuction.cs::HandleUnionAuction` 有 31668–31671 真实列表/竞价业务；Kotlin 当前仅登记消息契约，运行时拍卖账本、出价扣款、被超越退款、惰性结算/邮件发货尚未移植。原始上架来源也无权威表，不自动生成拍卖标的。

- **证券交易进度更新**：`SecuritiesTradeLedger.kt` 与 `SecuritiesTradeLedgerTest.kt` 已实现领域规则层（存取款规则、密码、冻结/撤单、盘口、订单记录、JSON状态序列化）；仍缺 TCP 39101–39118 handler 接线、`server_data(securities_trade)` 持久化和角色货币原子转账，因此客户端尚不能使用。


### GAP-013 补充：证券交易 TCP/SQLite 接线（2026-12-19）
- 已在 `GameTcpProtocolServer.kt` 接入 39101–39118 全部请求/响应路径：存取款、密码设置/解锁、总览、挂单、撤单、刷新盘口、订单记录。
- 已新增 `GameDatabase.commitSecuritiesTrade`：同一 SQLite 事务提交全局 `server_data(securities_trade)` JSON账本和角色货币delta；存款使用负delta扣款，取款使用正delta入账，任一余额不足/溢出/数据库异常则事务回滚。
- TCP会话使用证券交易专用锁串行化账本读改写；成功存取款后发送30344货币余额更新。
- 当前实现仍待本轮HEAD CI全量单测/构建结果及原版APK协议回放；不要将“已接线”误报为“已真机验收”。原始C#不支持自动撮合和自动超时结算，Kotlin保持空成交记录。

### GAP-013 补充：帮派成员关系运行时（2026-12-19）
- 新增 `UnionMembershipLedger.kt`：建帮、申请、接受/拒绝、退帮、帮主交接、踢人、帮派/成员查询；同一角色全局只允许加入一个帮派。
- `GameTcpProtocolServer.kt` 已接入 31601/31603/31613/31607/31609/31617/31619/31633；建帮5000铜钱与 `server_data(unions)` 写入同一 SQLite 事务，其他成员变更通过统一账本提交。
- JSON读写兼容原 C# `UnionBookState` 的 PascalCase 字段、`Members`角色ID数组和 `Positions` 字典，并保留暂未移植的帮派字段，避免破坏旧状态。
- 代码构建已通过（feature分支Build APK工作流）；全量CI与原版客户端协议回放仍待验收。帮派拍卖31668–31671尚未接TCP handler。



## 2026-12-20 本轮源码复扫与缺口校正

- 每轮执行约定：先重新扫描源码ZIP文件清单，再检查当前分支Kotlin映射；优先直接转换代码。只有转换过程中发现且本批能够用源码证据修复的问题才顺手修复；其余缺口登记，不为追求清单数量而偏离代码转换主线。
- 本轮重新读取 `/mnt/data/源码.zip`：7044个ZIP条目、2176个唯一C#文件；目录分布 ZxProtocol 1991、ZxGame 160、ZxUiShell 17、ZxGateway 4、ZxTools 4；归档SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与上次登记基线一致。
- 当前分支 `server-0.5.17-protocol-repair` 的文件树确认：存在 `UnionMembershipLedger.kt` 与测试，未包含 `UnionAuctionLedger.kt`；帮派拍卖账本目前位于独立分支 `feature/union-auction-ledger`，不能将其误报为当前工作分支已集成。
- 当前分支仍缺少预期的 `CONVERSION_LEDGER.md` 文件；已有 `GAP_REGISTER.md` 与 `SOURCE_CONVERSION_REGISTER.md`。本轮将补建转换台账，避免只有总缺口与源文件清册、缺少按批次的转换记录。
- 本轮发现的明确缺口：UnionAuction.cs 31668–31671 已有协议契约测试，但当前工作分支没有拍卖领域账本/运行时handler；UnionReal.cs 当前只覆盖基础成员关系消息，未覆盖原始文件其余帮派管理消息、建筑/技能/副本/红包等状态域。继续以实际源码方法为单位拆分，不把基础成员关系标成 UnionReal 全文件完成。
- 本轮未修改业务代码；原因是当前分支与独立拍卖分支的集成基线需要先核实，避免直接覆盖/丢失已有拍卖账本工作。下一批优先把拍卖分支代码逐文件审查后安全移植到当前工作分支，并补齐原子帮贡/邮件结算边界。


## 2026-12-20：UnionAuction.cs 领域账本移入主工作分支（首批）

- 本轮复核 `feature/union-auction-ledger` 的 `UnionAuctionLedger.kt` 与 `UnionAuctionLedgerTest.kt`，确认该实现是独立领域层，未依赖拍卖运行时handler；逐项检查了价格档位、当前竞拍人并发校验(error 7)、自竞价(error 6)、最多两件、帮贡余额校验、旧领先者退款信息、竞价后20分钟截止、无出价4320分钟下架及有出价结算记录。
- 已将领域文件与测试文件移植到当前 `server-0.5.17-protocol-repair`：
  - `UnionAuctionLedger.kt` commit `b5934b1615d091dbebef50311a2730edbb39b7d1`
  - `UnionAuctionLedgerTest.kt` commit `933f08ef0761d2686c8ad273be1844a8758a28fc`
- 代码目前只完成领域账本层；尚未写入 `server_data(union_auction)`、尚未与角色1106帮贡余额原子扣款/退款、尚未接31668–31671 TCP处理、尚未做邮件发货事务。因此不得将帮派拍卖标记为运行时完成。
- 源码证据边界：`UnionAuction.cs` 没有权威上架来源，`addItem` 只能由后续验证过的掉落/奖励入口调用；不自动生成标的。入帮600秒校验缺少持久化JoinTime，仍未启用。
- 下一批优先转换 `GameDatabase` 的拍卖账本持久化与跨角色帮贡原子事务，再接31668列表/31670竞价请求和31669/31671响应；结算邮件需幂等发放。
- 验证状态：文件已提交；当前提交后CI尚未取得结果，不能标记测试通过。


## 2026-12-20：UnionAuction.cs 持久化与竞价协议接线（第二批）

- 本轮重新扫描 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与前轮一致。
- 新增 `GameDatabase.commitUnionAuction(ledgerJson, currencyDeltas)`：在同一个SQLite事务内提交 `server_data(union_auction)` 和任意多个角色的1106帮贡余额变更；负delta扣款、正delta退款，余额不足/溢出/SQLite异常时整体回滚。
- 接入TCP请求31668/31670，响应31669/31671。列表按当前角色帮派过滤；竞价使用当前持久化帮派和拍卖账本、验证nowBidder、价格、最多两件、帮贡余额，并将竞价扣款与上一领先者退款连同账本原子提交。在线上一领先者会收到1106余额刷新；离线退款留在数据库余额中。
- 代码提交：`e38aba24fcfdccfeff01a50dd1e3309ccc929517`（SQLite事务）；`a2b4052fed2daec4f9dfd1ff00e085419a43beb4`（TCP接线）；`af6c9c322b42ae81976f9f3cda1966a6dfd597c8`（退款在线刷新）。
- 当前仍未实现：超时惰性结算和邮件发货/幂等；无权威上架来源，未开放自动上架；列表只返回当前未过期标的，不会自行移除过期行；角色退出/入帮变化时拍卖归属策略仍待按原版客户端行为验证。
- 协议响应按原始 `UnionAuction.cs` 字段定义构造，DItem bagType暂按1；需原版APK抓包确认该字段值及整包行为。
- 验证状态：代码已提交，CI/APK构建待本轮Actions完成；没有原版APK真机验收。


## 2026-12-20：UnionAuction.cs 到期结算与发货Outbox（第三批）

- 本轮复扫 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与基线一致。
- 数据库版本升至20；新增 `union_auction_mail_outbox`，以拍卖item_id为唯一幂等键，记录赢家角色、物品SN/数量/品质、已付帮贡和创建时间。新安装与旧库迁移均创建该表。
- 新增 `commitUnionAuctionSettlement`：拍卖账本移除到期标的与赢家发货outbox写入在同一SQLite事务完成；唯一键防止同一标的重复生成发货任务。新增查询未投递任务及投递后标记接口。
- 31668列表刷新现在执行惰性超时结算；只有账本与outbox成功落库后才返回刷新列表。无出价超时标的只下架，有出价标的创建赢家交付任务。
- 加强领域测试：验证结算记录保留赢家、支付金额、物品SN和数量。
- 代码提交：`f495fa025f557f2a86c771dca25f2a5b4a78f553`（数据库版本20/outbox）；`ef6f58f0d35f33d7d244f708cb0a4a8060f70c1c`（列表惰性结算）；`9824350e4454e2a2161d4e12767337dc0a98e9f5`（结算断言）。
- 重要限制：outbox 已持久化且幂等，但当前Kotlin服务端尚无30401/30404完整邮件箱和附件领取handler，因此不能称“邮件已发到客户端”或“物品已交付”。后续需将outbox消费者接入Mail.cs邮箱协议，并将领取与背包入库做原子事务。
- 验证状态：本批提交后的CI/APK构建尚待Actions结果；无原版APK真机验收。


## 2026-12-20：拍卖发货队列接入原版邮箱查询

- 复核原始 `源码/ZxGame/Mail.cs` 与协议消息：30408请求邮件列表、30401响应；30404领取附件/30405结果；30402已读/30411；30406删除/30407。原始MailEntry字段包括Id/Date/EndTime/Copper/Type/MailType/From/Title/Content/Read/Claimed/Items，拍卖邮件标题“帮派拍卖成交”、type=1、30天有效。
- 新增 `GameDatabase.deliverUnionAuctionOutboxToMail`：在同一SQLite事务中把未投递outbox行追加到角色 `role_data(mail)` 邮箱JSON，并标记outbox完成；事务失败时两者一起回滚。邮件附件按Mail.cs Items字段保存。
- TCP新增30408处理：先将该角色拍卖outbox投递到mail，再按原版SCQueryMails/DMailInfo/DMail字段结构回30401；邮件分组、状态、附件和时间均从持久化邮箱读取。
- 代码提交：`5b57b64860a588fd85a72cf6bfe6cb6221849fb6`（原子写入邮箱）；`afad540b44b40ab6c44190fafec74a6268b37ef6`（30408/30401邮件查询）。
- 尚未完成：30404领取附件/30405回包、30402已读、30406删除；物品附件领取尚未原子写入背包，因此不能声称邮件完整功能或物品领取完成。还需对照原版GiveItem/GrantMoney的背包叠加、容量、品质与货币行为实现事务化领取。
- 源码复扫仍为7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 本轮CI/APK构建需以最新Actions结果为准，原版APK真机未验收。


## 2026-12-20：Mail.cs 邮件读/领/删链路移植（第四批）

- 本轮复扫 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与既有基线一致。
- 按 `源码/ZxGame/Mail.cs` 及 `DMail.cs`、`DMailInfo.cs`、`DEndTime.cs`、`DAward.cs`、`DAwardBean.cs`、`DMailType.cs` 的 WriteTo 字段逐项核对：30408/30401邮件查询、30402/30411已读、30404/30405领取、30406/30407删除。
- 新增 `GameDatabase.claimMailAttachments`：SQLite单事务读取邮箱、校验未领取状态、将物品按目录堆叠上限分堆写入背包、发放铜钱1103、标记邮件已读/已领取并持久化邮箱。事务任一步失败则回滚，避免双领和先标记后发奖导致丢失。
- TCP新增30402、30404、30406 handler；领取成功下发30001物品变化、30344铜钱余额刷新和30405领取结果。邮件列表30401按原始DMail字段编号序列化，删除响应按SCMailRemove的repeated DMailType结构回包。
- 拍卖outbox投递生成的邮件附件现在保留品质字段；领取邮件时按ItemRecoveryCatalog提供的堆叠上限分堆入包。
- 新增 `MailProtocolContractTest.kt`，并扩充 `SourceProtocolContract.kt`，登记8个304xx消息和DMail/DMailInfo/DEndTime/DAward字段合同。
- 本批主要代码提交：`ee1e7b33f71708bd455224749b208478e56e98fd`（领取事务）；`5e822eefc1cf7a81d9227f1b9d15fa21db1e4753`（邮件读/领/删handler）；`8494e1253db236c3f30c13eef2e24561cf89331e`（堆叠上限取值修正）；`bcc1223dbdf791d2249a7575ebea1da82dc17d3a` 与 `2644c63265e0c874934eb88bf0101cd10489c90f`（品质字段和货币刷新修正）；`964f056539de21eb26c5c98b62983d399ba0692a`、`8c86c1c636f1fe026325994cb4d6be28e97243a3`、`2ef0aba124b8df132c666337de90d29e9ad7d18d`（协议清册及测试）。
- 尚未完成：30409/30410红点邮件；31625/31626帮派邮件；MailOnLogin欢迎礼包和在线DeliverMail推送；背包容量/满包时GiveItem的原版行为需进一步对照。当前邮件读/领/删和拍卖邮件查询已接入，但不等于Mail.cs全文件及所有投递来源完整移植。
- 验证状态：最近CI/APK run需等待最终Actions结果；此前快速连续提交触发的旧run已被取消，不能将cancelled算作通过。无原版APK真机验收。


## 2026-12-20：未读红点与帮派邮件（第五批）

- 本轮重新扫描 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，未发现新增文件。
- 重新直接检查 `源码/ZxGame/Mail.cs`、`源码/ZxGame/UnionReal.cs` 及 `CSRedPointMail.cs`、`SCRedPointMail.cs`、`CSSendUnionMail.cs`、`SCSendUnionMail.cs`。确认30409请求无字段、30410 field1 repeated bool；31625 title/content分别field1/2，31626 errorCode/mailTimes分别field1/2。
- 新增30409/30410未读红点查询handler：按邮件Type分组，逐组返回是否存在未读邮件。
- 新增31625/31626帮派邮件发送handler：只允许UnionBook中LeaderId对应帮主发送；给其他成员创建Type=1、MailType=1、14天有效的普通邮件；更新UnionData.MailTimes并回包。
- 扩充 `SourceProtocolContract.kt` 与 `MailProtocolContractTest.kt`，登记30409/30410和31625/31626的原始字段合同。
- 关键限制：源代码只证明MailTimes递增，未发现每日重置/次数上限规则，本移植不擅自添加；源代码帮邮发送者排除帮主本人；当前实现为逐个成员保存邮箱，再更新帮派MailTimes，尚非跨角色单事务，若中途DB写失败可能出现部分成员收到邮件，需后续补成事务式批量投递；在线成员的即时30401推送暂未接入。
- 本批提交：`c9f3609a17e4584cff3ebe1a8206c7b39f0e1c91`（红点和帮邮handler）；`7859a74bedf421dbeea237c7b7327c58c56bb2c8`（协议清册）；`63f52f24495d078854c9ec3b02d7b044f86c011c`（协议测试）。
- 尚未完成：MailOnLogin开服贺礼及WelcomeSent持久化；在线DeliverMail的30401推送；帮派邮件历史31654；GM邮件入口；帮邮跨角色事务化；原版APK真机验收。
- 验证状态：本批提交触发CI/APK构建，等待最终结果；不能将旧run cancelled计作通过。


### 2026-12-20：登录欢迎邮件 MailOnLogin 移植

- 原始依据：`源码/ZxGame/Mail.cs` 的 `MailOnLogin`：仅当 `WelcomeSent=false` 且邮箱为空时创建欢迎邮件；设置 `WelcomeSent=true`；邮件发件人“系统”、标题“开服贺礼”、内容“欢迎来到 1区-梦起河阳，附件已备好，请及时领取。”、铜钱888、物品203479×3、有效期30天；登录收尾推送30401。
- Kotlin 新增 `GameDatabase.ensureWelcomeMail(roleId, nowSeconds)`，在SQLite事务中原子写入欢迎邮件与 `WelcomeSent`，旧邮箱JSON无该字段时默认false；邮箱非空时不发，已发标志为true时不重发。
- 新增 `sendMailList` 统一构造30401，角色登录场景初始化及同伴状态发布后执行欢迎邮件检查并推送；30408查询邮件复用同一构造器。邮件附件字段保留品质映射；铜钱领取仍由既有30404事务处理。
- 提交：`05ae4b56a7933c1640d28f732bbc444939992d6a`（数据库事务）、`ea3b513a4273730b5be1dc8d9d2fcb38d1fca45`（登录推送）。
- 验证状态：新提交已触发 Android CI 与签名 APK workflow，run 仍排队；在两条流水线成功前不标记构建通过，尚未原版APK真机验收。
- 源码复扫：`源码.zip` 7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，与既有基线一致。


## 2026-12-20：帮派邮件历史31654/31655与原子投递补齐

- 本轮复扫 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，未发现新增源文件。
- 直接复核 `源码/ZxGame/UnionSearch.cs`、`源码/ZxGame/UnionReal.cs`、`CSUnionMailList.cs`、`SCUnionMailList.cs`、`DUnionMailInfo.cs`：31654请求无字段；31655 field1 repeated DUnionMailInfo、field2 sendMailToday；DUnionMailInfo字段1 senderId、2 senderName、3 timestamp、4 title、5 content。
- 31654 handler按当前角色所属帮派读取 `server_data(union_mail)`，31655按原始字段回传最近30条记录及MailTimes。30条保留上限来自UnionSearch.cs的明确实现。
- 帮派邮件发送改为一个SQLite事务同时保存所有成员邮箱、`server_data(unions)` 的MailTimes和 `server_data(union_mail)` 历史；成功提交后才推送在线成员30401。另加unionMailLock串行化同一服务进程内并发发送。
- 扩充 `SourceProtocolContract.kt` 与 `MailProtocolContractTest.kt`，登记31654/31655和DUnionMailInfo字段合同。
- 代码提交：`ccc4821a4ef93222bdaeba20738641ec773563d4`、`0ede07bbec4252f182029d442c531d4e8ac97ba1`、`9a242b1c956d9c7eee6ecf580bc7dcd9b60b8355`、`6ba7a04d`、`2c66ffbc45c23ca6927344d3c608c9436ed66bde`、`808e126450c737aec9c044d535e1a1527e9d1030`。
- 验证：`9a242b1c` 的Android CI与签名APK workflow均成功；`6ba7a04d` 的签名APK workflow成功，但对应CI被后续提交取消；最新协议合同测试提交 `808e1264` 的CI/APK run需以其自身Actions最终状态为准。无原版APK真机验收。
- 尚存边界：MailTimes原始字段注释为“今日帮邮已发次数”，源码中可见递增但未找到每日重置/次数限制实现，因此没有自行增加重置逻辑；帮派日志31646/31647事件contentId来源仍无证据；GM邮件入口仍未实现。


## 2026-12-20：怪物会话状态并发安全与原版语义复核

- 本轮重新扫描 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 重新检查 `源码/ZxGame/Scene.cs` 的 `SendMonsters/TickSession/RespawnMonster` 和 `源码/ZxGame/Combat.cs::HandleCast`：原版每个 `Session` 保存自己的 `Monsters/Mon/Hp`；怪物伤害、死亡与重生消息只发送当前socket。离开视距时删除该session对应的Mon/Hp；重生延迟为25000ms；满血公式为60+(level-1)*30。
- Kotlin对应 `GameTcpProtocolServer.kt`：`monsterHp`、`deadMonsterIds`、`monsterRespawnAt`、`monsterAiStates` 均在TCP会话worker内；玩家A击杀不会直接改写玩家B会话的怪物状态。该行为忠实匹配当前C#源逻辑，但不等于共享世界MMO怪物模型。
- 并发修复：`monsterAiStates` 从普通MutableMap改为ConcurrentHashMap，避免AI线程与会话处理线程并发增删时发生容器级竞态。注意State内部可变字段仍需持续审计；ConcurrentHashMap本身不自动保证State对象字段的原子性。
- 提交：`24cc1d05592520b62785c4da1780ea72d30ce2df`（fix: make per-session monster AI state concurrency-safe）。
- 验证：该提交触发Android CI run `50535525085` 与签名APK run `50535525108`；本记录更新时均在运行中，CI协议合同及Web注册回归步骤已成功，完整单测/APK步骤尚未结束。此前提交 `0f9f9df` 的CI和APK构建均成功。尚无双客户端实机验收。
- 更正：GAP-006与GAP-015中“怪物共享HP/AI/共享怪物状态”的旧描述不准确，已改为每TCP会话独立怪物状态；玩家角色的同屏广播仍然是共享的。


## 2026-12-20：共享怪物与队伍掉落产品规则确认
- 用户明确选择场景级共享怪物状态，不采用原版 C# 当前 Session.Mon/Session.Hp 的独立状态模型。当前 Kotlin 实现仍是 session-local，后续需要重构，尚未完成。
- 用户明确要求怪物掉落仅队伍共享；当前代码的 `grantKillRewards` 仍直接向击杀者角色背包发放简化物品，`pendingDrops` 也是连接本地映射，不构成真实队伍共享掉落。
- 本轮复核发现 TCP 场景角色 teamId 暂时固定为 0，未发现可供掉落授权使用的 party/team 在线成员服务。因此先记录目标与缺口，不伪造组队归属，也不把“帮会 Union”当作“队伍 Party”。
- 下一步应先设计场景级 MonsterRuntime（单一HP/死亡/重生/AI状态和单次AI调度），再接入真正的 Party 成员快照与掉落权限；队内具体分配模式尚未指定。


## 2026-12-20：按用户确认实现场景共享怪物（第一阶段）

- 需求基准以用户确认的产品规则为准，不沿用原版 C# 的 Session 独立怪物语义：同场景同一 spawnSn 的 HP、死亡、重生和 AI 状态由一个场景实体持有；玩家视野订阅仍按连接管理。
- 新增 `SceneMonsterRuntime.kt`：以 `(sceneSn, spawnSn)` 为键保存单一 HP、maxHP、死亡/重生时间和 AI State；伤害变更在实体锁内串行，击杀转换只允许一次；重生到期只允许一次；多会话 AI worker 通过 tick claim 保证同一怪物每个 tick 窗口只推进一次。
- `GameTcpProtocolServer.kt` 已接入共享状态：玩家进入视野时从共享 HP 初始化 60003；攻击伤害写入共享 runtime；HP、受击效果、怪物移动/攻击广播给当前已订阅该怪物的玩家；击杀后向观察者广播 60004 并清理各自视野订阅；重生由共享 runtime 单次提交并广播 60003。
- 目标选择改为检查场景共享怪物状态和当前会话视野订阅，避免玩家在怪物重生广播后因本地旧 HP 缓存缺失而无法攻击。
- 新增 `SceneMonsterRuntimeTest.kt`：覆盖双观察者共享 HP/死亡、并发伤害只产生一次击杀、重生只发生一次、离开视野不删除实体、不同场景同 spawnSn 隔离、AI tick 只由一个 worker claim。
- 本轮代码提交：`3cbbff489274d649129ef7c44020b662047bfe28`（runtime）、`369186211ba0e2c3207102b7430d12d1f8996e25`（生命周期测试）、`47719f8bcf617589af0ed6c5d1650a86f6d0afeb`（共享伤害和观察者广播）、`3db8385ab92990fb5e2cb6c6553e53fe228addb4`（共享 AI/重生）、`faeadc73bb78b759915a17431d0f3cb93de6152f`（观察者过滤）、`fc6266a8427da95e6b5585c3e284fd60a1c3e17a`（AI tick 测试）、`eefd521fda0771a850695987fac61915faf588b8`（共享状态目标校验）。
- 重要限制：该阶段代码已接入，但尚未获得最终 CI/APK 成功结果，也未进行双客户端真机验证；不能标记为验收完成。怪物位置/仇恨目标选择仍需双客户端场景压力验证。
- 队伍掉落：本轮重新扫描原始源码，确认 `源码/ZxGame/Party.cs` 存在真实 306xx 组队账本（`server_data(key=parties)`）、队长/成员/申请/邀请/离队及最多5人等规则；此前“原始源码没有 Party”的判断不准确。当前 Kotlin 工作分支尚未移植 Party 账本，`sceneRole.teamId` 仍固定为0，因此队伍掉落授权尚未实现。下一阶段先移植 Party 成员账本与登录/成员变更同步，再把掉落 ownerRoleIds 绑定击杀时队伍成员快照；不把 Union 帮会当 Party，也不擅自决定队内掉落分配方式。


- 后续并发加固：共享 AI tick 与伤害/重生共用同一实体锁，避免击杀与 AI 同时推进；AI 只由当前最近的在线可见玩家会话触发一次，并将移动/攻击表现广播给该怪物的当前观察者。攻击目标校验改用共享 runtime 与该连接的视野订阅，不再依赖会话缓存的旧 HP。
- 并发加固提交：`a2200d4725f139f9df1ec9a169b8000bae4c1ae0`、`85c15465ca749bdcf5a58f17ea77b2e6db8096ed`、`4db9cce455c4f5e256f615d8aeb90010a958d833`。


## 2026-12-20：Party 队伍账本与核心协议接入（第一阶段）

- 重新扫描 `源码.zip`：7044 ZIP entries、2176 unique C# files，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；直接读取 `源码/ZxGame/Party.cs`，确认真实账本为 `server_data(key=parties)`，队伍最多5人、每角色最多加入一队，包含队长、成员、申请人和队伍目标/等级范围。
- 新增 `PartyLedger.kt`：队伍账本JSON持久化/恢复、创建、申请、审批、加入、离队、踢人、转让队长和击杀时成员快照；损坏快照恢复时修复重复成员和失效队长。
- 新增 `PartyLedgerTest.kt`：覆盖最多5人、角色队伍互斥、队长离队移交、空队解散、成员快照稳定性及序列化恢复。
- `GameTcpProtocolServer.kt` 接入核心306xx：30601创建、30603申请、30605申请列表空响应、30607队长审批、30611邀请、30616接受邀请、30618离队、30626踢人、30628转让队长、30647队伍列表、30666按角色申请、30672招募申请、30696打开队伍面板。队伍状态写入 `server_data(parties)`；角色进入场景时60001的DSceneRoleStruct.field2携带teamId，登录后下发30695/30697，队伍变更时同步面板。
- 协议复核：原始 `CSTeamApply.cs` 将重复teamID写在field2；已按真实消息类修正，未沿用Party.cs中旧注释/读取字段1的错误。
- 代码提交：`414c42bae3254ac0f457ea5e2c1020f60474cd96`（Party账本）、`773606579d518d7841b8bb7386ce911b9d9da874`（账本测试）、`342d74ad1e65a71f0a74ac00f3128f6763d4c49a`（TCP核心接线）、`9aa3ab36b7db66e067e6ada9273e4512e32c97e1`（field2及teamId同步）。
- 未完成：306xx其他高级队伍设置/语音/跟随/队伍副本；SocialQuery 31233队伍ID查询；在线组队状态在同屏角色结构中的动态更新尚需客户端验证。
- 队伍掉落：已具备击杀时可读取的Party成员快照，但尚未接入掉落所有权/拾取授权。原版Combat.cs的60041仅发击杀者视觉奖励、物品先直接入击杀者背包；这不满足本项目的队伍共享要求。队内分配方式尚未确定，因此不擅自实现“先到先得”或“每人一份”。下一阶段把掉落所有权改为队伍成员集合，并保留领取策略为待产品规则确认。
- 验证状态：`342d74ad`对应CI run `50536883585`、APK run `50536883652`因后续提交而取消；协议合同检查步骤曾成功，但完整单测和APK构建未完成。最新提交后需要重新运行完整CI/APK，未通过前不标记为构建成功。


- Party协议补齐与边界修复：新增30609邀请列表空响应、30656邀请建队弹窗、30658接受邀请后加入邀请者所在队伍，并向新成员/现有成员推送30661/30664和队伍面板；30611按inviteType=2转发队员推荐邀请至队长30665。队伍创建现匹配原Party.cs：队长可退旧队重建，普通成员不能借创建操作移除原队伍；审批满员时不会误删申请记录。
- 原始Party.cs核对确认：30656/30658确实是邀请建队链；30672是点击招募信息按teamId申请；30609是邀请主列表。当前分支对这些消息的处理已修正。
- 本轮提交：`b6d12b7f6ea38dc1f403c83d8269197ba09896f6`（PartyLedger规则修复）、`085bc3e83b2e2c62b07a00305522fbe8b9240553`（邀请协议流程）、`de050982335cc2bc424968ededbdf1bde28c93db`（边界测试初版）、`5866bcbf870a7d8c48913924e177b5ab2aeac7d1`（修正审批满员测试）。


- CI回归修复：此前完整单测发现 `SceneMonsterRuntimeTest.sameSpawnNumberInDifferentScenesHasIndependentState` 的断言期望值错误（场景302怪物未受场景301伤害，应为满血60而非30），修正为60。代码提交 `975f625c65c08fb06f648914a4b8003c3eb7139b`。
- AI调度进一步加固：只有当前确实订阅该怪物视野的在线玩家连接才可成为该怪物AI tick执行者，避免场景内未看到怪物的玩家因距离排序错误而阻断AI。提交 `9f42647a4b2a3fed3aa7cc9c5e25ad6f1794d0d5`。
- 最新CI/APK run：CI `50537328332`、APK `50537328252`，由上述测试修复提交触发；之后AI调度修复有新提交，仍需最新HEAD最终构建确认。


- 队伍在线状态同步：角色登录/重连后，除给本人下发30697外，也向现有队友刷新完整队伍面板；角色正常断线清理后向剩余队员刷新在线状态。提交 `ac7fa95aae04488e96d940194910efa1ff025c21`。
- 已修正 Party 规则测试引用：`de050982335cc2bc424968ededbdf1bde28c93db`、`5866bcbf870a7d8c48913924e177b5ab2aeac7d1`、`975f625c65c08fb06f648914a4b8003c3eb7139b`、`9f42647a4b2a3fed3aa7cc9c5e25ad6f1794d0d5`、`ac7fa95aae04488e96d940194910efa1ff025c21`。


## 2026-12-20：社交基础信息与队伍推荐协议

- 原始源码复核：`源码/ZxGame/SocialQuery.cs` 定义31233请求f1=humanId，31234响应f1=teamId、f2=unionId、f3=humanId。Kotlin已接入查询：teamId从PartyLedger读取，unionId从UnionMembershipLedger读取，陌生角色返回0归属。
- 原始源码复核：`源码/ZxGame/TeamRecommend.cs` 定义30700查询、30701响应（f1=teamId、f2=leaderName、f3=goalSn）；只推荐非本人队伍、成员1-4人、玩家等级满足队伍等级限制、goalSn确实存在于conf_TeamTask；候选优先成员较多、再按teamId排序；无候选时不回包让客户端计时重试。
- 从原始 `源码/ZxGame/data/all_conf/conf_TeamTask.tsv` 提取真实三行目标定义（SN 1/2/3），加入Android assets `data/team_tasks.tsv`，推荐逻辑仅接受这些已验证目标；资源缺失时关闭推荐，不放宽过滤。
- 提交：`1b9a4fa1910a292f35b1da052083754ac39998da`（31233）、`1847b079668c893084ec2950cf01f84a0824fc4c`（conf_TeamTask资产）、`1729e9431b8358504f47a6c59310c21643a67363`（30700/30701）、`96e3a14a3880256bfed511668746bc89fe496b79`（未登录保护）。
- 待验证：本轮最新提交尚未通过新的完整CI/APK run；队伍掉落共享所有权/拾取分配仍未实现，队内分配策略不能擅自选定。


## 2026-12-20：Party 申请列表 30605/30606 补齐

- 复核原始 `源码/ZxGame/Party.cs`：30605 由队长查询自己的申请人列表，30606 响应字段为 f1=errCode、f2=repeated DHumanSummary；申请人条目通过 `HumanSummaryOf(roleId,name,level,profession)` 构造。
- 复核原始 `源码/ZxGame/GameData.cs`：DHumanSummary字段1=serverId(当前单服值1)、2=humanId、3=level、4=name、9=profession。
- Kotlin原处理仅返回30606 f1=0空列表，导致队长无法查看申请者。本次改为读取当前队伍账本中的 applicants，并按在线会话优先、角色数据库回退，逐个序列化完整DHumanSummary到30606 field2；无队伍或非队长仍返回成功空列表。
- 代码提交：`6ca08b9822c27fb5575e14a94a19fc15588322c9`（feat: return real party application list）。
- 验证状态：提交已触发Android CI与签名APK构建，等待本次HEAD的Actions最终结果；尚未原版客户端实机验证。


## 2026-12-20：Party 申请列表与跟随状态补齐

- 30605/30606：原始 `Party.cs` 证实队长查询自己的申请人列表，响应 f1=errCode、f2=repeated DHumanSummary；`GameData.cs` 证实摘要字段1=serverId(单服值1)、2=humanId、3=level、4=name、9=profession。Kotlin已从PartyLedger读取申请人，并按在线会话优先、角色数据库回退，返回真实摘要，不再回空列表。代码提交 `6ca08b9822c27fb5575e14a94a19fc15588322c9`。
- 61409/30652：原始 `PlayerStates.cs` 证实 EFollowState 为 None=0、FollowLeader=1、OutLine=2、Leader=3；请求1为新状态。普通成员可设置自身0..2；队长设置时影响全体其他成员；无队伍、队长跟随自己、非法状态分别返回错误。Kotlin已将跟随状态持久化到PartyLedger，按规则计算受影响成员，回30652并向队友广播；队伍面板DTeamMember.field11同步跟随状态，队长显示3。离队/踢人清理旧跟随状态。
- 新增PartyLedger测试覆盖队长设置范围、状态持久化恢复和离队清理。相关提交：`a2dcde4bae139e3e0898e65bcde56a3d4ef2f9fd`、`078abec719d4c03e1ec66bdbe734bc9cc71b0ab6`、`8140ee440cd40844911ae3df5f1d90124eed9d46`、`07bfb8fd4c840c6d37e3cb2ba9c88d0221264021`。
- 验证状态：最新代码HEAD `07bfb8fd4c840c6d37e3cb2ba9c88d0221264021` 的Android CI run `50538045096` 与签名APK run `50538045186` 已启动；本记录更新时仍在Gradle初始化阶段，尚无最终构建结论。尚未原版客户端实机验证。


## 2026-12-20：Party 设置、自动匹配、召集/队长申请与自动接受

- 30635/30636：对照 `源码/ZxGame/Party.cs` 与 `CSTeamSettings.cs`、`SCTeamSettings.cs`，补齐队长设置字段。请求：f1 goalSn、f2 applyAuto、f3 minLevel、f4 maxLevel、f8 openRobot、f9 name、f10 password（f11 pickFlag当前原服务端也未消费）；响应：f1..f4对应目标/自动申请/等级范围，f5自动匹配开始时间（仅启用时），f9 openRobot、f10 name、f11 password。PartyLedger持久化password/applyAuto/openRobot/autoMatch，DTeamInfo同步applyAuto/openRobot/password。相关提交：`e1c97783c2be7fbee389b99a89c2bcd549010412`、`837533afeb1e3e634121ae0bce57964d026d48a9`、`653b9393b30dfe514fae7bc143da0e0125d70db1`、`9950481003fa7c86f42fe1e7fe6ca506d9890bf1`。
- 30667/30668、30669/30670：队长开启/取消自动匹配，持久化autoMatch并按原协议返回目标和时间。30620/30622队长召集在线成员；30630/30631/30632队员申请队长、队长收到申请；30629/30662批准后变更队长并广播。相关提交：`330d5f907f068018535e781a3d7bbb9b1bfdde92`、`599d1c43f956f3424d5df80ba563511472521b90`、`51b8b71a1b6cdabacc440ac3d8c832f10fff0cbc`。
- 30653自动接受：对照 `源码/ZxGame/TeamGroup.cs`，flag=1开启并把已有申请者按名额加入；flag=0关闭并把首位待申请者推给队长。30603申请路径在AutoAccept开启时即时入队，通知申请者30661、现有队员30664并刷新30697；队伍满员后申请继续留待处理，跨队成员不会重复加入。30672仍按原逻辑仅申请，不错误触发自动接受。PartyLedger持久化autoAccept。相关提交：`af59b3c73424830af98dcb678ad7e515f05dc3f8`、`0d31a5869262c109f9ded14e3c3f37a6156807cd`、`0a92d1882eb5771164bf1ec6fb9af23fcff5c16f`。
- 新增设置权限/持久化、自动匹配状态、自动接受/队伍容量/跨队互斥测试。
- 验证：此前HEAD `07bfb8fd4c840c6d37e3cb2ba9c88d0221264021` 已通过Android CI与签名APK构建，发布版本 `testserver-v0.5.25`。本轮较新的HEAD `0a92d1882eb5771164bf1ec6fb9af23fcff5c16f` 的CI run `50538545454` 与签名APK run `50538545537` 当时仍在运行；协议契约检查已通过，web注册回归与签名APK构建尚未结束，故本轮新功能未宣称构建通过。尚未原版客户端实机验证。


## 2026-12-20：集结群/副队长/就位/语音协议移植

- 对照原始 `源码/ZxGame/TeamGroup.cs` 与消息类，新增PartyLedger持久化：teamType、viceLeaders、voiceStates、readyStates、readyLast；队员离队/被踢时同步清理副队长、语音和就位状态。
- 30679/30689：队长在普通队(0)与集结群(1)间切换，按原客户端语义调整FREE/LISTEN状态，广播30680/30690并刷新队伍面板。
- 30681/30682：队长/副队长发起就位确认，30秒冷却、清空上一轮答复并向全队广播发起者名字；30691/30692记录队员同意/拒绝并广播。
- 30683/30684、30685/30686：队长任命/撤销副队长，限制最多2名，仅队员可被任命，广播变更并刷新面板。
- 30693/30694：队员切换FREE/LISTEN/SILENT(1/2/3)，重复状态静默，广播并刷新面板。
- 30554/30555：按队伍ID查询集结群信息，返回队名、队长、成员、在线人数和队长名；未知ID返回空体。
- DTeamBaseInfo字段11/12同步teamType与repeated viceCaptainIds；DTeamMember.field12同步voiceState。
- 新增PartyLedger测试覆盖队伍类型切换、管理者语音保留、副队长权限/人数限制、就位冷却、队员答复、语音持久化及离队清理。
- CI曾发现一条旧自动接受测试断言错误：角色101已属于另一队，`apply()`按设计拒绝将其加入申请列表。已修正测试断言，不改变跨队成员互斥规则。
- 相关提交：`98421398868f46a5d002d42c4b5db6543f92ee9d`、`817899f8aa7ffa7504c42a77e34382247145757f`、`d0a3506e5b29e3e9485879c7598f66e06ae27ec9`、`838378c0963ea54d0f40bc24c07926ef699e0223`。
- 验证：此前签名APK在 `0a92d188` 构建成功，但该HEAD的完整CI有一条自动接受测试断言失败（已纠正）。本轮集结群代码及测试当前等待最新HEAD CI/APK验证；未进行客户端实机测试。



## 2026-12-20：队长交接状态一致性与版本号

- 修正队长转让/队长离队后的副队长名单：新队长不再同时残留在viceLeaders中，避免DTeamInfo重复标记队长和副队长；增加转让后再离队的回归测试。
- 版本号提升至0.5.26 / versionCode 78，避免新签名APK继续覆盖0.5.25旧测试版本。
- 提交：`f287ba02a980c53286560c84fdc8549eb29b6d0e`、`8007dd407ae0a853de3fe110bd1dfbf697bf2c42`、`646192a30003eb332da701925c34b61ec96163ef`。
- 上一轮验证的0.5.25签名APK已由Actions成功重建并覆盖原release资产（SHA256: `5343a1948b61521fa045d4b85757e3a0132eb8d458e825a6c9a9697739ba1ee6`）；但新版本0.5.26需等待本轮Actions完成。


## 2026-12-20：队伍设置 PickFlag 协议字段

- 对照 `CSTeamSettings.cs` 与 `DTeamBaseInfo.cs`，补齐请求 field11 `pickFlag` 的存储、持久化及 DTeamBaseInfo.field15 回显。
- 当前只保留并回显该协议值，不推断其掉落分配含义，也不改变现有奖励归属；队内掉落策略仍待确认原客户端枚举/行为证据。
- 新增设置字段跨重启回归断言。
- 提交：`17e13309a844d987424afa3e8021073ec25a09cb`、`ee31ac8a53cbea3d034115cacb0682c4850ea670`、`db6887ffab9884958db9eb2d406ae4e7bfbcfb7d`。


## 2026-12-20：共享掉落所有权账本第一阶段

- 新增 `SharedDropLedger`，以持久化 `server_data(shared_drops)` 保存掉落ID、场景、spawnSn、物品、击杀者、击杀时队伍ID、PickFlag及不可变的eligibleRoleIds快照；记录最多保留最近5000条，兼容空/损坏旧数据。
- 怪物击杀时在队伍账本锁内快照当前队伍成员；单人击杀仅记录击杀者。掉落记录与原有背包发放/视觉掉落链分离，防止成员事后加入队伍获得历史掉落权限。
- 60096拾取时，对已登记掉落执行击杀时eligibleRoleIds校验；不属于该队伍快照的角色返回失败，不允许通过猜测dropId领取。
- 新增SharedDropLedgerTest：队伍快照、单人所有权、重复ID/非法记录、持久化恢复、损坏数据和历史记录上限。
- **未实现队伍内具体分配**：当前仍沿用既有击杀者即时入包行为；虽然记录了队伍成员权限和pickFlag，但在客户端枚举/行为未证实、产品未确认之前，不实现先到先得、队长分配、轮流或每人独立发放。队伍成员共享地面拾取和库存分配仍是下一阶段缺口。
- 提交：`22fef5640bb127b00f53661a9ce356e51bb6d82d`、`77f84acfbe5b63a8330468d17e06f9b09d97f2d0`、`a5b44166ce6b88a9306bfd3744bae79be7553e6c`、`b566e79c17c68a77d162bdf7fa4755f76c67bfd1`、`12d6b1c084300a7e7544f7b691da1a1e5f3c9390`。
- 版本号提升为0.5.27 / versionCode 79，等待最终CI与签名APK验证；未进行客户端实机测试。


## 2026-12-20：共享掉落拾取安全边界修正

- 依据原版 `Build60001.cs`，60041消息结构是位置field1、repeated DItemView field2、dropSn field3、dropperId field4；DItemView包含sn/count/quality/itemId。原版 `DDropItem` 的eligiblePickUpRoleIds字段11并不等于60041载荷，不能把它直接塞入60041。
- 原版 `TeamGroup.cs` 未找到PickFlag枚举或实际分配逻辑；`CSTeamSettings.cs`只证明请求field11是整数，`DTeamSetting.cs`响应field12回显整数。当前无法从给定源码证明0/1/2各自分配含义。
- Kotlin拾取处理已修正：掉落账本存在时，只有击杀者且有本Session待处理记录才会收到成功60097；队伍其他成员即使在eligibleRoleIds快照中，也暂不被谎报拾取成功。队内分配策略未确认前不发放物品，避免虚假成功或重复奖励。
- 共享掉落账本和拾取保护提交：`22fef5640bb127b00f53661a9ce356e51bb6d82d`、`77f84acfbe5b63a8330468d17e06f9b09d97f2d0`、`a5b44166ce6b88a9306bfd3744bae79be7553e6c`、`b566e79c17c68a77d162bdf7fa4755f76c67bfd1`、`c31216e93eea8f34dff5cf60f28e5c3c588e915e`、`b86e3ee73894c98766980e2132f556a5d530b373`。
- `12d6b1c` 对应的签名APK构建失败，日志明确为 `SharedDropLedger.kt:96` 的集合类型 `takeLast` 不兼容；已在 `c31216e` 修复。最新CI/APK针对 `b86e3ee` 正在排队/运行，尚未宣称通过。


## 2026-12-20：0.5.27 构建验证完成

- 对应代码HEAD：`b86e3ee73894c98766980e2132f556a5d530b373`（之后仅追加GAP文档）。
- Android Test Server CI：run `50539815710`，completed / success；全量unit test suite、debug APK build、checksum与上传步骤均成功。
- 永久签名APK：run `50539815695`，completed / success；签名构建与Release资产发布成功。
- Release：`testserver-v0.5.27`，APK `zx.server0.5.27.apk`，大小1,426,097 bytes；GitHub资产SHA256：`5b2c42f81b74c105b459e3c8d4d39347aa2ec59a39f02532ff30bcc6926a3412`。
- 下载：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.27/zx.server0.5.27.apk`；校验文件：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.27/SHA256SUMS.txt`。
- 本次签名APK包含共享掉落账本和拾取保护，但不代表队内分配功能完成；尚未做双客户端实机验证。


## 2026-12-20：PickFlag 源码追查补充

- 全量检索ZIP后，`PickFlag` 在可读C#业务源码中的命中仅有 `Party.cs` 的30635协议注释；其字段循环实际只处理1/2/3/4/8/9/10，**没有处理请求field11**，也没有发现PickFlag枚举或掉落分配逻辑。
- `CSTeamSettings.cs`定义上行field11，`SCTeamSettings.cs`定义回显field12，`DTeamBaseInfo.cs`定义field15；这些仅证明数据结构，不证明取值语义。
- 因此服务端保留pickFlag原值并回显是协议兼容性处理；不可将0/1/2臆测为自由拾取/队长分配/轮流拾取。需要客户端代码、配置或实测协议样本才能继续。


## 2026-12-20：共享掉落ID重启连续性修复（0.5.28）

- 修复固定从1,000,001开始分配dropId的问题：进程重启后可能与持久化账本中的旧ID冲突，导致新掉落记录创建失败。
- `SharedDropLedger.allocateDropId()`现在在账本同步锁内从持久化`nextId`分配单调递增ID；恢复时沿用JSON的nextId，并以保留记录最大ID+1作为下限。
- 怪物击杀路径改为从共享账本分配ID，不再使用每进程重置的AtomicLong。
- 新增重启恢复回归测试：跨多次encode/decode仍连续分配，不复用旧ID。
- 提交：`118c9f8fa463d5802e01d5dad812c1ddc7b630cf`、`17e168db3884c3863b44230c8de5b2640ed5cf8c`、`4f72a84c8c19fef66a2d9cb22dfac8a06c6e13fe`、版本号提交`233d9e63af7eeea21cdddcffa7a10288cbcfa2b6`。
- 版本号：0.5.28 / versionCode 80。等待本轮CI和永久签名APK验证；未进行客户端实机测试。


## 2026-12-20：掉落领取成功判定加固（0.5.29）

- 修复未知dropId因ownership为null而落入成功分支的问题。
- 修复库存写入失败仍回60097 result=0的问题；失败时恢复session pending claim，返回result=1供客户端重试。
- 将当前已验证的领取规则集中到`SharedDropLedger.canClaim`：必须存在账本记录、当前角色是击杀者、在击杀时资格快照内且session仍有pending claim。队友资格不等于已获分配权限，PickFlag语义未证实前仍拒绝队友领取。
- 新增单测覆盖未知ID、队友、非队友、无pending claim和击杀者有效领取。
- 相关提交：`77a311156db88a67f95f1792049a3e35989090b9`、`b8489bc8fb799268598a4c8cc69a6a3eba1f5632`、`5b0ec3e35628f0ff35c2e4e1695277cf7d097938`、`48b0fc861e7be7c4da5fc9caa2a9b7821889fdbe`、版本提交`6256cfa049d32adcae4d53aa2852e20b0765fb2a`。
- 版本号：0.5.29 / versionCode 81。等待CI和永久签名APK验证。


## 2026-12-20：共享怪物AI状态隔离修正（0.5.29候选构建）

- `SceneMonsterRuntime.aiState()`原先向会话代码暴露可变的场景全局AI状态引用；现已移除该接口。
- 移除会话本地`monsterAiStates`镜像和玩家回城时对其执行的`resetForTownRevive`。玩家回城不再重置其他观察者正在共享的怪物仇恨/攻击冷却。
- 共享AI推进仍由`SceneMonsterRuntime.tickAi`在实体锁内原子执行；会话只管理视野订阅，不持有或重置全局AI对象。
- 代码提交：`8877f20245157c2f24e23377712ee6d7d519ff2c`、`5f2a78044069495c3b45e990b4b2184bf6ce7578`。
- 当前最新CI/APK针对`5f2a780`排队；先前0.5.29构建仍在运行，必须以包含全部最终提交的最新构建为准。



## 2026-12-20：0.5.29拾取编译修复与重复请求防护

- 针对HEAD `5f2a780` 的永久签名构建日志，修复 `GameTcpProtocolServer.kt` 中60096拾取处理的Kotlin可空类型错误：在成功分支显式确认账本记录与session待领取项均存在，避免将nullable Pair/DropRecord传入背包处理。
- 进一步修复重复60096请求的风险：权限检查通过后必须从session pendingDrops中原子移除本次领取项；若该项已被前一个请求消费，则拒绝并回result=1，不再使用先前读取的pending快照作为回退值，避免重复请求重复发奖。
- 提交：`0e5d00a93d444db6ff1852fe2bef1dfc5675e60d`（可空类型编译修复）、`6176a475175c02ab009fbbd985591345599d39a6`（重复领取拒绝）。
- 原始ZIP重新全量检索：7044个条目、2176个C#文件，SHA256仍为 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。在整个ZIP中，`PickFlag`只出现在Party.cs及四个协议结构文件；`eligiblePickUpRoleIds`和`belongRoleTeamId`只出现在DDropItem协议结构定义，没有业务构造/分配调用。故目前仍无证据决定队伍内领取策略。
- 最新代码HEAD `6176a475175c02ab009fbbd985591345599d39a6` 的Android CI与永久签名APK构建已触发，run分别为 `50541086991`、`50541087131`；等待结果，尚未宣称构建通过。
- 当前功能边界：怪物共享HP/死亡/重生/AI持续推进；共享掉落账本持久化击杀时队伍快照和ID；拾取校验未知ID、击杀者权限、pending状态和重复请求。**队伍成员之间真正的掉落展示/分配/领取仍未完成**，不能将账本资格快照描述为已实现共享领取。



## 2026-12-20：共享掉落场景对象与队伍视野广播（0.5.30候选）

- 对照原始协议模型确认：`DSceneUnit` field15为`DDropItem`；`DSceneUnit`在`SCSceneObjectEnterView`中通过repeated units传输；`DSceneObject.SceneObjectType`枚举值14为`DROP`。此前服务端只有60041飘字/飞入效果和账本，未构造真正的地面掉落场景对象。
- 新增地面掉落对象构造：DSceneUnit包含base对象（id=dropId、sn=itemSn、位置、type=DROP）和DDropItem（itemSn、击杀者、队伍ID、数量、monsterSn、击杀时eligiblePickUpRoleIds）。
- 新增按击杀时成员快照的视野过滤：队伍成员在线且处于场景掉落附近时收到60003；后来进入场景/移动进入视野时通过refreshSceneMonsters同步现存掉落；离开视野时发60004。
- 击杀时向在线且符合eligibleRoleIds快照的成员广播掉落对象；击杀者60096成功消费后从持久化账本移除，并向当前可见的合资格成员广播60004，避免场景内残留。
- 新增SharedDropLedger可见性/消费测试；移除记录持久化于shared_drops，避免重连后重新显示已消费对象。
- 原始ZIP本轮重新校验：7044 entries、2176 unique C#、SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。协议中Drop对象结构和DROP枚举值有明确证据；PickFlag分配语义仍没有业务实现证据。
- 版本号提升为0.5.30 / versionCode 82；CI APK命名改为读取Gradle真实版本，修复旧workflow始终错误标为0.5.21的问题。
- 代码提交：`1c61dd6c54c9d7bb61d0b2e3718e505308f0a0c6`（账本视野/消费接口）、`74415e5a3c16938c6881713b91c62d4860a60e4c`（测试）、`b4d5dfc15f2c9426bfd617eefae3afe3a8ed9949`（60003掉落场景对象与广播）、`8d9d6612620f811f956b54925de79244fc3eaadd`（版本升级）、`b1d67a4b7a8b839028eecc82c0b5f3ec0d341b0c`（CI版本化命名）。
- 最新HEAD `b1d67a4b7a8b839028eecc82c0b5f3ec0d341b0c` 的Android CI run `50541625479` 正在运行；永久签名APK run `50541620122` 对应同一份应用代码和0.5.30版本，正在构建。完成前不宣称0.5.30可下载。
- **限制仍在**：当前可见成员可看到地面掉落对象，但队内谁能实际领取/物品如何分配仍只允许已验证的击杀者领取；PickFlag含义未知，不能宣称完整队伍共享领取已经完成。

- **0.5.30构建验证完成**：Android CI run `50541625479` completed/success，协议契约检查、web注册回归、全量单元测试、Debug APK构建、checksum及上传全部通过；永久签名构建run `50541620122` completed/success。
- Release：`testserver-v0.5.30`，APK `zx.server0.5.30.apk`，大小1,426,993 bytes；GitHub Release SHA256：`7d2a0cef3d5f380f76b3aae9c2cff5bdb86850ca00eddc8af432cc92c362902b`。
- 下载：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.30/zx.server0.5.30.apk`；校验文件：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.30/SHA256SUMS.txt`。
- 本次构建验证的是地面掉落场景对象/视野同步及账本代码。队伍内真正的拾取分配仍只允许击杀者领取，不能把队伍可见误报为队友可领。


## 2026-12-20：队伍设置 PickFlag 回包修复（0.5.31候选）

- 重新核对原始 `SCTeamSettings.cs`：`PickFlag`明确是响应字段12；字段13是`FromWhere`。原0.5.30的30636回包只写到字段11，漏掉字段12，虽然请求字段11已被服务端保存进`PartyLedger.pickFlag`，但客户端读取设置时拿不到回显值。
- 已在30636响应中补充`int32(12, updated?.pickFlag ?: 0)`，并修正协议注释；不推断PickFlag的枚举含义，也不改变任何拾取授权策略。
- `PartyLedgerTest.leaderSettingsArePersistedAndNonLeaderCannotChangeThem`已覆盖队长更新PickFlag、编码重启恢复及非队长禁止修改；本次回包字段修复将由Android CI完整测试验证。
- 原始ZIP本轮复核：7044 entries、2176 unique C#、SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。`Party.cs`注释确认请求field11是PickFlag，但原始Party.cs处理循环未处理field11；Kotlin端已保存该字段，当前补齐下行field12。
- 版本提升为`0.5.31 / versionCode 83`。代码提交：`91b7376d528e60ae0ad06da13313a073c32b5afb`。等待CI与永久签名APK结果，尚未宣称0.5.31可下载。


## 0.5.31 发布验证完成（2026-12-20）

- Android CI run `50542056905`：completed/success；协议契约检查、web注册回归、全量单元测试、Debug APK构建、checksum及上传全部通过。
- 永久签名构建 run `50542056920`：completed/success；签名APK构建、版本化命名、Release发布全部通过。
- Release：`testserver-v0.5.31`；APK `zx.server0.5.31.apk`，大小 1,427,061 bytes。
- APK SHA256（GitHub Release asset digest）：`a6970f19f9fd4bb79b198e2361a39db34a4faed51d5ad8ff63ab9333dcdee6b9`。
- SHA256SUMS.txt asset digest：`d849b82ee06fb99e8d64b3a8555a6a7e8c701a06d0725ac17653298894bde05e`。
- 下载：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.31/zx.server0.5.31.apk`。
- 本轮源文件复核：`DDropItem.cs`明确字段6=pickupType、7=belongCountdown、8=bind、10=belongRoleUnionId、11=eligiblePickUpRoleIds、12=dropItemDetail；这些字段虽为可选序列化字段，但源码没有揭示其业务取值/规则，当前不填猜测值。
- `SCTeamSettings.cs`确认响应field12=PickFlag、field13=FromWhere；`CSTeamSettings.cs`确认请求field11=PickFlag。原始`Party.cs`的30635处理循环只应用field1..4、8..10，注释虽标注field11但该循环没有写入PickFlag；本移植端保留请求field11的持久化，并已在30636响应field12回显。
- 当前队伍掉落：场景可见和击杀时队伍资格快照已实现；队友实际拾取/分配策略仍无客户端/服务端业务证据，不能擅自开放领取。怪物共享HP、死亡、重生和AI第一阶段仍保持。


## 0.5.32候选：恢复原版60096无PendingDrops时的视觉确认（2026-12-20）

- 对照原始`源码/ZxGame/Item.cs`第40-52行：当session的`PendingDrops`为空时，原版仍返回`60097 result=0 + dropItemId`，注释明确这是“别处/历史掉落”，只触发客户端飞入身上动画，不重复发放物品。
- Android移植之前把`pendingDrops == null`一律拒绝，导致持久化地面掉落在重连后无法清理；并且场景转移时清空pending队列，但没有清理持久化ledger，回到原场景后同样会出现无法完成视觉拾取的掉落。
- 修复：`SharedDropLedger.canClaim`只验证记录存在、击杀者身份和击杀时资格快照；`60096`遇到无pending记录时只返回成功视觉确认、移除该掉落ledger并广播60004，不发放第二份物品。未知dropId、队友、非队员仍拒绝。真正补发物品仍只走原pending claim路径。
- 场景转移不再清空当前角色的pendingDrops；账号登录、角色重连/注销仍清理session队列，避免身份串用。
- 更新`SharedDropLedgerTest.pickupClaimRequiresKnownDropKillerEligibilityAndPendingState`，覆盖无pending时仅允许击杀者完成视觉确认，队友/外人仍不能领取。
- 原始ZIP本轮复核：7044 entries、2176 unique C#、SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。二进制扫描确认上传包内没有客户端Unity DLL；拾取规则的额外客户端证据仍缺失，队友物品分配策略不作猜测。
- 版本升级为`0.5.32 / versionCode 84`。相关代码提交：`42dca2cb2f077098d3c2b69bf1ca6e2aa48afbda`、`0b4abc659ae064dd6c0315a8e95612e1242de01b`、`f3f81a188e627d4c2924e2cdeb53b1c0738a33d2`。等待CI验证。


## 2026-12-20：共享怪物接入原版基础属性（当前工作分支）

- 本轮重新扫描完整 `源码.zip`：7044个ZIP条目、7044个唯一路径、2176个C#文件；SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。逐目录确认ZxGame原始数据、Debug/Release重复资源、ZxUiShell发布资源和ZxProtocol程序集均在清单中；未发现路径遗漏或重复条目。
- 使用原始 `ZxGame/data/all_conf/conf_Creature.tsv` 的 `attrSn` 连接 `conf_CreatureCommonAttr.tsv`，并用 `conf_Attribute.tsv` 核对 value-id：11=HP上限、71=攻击、91=防御。当前scene_301实际使用的28种怪物模板均能解析出对应三项属性。
- 发现并修正当前共享怪物运行时的一个真实转换缺口：`SceneMonsterRuntime.Entry`原先统一按 `60 + (level-1)*30` 生成最大HP，未使用原版怪物配置。现将scene_301的28种怪物HP/攻击/防御原始值映射到运行时；新生成的场景对象HP、共享实体初始HP及重生HP统一使用配置HP；玩家攻击怪物时的防御值也从同一配置记录读取，不再使用独立且容易漂移的防御表。
- 增加共享怪物配置HP及重生回归测试。未修改AI怪物对玩家伤害的3..7随机值，因为本轮尚未找到能证明该随机范围的原版AI伤害公式/配置依据。
- 本轮代码提交后以对应HEAD的Actions为准；未完成的验证不提前关闭缺口。
- **仍开放的转换缺口**：scene_302及后续场景资源未导入Android assets；其他场景怪物模板属性未接入；原版怪物AI攻击伤害/技能选择/仇恨参数仍未全量转换；真实掉落仍需沿 `Creature.drop → Award → AwardRand` 核对随机语义并接入；队内掉落实际分配/领取策略仍缺客户端/服务端业务证据。


## 2026-12-20：scene_301 怪物掉落配置链首轮接入

- 全量复核 `源码.zip` 后，继续沿原版配置追踪：scene_301的28种怪物模板中，24种有有效 `Creature.drop` 奖励ID，4种配置为0；17个不同的 `conf_Award.sn` 均能找到，所有引用的 `randomItemIdN` 都能匹配 `conf_AwardRand.groupId`。
- 已从原始 `conf_Creature.tsv`、`conf_Award.tsv`、`conf_AwardRand.tsv` 提取scene_301专用资源：`creature_drop.tsv`、`award_drop_slots.tsv`、`award_rand.tsv`。覆盖28个creature模板、17个Award、131个随机槽位和17个Rand组。
- 配置证据：普通怪物样例 `2003042` 为 `randomType=0`，概率字段37600/1000000，槽位按dropRate选择组；狂暴怪物样例 `2004002` 为 `randomType=1`，6个重复组槽位各自独立，前4个10000/10000、后2个5000/10000。Rand组内部按 `baseWeight` 加权选物品；权重为0的条目不进入抽取。
- Kotlin新增 `CreatureDropCatalog`，将这两种随机模式与原始配置接入击杀奖励；一个击杀可以生成多个独立掉落对象，分别写入共享掉落账本、广播场景对象并写入击杀者背包。原有等级发药占位逻辑已从击杀奖励路径移除。
- 增加普通随机池、重复独立槽位、全局掉落率关闭和概率失败测试。
- **重要限制**：原版 `Combat.cs::GrantKillRewards` 自己仍明确标注真实掉落为TODO；因此当前是依据原始配置结构实现的配置驱动抽取，不宣称复刻了未存在于C#服务端的运行时算法。scene_301所用的概率/槽位解释已按字段和值分布实现，但需继续对照客户端表现和更多配置样本验证。
- **仍开放缺口**：`dropType`完整枚举语义、`dropBagFull`背包满规则、Award的货币公式（roleExp/money）、随机池与队伍PickFlag的关联规则、其他场景怪物掉落配置未导入。不得把BoxPrize的最大baseWeight保底选择当作怪物真实随机算法。


## 2026-12-20：队伍掉落规则与场景301-306掉落表扩展

- 原始证据：源码/ZxGame/data/all_conf/conf_Localize.tsv 的 1000004235/1000004236 分别为“自由拾取/轮流拾取”；1000007076 明确说明自由拾取只能拾取自己击杀的怪物掉落，轮流拾取按组队排序。CSTeamSettings field11 为 PickFlag，SCTeamSettings field12 为 PickFlag。
- 原始配置覆盖：重新读取 scene_301.tsv 至 scene_306.tsv，提取全部怪物模板及其 conf_Creature.drop → conf_Award → conf_AwardRand 关系；共151个唯一怪物模板、69个Award、479个Award槽位、88个随机组、778条组内物品权重行。scene302-306的所有正数Award及引用组均可解析，无缺失引用。
- Kotlin：PartyLedger持久化队伍顺序轮转游标；PickFlag仅接受0=自由拾取、1=轮流拾取，未知值安全回退为自由拾取。自由拾取快照仅击杀者可见/领取；轮流拾取按当前队伍成员顺序循环分配领取人，队友可见，只有被分配成员可领取。
- SharedDropLedger新增assignedRoleId和granted持久状态；60096领取时校验被分配角色，背包满载时按配置数量重试，成功后移除场景掉落并广播离开视野。掉落归属使用分配角色，击杀者与领取人分离。
- 配置资源改为gzip+Base64压缩资产，覆盖301-306的全部151个怪物模板，避免新增资源膨胀；保留原始dropType/dropBagFull字段，但其完整运行语义尚无服务端实现证据，未据此编造额外规则。
- 边界：轮流拾取“按组队排序”的本地化文字可证实顺序分配，但首次领取顺序及队伍成员变动时原版游标重置策略仍未由C#服务端实现证实；当前以队伍成员列表顺序和持久化游标实现可重复的轮转策略。货币公式、固定奖励组/固定物品仍未接入怪物奖励。


## 2026-12-20：怪物掉落物品品质与堆叠规则

- 来源：源码/ZxGame/data/all_conf/conf_Item.tsv。六个场景全部掉落随机组引用到277种不同正数物品SN，277种均可找到物品配置；其中overlapNum分布为1（176种）、999（101种），itemQuality分布为0（214种）、2（30种）、3（22种）、4（11种）。
- 转换：新增压缩资源 drop_item_meta.tsv.gz.b64；CreatureDropCatalog将conf_Item的itemQuality/overlapNum与AwardRand的物品数量合并到每条抽取结果；SharedDropLedger持久化品质和堆叠上限；击杀入包与背包满载后的拾取重试均使用相同配置，避免品质丢失和统一按999堆叠。
- 旧掉落账本兼容：历史记录缺少品质/堆叠字段时按旧行为quality=0、overlap=999恢复；新记录使用源配置。
- 尚未转换：物品绑定、限时、离开副本删除等规则需确认conf_Item与conf_ItemRule的实际关联，当前未推测。


## 2026-12-20：多堆叠掉落入包完整性

- 审查GameDatabase.addInventoryItem发现：原函数只写入min(overlapNum,count)，遇到conf_AwardRand数量5/10且overlapNum=1时会静默丢弃剩余数量。
- 修复：新增addInventoryItems，在单个SQLite事务中先填充相同品质的现有堆叠，再按conf_Item.overlapNum拆分剩余数量为多个物品行；击杀即时入包和60096背包满载重试均发送所有SC_ITEM_CHANGE，确保数量不截断。
- 新增splitInventoryCount单元测试覆盖不可堆叠数量5、堆叠上限999时数量1000以及非法输入。


## 2026-12-20：怪物属性表由硬编码改为原始配置加载

- 原始链路已核实：conf_Creature.attrSn -> conf_CreatureCommonAttr.sn；属性数组中的value-id 11=HP、71=攻击、91=防御（conf_Attribute.tsv定义）。此前误把conf_CreatureCommonAttr描述为空，重新读取原始Release数据后确认其实际包含有效属性。
- scene_301实际使用的28种怪物模板均能解析出正数HP/攻击/防御；例如山猪21001 attrSn=95 -> HP79/攻击20/防御11，狂暴野狼21101 attrSn=180 -> HP1280/攻击35/防御14。
- 转换：新增CreatureCombatCatalog与压缩资源 creature_combat.tsv.gz.b64；运行时按creatureSn查找源配置，替代GameTcpProtocolServer中的28条手写属性映射。加载失败时保留旧的等级公式回退。
- 当前接入：怪物出生/共享运行时HP上限使用源HP；攻击、防御随Spawn保留。怪物AI当前攻击伤害仍遵循现有Scene.cs验证到的3..7随机逻辑，不擅自改成攻击属性计算；玩家对怪物伤害公式也不据此猜测。


## 2026-12-20：修正怪物属性资源覆盖并补齐场景301-306

- 对源码ZIP重新按scene_301至scene_306的type=2怪物出生行核对，发现前一提交的压缩资源实际只有scene_301部分模板，未达到此前记录的151种覆盖范围；现已按conf_Creature.attrSn -> conf_CreatureCommonAttr属性数组重新生成完整资源。
- 新资源覆盖六个场景共151种唯一怪物模板，其中150种具有正数HP/攻击/防御；黑节竹22001的原始配置为HP=10、攻击=0、防御=99999999，按源值保留并单独测试，不擅自修正。
- 修复初始样本回退路径：即使scene_301出生点资产加载失败，也会尝试从怪物属性目录填充HP/攻击/防御，而不是退回等级公式HP。
- CreatureCombatCatalog增加加载数量日志和失败日志；新增对特殊源属性值的回归测试。
- 目前运行时仍只启用scene_301；302-306属性数据已完整准备，后续需随对应场景出生点/场景逻辑接入。攻击/防御公式仍未推测。


## 2026-12-20：轮流拾取游标回归覆盖与属性表边界复核

- 新增PartyLedger测试：按队伍成员顺序轮流分配、游标跨进程序列化恢复、队伍成员变更后按当前成员数量取模，保证不会分配给已离队成员。
- 进一步核对conf_CreatureAttr：其creatureSn字段实际只出现1..8，与conf_Creature.attrType类别相符；level字段是等级区间，不能误当成场景怪物模板SN。源码服务端未找到该表的读取/应用代码，因此暂不将它覆盖到已由conf_Creature.attrSn -> conf_CreatureCommonAttr确认的怪物属性上。
- scene_301至306的151种模板均未发现可直接按creatureSn匹配的CreatureAttr行；是否按attrType+level叠加/替代CommonAttr，仍需客户端配置消费逻辑或可靠运行证据确认。
- 本轮不改变轮流拾取算法，只补齐其顺序和持久化测试；不更改未经证实的怪物属性优先级。


## 2026-12-20：掉落背包发放增加SQLite幂等键

- 发现掉落发奖与共享掉落账本是两个独立持久化步骤：若背包事务成功后进程立即退出、共享掉落granted标记尚未写入，重连拾取重试可能再次发放同一掉落。
- 新增inventory_grants表，使用dropId生成稳定grantKey；背包物品变更与grantKey写入处于同一个SQLite事务。
- 击杀时即时发奖与背包满/重试拾取共用同一个grantKey。重复执行时若该key已由同一角色成功提交，返回空变更列表但视为成功，不重复增加物品；若key归属不同角色则拒绝。
- 数据库版本从20升至21，新增显式升级迁移；既有角色、背包和服务器数据均保留。
- 这解决“物品事务已提交但共享掉落账本标记尚未提交”造成的重启重复发奖窗口。若进程在掉落账本创建前崩溃，仍需后续处理掉落生成整体事务边界。


## 2026-12-20：共享怪物延迟攻击击杀后失效

- AI攻击施法后存在约550ms延迟命中窗口；窗口内若其他队员先击杀同一只共享怪物，旧逻辑仍会对原目标玩家结算伤害。
- 新增SceneMonsterRuntime.isAlive(sceneSn, spawnSn)，通过共享实体锁读取权威死亡/HP状态。
- 延迟伤害结算前重新检查共享怪物仍存活；若已死亡或实体不存在，则取消这次延迟命中。重生后可正常再次攻击。
- 新增回归测试覆盖存活、击杀后失效、错误场景拒绝、重生后恢复。
- 不改变未经原版证据确认的怪物攻击伤害公式。


## 2026-12-20：共享怪物复活节奏与观察者门控（0.5.39）

- 原版证据：源码/ZxGame/Program.cs 定义 MON_RESPAWN_MS = 25000；Combat.cs 在击杀时设置 RespawnAt = TickCount64 + MON_RESPAWN_MS；Scene.cs 仅在计时到期且玩家距离怪物不超过 MON_R_IN 时复活。MON_R_IN=100m。
- 原版 Scene.cs::RespawnMonster 在复活后将首次AI行动延迟随机设置为800-3000ms。
- 服务端统一采用25秒固定复活冷却，不在玩家加入/重新进入场景时重置或立即复活；冷却到期后，仅当场景内至少一名在线玩家距离出生点100m以内才真正复活。无人观察时保持死亡状态，玩家进入范围后才在下一次调度扫描中复活。
- 复活后首次AI行动增加800-3000ms随机缓冲，降低复活包与AI移动/攻击包同时到达造成的客户端瞬时负载。
- 新增按场景共享的450ms复活扫描领取锁：多人会话不再各自重复遍历全部怪物；每个场景每个扫描窗口仅一名工作线程处理复活。每只怪物的复活状态仍由实体锁保证原子性。
- 新增测试覆盖无观察者不复活、冷却未到不复活、到期且有观察者才复活、并发扫描只被一个线程领取。


### 2026-12-20 — 队伍共享掉落库存发放事务回归补强
- `GameDatabase.addInventoryItems` 的 `grantKey` 先在SQLite事务内占位，再更新背包；相同key同角色重试返回空变更，其他角色复用同key拒绝。
- 新增 `GameDatabaseInventoryGrantTest`，通过Robolectric实际SQLite覆盖：重复发放不重复入包、不同角色不能盗用key、背包写入失败时grant占位回滚、全新数据库建表、v20升级v21保留既有数据。
- `app/build.gradle` 增加Robolectric 4.14.1和Android资源测试支持。
- **状态（2026-12-20复核）**：SQLite事务集成测试已在提交 `4a843d028c99ecc351982e8ff8f2e4951dfd6b31` 通过CI（run `50550099724`）：协议合同回归、Web注册回归、完整单测（含Robolectric SQLite测试）、Debug APK构建及APK校验/上传步骤全部成功。测试夹具按 `account_id + role_name` 查询真实 `role_id`，不再依赖 `last_insert_rowid()`。这只关闭自动化测试验证，不代表队伍掉落实机端到端验收完成。
- **边界**：掉落账本和库存都存于同一SQLite数据库，但当前分属不同事务：先持久化掉落记录，再以稳定grantKey发放库存，最后标记账本granted。崩溃后重试依靠grantKey幂等，设计上可避免重复发奖；仍需补充事务边界故障注入/进程重启测试，验证各崩溃点的恢复行为。

- 补充进程重启恢复集成测试：模拟背包事务已提交、`SharedDropLedger.granted` 尚未保存时退出；重启后从 `server_data` 恢复掉落记录，使用相同 `monster-drop:<id>` 凭证重试，必须返回空变更且背包数量不变，再持久化 granted 状态。该测试等待当前CI验证。

- 首轮Robolectric运行发现3个库存发放测试都在测试夹具创建角色时失败：测试误把`character_sn=1`与`profession=1001`组合，而生产`GameDatabase.createRole`明确要求二者相等。已将夹具调整为`1001/1001`，并把账号ID查询改为按唯一`client_uid`读取，避免依赖`last_insert_rowid()`。修复提交`d82379c`正在重新执行CI；原业务代码未因该测试夹具错误而修改。


### 2026-12-20 — 队伍非轮流掉落的可见性修复与CI复核（提交 e028abcb）
- 发现并修复队伍非轮流模式掉落可见性范围过窄：此前该分支把eligibleRoleIds只写入击杀者，导致同队其他成员无法在场景中看到该掉落。
- 现在击杀时冻结完整队伍成员快照作为eligibleRoleIds；同场景、进入130m视野的快照成员均可收到/重新进入场景掉落对象。领取权限仍由assignedRoleId单独控制，非轮流模式指定击杀者领取，其他队员即使可见也不能领取；轮流模式仍由持久化游标指定领取人。快照在重启后保留，不因后来入队而扩大。
- 新增SharedDropLedger专项测试：验证队伍成员可见、非成员不可见、只有assignedRoleId可领取，以及序列化恢复后权限不变。
- 审核60096处理：canClaim与账本读取分开检查，但真正发奖时在sharedDropLedgerLock内重新读取记录；同一掉落并发请求由全局锁串行化，库存发奖还受SQLite grantKey幂等保护。背包满/库存事务失败时不移除账本，允许重试；成功后移除并广播60004。在线领取成功后仍需客户端确认实际表现。
- 审核重连路径：断线时移除会话视野集合但不删除共享掉落账本；重连后refreshSceneDrops从持久化ledger按场景、击杀时资格快照和130m范围重新下发。断线期间的队伍掉落不会因在线视野集合清空而丢失。
- 怪物AI审阅：每只怪物的tickAi在实体锁内推进，选择当前同场景且实际观察该怪物的最近在线角色作为调度者，使用该角色会话坐标推进AI；攻击延迟结算再次校验调度角色仍在线/同场景/存活，怪物实体仍存活，且目标未超出8m移动校验。claimAiTick为兼容/测试接口，当前主路径使用tickAi原子推进。
- 分支HEAD为 `e028abcbba491e8940b904fd989105eb6d908b77`。Actions CI run `50550530643` completed/success：协议合同回归、Web注册回归、完整单测、Debug APK构建、校验和及测试APK上传均成功。永久签名构建run `50550530632` completed/success，APK成功签名并发布到私有测试发布资产。该构建未创建公开Release，不将其标记为公开下载版本。
- 原始源码ZIP复核：7044条目、7044唯一路径，SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，ZIP testzip通过。
- 尚未完成：实际客户端对掉落对象字段/动画的验收、队伍不同PickFlag模式的实机端到端验收、崩溃故障注入覆盖完整的“掉落账本创建—库存发奖—granted标记”窗口。不得把CI成功等同实机验收。


## GAP-020 — 原始 C# 2148 个源码候选的逐文件/逐方法映射未完成

- **C#依据**：用户源码归档全量盘点；项目路径分布为 ZxProtocol 1985、ZxGame 150、ZxUiShell 11、ZxGateway 1、ZxTools 1（已排除28个bin/obj生成C#文件）。
- **Kotlin对应**：当前分支有75个主源码文件、45个测试文件；合并式架构的主要入口包括`GameTcpProtocolServer.kt`、`GameDatabase.kt`、各Catalog/Policy/Ledger及协议DTO。
- **现状**：归档共7044条目、7044唯一路径、2176个C#文件；SHA256为`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。2148个非构建产物C#源码候选尚未全部形成逐文件/逐方法的Kotlin映射。现有转换台账只覆盖已处理批次，未登记文件不得推定已转换。
- **本轮审计文件**：`SOURCE_CONVERSION_REGISTER.md`、`CONVERSION_LEDGER.md`；完整归档路径清单为`source_zip_inventory_2026-12-20.csv`（7044行）。
- **状态**：未完成，P1。
- **验收**：逐个记录C#路径、类型/方法/消息、依赖配置、Kotlin目标位置、转换状态和测试证据；每轮重新扫描归档并检测新增/删除文件。先完成ZxGame 150个业务源码，再逐批处理ZxProtocol 1985个协议源码。

## GAP-021 — Party.cs 的 PickFlag 字段未在原版 30635 handler 中应用

- **C#依据**：`源码/ZxGame/Party.cs` 30635；`源码/ZxProtocol/Messages/CSTeamSettings.cs` field11。
- **证据**：Party.cs注释写明CSTeamSettings field11=PickFlag，但实际ParseAll循环只处理field1–4、8–10，没有field11分支；协议类只证明field11存在，不证明服务端实际使用。
- **Kotlin对应**：`PartyLedger.kt`、`GameTcpProtocolServer.kt`，当前支持自由/轮流分配和持久化轮转游标。
- **现状**：Kotlin策略是为了实现可用队伍共享掉落而加入的移植侧逻辑；目前没有原版服务端运行代码证明field11的0/1值及游标语义。原版本地化文案能说明“自由拾取/轮流拾取”的客户端文字，但不能替代服务器执行证据。
- **状态**：待确认，P1。不得宣称PickFlag服务端语义已完整复刻；保留当前兼容行为并持续寻找客户端/配置/抓包证据。
- **验收**：找到权威服务端实现或客户端真实请求/响应及行为证据；逐字段验证30635/30636设置回显、成员变化后的分配顺序、拾取权限。

## 2026-12-20 本轮缺口更新：共享掉落持久化

- **新增验证基线**：当前分支HEAD `bd54a956cb6999aea46709868c140b2c9a8f97b6`；ZIP SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- **游标推进修复**：提交`bd54a956`新增`peekNextLootRecipient`、`advanceLootCursor`、`rollbackLootCursor`；掉落记录成功保存后才提交轮转游标；增加回归测试。该提交尚不能关闭掉落/游标跨事务的全部故障恢复缺口。
- **仍开放**：SharedDropLedger仍以单个`server_data(shared_drops)`值保存，数据库单字段上限4,000,000字符；超过该容量时`persistSharedDropLedger`会抛异常。还未改为分片/规范化表，也未完成保存失败时账本内存状态回滚与故障注入测试。
- **仍开放**：掉落记录、PartyLedger游标和inventory_grants/背包发放不属于同一个SQLite事务。inventory grantKey能防止背包事务成功后granted标记未保存导致重复入包，但尚未验证掉落创建与游标提交之间所有崩溃点。

- **最终Actions结果（提交 bd54a956）**：Android Test Server CI run `50554257978` completed/success；协议合同回归、Web注册回归、完整单测、Debug APK构建、校验和及测试APK上传全部成功。签名APK workflow run `50554257916` completed/success；永久签名构建及私有测试Release资产发布成功，artifact upload因仓库配额耗尽而跳过。

## GAP-022 — ZxGame 业务源码逐消息ID的 C#→Kotlin 覆盖核验未完成

- **范围**：`源码/ZxGame/*.cs`，150个非bin/obj源码文件。
- **静态证据**：本轮提取到1096个协议case；16个文件存在DomainReply调用；其中14个文件显式注释通用回包缺口合计609条；4个文件含TODO/待实现标记。
- **重要限制**：609是原始C#源码注释所述的缺口数，不是Kotlin当前未实现数。Kotlin可能已对同一消息ID做专用实现，必须逐消息ID对比，禁止直接将609当作Kotlin缺口总数。
- **Kotlin目标树**：75个主源码文件；多个C#域合并到`GameTcpProtocolServer.kt`、`GameDatabase.kt`、Catalog/Policy/Ledger及协议DTO。
- **审计附件**：`zxgame_source_method_audit_2026-12-20.csv`，150行，SHA-256 `e8d67fd9e5d12c50e18d7a944a66321b8a27dc3121d513820cba8b23a22f8117`。方法名通过正则初筛，不作为AST级完整解析。
- **已明确映射**：Combat、Scene、Party、Team、Item、Bag、Equip、Social、Role对应的Kotlin目标及未关闭项，见SOURCE_CONVERSION_REGISTER本轮章节。
- **状态**：进行中，P1。
- **验收**：逐个消息ID记录C# handler、Kotlin分发分支、响应消息、字段构造、持久化/状态副作用和测试；只有存在专用逻辑且通过回归测试才能标记已转换。


## 2026-12-20：原子持久化修复的Actions最终验证

- 代码提交：`2f4c28e6562bb9e4a50fc1ff5e84a66a463a4805`。
- Android CI run `50554786890`：completed/success；协议合同检查、Web注册回归、完整单元测试、Debug APK构建、校验和及测试APK上传均通过。完整单元测试已通过，包含新增`saveServerDataBatchRollsBackAllRowsWhenSecondWriteFails`故障注入测试。
- 永久签名APK run `50554786972`：completed/success；永久签名APK构建和私有测试Release资产发布成功；Actions Artifact因仓库配额耗尽跳过。
- 原子边界：共享掉落账本和轮流拾取队伍游标通过同一SQLite事务写入；写入失败时数据库回滚，内存掉落账本恢复快照、队伍游标回滚。背包奖励仍由独立事务发放，依靠`inventory_grants`稳定grantKey保证重复请求不重复入包。
- 仍未关闭：共享掉落账本单字段4MB限制；SQLite完全不可用时掉落奖励会失败并抛出异常，调用层韧性/重试策略还需继续验证；掉落记录与背包发奖不是同一事务，但现有幂等键覆盖已确认的崩溃窗口。
- ZIP本轮重新全量扫描：7044条目、唯一路径7044、CRC通过、SHA256仍为`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。新清单`source_zip_inventory_2026-12-20-r2.csv`（7044条路径元数据）及ZxGame初筛审计表`zxgame_source_method_audit_2026-12-20.csv`保存在本轮对话文件输出中。


## GAP-023 — 原始 C# SQLite 数据库到 Kotlin 数据库的显式迁移/导入尚未完成

- **证据**：本轮实际读取ZIP中的5个SQLite数据库及关联WAL/SHM副本，均通过只读`integrity_check`。原始C#数据库使用`roles/role_bag/role_currency/role_data/role_equip/role_magic/role_quest/role_shop_limit/server_data`等表；Kotlin侧使用`accounts/roles/role_inventory/role_currency/role_data/server_data/inventory_grants`等表，字段、主键和账户关系均有差异。
- **现状**：旧库含真实角色、背包、货币、角色状态及队伍等数据。当前Kotlin的`GameDatabase.onCreate`创建的是新schema；尚未证明已存在完整旧库导入器，也不能将新建空库当作旧服数据迁移完成。
- **要求**：新增只读源库解析与显式迁移层；先备份并校验源库/WAL一致性，再在目标SQLite事务中导入，保留角色ID映射、物品实例ID、货币键值、角色JSON状态和server_data状态；迁移需可重复执行、冲突可检测、失败整体回滚，并提供旧库fixture测试。不得提交原始数据库或个人数据。
- **状态**：未完成，P1。当前只完成数据库结构与数据规模审计，尚未修改生产迁移代码。


## 2026-12-20：原始 SQLite/WAL/SHM 与运行日志实读（本轮新增证据）

- 本轮重新扫描归档：7044 entries、7044 unique paths、0 duplicates、ZIP CRC通过；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。本轮实际隔离提取并读取5个`.db`、4个`.db-wal`、4个`.db-shm`、27个`.log`；未读取`.pfx`。所有原件仅在本地分析副本中使用，未上传原始数据库、日志或身份字段。
- 5个数据库均能通过SQLite只读检查，`PRAGMA integrity_check=ok`。其中Debug服务端库`源码/ZxGame/bin/Debug/net8.0/zx.db`含177个角色、226条背包记录、366条货币记录、2162条role_data、35条server_data；Release publish库含171个角色、223条背包记录、360条货币记录、2089条role_data、35条server_data。不同构建目录数据库是不同快照，不能相互覆盖或当成同一份库。
- 原始C#数据库表结构与Android Kotlin测试服务器数据库不是同一schema。原库主要为`roles(id,uid,name,profession_sn,level,xp,hp,mp,create_time,last_login,pos_x,pos_y,pos_z,scene_sn)`、`role_bag(role_id,item_id,sn,num,bag_type)`、`role_currency(role_id,key,value)`、`role_data(role_id,key,value)`、`role_equip`、`role_magic`、`role_quest`、`role_shop_limit`、`giftcodes`、`server_data(key,value)`；Kotlin侧为`accounts/roles/role_inventory/role_currency/role_data/server_data/inventory_grants`等。必须增加显式、事务化、可重复验证的旧库导入/字段映射；不能把原始数据库忽略后只创建空数据集，也不能把两个schema名称直接等同。
- 原始`server_data`中真实存在`parties`、`groups`、`unions`、`union_mail`等状态键；`parties` JSON包含Teams数组及LeaderId、TeamType、Members等字段。当前样本没有足够证据证明原版PickFlag运行时分配规则，不能仅凭该持久化结构推断自由/轮流拾取语义。
- 原始运行日志提供了可核实的场景行为证据：多份ZxGame日志出现`60003`场景怪物进入/增量同步、`60004`移除同步、`61306/61013`击杀、`60041`掉落对象；日志样本中存在掉落物品SN `203479`，部分旧日志记录怪物移除延迟约1.5秒，另有`[AI] ... respawn`记录。该日志是构建运行日志，不能替代C#源码对25秒复活常量和100m门控的权威证据；不同日志批次也可能对应不同版本/参数，不能把1.5秒移除延迟误读为复活时间。
- 日志样本的掉落行为证明旧运行版本确实向客户端发送地面掉落对象，但不能证明完整掉落概率、队伍分配、PickFlag、拾取权限或所有物品来源。原始`Combat.cs`中的真实奖励算法仍有TODO；Kotlin配置驱动掉落是移植侧实现，不得宣称已逐字复刻原版奖励算法。
- 本轮只输出脱敏结构与统计，不输出UID、角色名、密码散列、票据或完整业务JSON。原始数据库与日志未提交GitHub。


## 2026-12-20：旧 C# SQLite 数据导入器首版

- 新增 `LegacySqliteImporter`：只读打开原始SQLite文件，在目标数据库单事务中导入角色账户/角色基础属性、场景坐标、背包、货币、role_data、任务、装备、技能、商店限购、删除保护期和全局server_data。
- 导入以专用server_data标记实现一次性执行；冲突采用不覆盖目标已有记录策略；任一必需表缺失或导入异常时目标事务回滚。
- 新增Robolectric迁移测试，使用原始C#表结构合成夹具验证角色、背包、货币、位置、parties状态导入及重复执行不重复导入，并验证缺表时无部分写入。
- **限制**：这是迁移首版，尚未对原始数据库所有构建版本逐一跑导入；旧库角色profession_sn暂映射到Kotlin的character_sn/profession；原库背包/装备没有quality/page字段，首版用目标schema默认值，不能推断原始品质。登录凭证/网关用户认证数据未导入；旧uid仅作为client_uid，须由部署者明确账号映射策略后才能用于正式登录。不要把本首版视为完整线上切换工具。
- **验证状态**：代码已提交，等待Android CI执行；通过前不标记迁移测试成功。


## 2026-12-20：本轮复核补充（源码ZIP访问阻塞与场景/数据库缺口）

- 本轮分支HEAD复核为 `5ea6538ec6f6d14f6d09511919cee9819a7874fc`；GitHub树581条目，其中128个Kotlin文件、0个tracked C#、0个独立DB文件、1个LOG文件、35个assets文件。
- **本轮源码ZIP重新扫描未完成**：当前对话可访问的上传文件检索未返回原始`源码.zip/sjkwj.zip`。历史7044项清单和SHA256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`仅作为历史基线，不得计为本轮复扫。重新取得ZIP后必须重新做CRC、SHA256、路径唯一性及逐文件内容检查。
- 场景核对：301=465、302=458全量；303=52/522、304=90/435、305=84/383、306=86/425仍为入口样本。六场景目标总数2688，当前全量加样本共1235。
- 数据库导入器已存在SHA256源快照指纹和单事务导入，但仍缺对原始5份数据库/WAL/SHM逐个执行导入并核对完整数据的验证；合成fixture测试不能代替真实快照验证。
- 继续开放：2148个C#非生成源码候选逐文件/逐方法映射、Combat真实奖励算法（原版TODO）、Party PickFlag权威语义、DDropItem字段语义、共享掉落容量及崩溃故障注入。
- 本轮只完成仓库代码和既有记录核对；没有声称完成ZIP全量复扫、没有修改业务代码、没有新建构建。


## 2026-12-20：本轮源码ZIP全量复扫与六场景刷新表复核

- 本轮重新读取 `/mnt/data/源码.zip`：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，157,250,197 bytes；7044条目、7044唯一路径、0重复，全部条目CRC通过。
- C#共2176个，其中排除bin/obj后的源码候选2148个；项目候选数：ZxGame 150、ZxProtocol 1985、ZxUiShell 11、ZxGateway 1、ZxTools 1。当前Kotlin树仍未完成2148个候选的逐文件/逐方法映射。
- 六场景源表重新核验：301=465、302=458、303=522、304=435、305=383、306=425个服务端怪物刷新点，合计2688；所有spawnSn在场景内唯一，怪物字段校验通过。301/302 Android资源全量；303–306仍为入口样本（52/522、90/435、84/383、86/425），全图资源尚未接入，GAP-004保持未完成。
- 五份归档SQLite数据库分别执行只读 `PRAGMA integrity_check`，均为ok；这不等于已完成真实快照导入，GAP-023仍开放。
- 原版Combat奖励算法、Party PickFlag语义、DDropItem字段语义和共享掉落崩溃故障注入仍开放。详见 `analysis/2026-12-20-round-audit-full-zip-rescan.md`。
- 本轮只更新审计记录，没有业务代码修改或新APK构建；不得将源码数据核验误记为Android场景全图已接入。


## 2026-12-20：服务端专注轮次——ZIP复扫、掉落映射与持久化优化

- 本轮重新逐条读取 `/mnt/data/源码.zip` 并计算SHA-256：`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；157,250,197 bytes；7044条目、7044唯一路径、0重复，全部CRC通过。C#共2176，其中排除bin/obj后2148个源码候选；项目分布：ZxGame 150、ZxProtocol 1985、ZxUiShell 11、ZxGateway 1、ZxTools 1。
- 重新核对六场景源表：服务端怪物刷新点301=465、302=458、303=522、304=435、305=383、306=425，合计2688。当前Android资源仍是301/302全量，303=52/522、304=90/435、305=84/383、306=86/425入口样本；缺全图点1453。此轮没有把入口样本冒充全图，也没有关闭GAP-004。
- 对原始 `ZxGame/Combat.cs` 重新做奖励链核对：`GrantKillRewards`明确注释真实 `conf_Creature.drop → conf_Award → conf_AwardRand` 尚为TODO，现有C# handler用等级药品兜底、即时入包并保存。Kotlin `CreatureDropCatalog`已有基于配置表的随机物品抽取，但不是原始Combat方法的逐行移植。
- 对六场景151种怪物配置做数据关联：121种使用 `dropType=2` 且配置了有效Award ID，共69个不同Award，全部可在conf_Award找到；Award的 `randomType` 分布为0类47条、1类22条；本六场景关联的69条Award均有 `money=taelBuff*levelDiffExpRate*worldLevelExpRate` 与 `roleExp=expBuff*levelDiffExpRate*worldLevelExpRate`表达式。现有Kotlin掉落目录只处理随机物品组，尚未实现/验证上述货币和Award角色经验表达式及其Buff、等级差、世界等级因子。六场景关联Award没有非零 `sureIGroupId` 或 `sureItemId1..10`。
- 对原始 `ZxGame/Party.cs` 全文及C#源码PickFlag引用复核：业务代码只在 `CSTeamSettings` 更新/回显 `PickFlag`；没有找到原版击杀奖励或拾取分配算法。因此Kotlin轮流拾取行为是当前服务端实现，不应宣称已由C#源码证明等价；GAP-PartyPickFlag保持开放。
- 代码提交 `26698aec9d7324e608e635e6bf9c6df206d26213`：`GameDatabase.saveSharedDropLedgerBatch`由全表delete/reinsert改为按dropId比较后增量insert/update/delete；新增触发器审计测试，验证相同快照零行写入、只新增/删除对应行。
- Android CI run `50564603321` completed/success：协议合同检查、Web注册回归、完整单元测试、Debug APK构建、校验和及Artifact上传全部成功；Artifact `zx-server-573`，1,483,281 bytes。此为Debug测试APK，不代表永久签名Release已重新发布。
- 本轮未完成303–306全量资产接入，未完成2148个C#候选逐方法映射，未完成旧库五份快照逐个真实导入；上述均继续开放。原始ZIP、数据库、WAL/SHM和日志未上传GitHub。


## 2026-12-20：服务端性能与旧库兼容复核（本轮）

- 本轮重新扫描 `/mnt/data/源码.zip`：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；157,250,197 bytes；7044条目、7044唯一路径、0重复，ZIP CRC全部通过，无绝对路径/目录穿越路径。C#共2176，其中排除bin/obj后2148个源码候选；分布为ZxGame 150、ZxProtocol 1985、ZxUiShell 11、ZxGateway 1、ZxTools 1。
- 本轮隔离只读打开归档内5份SQLite快照，并保留同目录WAL/SHM侧车；五份 `PRAGMA integrity_check` 均返回 `ok`。快照不是同一数据：Debug ZxGame库177 roles/226 role_bag/366 role_currency/2162 role_data；publish库171/223/360/2089；其他三个构建快照行数较少或为空。原始数据库、WAL/SHM、日志没有上传。
- 发现真实schema兼容缺口：`源码/ZxGame/bin/Release/net8.0/zx.db` 的 `roles` 表没有 `scene_sn` 列（Debug及部分UI快照有该列）。当前旧库导入器直接SELECT scene_sn，会在该早期Release schema上失败，即使roles表为空也会失败。本轮已准备修复：检查列是否存在；缺失时使用默认场景301；新增不含scene_sn的Release结构回归测试。代码已准备Git blob，等待本轮当前CI完成后提交，避免并行提交取消构建。
- 六场景源表完整目标仍为301=465、302=458、303=522、304=435、305=383、306=425，合计2688。当前Android仍是301/302全量、303=52、304=90、305=84、306=86；303–306缺全图点1453，GAP-004保持开放。
- 代码提交 `5e7cd41257b05535781374d0b91462fb79d25098`：怪物AI worker从遍历场景全体刷新点改为遍历当前会话可见怪物ID；复活扫描从遍历全场景改为查询该场景已死亡实体快照；新增按场景过滤的deadSnapshots并发回归测试。目标是让每个会话AI工作量跟可见怪物数相关，复活扫描跟已死亡怪物数相关，而不是每个500ms周期重复扫描全部地图点。
- 本提交Android CI run `50565215937`：协议合同、Web注册回归、完整单元测试均已通过；Debug APK步骤当时仍在执行。永久签名APK workflow run `50565215942`已完成success。最终产物和全部工作流结论待确认。
- 仍未完成：303–306完整刷新资产接入、2148个C#候选逐文件逐方法映射、五份真实数据库快照逐个跑完整迁移并逐表对账、原版Combat奖励表达式运行时因子、Party PickFlag权威拾取语义、共享掉落崩溃故障注入。


## 2026-12-20 本轮补充：怪物复活索引与验证状态

- 本轮重新扫描 `/mnt/data/源码.zip`：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，157,250,197 bytes，7044 entries/7044 unique paths，所有文件CRC读取成功；2148个非bin/obj C#源码候选。
- 提交 `a75f41651a658c609ad8bae09beaefddcd79cca0`：新增按场景维护的死亡怪物spawn ID并发索引。死亡转态加入索引、复活时移除；`deadSnapshots(sceneSn)`只遍历该场景死亡ID集合，避免扫描全场景全部活体实体。新增复活后索引清空测试。
- 本提交CI run `50565837657`：协议合同回归通过；Web注册回归测试仍在执行/等待Gradle依赖步骤完成，完整单元测试与Debug APK步骤尚未开始。签名APK workflow run `50565837652`已success并更新私有测试Release资产。不得将本轮完整CI表述为已通过，待后续确认。
- 场景刷新点状态没有改变：301=465、302=458全量；303=52/522、304=90/435、305=84/383、306=86/425，仍缺1453个完整刷新点。六场景的目标行数全部继续纳入核对，不得跳过301。
- 旧数据库兼容修复 `f3cc183c` 已由CI及签名APK构建success验证：早期Release的roles表无scene_sn时默认场景301。原始五份SQLite快照连同WAL/SHM只读检查，完整性均ok；原始数据库及侧车未上传。
- 当前剩余优先缺口：303–306完整地图资产接入；五个数据库快照逐个执行Kotlin导入及逐表对账；Combat配置奖励中的货币/角色经验表达式及Buff因子；Party PickFlag拾取算法原版证据；共享掉落崩溃窗口故障注入。


## 2026-12-20 本轮补充：场景分区索引与验证

- 本轮重新完整扫描原始 `源码.zip`：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，157,250,197 bytes，7044 entries/7044 unique paths，CRC检查无错误，2148个非bin/obj C#源码候选。
- `a75f41651a658c609ad8bae09beaefddcd79cca0` 的死亡怪物索引优化已完成完整CI重跑：run `50565837657` success；协议合同、Web注册、全量单测、Debug APK均通过。签名APK workflow `50565837652` success。
- 新提交 `d5ac07f9eaf88a3d1df3bf8136ee8649658da4e9`：新增不可变 `SceneMonsterSpawnIndex`，将全地图刷新点按sceneSn预分区；视野查询不再先遍历全部场景刷新点再过滤，转场目标场景存在性检查也改为索引查询。新增跨场景隔离、空场景测试。该提交CI与签名APK workflow已触发，当前待验证。
- 地图数据状态未改变：301=465、302=458全量；303=52/522、304=90/435、305=84/383、306=86/425，仍缺1453个完整刷新点。不得把入口样本说成完整地图；301仍须纳入六场景完整回归。
- 新复核原始 `FunctionNotice.cs`：`FnReward`仅证明该功能按 `conf_Award.sn`读取 `sureItemId1..10/sureItemNum1..10` 与 `roleExp`，不能据此推定普通Combat奖励的money/roleExp公式。普通击杀奖励缺口保持开放。
- 后续重点：303–306完整地图资产接入；五个旧数据库快照逐个执行Kotlin导入与逐表对账；Combat奖励表达式/Buff因子；Party PickFlag原版语义；共享掉落崩溃窗口故障注入。


## 2026-12-20 本轮补充：共享怪物场景实体索引

- 再次完整扫描 `/mnt/data/源码.zip`：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，157,250,197 bytes；7044 entries、7044 unique paths；全部成员解压CRC验证通过；2148个非bin/obj C#源码候选。
- `d5ac07f9`：场景刷新点数据按sceneSn预分区；签名APK workflow `50566414506` success。CI run `50566414539`在web注册回归步骤被后续提交并发取消，协议合同步骤先前success，不能视为完整CI通过。
- `6f67ff5ab3e44f8df790a4d4e60e9d5e5c89c263`：新增 `spawnIdsByScene` 实体成员索引；`SceneMonsterRuntime.snapshots(sceneSn)`只遍历目标场景的spawn ID，不再遍历所有场景entries后过滤；新增同场景/跨场景/未知场景快照测试。该提交CI run `50566633110` pending；签名APK run `50566633068` in_progress，尚未验证完成。
- 六场景刷新点已完整接入：301=465、302=458、303=522、304=435、305=383、306=425；总计2688条。303–306已加入完整压缩资产，加载器逐场景强制校验行数。301必须保留在六场景完整回归范围内。
- 旧Combat普通击杀奖励的money/roleExp公式、Buff/等级差/世界等级因子、Party PickFlag原版算法仍无充分证据；不以宝箱/功能奖励逻辑代替普通Combat算法。


## 2026-12-20：装备/道具资源与业务handler专项复核

- 本轮重新扫描原始`/mnt/data/源码.zip`：7044个ZIP条目、2176个C#文件，CRC全通过；SHA-256为`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 原始服务端Debug数据目录核对：`equipment.tsv`6108行数据、`items.tsv`2991行、`equip_refine.tsv`3520行、`equip_slot.tsv`6400行。当前APK对应资产分别只有192、11条正数回血投影等有限子集；完整表尚未打包。
- 重新逐段读取`EquipGrow.cs`、`EquipRandom.cs`、`Equip.cs`、`Item.cs`。原始C#已提供装备精炼/镶嵌/拆宝石/分解/历史、随机属性重铸与确认、继承等专用handler；Kotlin当前仅有穿脱装备专用handler，装备成长与随机属性协议仍属缺口。不得将C#注释中的设计说明当作实际成功实现，后续需按方法执行路径逐项转换。
- CI run `50568146443` completed/success，修正全地图刷新测试后的完整单元测试与Debug APK构建通过。
- 当前工作重点：优先补齐完整装备/物品配置资产，再按原始handler顺序转换37404分解、37408精炼、37411镶嵌等有完整配置与数据库依据的功能；随机属性、继承和宝石合成须先核验原始配置缺行/自环边界，不得伪造成功结果。


## 2026-12-20：物品系统配置全量盘点（本轮复扫）

- 本轮重新完整读取`/mnt/data/源码.zip`：7044个归档条目、2176个C#文件、CRC错误0；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。以`ZxGame/bin/Debug/net8.0/data`为当前核对基准，避免将Debug/Release/publish的不同快照混合。
- 物品主表：`items.tsv` 2991行；配置表`conf_Item.tsv` 17344行/65列。关联配置：`conf_ItemCompose` 5行、`conf_ItemExchangeAward` 737行、`conf_ItemGain` 3行、`conf_ItemRule` 2行、`conf_ItemShowServer` 13行、`conf_ItemSpecifiedData` 0行、`conf_ProduceItem` 2072行。
- 商店配置：`conf_ShopGoods` 444行、`conf_Shop` 18行、`conf_ShopTab` 53行、`conf_ShopThirdTab` 27行；轻量`shop_goods.tsv` 279行。Kotlin已有`ShopGoodsCatalog`但仅加载轻量子表，不能代表全部商店配置/购买协议迁移完成。
- 装备及宝石相关：`conf_Equipment` 20068行、`conf_EquipmentRefineN` 9600行、`conf_EquipmentSlotN` 6400行、`conf_EquipmentRockN` 1行、`conf_EquipmentRockRemakeN` 42行、`conf_EquipmentInheritance` 33行、`conf_EquipmentElementN` 1120行、`conf_EquipmentElementAttrN` 920行、`conf_EquipmentAttribute` 72行、`conf_EquipmentAttributeSet` 24行、`conf_EquipRefineEff` 700行。轻量`equipment.tsv` 6108行、`equip_refine.tsv` 3520行、`equip_slot.tsv` 6400行。
- 奖励/掉落配置：`conf_Award` 4973行、`conf_AwardFix` 9299行、`conf_AwardRand` 20516行、`conf_MoneyDrop` 143行、`conf_CombinationDrop` 7行。它们被多个系统复用，必须按实际handler调用链筛选，不可一次性把所有奖励配置等同于普通击杀奖励。
- 原始C#物品相关handler：`ItemOps.cs` 的30040生产；`ItemExchange.cs` 的40301/40303/40371/40373兑换与直购；`Shop.cs` 的NPC出售/商店购买及多个商店业务分支；`Item.cs` 的30002使用物品；`EquipGrow.cs` 的37408/37411/37413/37404/37406；`EquipRandom.cs` 的37415/37422/37424/37426/37428/37429/37431/37433；`FashionGem.cs` 的35520/35522/37417/37419。
- 当前Kotlin分支确认存在`ShopGoodsCatalog`、`ItemRecoveryCatalog`、`ItemEffectCatalog`、`EquipmentCatalog`等数据读取组件；但`GameTcpProtocolServer.kt`未发现30040、40301/40303/40371/40373、37408/37411/37413、37415/37422/37426/37428/37429/37431/37433、35520/35522/37417/37419等对应专用分支。须按配置完整度与数据库事务支持逐项转换。
- 本轮已实现37404装备分解首版并加入事务/缺少回收配置保护；CI `50569014402` success，签名APK构建 `50569014380` success。当前APK并未因此获得完整物品/装备资源，后续须逐批接入并做行数/唯一SN校验。
- 注意：本轮尝试生成全量物品压缩资产时，校验发现上传内容不匹配，已立即删除错误资产；仓库当前不保留该无效文件，不计为完成。

## 2026-12-20 本轮专项复核：物品生产、兑换与完整资源

- 本轮重新读取ZIP并检查CRC：7044条目、6730个文件，SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- `Item.cs::HandleItemUse(30002)`：Kotlin已有专用处理分支，但当前完整2991条items源表尚未进入Android assets；`ItemRecoveryCatalog`的full-source加载路径不能代替实际资源。
- `ItemOps.cs::HandleItemOps(30040)`：Kotlin无专用handler。待迁移真实配方、等级校验、材料扣除、产物堆叠校验和发奖；需要数据库单事务覆盖材料扣除与产物发放，并做失败回滚/并发测试。
- `ItemExchange.cs::HandleItemExchange`：40301/40303/40371/40373均无Kotlin专用handler。兑换与直购配置、次数账本和奖励发放均未形成原子事务；原C#现有顺序也存在失败窗口，Kotlin不得照搬。
- `Shop.cs`：30361、30343、30336、30353在Kotlin已有对应处理入口；仍需完整配置覆盖和交易事务测试，不能据此关闭Shop域整体缺口。
- 资源目标：items.tsv 2991行（源SHA-256 `41272c2b83dcd79781349447a7552d40a0314920914f7b58ed39e8ec33c976ad`）；equipment.tsv 6108行（源SHA-256 `b20f6f2ca9a49d0343454c859758cc1f634121d8063b97624c9c9da2d8762527`）；装备属性仅导入C#已证实映射的六个baseAttr key。本轮生成了本地校验数据，但未提交到APK，相关缺口继续开放。
- 本轮未产生代码提交或新Actions结果。不得将当前分支既有CI成功标为本轮完成。


## 2026-12-20 本轮全归档复扫：数据库、日志与物品解析器

- 本轮重新从头扫描 /mnt/data/源码.zip 全部成员，而非复用旧统计：157,250,197 bytes；SHA-256 d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf；7044 entries、6730 files；ZipFile.testzip() 无CRC错误。扩展统计：TSV 4131、C# 2176、DLL 89、SO 60、JSON 46、LOG 27、DB 5、DB-WAL 4、DB-SHM 4、PFX 1。根目录项目：ZxGame 2739、ZxProtocol 2021、ZxUiShell 1865、ZxTools 53、ZxGateway 45。私钥PFX未读取；数据库/日志只读分析，未上传。
- 本轮隔离提取5份数据库，并将同目录WAL/SHM与对应主库一起打开；五份 PRAGMA integrity_check 全部为 ok。Debug ZxGame快照：roles 177、role_bag 226、role_currency 366、role_data 2162、role_quest 167、role_equip 4、role_magic 4、role_shop_limit 4、giftcodes 27；Debug ZxUiShell：roles 3、role_bag 5、role_currency 6、role_data 47、role_quest 2、role_shop_limit 1；Release ZxGame：roles 0、role_data 12、server_data 2；Release UI：角色业务表为空；publish UI：roles 171、role_bag 223、role_currency 360、role_data 2089、role_quest 164、role_equip 4、role_magic 4、role_shop_limit 4。快照彼此不一致，不可混合导入；本轮尚未将五份快照逐个跑Kotlin导入器并逐表对账，缺口继续开放。
- 本轮重新读取全部27份日志（含空日志），聚合到30311=5038、30312=1329、40141=403、30002=215、60003=198、60099=182、30344=163、60004=132、30001=85、30003=51等协议记录；没有发现30040生产或40301/40303/40371/40373兑换直购的实测日志证据。UI console日志中30101出现2次 CodedInputStream: read past limit（第43、57行），尚未证明是服务端业务handler缺陷，需对照帧长度/协议解码边界继续定位。另有SocketException 10060共5条、10054共5条，属于连接超时/对端关闭现象，不能直接认定业务逻辑错误。
- 原始归档含2176个C#文件；本轮完成全量成员/扩展统计及数据库、日志的重新读取，但没有声称已逐个完成2176个C#文件的方法级迁移对照。物品相关重点仍为 Item.cs 30002、ItemOps.cs 30040、ItemExchange.cs 40301/40303/40371/40373、Shop.cs 商店分支及 EquipGrow.cs/EquipRandom.cs 装备成长链；生产/兑换/直购handler和对应完整资源仍是缺口。
- 新提交 0f5c716e30c65794539a4c3593e1b84f1802b5ad：ItemRecoveryCatalog.parseFunctionalItems 增加严格行数、列数、数值范围和唯一SN校验。该提交CI run 50609619189、APK构建run 50609619147 已触发；本次检查时两者仍在执行，不能报成功。
- 仍未关闭的关键缺口：items.tsv完整资源2991行尚未进入APK；ItemRecoveryCatalog.loadConfigs仍会在full/functional资源都缺失时静默回退旧小表，因此严格解析器修复并不等于运行时完整性已解决；需接入完整资源并加压缩/原文SHA-256与唯一SN校验，再移除静默降级。装备6108行与已证实装备属性投影17756行也尚未进入APK；商店配置444行与轻量279行不一致；30040生产、40301/40303/40371/40373兑换直购事务尚未移植；30101解码越界需继续排查。六场景301–306全量资源与回归仍需保持全部覆盖。

## 2026-12-20 本轮全量复扫：物品资源加载降级与原始业务链对照

- 本轮重新扫描整个 `/mnt/data/源码.zip`：157,250,197 bytes，SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044 entries、6730 files、314 directories；重复路径0、CRC错误0。扩展清单重新统计：TSV 4131、C# 2176、JSON 46、LOG 27、DB 5、DB-WAL 4、DB-SHM 4、PFX 1。PFX未读取。
- 本轮重新提取5份SQLite主库，并连同同目录WAL/SHM只读打开；5份 `PRAGMA integrity_check` 均为 `ok`。Debug ZxGame角色177、背包226、货币366、role_data 2162、任务167；Debug UI roles3；publish UI roles171；Release ZxGame/UI快照角色表为空或近空。快照并非同一时间点，不可混合导入。尚未完成五份快照逐个通过Kotlin导入器并逐表对账。
- 本轮重新读取全部27份日志（含空日志）；`zxgame_console.log` 的 `30101 CodedInputStream: read past limit` 在第43、57行各出现一次，原因仍未证实。日志有大量30311/30312心跳与断连记录；未发现30040生产或40301/40303/40371/40373兑换直购的实测请求。不得将Socket断连直接归为业务错误。
- 重新核对原始C# `ItemOps.cs`：30040含配方、数量1..99、等级、产物配置、材料库存、背包叠加上限、扣料、发产物及生产流水。原始 `ItemExchange.cs`：40301/40303/40371/40373有查询、兑换和直购实现；其中兑换先更新次数再扣材料，直购发奖后才更新次数，存在并发/失败窗口，Kotlin迁移应使用事务。当前Kotlin `GameTcpProtocolServer.kt` 未包含这五个协议号的专用实现（本轮直接检查源码字符串）。
- 当前分支 `server-0.5.17-protocol-repair` 起始HEAD `6ecbf80b6e3b0baa15b98a091a8cdea07fafd449`，tree `b5de6531751bfd02c44736f7a21186e928d96854`。完整2991行 `items.tsv` 在ZIP中7个副本SHA-256完全一致：`41272c2b83dcd79781349447a7552d40a0314920914f7b58ed39e8ec33c976ad`；但Android assets仍缺 `items_full.tsv.gz.b64` 和 `items_functional.tsv.gz.b64`。完整源资源尚未进入APK。
- 本轮代码修复：`ItemRecoveryCatalog` 现在只把明确的 `FileNotFoundException` 当作资源缺失；Base64/GZIP损坏或完整表解析失败会直接暴露，不再被 `runCatching` 吞掉并静默降级。完整资源缺失时旧兼容路径仍保留，但新增明确错误日志提示其数据不完整。新增完整源表缺行及重复SN测试。
- 未关闭缺口：完整2991物品资源接入APK及SHA校验；装备6108行与已证实属性投影17756行未完整进入APK；商店原始444行与轻量279行不一致；30040生产与40301/40303/40371/40373事务移植；五份数据库Kotlin导入逐表对账；30101解码边界；301–306全部场景源码对照和自动化回归。不得将本轮解析器修复表述为物品系统完成。


### 本轮复核更正

- 对当前分支的完整 `GameTcpProtocolServer.kt`（4462行）重新逐字检索，未找到 `30040`、`40301`、`40303`、`40371`、`40373` 协议号；因此这些协议在Kotlin服务端仍没有专用handler，前述C#业务实现尚未迁移。以本次完整文件复核结果为准。
- 上一条记录中“本轮直接检查源码字符串”的措辞不够精确，现明确限定为完整Kotlin主协议服务文件检索，不代表已经检查所有Kotlin文件或完成全部协议域迁移。


### 30101 登录解码日志进一步定位

- 原始 `zxgame_console.log` 第43、57行均记录收到 `30101 278B` 后发生 `CodedInputStream: read past limit`；堆栈定位到原始 `ZxProtocol/Messages/CSLogin.cs` 的 `MergeFrom` 第699行，即 protobuf field 6 / tag 50 的 `os` 字符串读取。
- 原始C#定义字段6为OS字符串；当前Kotlin `CSLogin.kt` 同样将tag 50解析为字符串，字段编号映射一致。日志没有保存278B原始payload，暂时无法确认是客户端长度字段损坏、截断帧还是具体内容触发；不能把这条旧C#日志归因于当前Kotlin实现。
- 本轮修复代码提交 `de36af6b8678369a47e80d3a691917685875be76` 的签名APK构建workflow `50610117903` 已success；同提交完整CI `50610117895` 检查时仍在全量单元测试阶段，尚未取得最终结论。最新分支HEAD为本记录提交前的 `562fdf92b926623cc03d4a765c88b25ab2f9db33`，本次仅补充证据记录。


## 2026-12-20 本轮全量复扫：完整物品表严格行校验与物品业务缺口复核

- 本轮重新扫描 `/mnt/data/源码.zip` 全部归档成员：157,250,197 bytes；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044 entries、6730 files、314 directories；重复路径0、CRC错误0。扩展复核：TSV 4131、C# 2176、LOG 27、DB 5、DB-WAL 4、DB-SHM 4、PFX 1。PFX未读取。
- 本轮重新隔离提取5份数据库，并分别连同同目录WAL/SHM只读打开；五份 `PRAGMA integrity_check` 均为 `ok`。Debug ZxGame：roles 177、role_bag 226、role_currency 366、role_data 2162、role_quest 167、role_equip 4、role_magic 4、role_shop_limit 4、giftcodes 27；Debug UI：roles 3、role_bag 5、role_currency 6、role_data 47；publish UI：roles 171、role_bag 223、role_currency 360、role_data 2089；两个Release快照角色表为空或近空。五份快照不同步，不能合并导入；Kotlin导入器逐快照逐表对账仍未完成。
- 本轮重新读取27份日志（含空日志）：30002记录215次；30101记录50次；Exception匹配12次；SocketException匹配10次；UI console中 `CodedInputStream: read past limit` 2次。未发现30040生产或40301/40303/40371/40373兑换直购请求实测记录。30101越界仍缺原始278B payload，不能确定根因；网络断连不能直接认定业务逻辑错误。
- 重新读取原始 `ItemOps.cs`、`ItemExchange.cs`、`Shop.cs`、`Item.cs`、`Bag.cs`、`NpcShop.cs` 与对应协议消息。确认C# 30040生产需要配方/数量1..99/等级/材料/背包堆叠/流水；40301/40303/40371/40373涉及活动兑换查询、限次兑换和个人直购。当前Kotlin完整 `GameTcpProtocolServer.kt`（4462行）仍没有30040、40301、40303、40371、40373专用分支；没有ItemOps/ItemExchange Kotlin业务模块。30361普通商店购买、30343 NPC出售已有处理，不应误记为完全未实现。
- 本轮重新读取Kotlin `ItemRecoveryCatalog.kt`：完整源表解析虽校验2991唯一SN，但此前会忽略空白行/注释行，导致源表结构异常可能仍通过行数校验。本轮提交 `50462c9a2036145faec4ff7a517e5e1405bec7b3`，完整源表现在严格要求表头+2991行、每行9列、禁止内部空白/注释行、校验数值范围和唯一SN。此前功能投影解析严格校验提交 `0f5c716e` 仍保留。此代码修复不等于完整资源已进入APK。
- 仍开放的关键缺口：完整items 2991行与SHA校验资源未进入APK；ItemRecoveryCatalog在两份完整资源都缺失时仍保留带明确错误日志的旧兼容回退，正式完整资源尚未接入；equipment 6108行和已证实属性投影17756行未完整打包；ShopGoods源表444行而轻量资源279行；30040生产与40301/40303/40371/40373原子事务handler未移植；五份数据库快照尚未逐个通过Kotlin导入并逐表对账；30101帧解码边界仍需真实payload；301–306六场景必须继续完整源码对照和自动化回归。
- 本轮未读取或上传PFX、原始数据库、WAL/SHM、日志。以上仅记录分析结论，不将原始敏感文件上传仓库。


## 2026-12-20 本轮重新全归档扫描：生产配方解析器首批迁移

- 本轮重新对 `/mnt/data/源码.zip` 从头计算SHA并验证所有成员：157,250,197 bytes；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044 entries（6730 files、314 directories）、重复路径0、CRC错误0。扩展统计重新确认：TSV 4131、C# 2176、LOG 27、DB 5、DB-WAL 4、DB-SHM 4、PFX 1。PFX未读取。
- 本轮重新将5份SQLite主库与各自同目录WAL/SHM隔离复制后只读打开；5份 `PRAGMA integrity_check` 全部为 `ok`。角色数：Debug ZxGame 177、Release ZxGame 0、Debug UI 3、Release UI 0、publish UI 171。快照时间/内容不同，不能混合；逐个通过Kotlin导入器并逐表对账仍未完成。
- 本轮重新读取27份日志：30101=50、30311=5038、30312=1329、30002=215；未见30040、40301、40303、40371、40373请求记录。30101 `CodedInputStream: read past limit` 仍在UI console第43、57行各一次，缺少原始payload无法定因。
- 本轮重新读取原始 `ItemOps.cs` 与 canonical Debug `conf_ProduceItem.tsv`：表头为10列，数据2072行，recipe SN无重复。字段包括配方SN、材料SN数组、材料数量数组、optionalItem、awardSn、LV、vocationNum、gender、type、partNum。原始C# 30040使用材料数组、等级、awardSn和背包限制；optionalItem等字段的实际处理仍需逐路径核对，不可擅自推断。
- 重要复核：Kotlin `GameDatabase.produceInventoryItems()` 已经实现材料库存预检、背包产物叠加限制、同SQLite事务扣料+发货；因此缺口不是“没有事务底座”，而是缺少2072行真实配方Catalog接入、协议30040 handler、等级/产物配置校验、背包变化回包及事务测试。
- 本轮新增 `ProduceItemCatalog.kt`（提交 `644858a8`）：严格校验canonical表头、2072行、10列、唯一配方SN、材料数组长度和值、产物SN和等级字段；重复材料按配方数量聚合。新增 `ProduceItemCatalogTest.kt`（提交 `ac4e5d39`）：覆盖解析、重复材料合并、材料数组不匹配、重复配方SN和完整行数校验。
- 本轮新Catalog尚未接入APK assets，也未接入30040 handler；测试尚待Actions结果验证，不能称生产功能已完成。
- 仍开放：2072行conf_ProduceItem资产打包及完整性hash校验；30040协议handler、Level/awardSn真实配置校验、成功/失败应答和背包delta回包；optionalItem/vocationNum/gender/type/partNum条件的原版语义；兑换/直购handler；完整物品/装备/商店资源；5份数据库逐快照导入对账；30101帧边界问题；301–306完整回归。
- 原始数据库、WAL/SHM和日志仅本地只读分析，未上传；PFX未读取。


## 2026-12-20 本轮继续：30040生产handler接线与事务流水

- 本轮再次扫描原始ZIP：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044条目、6730文件、314目录；重复路径0、CRC错误0。
- 本轮重新隔离读取5份SQLite主库并连同WAL/SHM只读打开，5份 `PRAGMA integrity_check` 均为 `ok`；角色数依次为Debug ZxGame 177、Release ZxGame 0、Debug UI 3、Release UI 0、publish UI 171。未将不同快照混合，也未上传数据库/WAL/SHM。
- 本轮重新读取27份日志：30101=50、30311=5038、30312=1329、30002=215；未发现30040及40301/40303/40371/40373请求记录；30101的`CodedInputStream: read past limit`仍为2次，缺少原始payload不能定因。
- 复核原始`ItemOps.cs`实际30040分支：请求字段1=recipe SN、字段2=count；数量限制1..99；检查配方存在、角色等级达到`LV`、产物在`conf_Item`存在、材料足量及产物叠加上限；成功回`SCProduceItem(30041)`，field1为`DAward`、field2为result=0。失败路径当前C#实现不发应答。该分支实际没有读取`optionalItem/vocationNum/gender/type/partNum`，本轮Kotlin没有擅自增加这些条件。
- 新增Kotlin产品投影Catalog：从Debug canonical `conf_Item.tsv`按2072条配方实际引用的1828个唯一awardSn提取`sn/overlapNum/itemQuality`，1828个产品SN全部在conf_Item存在；投影源数据SHA-256为`79ff02a11b713d45436a37198bd17e98019f9a6be35a92a8f71be995f56fd819`。此投影不是完整conf_Item表。
- Kotlin新增30040 handler接线：按真实配方/等级/产物叠加配置验证，调用现有SQLite事务方法扣材料并发产物，发送30001背包delta，再发送30041成功应答；不伪造失败文本ID。数据库生产流水`produce_log`在同一SQLite事务更新`ProduceCount/LastSn/LastCount/LastAt`，避免物品交易成功但流水未写入。
- 重要限制：本提交只加入解析器/handler代码，两个压缩资产`conf_ProduceItem.tsv.gz.b64`与`produce_products.tsv.gz.b64`尚未进入Android assets；因此30040目前不能在APK实际运行，不能称生产闭环完成。后续必须把两个资产写入`app/src/main/assets/data/`并做源SHA/行数/唯一SN测试，再进行事务集成测试。
- 本轮改动仅准备提交到`server-0.5.17-protocol-repair`；未改main。原始数据库、WAL/SHM、日志和PFX均未上传或读取PFX。


## 2026-12-20 CI失败修复：生产测试调用与流水断言

- 复查提交`19ca38d8`的CI job日志，确认失败点为`GameDatabaseInventoryGrantTest.kt`三处`produceInventoryItems`旧调用缺少新增的`recipeSn`命名参数；主源码编译步骤已通过，失败发生在`compileDebugUnitTestKotlin`。
- 本轮补齐三处测试recipeSn，并为成功生产增加`produce_log`字段断言；材料不足场景增加“不得创建生产流水”断言。
- 新增`ProduceProductCatalogTest`覆盖合法行、重复SN和非法叠加上限。
- 本轮尚未证明CI修复通过；等待新提交Actions结果。生产配置资产仍未写入APK，30040运行闭环仍未完成。


## 2026-12-20 本轮重新扫描与生产事务故障注入

- 再次完整扫描`/mnt/data/源码.zip`：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044 entries、6730 files、314 directories；CRC错误0、重复路径0。
- 本轮重新只读打开5份SQLite主库并载入同目录WAL/SHM：5份`PRAGMA integrity_check`均为`ok`；roles数量依次177、0、3、0、0。各快照保持独立，未上传DB/WAL/SHM。
- 本轮重新读取27份日志：30101=50、30311=5038、30312=1329、30002=215；30040/40301/40303/40371/40373均未见请求；`CodedInputStream: read past limit`共2次，仍缺少原始payload。
- 本轮重新对照原始C# `ItemOps.cs`的30040：sn/count 1..99、角色LV、conf_Item产物、材料数组、材料数量、背包叠加限制；成功先发物品delta，再发30041的DAward+result=0，并更新produce_log。Kotlin现有实现与这些主路径对齐；vocationNum/gender/optionalItem等未被原版30040 handler读取，不额外推断。
- 新增故障注入测试：在生产流水写入时由SQLite trigger强制失败，验证材料扣除和产物发放都随事务回滚；待本提交CI确认。
- 继续核对ItemExchange：原始配置有737条兑换行、193条直购活动行、9299条AwardFix行；conf_ActivityLimit有1条记录，但27个兑换exchangeGroup均未在该表找到对应gameGroupSn，不能猜测活动SN映射。兑换配置中28条记录的awardSn缺少AwardFix groupId，对应8个唯一awardSn；必须扣材料前校验奖励配置。Kotlin GameTcpProtocolServer目前没有40301/40303/40371/40373 handler。
- 生产资源仍未进入APK；当前仓库只含严格解析器与handler，不能称30040运行闭环。下一步要解决配置资产写入与源数据完整性校验，再推进403兑换/直购原子化实现。


## 2026-12-20 生产资源对照与协议容错复核

- 本轮重新扫描ZIP：7044 entries、6730 files、314 directories，CRC通过，重复路径0；SHA-256仍为`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 重新只读检查5份SQLite：integrity_check全部ok；roles行数分别177、0、3、0、171；DB/WAL/SHM未上传。
- 重新读取27份日志：30101=50、30311=5038、30312=1329、30002=215；30040、40301、40303、40371、40373均未见记录；`CodedInputStream: read past limit`两次，原始payload仍缺失。
- 生产配置版本差异已查清：根目录与Debug的`conf_ProduceItem.tsv`均为2072行且SHA-256为`f486106060bbaf071197dcfa7993c71f86959f982ecb2c2d35ee190ffd649158`；Release副本只有816行（SHA-256 `2de190dce41c864a0d7a9d1f7a30c792c5a4c90fe2f3bd10b1dc434a78f696ca`）。Kotlin严格Catalog选择完整根目录/Debug版本2072行；不能把Release的816行误作完整数据。
- 根目录/Debug的`conf_Item.tsv`一致，SHA-256 `f324237ffa2bf60c857eaa67dc17ca42b0f08b087368f1f5d86b34094aed3cbc`。2072条配方引用1828个唯一awardSn，均能在conf_Item找到；投影后的1828条产物配置均有正叠加上限和非负品质值，叠加值为1的1478条、9999的350条。
- 当前APK assets树仍缺少`data/conf_ProduceItem.tsv.gz.b64`与`data/produce_products.tsv.gz.b64`。30040 handler已经存在并调用这两个Catalog，但此前缺资源时会让资产读取异常冒泡。本轮修复为配置缺失/损坏时拒绝本次生产并记录原因，不再因Catalog异常中断TCP会话；不添加不完整回退。
- 30040主处理仍待两个真实资源进入APK并通过构建验证后，才能视为资源加载闭环。40301/40303/40371/40373处理器仍未实现；活动分组映射未证实，继续保持不猜测。


## 2026-12-20 新上传源码.zip复核：ItemExchange真实C#实现与Kotlin迁移缺口

- 本轮重新从用户上传的`/mnt/data/源码.zip`读取原始文件；归档SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，7044 entries、6730 files、314 directories，CRC错误0、重复路径0。
- 本轮实际读取 `源码/ZxGame/ItemExchange.cs`、`Shop.cs` 及canonical根目录配置，而非沿用旧摘要。原始C#文件已经包含40301/40303/40371/40373的业务处理实现（源码注释批次92/132/133）；这只证明C#参考实现存在，不代表Kotlin已经移植。当前Kotlin `GameTcpProtocolServer.kt` 仍无这四个handler。
- 真实协议字段（由ItemExchange.cs注释及构包代码记录）：40301请求field1=activitySn，40302回field1=activitySn、重复field2为{1=配置sn,2=已兑次数}；40303请求field1=activitySn、field2=exchangeSn、field3=exchangeNum，40304回field1=activitySn、field2=兑换sn/累计次数KV、field3=DAward；40371请求field1=actSn、field2=index，40372回field1=actSn、field2=index、field3=已购次数、field4=DAward；40373请求field1=actSn，40374回field1=actSn、重复field2为{1=index,2=已购次数}。
- canonical配置重新计数：`conf_ItemExchangeAward.tsv` 737条数据、`conf_DayDirectBuy.tsv` 193条数据、`conf_AwardFix.tsv` 9299条数据、`conf_ActivityLimit.tsv` 1条数据（另有表头）。因此C#文件头部所写“ActivityLimit 0行”与当前归档实际不一致，应以当前文件内容为准。
- 兑换配置有27个exchangeGroup；唯一ActivityLimit.gameGroupSn为5409001，与这27个group均不匹配。不能将请求activitySn映射到兑换group作猜测。兑换配置中28条记录的awardSn缺失AwardFix.groupId，共8个唯一awardSn：2013032(3行)、2025001(1)、2030151(7)、2030153(3)、2030157(3)、2031111(3)、2031351(7)、2031361(1)。兑换扣材料前必须拒绝这些缺奖励配置的行。
- 直购配置引用181个唯一awardSn，全部能在AwardFix.groupId找到；可作为Catalog完整性测试基线。
- C#实现本身存在需要在Kotlin迁移时修正的事务风险：40303先持久化增加兑换次数，再逐项扣材料并调用发奖，若扣款或奖励发放失败会留下错误次数/部分扣款；40371先读旧次数、发奖，再写次数，跨连接并发可能超限重复领取。Kotlin应在一个SQLite事务内完成限次校验、材料扣除、奖励入账与次数更新，并对写入失败做回滚测试，不能照搬该顺序。
- C#私服实现将个人直购GiftSn作为充值商品ID但没有支付通道，当前代码选择不扣款而按limitNum发奖励。Kotlin不得将此行为伪装成真实支付成功；需要显式服务端策略开关/禁用策略，并在协议响应和文档中清晰说明。
- 原始C#实现的活动SN直接按请求值匹配exchangeGroup是临时私服口径，不是由ActivityLimit数据证实的客户端活动映射。活动映射仍为开放缺口。
- 本轮仅更新缺口登记；没有把C#实现误报为Kotlin完成，也没有把源码ZIP、数据库/WAL/SHM、日志或PFX上传仓库。

## 2026-12-20：ItemExchange 源码与 CI 复核（数据层尚未接线）

- 分支 HEAD 核验：`50dc81a959a4291ba2cafc33d3d5c57ea85fd86f`；本次仅在 `server-0.5.17-protocol-repair` 记录，不触碰 main。
- Actions 复核：Android Test Server CI run `50616124205` success（协议契约回归、Web注册回归、完整单元测试、Debug APK 构建及上传均成功）；签名 APK workflow run `50616124186` success。验证对象均为上述 HEAD。
- 原始 C# `ZxGame/ItemExchange.cs` 再核对：40301/40302 查询兑换组及次数；40303/40304 执行兑换；40371/40372 领取个人直购档位；40373/40374 查询档位次数。C# 状态键为 `role_data(item_exchange)`，兑换次数按 exchangeSn、直购次数按 actSn:index 保存。
- C# 业务风险确认：40303 的次数先更新、后扣材料/发奖励，失败会造成次数与资产不一致；40371 发奖励后才增加次数，并发可能超限重复领取。Kotlin 后续实现必须把限次账本、材料扣除、奖励入账放入同一个 SQLite transaction，不能照搬上述非原子时序。
- 已核对 Kotlin `GameDatabase.kt`：存在 `role_inventory`、`role_currency`、`role_data`，并有独立的背包增减和货币写入接口；这些独立接口不能组成跨资源原子事务，需新增专用事务入口。
- 源配置核验：`conf_ItemExchangeAward` 737 条、`conf_DayDirectBuy` 193 条、`conf_AwardFix` 9299 条；兑换材料数组长度/正数校验通过，直购三组档位数组长度一致；兑换引用中有 8 个 awardSn 在 AwardFix 无奖励组，40303 必须在扣料前拒绝。直购引用的奖励组均存在。
- 配置文件尚未进入 Android assets；`ItemExchangeCatalog.load*` 当前会因缺少 `assets/data/*.tsv.gz.b64` 失败。当前 Kotlin 仅有严格解析器与解析测试，四个协议 handler 仍未接入，不能标记玩法完成。
- 直购 GiftSn 在原 C# 注释及实现口径中是充值商品标识；本服没有支付通道，不得伪造支付成功。若按当前私服实现领取，仅可明确作为无支付验证的限次奖励领取。
- 下一步：新增原子兑换/直购数据库事务，补齐奖励物品堆叠配置与真实 assets，再接四个协议并覆盖失败回滚、超限及并发双请求测试。

## 2026-12-20：ItemExchange SQLite 原子事务底座

- 当前代码提交：`5f9af7bbc11c03dcdab678c3b09a6b0e4589e587`（数据库事务）；`d74c2d4ea51497b6be8412a10c200e56e67a7c75`（事务回归测试）。
- `GameDatabase.transactItemExchange` 新增专用事务：同一 SQLite transaction 内读取并校验 `role_data/item_exchange` 次数、校验兑换材料、扣除1100–1199货币或普通背包材料、按奖励堆叠上限发物品/货币、最后保存次数账本。SQLite/JSON/整数溢出异常回滚；并发领取通过数据库写事务串行化后再次读取账本，避免使用连接外陈旧次数。
- 该接口同时支持 `times + exchangeSn` 兑换计数和 `buys + actSn:index` 直购档位计数；直购无支付扣款逻辑，GiftSn 不会被误当成货币或伪造支付成功。
- 新增 `GameDatabaseItemExchangeTest.kt`：成功扣材料/发多种奖励/更新货币；直购限次与重复请求拒绝；材料不足无副作用；故意触发 role_data 写入失败验证物品扣除/奖励全部回滚；双线程同一限次直购只能成功一次。
- 最新分支 HEAD：`d74c2d4ea51497b6be8412a10c200e56e67a7c75`。该提交的 Android CI run `50616640521`、签名 APK run `50616640535` 已触发，状态待检查；不得沿用上一提交的通过结果。
- 尚未接入：四个 TCP 协议 handler、真实配置 assets、DAward/DItem响应同步、全量物品堆叠配置。奖励参数必须由真实 AwardFix 和 Item 配置生成；缺失奖励组必须在事务前拒绝。当前只能标记“数据库原子事务底座已写入、等待CI”，不能标记兑换/直购可玩。

## 2026-12-20：ItemExchange 四个协议 handler 接线（配置资源仍缺）

- SQLite 原子事务与其五项测试已由 CI run `50616788925` 全部通过（head `b9a845d77fa2e4017ef47513f20b5d8e70b34014`）；签名 APK run `50616788911` 也成功。此结果验证的是 b9a845d，不是后续 TCP handler。
- TCP dispatch 已新增：
  - 40301 -> 40302：按 activitySn 查询兑换规则及角色 times 账本。
  - 40303 -> 40304：检查 activity/exchange 归属、AwardFix 和物品堆叠配置，再调用 SQLite 原子兑换；同步背包、货币和 DAward。
  - 40371 -> 40372：按 actSn/index 领取个人直购奖励并按 buys 账本限次。
  - 40373 -> 40374：查询个人直购各档位领取次数。
- 直购守卫：仅 GiftSn=0 的免费档位可走本地领取；GiftSn 非零的档位需要支付回调/凭证验证，当前没有支付服务，必须拒绝，不能伪造付款成功。
- C# ActivityLimit 源表为空，当前仍按已核对的私服逻辑将请求 activitySn 对应 exchangeGroup、actSn 对应 DayDirectBuy.sn；这是兼容映射，不是已验证的正式活动映射。
- 最新 handler 提交 `e81fdb515012db11b910f80ac31a9b5e99fde049`；支付守卫提交 `62136dedb2fa0756229d78eda52a8ddb3af0dd37`。e81fdb 对应的 CI run `50617332160` 和 APK run `50617332141` 已启动；守卫提交尚未得到对应构建结果。
- 阻塞项：`android-test-server/app/src/main/assets/data/` 目前没有三份 ItemExchange 运行时资源，故 loadExchanges/loadDirectBuys/loadAwards 会失败，handler 只返回空查询/拒绝执行。原始 ZIP 的配置已核对，包含 737 条兑换、193 条直购、9299 条 AwardFix；另有 777 行相关 AwardFix 投影，但 8 个兑换奖励组源表缺失。必须将真实配置资产入仓并对缺失组明确禁用后，才能做客户端联调。
- 当前结论：协议分发和业务入口已接线；不是“玩法完成”，也不是“当前 APK 已具备可用兑换功能”。

## 2026-12-20：C# 角色账本大小写兼容修正

- C# `RoleState<T>` 序列化字段保持 PascalCase；Kotlin 事务现将计数存储为 `Times`、`Buys`，同时读取旧版小写 `times`、`buys` 数据并在写入时规范化。
- 40301/40303/40371/40373 handler 同时兼容新旧账本键名。
- 兑换奖励加载改为独立的 `conf_AwardFix_ItemExchange.tsv.gz.b64` 资源，严格要求筛选投影 777 行；全量 9299 行 `parseAwards` 默认解析器和既有源数据测试保持不变。
- 测试断言已更新为 PascalCase。提交：`03d43929ce6abb6029d70b9508c638471fb42980`。
- CI run `50617636622` 与签名 APK run `50617636596` 正在验证此提交；最终结论待完成后记录。
- 运行时阻塞仍在：`conf_ItemExchangeAward.tsv.gz.b64`（737行）、`conf_DayDirectBuy.tsv.gz.b64`（193行）、`conf_AwardFix_ItemExchange.tsv.gz.b64`（777行）尚未提交到 assets/data；本次代码已切换到第三个资源名，必须完成资源入仓后才能启用运行时目录加载。


## 2026-12-20：ItemExchange 查询过滤与 DAward 奖励汇总修正

- 分支当前基线：`4ceac5c14410360b5159fceada475e3d1b8ed6cd`，仅操作 `server-0.5.17-protocol-repair`。
- 提交 `51a92e15ee1eb179d29e2287bc23e523ec8b3090`：40302兑换列表查询只返回存在非空AwardFix奖励组的配置；40374直购次数查询只返回存在奖励组的档位，避免客户端展示无法兑现的兑换/直购项目。该提交后续被本轮新提交取代。
- 提交 `4ceac5c14410360b5159fceada475e3d1b8ed6cd`：40304/40372的DAward由真实AwardFix grant汇总构造，包含普通物品和货币奖励行；背包变化仍通过库存delta发送，货币余额仍通过货币刷新发送。DAward不是背包itemId的简单复制，货币奖励itemId以0表示汇总项，客户端对该编码的兼容性仍需真实客户端联调。
- 代码提交已触发Actions：CI run `50617905589`、签名APK run `50617905562`。在该记录写入时仍处于运行中；不得沿用前一提交的CI结果。
- 运行时关键阻塞未解除：三份ItemExchange资源仍未存在于仓库assets/data：`conf_ItemExchangeAward.tsv.gz.b64`（737行）、`conf_DayDirectBuy.tsv.gz.b64`（193行）、`conf_AwardFix_ItemExchange.tsv.gz.b64`（777行）。对应压缩Base64文本已在执行容器临时目录生成，但尚未提交GitHub；因此APK仍无法加载兑换Catalog，不能宣称兑换/直购已可运行。
- 本轮核验最新开发分支HEAD为 `4ceac5c14410360b5159fceada475e3d1b8ed6cd`；main未修改。后续优先完成三个资源的原子Git tree提交，再对资源行数、SHA、CI和APK运行结果做核验。


## 2026-12-20：ItemExchange 三份运行时资源入仓并通过构建

- 资源提交：`cf938a3495cc3018aac76cb4ca61c7e63ca5033f`，仅开发分支 `server-0.5.17-protocol-repair`。
- 新增 assets：
  - `data/conf_ItemExchangeAward.tsv.gz.b64`：737条数据，文件6180字符，SHA-256 `d41eb3248ac3f3004057e9e8722d35325b92b6fb3e7167240253edd3c5f8bbb6`。
  - `data/conf_DayDirectBuy.tsv.gz.b64`：193条数据，文件3044字符，SHA-256 `7c46f34e71c8c2f3f290b783ac37bc68b0368ec0cd96bfb335cd682909fb1302`。
  - `data/conf_AwardFix_ItemExchange.tsv.gz.b64`：777条数据，文件6368字符，SHA-256 `068e8b5a649945f0abc25ff116117de1f4a0585497521cf8ae2ac3c2b3c93f47`。
- 三份资源已在执行容器独立Base64解码、GZIP解压，核对表头及行数；随后通过GitHub重新读取仓库文件，长度与本地文件一致。
- `ItemExchangeCatalog.loadAwards` 严格加载筛选AwardFix投影，要求777条数据；exchange/direct buy解析器分别要求737/193条数据。
- CI run `50618373816` success：协议契约回归、Web注册回归、完整单元测试、Debug APK构建及上传全部成功。
- 签名APK run `50618373789` success：签名构建与release资产发布成功。发布资产：`testserver-v0.5.39`，APK SHA-256 `83c6514d8d2afcfa5bcadf6c8beb82d356f7c52c6c256f4582a2860869326f41`。
- 重要边界：构建通过和资源存在不等于客户端兑换端到端验证。普通奖励物品仍须验证ItemRecovery/ShopGoods中是否有可靠叠加上限；缺失时resolveGrants拒绝发奖。8个兑换配置行引用不存在的AwardFix组，查询已过滤，执行也会拒绝。非零GiftSn直购档位仍因缺少支付凭证验证而拒绝。活动Sn映射及客户端DAward兼容性仍待真实客户端联调。


## 2026-12-20：生产配置提取及 ItemExchange 奖励覆盖率审计

- 重新读取用户上传的源码 ZIP 中 Debug canonical 配置：`conf_ProduceItem.tsv` 为2072条（SHA-256 `f486106060bbaf071197dcfa7993c71f86959f982ecb2c2d35ee190ffd649158`）；Release副本只有816条，不能用作完整运行时资源。
- 已在本地生成两份生产资源候选：`conf_ProduceItem.tsv.gz.b64`（2072条、zopfli gzip/base64 19008字符）及 `produce_products.tsv.gz.b64`（1828条、3544字符）。产物键来自配方引用的awardSn；逐项从canonical `conf_Item.tsv` 读取overlapNum列17与itemQuality列13，1828个引用全部存在且overlap>0、quality>=0。当前这两份候选尚未上传仓库，30040仍不能宣称资源加载闭环。
- 新审计ItemExchange奖励组：以737条兑换配置和193条直购配置引用的AwardFix组为范围，筛选奖励行共777条，139个唯一非货币奖励SN。与当前完整`items.tsv`（2991行）匹配仅3个（203310、203322、203324）；与canonical ShopGoods itemSn合并后也仅4个（另有203160）。其余135个唯一奖励SN目前没有可验证的ItemRecovery/ShopGoods叠加配置。
- 这意味着当前`ItemExchangeCatalog.resolveGrants`对大部分含普通物品的奖励组会返回null并拒绝领取；这是安全拒绝，不能为了“提高成功率”给这些物品臆造999叠加上限。即使AwardFix组存在，不能据此认定奖励可交付。
- 下一步应追踪这些135个奖励SN的客户端物品定义来源（例如完整物品/装备/外观/功能物品配置映射），确认其背包类型、品质、叠加规则及GiveItem语义后，再补充严格投影和测试；未证实前继续拒绝发奖。生产两份资源待上传并完成对应CI后，才可重新评估30040。


### ItemExchange奖励SN的二次跨表核验补充

- 对上述139个非货币奖励SN再次逐表检查Debug `all_conf/*.tsv` 的首列键，不把在其他系统表中出现误当作物品定义。139个SN中有60个能在至少一个其他配置表首列找到，但只有5个存在于canonical `conf_Item`：203310(overlap 999, quality 0)、203322(999,0)、203324(999,4)、204221(9999,2)、204222(9999,2)；在`items.tsv`中只有前三个。
- 另有203160出现在ShopGoods，源`biggestNumber=100`；但这仍不代表其余SN有背包叠加配置。大量ID只出现在Aura/Magic/Model/Fashion/Quest等其他配置表，不能把这些表的SN直接解释为可堆叠背包物品。
- 因而“135个缺ItemRecovery/ShopGoods叠加配置”是当前运行时目录的缺口；其中仅5个有canonical conf_Item物品行，另外大量奖励ID的物品类别/背包投递语义尚未证实。必须先找到客户端/服务端GrantItem对这些ID的真实映射，不能用同号跨表命中来推导背包物品。


## 2026-12-20：生产产物目录部分入仓及生产解析器测试补强

- 提交 `212934cd966f153d906bab27a5d634a4bd40dcbd`：新增 `data/produce_products.tsv.gz.b64`，来自Debug canonical `conf_Item.tsv` 的1828个生产产物投影；文件3544字符。首次上传发现人工转录多一个字符，已在后续提交 `212934c` 中按本地原文定位并删除该额外字符，最终长度恢复3544。仍需在APK运行时完成GZIP/行数加载验证。
- 当前开发分支仍缺 `data/conf_ProduceItem.tsv.gz.b64`（2072配方，19008字符）；因此30040运行时加载尚未闭环，不能把产品目录单独当成生产功能完成。
- 从原始C# `ItemOps.cs` 核实30040语义：请求字段1 recipe SN、字段2 count；count范围1..99；检查角色等级达到LV、产物存在于conf_Item、扣除itemSn/itemNum材料后发放awardSn，回包30041字段1 DAward、字段2 result=0。原服务端不按vocationNum/gender过滤，optionalItem不进入扣材数组。Kotlin目前沿用这一私服口径，不伪造职业/性别映射。
- 增加ProduceItemCatalog单元测试：重复材料SN合并计数、optionalItem保留、等级/奖励字段解析、材料数组长度不一致拒绝、重复recipe SN拒绝。待CI确认。


### ItemExchange奖励物品缺口：按原版 GiveItem 回退规则修正

- 本轮直接检查Debug源码 `State.cs` 的唯一背包发放入口 `GiveItem(Session, Socket, sn, num, from)`：`GameConf.GetItem(sn)` 查不到配置时，原版明确使用 `quality=0`、`overlap=999`，仍然创建/累加背包物品并发送30001；并非拒绝未知SN。
- `ItemExchange.cs` 的 `ShGrant` 对1100..1199走货币，其余奖励直接调用 `GiveItem`。因此之前Kotlin对无conf_Item/ShopGoods叠加配置的奖励全部拒绝，反而偏离了原版私服的真实行为。
- 提交 `4e39d34` 后续修正：`ItemExchangeCatalog.resolveGrants` 对缺失物品定义采用原版精确回退 `quality=0, overlap=999`；有conf_Item/ShopGoods配置的仍优先使用真实品质和叠加上限。新增测试覆盖未知SN回退和已配置SN精确值。
- 该修正是对原版代码行为的复刻，不是任意猜测999；但仍需客户端实际背包显示与领取联调，尤其确认未知SN是否均由客户端通用物品视图承接。


## 2026-12-20：ItemExchange fallback规则的过时测试修正

- CI run `50619934617` 在协议契约与Web注册回归通过后，完整单元测试276项中有1项失败：`ItemExchangeCatalogTest.resolvesCurrencyRewardsAndRequiresVerifiedItemStackLimits`。
- 失败断言仍要求缺少物品配置/品质时拒绝发奖，与`State.cs::GiveItem` 已确认的原版默认行为（quality=0、overlap=999）冲突；实现本身按原版回退，测试预期过时。
- 修正测试：无物品配置时断言回退为quality 0/overlap 999；有overlap但无品质配置时断言quality 0并保留overlap；不存在AwardFix组仍断言拒绝。未放宽支付校验或缺失奖励组校验。
- 本次只更新测试与差异登记，不更改运行时代码。等待修复提交后的完整CI复验；上一轮签名APK虽已发布，但CI失败，因此不得将该构建作为通过完整测试的版本。


## 2026-12-20：ItemExchange测试断言补齐整组奖励
- CI run `50620315522` 的协议契约与Web注册回归均通过；完整单元测试276项中1项失败，定位为 `resolvesCurrencyRewardsAndUsesOriginalFallbackForUnknownItems` 的第二个fallback断言。
- 该断言只期待普通物品2001，却遗漏同一AwardFix组中的货币奖励1103。实现按AwardFix原始行顺序返回完整奖励组，包含1103货币和2001物品；不应在测试中丢弃货币奖励。
- 已将断言改为同时期待 `ItemExchangeGrant(1103,50,0,1)` 与 `ItemExchangeGrant(2001,3,0,20)`。本次仅修正测试预期，运行时代码不变；需要新CI完整复验。
- 对应签名APK run `50620315507` 成功并更新 `testserver-v0.5.39` release资产，但它在测试CI失败前独立构建，不能作为本次完整CI通过的证明。


## 2026-12-20：ItemExchange修复后完整CI与签名APK全部通过
- 修复提交：`192ae794a2d5ef9db803a30f9a8fc5f2dcdf0b19`，只改测试断言与差异登记；将同一AwardFix组的货币奖励1103与普通物品2001都纳入预期结果。
- CI run `50620703732`：success。协议契约回归、Web注册回归、完整单元测试、Debug APK构建、APK工件上传全部通过。
- 签名APK run `50620703684`：success。发布资产已更新到 `testserver-v0.5.39`。
- APK资产：`zx.server0.5.39.apk`，1,581,514 bytes，GitHub release API digest `sha256:f71710fd86d9e7b651a0a9313502b4b389fe67811dcbd2f05b8c8ac20a8b595c`。
- Debug CI artifact：`zx-server-627.zip`，artifact ID `17363514992`；artifact ZIP SHA-256 `ae03efddf807341d4d9e8b76f6202506cbc743a269329f0f8e29755be55b00b3`。
- 该成功仅证明当前代码测试与构建通过，不代表30040生产配方资源已进入APK。当前仓库仍缺完整 `conf_ProduceItem.tsv.gz.b64`；`produce_products.tsv.gz.b64` 需要完成全量解压校验。生产系统仍未闭环。


## 2026-12-20：生产物品按原版SN单槽位语义合并
- 复核原始 `State.cs::GiveItem`：背包字典以物品SN为唯一键（`Session.Items[sn]`），不是以(SN,quality)为键；已有物品时沿用既有itemId并更新数量，品质使用当前conf_Item配置。
- Kotlin生产事务原先查找产物时额外按quality过滤。若导入背包中同SN存在旧品质记录，会误判为无现有槽位，尝试新建第二条记录，与原版单SN槽位语义不一致。
- 已修正 `produceInventoryItems`：按role_id/bag_type/page_id/item_sn查找既有产物，不按quality分槽；更新数量时同步校正为当前配置quality。材料扣除、产物增加、produce_log仍在同一SQLite事务内。
- 这是服务端背包兼容修复；需经完整CI复验。配方资源缺失问题仍未解决，30040不能宣称运行时可用。


## 2026-12-20：兑换奖励发放改为逐行复刻原版GiveItem
- 原版 `ItemExchange.cs::ItExGrant` 对每次兑换逐行调用 `ShGrant`；`StrongHold.cs::ShGrant` 再逐行调用 `GiveItem`。原版背包按item SN唯一键：已有槽位执行 `min(overlap, oldCount + grantCount)`，新建槽位则直接使用本次grantCount，不拆分成多个槽位。
- Kotlin此前把奖励按(SN,quality,overlap)汇总并拆成多个堆叠槽位；这与原版逐次GiveItem行为不同。现已改为按请求次数、AwardFix源行顺序逐次发放；同SN只复用一个槽位，重复/导入的同SN记录合并；货币按每条grant逐次增加。
- 新增纯逻辑测试覆盖新槽位不预截断、已有槽位按overlap截断、未达上限正常累加。奖励DAward仍按原版汇总got数量构造；背包实际发放按GiveItem语义处理。
- 此改动待新CI确认；不能把CI通过等同于客户端验证。生产配方资源仍待完整入仓。


## 2026-12-20：扩展旧版SQLite迁移回归覆盖
- 原有迁移测试覆盖角色、背包、货币、任务、giftcode、server_data及快照指纹/事务回滚。
- 新增真实SQLite迁移测试覆盖装备槽位、技能等级、商店限购计数、角色删除倒计时四类次级账本，核对导入后的目标表字段和值。
- 该测试用于防止旧数据库升级时次级角色状态静默丢失；等待CI复验。


## 2026-12-20：背包物品ID改为全服全局序列
- 原始 `Item.cs` 定义进程级 `ItemIdSeq=1000`，`State.cs::NextItemId` 对所有角色共用该序列；角色加载时会用背包中最大itemId抬高序列。
- Kotlin此前在7处按当前角色查询 `MAX(item_id)+1`，不同角色可能生成相同itemId，与原版全局序列不一致。
- 现改为SQLite持久化 `server_data.global_item_id_seq`，每次分配取全服现存背包最大ID、已保存高水位和1000的最大值再加一；批量发放逐个分配。分配在既有写事务内执行。
- 新增回归测试：先在第二角色导入高位itemId，再给第一、第二角色发物品，验证新ID全局递增且不碰撞。该修复待CI复验。

- 追加验证：全局物品ID高水位在关闭并重新打开SQLite数据库后仍保持单调递增，覆盖服务进程重启场景。

- 生产流水时间单位校准：C# ItemOps.cs 使用 DateTimeOffset.UtcNow.ToUnixTimeSeconds() 写入 ProduceState.LastAt；Kotlin 继续用毫秒写 updated_at，但 produce_log.LastAt 改为 Unix 秒，并新增回归断言，防止毫秒/秒混淆。


## 2026-12-21：源码.zip 全量清点、数据库与日志证据审计（每轮固定审计）

### ZIP 全量清点
- 对用户提供的 `/mnt/data/源码.zip` 重新读取 ZIP central directory：7,044个目录项，其中6,730个文件；解压后声明总大小555,223,432 bytes（约529.4 MiB）。本轮不把压缩包内bin/obj重复副本当作独立源配置。
- 文件类型统计：TSV 4,131个（约271.9 MB），C# 2,176个（约7.44 MB），JSON 46个，LOG 27个（647,707 bytes），SQLite DB 5个（3,792,896 bytes），另有4组DB-WAL/SHM配套文件。另有协议响应模板 `s2c_template.txt`（16,273 bytes）、解决方案/项目文件及构建产物。
- 配置目录去重核对：`ZxGame/data/all_conf` 与 Debug net8.0副本均539个TSV、45,376,329 bytes；Release net8.0副本525个TSV、26,279,485 bytes。Release不是完整配置源，优先使用源目录/Debug canonical，并记录重复副本差异。
- 重点确认Debug `conf_ProduceItem.tsv` 2,072条；Release配置/控制台日志中曾加载816条，证明旧Release数据不可作为全量生产配方。Debug控制台日志还记录了conf加载行数及TCP监听端口，是校验资源运行时加载状态的重要证据。
- ZIP含2,176个C#文件，不应只盯单一ItemOps.cs；后续按协议号/业务入口反向定位跨模块调用、状态写入、奖励和计时器逻辑。

### 数据库与WAL审计
- 本轮抽取并检查5份SQLite主库：Debug ZxGame、Release ZxGame、Debug ZxUiShell、Release ZxUiShell、Release publish ZxUiShell。对主库单文件执行只读 `PRAGMA integrity_check` 均返回ok。
- Debug ZxGame快照：roles 177、role_bag 226、role_currency 366、role_data 2162、role_quest 167、role_equip 4、role_magic 4、role_shop_limit 4、giftcodes 27、server_data 35。
- Release publish快照：roles 171、role_bag 223、role_currency 360、role_data 2089、role_quest 164、role_equip 4、role_magic 4、role_shop_limit 4、server_data 35。其余Release构建DB多为初始化/小样本库，不能当作生产数据源。
- 重要限制：ZIP同时包含4组WAL/SHM文件；本轮完整性检查针对抽取的主库文件，不代表已把对应WAL事务合并后的最新逻辑快照全部核验。后续必须将每组DB与其同目录WAL/SHM配对，在副本上用SQLite正常恢复/只读备份后再做表行数、主键重复、跨表外键/角色状态一致性比较；不得直接覆盖原始快照。
- 本轮已确认DB schema中包含角色、背包、货币、role_data、装备、技能、任务、商店限购、giftcode和server_data等表；下一轮应将Debug与Release publish两份有效快照按角色ID做差分，重点检查背包item_id/SN、角色货币、role_data关键键、任务和限购状态，并与Kotlin迁移代码逐字段核对。

### 日志与协议模板审计
- 已枚举27份LOG并统计请求号覆盖。主要游戏日志包含登录/角色查询/角色登录/场景视野请求（30101、30201、30207、60002）；未发现30040/30041生产、40301/40303/40371/40373兑换直购、30361商店购买的明确请求记录。日志缺少这些操作证据，不能声称它们有真实运行日志验证。
- `ZxUiShell/bin/Debug/net8.0-windows/zxgame_console.log` 共约7,813行，记录配置加载、服务监听、数据库路径、协议收发及运行错误；已发现原始控制台记录conf_ProduceItem加载816行。它应纳入每轮C#/Kotlin差异核对，不应只读game_run*.log。
- Gateway请求日志包含登录、版本、维护信息、角色列表、推荐服务器列表等路由样本；日志中含认证token/用户标识等敏感值，后续分析只统计路由、参数名和响应状态，严禁把token、账号或原始凭证复制进GitHub报告。
- `s2c_template.txt` 有16,273 bytes，包含30102、30202、30312、32806/32807/32808、30204/30208/30209/30210、60013、60103/60105等服务端响应模板；应与C#序列化实现、Kotlin Proto builder逐字段比对，是比猜测协议字段更可靠的证据源。
- 本轮未发现独立.proto文件；协议定义主要分散在C#序列化代码和s2c模板中。后续要将协议模板纳入协议覆盖率清单。

### 本轮登记的缺口与行动项
1. **ZIP内容级清点尚未闭环**：已统计所有文件类型和重点证据目录，但尚未逐个对2,176个C#文件做业务域索引、对4,131个TSV做schema/引用关系图。继续建立文件清单与用途索引，避免遗漏对转换有帮助的模块。
2. **WAL一致性审计未完成**：四组WAL/SHM必须配对恢复后比较逻辑快照；主库单文件integrity_check通过不等于WAL状态完整。
3. **DB迁移逐字段差异未完成**：需逐表对照C# SQL读写/序列化和Kotlin GameDatabase迁移/导入，列出字段映射、默认值、唯一键、索引、事务边界与缺失状态。
4. **日志协议覆盖缺口**：当前日志证明登录/角色/场景链路存在样本，但生产、兑换直购、商店购买等关键操作没有请求样本；只能依据源码和单元测试，不能写成真实日志验证通过。
5. **协议模板覆盖缺口**：s2c模板尚未完整解析为消息号/字段结构与Kotlin回包映射；需要建立消息号矩阵。
6. **生产资源仍未入仓**：`conf_ProduceItem.tsv.gz.b64` 与完整物品投影本轮仍是本地候选，未提交GitHub；30040不能标记完成。
7. **装备/商店资源缺口待重算**：此前equipment行数统计口径有误，本轮仅确认Debug canonical配置目录539表；下一轮按canonical原始文件精确提取conf_Equipment、装备属性、ShopGoods及物品表的行数/字段/引用覆盖，不沿用旧数字。
8. **安全与隐私**：Gateway日志含认证凭证，报告只保留统计结果；不上传原始日志/数据库/凭证到仓库。

### 本轮审计边界
- 本轮完成ZIP结构清点、5份主库只读完整性检查、27份日志枚举/协议号覆盖粗审、Gateway日志和S2C模板抽样读取。
- 本轮未修改运行时代码、未新增资源文件、未运行新Actions；无新APK构建。
- 下一轮开始前仍需重新核验指定分支HEAD，并在本轮审计完成后更新本登记文件。


## 2026-12-21：WAL恢复后数据库快照差异与C#迁移字段复核

### WAL配对恢复结果
- 使用源码ZIP中每个数据库同目录的 `zx.db`、`zx.db-wal`、`zx.db-shm` 配套文件，在容器临时副本上打开SQLite并通过SQLite backup API生成一致性快照；未修改ZIP原件。对恢复后的快照执行 `PRAGMA integrity_check`，5份均为 `ok`。
- Debug ZxGame WAL 4,120,032 bytes；Release ZxGame WAL 337,872 bytes；Debug ZxUiShell WAL 4,120,032 bytes；Release ZxUiShell普通目录无主库表（仅4KB空DB及SHM）；Release publish ZxUiShell无WAL，主库已包含完整快照。
- 恢复后的Debug ZxGame与Release publish快照行数：roles 177/171、role_bag 226/223、role_currency 366/360、role_data 2162/2089、role_quest 167/164、role_equip 4/4、role_magic 4/4、role_shop_limit 4/4、server_data 35/35。Debug多6个角色、3条背包、6条货币、73条role_data、3条任务；装备/技能/限购/服务端数据数量一致。
- Debug独有role ID：7、11、7140、7141、7142、7143。两份快照的role_data key种类均为78，但Debug中mail、boss_solo、achievement、active_daily、activity、dungeon、fashion、lucky_draw、mount、pet、qigong、title、warehouse等key的角色记录数较多，说明差异是角色快照/业务数据，不是缺少这些key定义。
- 两份快照均无同一角色内重复(item role_id,item_id)；但存在跨角色重复item_id（旧快照的item_id 1001等），这是历史数据事实。Kotlin新发放路径使用全服global_item_id_seq避免继续制造跨角色碰撞，不应在导入时简单拒绝这些历史重复。
- 两份快照均有一条role_bag异常记录：role_id=104、item_id=203413、sn=203413、num=0、bag_type=1。C#加载时会把它作为背包条目载入；Kotlin导入器目前按原始值写入，需确定登录时是否过滤/清理零数量物品，避免客户端收到空槽或数据库留下无效库存。
- 两份快照均有20个重复的跨角色item_id组；这不构成旧表主键冲突，因为旧表主键是(role_id,item_id)，但说明不能把item_id在历史快照中的全局唯一性作为导入前置条件。

### C# State.cs 与 Kotlin LegacySqliteImporter 对照
- C# `State.cs::LoadPlayerState` 读取RoleDb.LoadBag/LoadCurrency/LoadEquip/LoadMagic/LoadShopLimit；将背包按SN装入Session.Items（SN单槽位），并从已加载itemId抬高进程级ItemIdSeq。首次货币缺失时补1103/1101启动资金；新角色空背包时补203479 x5。随后SavePlayerState全量保存背包、货币、装备、技能、限购。
- C# `State.cs::GiveItem` 使用 `GameConf.GetItem(sn)?.Quality ?? 0`；叠加上限取配置Overlap，缺失/非正时回退999。已有SN槽位沿用itemId并截断到overlap；新SN槽位分配全局NextItemId。
- Kotlin `LegacySqliteImporter` 按原始表导入角色、位置、背包、货币、role_data、任务、装备、技能、商店限购、删除倒计时、giftcodes和server_data，并在一个目标事务中提交；对来源表内容计算SHA-256指纹，阻止误将不同快照重复/混合导入。
- **新发现的字段差异**：旧C# `role_bag` schema没有quality列；Importer导入role_inventory时将quality硬编码为0。C#登录全量背包同步会按conf_Item重新读取真实Quality；Kotlin登录当前直接把数据库InventoryItem质量字段用于30001回包。若导入角色持有quality>0的物品，Kotlin可能发错品质。完整items_full资源入仓后应在Kotlin登录同步时从ItemRecoveryCatalog/conf_Item投影恢复品质（包括装备槽），或在导入时注入经验证的SN->quality映射；必须增加迁移测试覆盖quality>0，不能直接把0视为源配置真实品质。
- **角色创建默认状态差异待核**：C# LoadPlayerState对新角色补100000铜/银及203479 x5；Importer只迁移旧库记录，不会为旧库已有但currency表缺少key的角色补默认值。需对照Kotlin登录后的starterCurrencyDefaults/shouldGrantStarterMedicine调用条件，确认迁移角色缺key时行为与C#一致，避免把“新角色初始化”错误应用到老角色。
- **零数量背包记录差异待核**：旧快照存在num=0行，C# Session.Items仍会载入；Kotlin listInventory/登录回包是否过滤未确认。需要测试/规则确认后再修复，不擅自删除原始数据。

### 本轮新缺口登记
1. WAL恢复审计已完成5份主库，但Release普通UI目录仅空DB，不能作为数据源；只使用Debug ZxGame与Release publish作有效快照差分。
2. 旧C#背包表没有quality字段；Kotlin importer硬编码0，Kotlin登录回包直接使用持久化quality，需补配置映射恢复及quality>0迁移回归。
3. 旧快照有num=0背包记录（role104/item203413）；需确认C#/Kotlin登录对零数量行处理。
4. 历史快照跨角色item_id重复20组；Kotlin当前全局序列方案能防止新碰撞，但历史导入必须允许旧重复。
5. Debug比Release publish多6角色、3背包、6货币、73 role_data、3任务；需要逐角色/逐字段差异摘要，确认哪些是调试数据新增、哪些为发布数据丢失，不能简单把Debug覆盖到Release。
6. 本轮仅完成DB恢复与迁移字段审计，未修改运行时代码、未新增资源、未运行Actions；生产配方和完整物品资源仍未入仓。


### 本轮执行状态补充
- 在容器中另外生成了 `items_functional.tsv.gz.b64` 候选：2991条，6916字符，解压回环校验通过；原始投影SHA-256为 `1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91`。
- 更正上一节“Blob已创建”的表述：本次将文件分块转交GitHub时，拼接长度校验发现手工转录为6917字符而源文件为6916字符，校验在创建Blob前中止；因此该资源目前只在容器本地，尚未上传、尚未提交、尚未进入APK。没有把失败的分块写入仓库。
- 当前HEAD仍以GitHub实际分支读取为准；本轮无运行时代码修改、无新Actions、无新APK。下一次资源上传必须按源文件长度和回读内容做字节级校验。


## 2026-12-21：旧角色登录品质恢复代码修复
- 修改 `GameTcpProtocolServer.kt` 登录初始化：读取 `ItemRecoveryCatalog.qualityValues(context)`，对旧C# `role_bag` 导入后品质占位值0的普通背包物品，按SN优先恢复配置品质；装备实例同步按物品SN恢复品质，配置没有该SN时保留数据库原值。
- 该修复不改写旧数据库、不在登录时持久化伪造值，只修正发往客户端的登录物品快照；因此不会破坏旧库原始记录。
- 资源依赖仍然存在：仓库必须包含完整 `items_functional.tsv.gz.b64` 或 `items_full.tsv.gz.b64`，否则当前兼容目录未覆盖的SN仍保留原品质占位0。本轮功能物品资源上传因转交校验失败而未提交。
- 本轮未修改Importer表结构，不改变物品堆叠或itemId语义；待完整物品资源入仓后，必须运行CI并增加迁移品质非零物品的端到端/回包测试。


## 2026-12-21：旧角色品质恢复修复CI验证结果
- 提交 `4e93da9d2c859006196a5c39c1203b0a690c92a7` 的Android Test Server CI run `50653196923` 已完成，结论success。
- 协议契约检查通过；Web注册回归通过；完整 `:app:testDebugUnitTest` 通过；`:app:assembleDebug` 成功。
- CI上传测试APK artifact：`zx-server-638`，artifact ID `17377585273`，仅debug test签名，不是正式release签名。
- 本次CI只验证登录品质恢复代码编译与既有单元测试；尚未加入“旧C# role_bag质量缺列、迁移后SN映射品质>0”的专门回归测试，不能把专项行为测试标记为完成。
- 资源入仓核验：当前仓库资产目录仍只有 `produce_products.tsv.gz.b64`；`items_functional.tsv.gz.b64`、`items_full.tsv.gz.b64`、`conf_ProduceItem.tsv.gz.b64` 均尚未提交。容器本地候选实际长度分别为6,916、22,864、19,096字符（以本地文件为准；早期报告把配方长度记为19,008是旧估算，应以当前文件重新校验）。
- 本轮重新扫描ZIP central directory：6,730个文件；4,131 TSV、2,176 C#、5个主DB、27个LOG，4组WAL/SHM配套仍存在；本轮没有遗漏新增文件类型。
- 当前明确阻塞：将本地资源内容可靠传入GitHub Blob的传输流程。上轮手工复制资源内容时因源文件长度校验不匹配而中止；本轮另一次尝试因对不存在的目标文件先行fetch返回404而中止，未写入错误资源。


### 品质映射专项单元测试
- 将SN->正品质映射抽为可单测纯函数；增加测试验证品质0不覆盖、品质3/5按SN返回。
- 这验证配置映射层，不替代真实旧库迁移/30001回包集成测试；该端到端用例仍列为缺口。


## 2026-12-21：C#核心服务端文件索引补充
- 本轮重新从ZIP读取核心C#文件并建立首批函数/SQL索引：`State.cs` 10.6KB（LoadPlayerState/SavePlayerState/SyncFullState/GiveItem/TakeItemBySn/TakeItemById/Money/Spend/GrantMoney）；`RoleDb.cs` 45.0KB（11张表定义、角色/背包/货币/装备/技能/任务/角色扩展数据/礼包码CRUD）；`Login.cs` 28.2KB（CSLogin、角色查询/创建/登录、重连、引导）；`ItemOps.cs` 9.7KB；`ItemExchange.cs` 10.1KB；`EquipGrow.cs` 12.2KB；`Shop.cs` 11.9KB；`NpcShop.cs` 4.8KB；`ProtocolMap.cs` 4.5KB。
- ZIP中C#总量2,176；按核心类名关键词得到360个文件候选，业务关键词命中505个（关键词集合有重叠，不代表独立模块数）；DB/SQLite路径关键词51个。当前先完成核心服务端类，不声称已逐行审完全部C#。
- RoleDb确认SQLite schema包括roles、role_quest、role_bag、role_currency、role_equip、role_magic、role_shop_limit、role_data、server_data、role_delete、giftcodes；role_bag字段为(role_id,item_id,sn,num,bag_type)，确实没有quality。
- 本轮C#索引再次确认物品品质必须来自conf_Item，而不是旧role_bag列；背包物品按SN在Session.Items中处理，NextItemId为全局递增语义。
- 后续需将这9个核心C#文件逐函数映射到Kotlin文件与测试；再扩展到360个协议/业务候选，并将4,131份TSV建立列名、主键、引用关系索引。


## 2026-12-21：品质专项测试通过、签名APK重新构建
- 品质映射专项测试代码提交：`b21b1b4fe5cce484c0cb78ecc0571a3056785e29`。CI run `50653566266` completed/success；对应作业完成，整套 `:app:testDebugUnitTest` 与Debug构建通过。
- 同一提交的签名APK工作流 `50653566286` completed/success。签名密钥恢复、永久签名构建、版本化APK、发布APK与校验和步骤全部成功。
- 私有测试Release `testserver-v0.5.39` 的APK资产于 `2026-12-20T16:59:54Z` 更新，文件 `zx.server0.5.39.apk`，大小1,581,218 bytes；校验和文件同步更新。下载地址：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.39/zx.server0.5.39.apk`。注意：tag/version仍是v0.5.39，本次为同版本资产更新，不应称为新版本号。
- 源码ZIP本轮重新扫描：7,044 entries / 6,730 files；C# 2,176、TSV 4,131、JSON 46、LOG 27、主DB 5、WAL 4、SHM 4。
- C# RoleDb进一步确认11张表：roles、role_quest、role_bag、role_currency、role_equip、role_magic、role_shop_limit、role_data、server_data、role_delete、giftcodes。role_bag主键(role_id,item_id)，字段(role_id,item_id,sn,num,bag_type)；RoleDb.LoadBag按item_id,sn,num,bag_type读回，State.LoadPlayerState按SN构建Session.Items并把ItemIdSeq推进到历史最大item_id，后续NextItemId全局递增。Kotlin侧需持续保持跨角色、重启后的item_id高水位语义。
- C#装备表以(role_id,pos)为主键，保存item_id和sn；装备品质同样必须由配置SN还原。角色货币表按(role_id,key)存储；role_data按(role_id,key) upsert JSON字符串；shop_limit按goods_sn记录已购次数。
- Kotlin的登录品质纯函数专项测试已通过，但仍缺旧SQLite导入后真实登录回包端到端测试。完整物品品质资源尚未提交，当前登录品质映射覆盖依赖仓库已有资源范围，资源缺失的SN无法从本次新增测试中得到保证。
- 资源入仓阻塞未解除：本地`items_functional.tsv.gz.b64` 6,916字符、`items_full.tsv.gz.b64` 22,864字符、`conf_ProduceItem.tsv.gz.b64` 19,096字符仍未成功提交。此前复制过程校验不一致已中止；不能宣称完整物品/生产配置已入仓。


## 2026-12-21：旧库导入后的全局物品ID高水位回归补强
- 重新核对C# State.cs::LoadPlayerState：登录时遍历当前角色 role_bag，将进程级 ItemIdSeq 至少提升到已加载背包的最大 item_id；NextItemId 随后递增。RoleDb.LoadBag只读取item_id/sn/num/bag_type，旧表没有独立序列字段。
- Kotlin GameDatabase.nextGlobalItemId 在写事务内同时比较持久化的 server_data.global_item_id_seq 与全服 role_inventory 的最大 item_id，再分配并写回高水位。导入器复制旧背包行后不需要另写一个序列初始化步骤；首次新物品分配会从导入后的全服最大ID继续。
- 新增 LegacySqliteImporterTest.importedLegacyItemIdsSeedTheGlobalAllocatorBeforeNewGrants：先导入旧C#样本（背包item_id=9001），再发放新物品，断言新ID严格大于9001，并断言server_data序列值与分配ID一致。该测试目前已写入分支，等待Actions验证；不能提前标记通过。
- 源码ZIP本轮重新扫描：7,044 entries / 6,730 files；C# 2,176、TSV 4,131、JSON 46、LOG 27、SQLite主库5、WAL 4、SHM 4。
- C#登录路径抽查：30101登录只解析uid/token并回30102；30201角色查询先清理到期删除；30203创建角色；30207先校验删除保护期、角色存在性与UID属主，再加载角色状态、任务、背包/货币/装备/技能/限购并恢复场景。Kotlin测试服务采用本机免密guest identity，与C# UID/token认证不是同一种身份机制；该差异属于当前测试服务架构边界，不能宣称完全复刻C#认证。
- 本轮未修改客户端、未修改生产运行代码；新增的是旧库导入与物品ID分配之间的专项回归测试。完整物品/生产配置资源仍未入仓，品质映射覆盖仍受资源完整性限制。

## 2026-12-21：任务奖励多堆叠发放修复
- 复核 Quest.cs 的 GrantQuestReward 与 Kotlin GameTcpProtocolServer.grantQuestReward：旧C#通过 State.GiveItem 发放完整奖励数量，按物品Overlap先填充已有堆叠，再为剩余数量创建额外物品实例。
- Kotlin任务奖励此前调用单实例 addInventoryItem，当奖励数量超过单堆Overlap时只写入一个堆叠上限数量，超出部分会丢失；生产、兑换和掉落路径已有多堆叠方法，但任务奖励未使用。
- 修复任务奖励改用事务化 addInventoryItems，并逐条发送所有堆叠变化；不改变经验/货币或任务状态流程。
- 新增数据库回归：已有4/5堆叠，再发放12个、Overlap=5，断言最终总数16、堆叠为5/5/5/1，且返回四条变化：一条更新已有堆叠、三条新建堆叠。
- 本轮未修改登录认证、客户端或登录流程。完整CI与APK构建以本次提交后的Actions结果为准。

- 补充核对测试夹具：已有4个物品，奖励12个，Overlap=5，正确结果为4条库存记录（5/5/5/1）；专项断言修正为四条库存记录和四条变化：一次旧堆叠更新、三条新堆叠创建。


## 2026-12-21：任务奖励多堆叠回归测试编译修正
- 最新CI run 50654856079 的协议契约检查通过，但完整单元测试在 Kotlin 测试源码编译阶段失败：`GameDatabaseInventoryGrantTest.kt` 对 `InventoryChange` 使用了不存在的 `created` 属性。
- 实际数据类字段为 `isNew`；已将多堆叠奖励测试中两处断言改为 `isNew`，不改动运行时代码及奖励逻辑。
- 对应签名APK工作流 run 50654856187 已成功，但其工作流不运行完整单元测试；因此不能用签名APK成功替代CI测试成功。修正提交后的完整CI仍需重新验证。
- 本轮重新扫描源码ZIP：6,730文件，TSV 4,131、C# 2,176、JSON 46、LOG 27、SQLite主库5、WAL 4、SHM 4。
- 装备成长仍是未完成项：原版 `EquipGrow.cs` 覆盖37408强化、37411镶嵌、37413拆宝石、37406/37407精炼历史；当前Kotlin已实现装备穿脱和37404分解，但成长状态、配置驱动成功率/材料/货币、历史持久化及相关协议仍未完整移植。本轮没有用占位逻辑冒充完成。


## 2026-12-21：装备精炼历史查询协议 37406/37407
- 对照原版 `源码/ZxGame/EquipGrow.cs`：37406请求字段1为装备位pos；37407响应字段1回传pos，重复字段2为历史记录，子消息字段依次为success(bool)、level(int32)、0(int32)、false(bool)。C#仅返回该装备位最近20次强化结果。
- 新增Kotlin `EquipmentRefineHistory` 读取 `role_data.equip_grow`，兼容System.Text.Json默认PascalCase（Slots/History）及Android lower-case字段；过滤非法等级并限制最近20条。
- 接入TCP 37406请求并回37407，缺少历史时仍返回包含pos的空历史响应，与C#行为一致。
- 新增5项测试覆盖C#字段大小写、Android字段大小写、20条截断、非法/缺失数据、37407 protobuf字节契约。
- 重要边界：本次只完成历史查询与读取；37408强化目前尚未移植，故新服尚无完整强化历史写入路径。强化材料/货币原子扣除、概率配置、失败降级及角色属性联动仍列为未完成；不能宣称装备成长已完成。
- 源码ZIP本轮重扫：7,044 entries / 6,730 files；C# 2,176、TSV 4,131、JSON 46、LOG 27、SQLite主库5、WAL 4、SHM 4。

- 2026-12-21 验证修正：按 `DRefineHistory.cs` 的 WriteTo，false 的 Stone 字段仍显式写出（因为属性已赋值），单条消息长度为8字节；37407测试的嵌套长度由6更正为8。签名APK在更正前的代码上已构建成功，完整单测仍以新提交CI为准。


## 2026-12-21：装备强化配置解析基础
- 重扫源码ZIP：7,044 entries / 6,730 files；C# 2,176、TSV 4,131、JSON 46、LOG 27、SQLite主库5、WAL 4、SHM 4。
- 已核对原版 `conf_EquipmentRefineN.tsv`：9,600行，列包含slotSn/useLevel/tier/level/successRate/reduceLevel/upgradeMateriaId/upgradeMateriaMoney等；费率以万分比表达，材料与货币成本来自两个数组。
- 新增 `EquipmentRefineCatalog`：从服务器已选资源根目录读取完整原始配置，按(slotSn, level, tier)索引；不提供假默认成功率或材料。缺少文件、字段错误、重复键或非法费率均拒绝加载。
- 新增5项解析测试：源字段映射、tier/level索引、失败降级字段、非法费率、非法材料和重复键。
- 本次仅完成配置读取层；37408强化处理、道具/货币同事务扣除、保护道具语义、强化等级写入role_equipment及equip_grow历史仍未完成。37411/37413宝石路径亦未完成。

- 同日追加 `EquipmentSlotCatalog`：读取原始 `conf_EquipmentSlotN.tsv`，索引(slotSn, level)，解析镶嵌成功率、货币消耗、幸运道具数组及拆卸道具/数量。原始配置6,400行；不在资源缺失时生成免费拆卸或默认成功。
- 新增5项配置测试覆盖货币/概率/幸运道具/拆卸费用、索引、概率越界、拆卸数组错配及重复键。注意：目前仍是配置层，37411镶嵌与37413拆卸协议事务尚未接入。

- 2026-12-21 新增37408强化数据库事务：同一SQLite事务内校验装备归属、材料数量与货币余额，扣材料/货币、更新已穿戴装备refine_level、更新role_data(equip_grow)中的Refine/Gems/History；失败时按配置reduceLevel降级并记历史，历史保留最近20条。强化随机结果由协议层传入，数据库层可确定性测试。
- 新增4项事务测试：成功强化、失败降级、材料/货币不足不扣费、历史写入异常时材料/货币/装备等级全部回滚。
- 本次暂不接入37408 TCP handler：装备位映射/配置档位选择、保护道具语义与物品/货币变化包还需再核验；37411/37413仍未接入。

- 37408 TCP强化处理已接入：按itemId确认装备属于当前角色（已穿戴或单件背包装备），用装备pos/tier与真实配置查找下一级，缺档回退原版slotSn=1；按真实成功率抽取结果，保护字段按原C#当前行为读取但不擅自消耗。事务成功后推送材料变化、货币余额、37401装备快照及37409结果。
- 强化配置或装备目录缺失时安全失败；数据库层同事务处理材料/货币/等级/历史。注意本地 `equipment.tsv` 仍是当前打包目录覆盖集，完整资源目录需含原版装备表及两份增长配置才能覆盖更多装备。

- 编译可见性修正：37408事务方法标记为internal，避免公共GameDatabase API暴露internal配置类型；对应CI曾报此Kotlin可见性错误，已修复并重新触发构建。

- 37411/37413 数据库处理已加入：镶嵌同事务校验装备、槽位等级、宝石与货币，扣除宝石/货币；失败概率仍消耗两项成本，成功才写入Gems。拆卸按配置removeCost/removeCostNum扣除道具、删除指定宝石并按真实背包叠加上限返还宝石，状态和背包同事务。
- 新增4项事务测试覆盖镶嵌成功、镶嵌失败消耗、拆卸扣道具返还宝石、拆卸道具不足不改状态。TCP处理待接入及回归验证。

- 37411/37413 TCP协议已接入：37411按装备pos和当前宝石数量查真实槽位配置，宝石与货币原子扣除，成功才写入Gems；失败概率仍按C#行为消耗材料与货币并回37412。37413读取f1装备itemId/f2宝石索引/f3拆卸道具SN，跨槽配置查找removeCostNum，原子扣除拆卸道具、删除宝石并按物品配置叠加上限返还，37414保持空消息。
- 当前幸运道具字段按C#现有处理读取但不消费；若后续找到客户端/服务端确切幸运道具规则再补，不虚构增益。

- 强化配置查找补齐C# `GameConf.GetRefine`四级回退顺序：(slot,level,tier) → (slot,level,1) → (1,level,tier) → 首条相同level配置；数据库不再错误拒绝最终兜底档。无角色成长JSON时从已穿戴装备refine_level读取当前等级。

- 修正强化配置最终fallback测试期望：C#原逻辑取同等级首条配置，测试按LinkedHashMap首条源行验证。

- 关键配置兼容修正：原版GameConf对精炼配置按(slot,level,tier)字典赋值、对镶嵌配置按(slot,level)赋值；同键的不同useLevel行由后出现的源行覆盖前行。原始TSV确有重复键（精炼600组、槽位56组），Kotlin此前拒绝重复键会导致完整真实配置无法加载。现已改为与C#一致的last-row-wins，并增加回归测试。另需核对拆卸费用扫描应遵循原版RawConf源行顺序，而不是去重后的索引顺序。

- 修正拆卸道具费用查询：原版C#按RawConf原始行顺序扫描removeCost并取首个匹配项；Kotlin现在独立保留源行顺序的拆卸费用索引，避免字典去重/覆盖改变费用。
- 修正重复配置回归测试：验证同键后行覆盖前行，而不是仍期待抛出重复键异常。

- 原始配置全量静态审计结果（源码ZIP Debug ZxGame配置）：精炼9,600行，按C#实际字典键(slotSn,level,tier)去重后680项；槽位6,400行，按(slotSn,level)去重后56项；两份配置所有必需数组、材料、货币和概率字段均可解析，无坏行。原始配置的重复键覆盖行为现已在Kotlin按源行顺序last-row-wins复刻。
- 拆卸费用原始扫描结果：按C# RawConf顺序仅发现两种有效拆卸工具SN（203160、203356），各自首条匹配数量均为1。此项是配置审计结果，不代表游戏端到端客户端联调完成。
- 最新装备成长专项事务测试数：强化4项（先前记录）、宝石镶嵌/拆卸4项；配置测试覆盖重复键覆盖、原始行顺序拆卸费用、精炼fallback。待最新Actions完成后再标记测试通过。

- 装备属性读取进一步对齐原版 Equip.cs：运行时优先从用户资源根目录 data/all_conf/conf_Equipment.tsv 读取 baseAttr 与 baseAttrSectionMin，严格按原版映射 11→10、711→710、71→70、91→90、111→110、121→120；其他未确认键忽略。数组不匹配或源字段缺失会报错，不静默编造属性。资源未提供时才回退APK内既有equipment_attributes.tsv。
- 新增装备属性纯解析/汇总测试，覆盖映射、重复属性求和和多装备聚合。完整20,068行源表需在用户资源目录中提供，当前源码ZIP已核验源表行数与字段。

- 装备属性上限联动修复：原版 Equip.cs 将装备 711 属性映射到面板 710，并将 HeroMaxMp 设置为120+装备加成；Kotlin此前只在面板属性包累加710，却在登录和穿脱时仍把会话maxMp固定为120。现已在登录、穿戴、脱下三个路径同步计算maxMp=120+bonus[710]，并在穿脱后将当前MP夹回新上限。此修复与conf_Equipment原始属性映射一起验证。

- Equip.cs 细节再对齐：原版索引构建会跳过空的 baseAttr/baseAttrSectionMin 数组，并按 min(keys.Length, vals.Length) 处理，不要求两数组等长。Kotlin解析器现已按这一实际行为处理，新增不等长/空数组测试，避免真实全量表中非战斗装备行导致整表加载失败。

- 已补入完整功能物品目录压缩资源 `items_functional.tsv.gz.b64`（2991条，包含SN、堆叠上限、回收货币/金额、品质、回血值），ItemRecoveryCatalog 会优先加载该资源；这替代此前20行的残缺回收/品质fallback，可覆盖装备分解、品质恢复、堆叠上限和回血读取。全量原始items表其余非功能字段仍未全部入包。

- 装备成长配置已实现APK内置压缩回退：完整Debug精炼配置按C#键去重为680条（保持首次键顺序、末行覆盖值），完整槽位配置按C#键去重为56条；原始拆卸费用首次命中顺序单独保留。两个资源已放入APK assets，外部资源目录存在原始TSV时仍优先使用。新增真实压缩资源解压/全量行数/关键值测试。精炼资源5,640字符，槽位资源656字符，均由源码ZIP Debug表生成，不使用Release精简数据。


## 2026-12-21 本轮全量源码复扫、精炼资源修复与CI失败定位

- 本轮重新读取用户上传的 `/mnt/data/源码.zip`：ZIP 7044条目、6730文件，CRC完整；C# 2176、TSV 4131、JSON 46、LOG 27、SQLite主库5、WAL 4、SHM 4；归档内 Kotlin=0。GitHub目标分支树含Kotlin 147个（主源码/测试合计），tracked C#=0。
- SQLite复核：将各主库及对应WAL/SHM复制到隔离目录后再连接检查，5个数据库均 `PRAGMA integrity_check=ok`。Debug ZxGame库含roles177、role_bag226、role_currency366、role_data2162、role_quest167等；Release publish库含roles171、role_bag223、role_currency360、role_data2089、role_quest164等。Debug与Release数据集不同，未将数量差异直接认定为迁移错误。
- 日志复核：27个LOG文件按文件名、字节、行数和协议编号统计；不将原始日志或token/UID等敏感值上传。
- GitHub Actions run `50659901121`：协议合同回归、Web注册回归成功；完整单测324项中1项失败，`EquipmentRefineCatalogTest.bundledCompleteRefineConfigParsesAllLegacyKeys` 抛出 `ZipException`，APK构建被跳过。
- 对照原始Debug `conf_EquipmentRefineN.tsv`（9600行）按C#键 `(slotSn,level,tier)` 保留末条覆盖，生成680条资源；仅保留当前Kotlin解析所需的9个源字段，gzip/base64在容器内完成往返解压校验。原GitHub资源Blob SHA为 `8bf088660a8a1051380205f63c49ff096ca44f3f`，与从本轮源码ZIP重新生成的内容不同，故本轮替换并重新验证。
- C#→Kotlin对照：原始 `ZxGame/EquipGrow.cs` 定义37408精炼、37411镶嵌、37413拆宝石、37404分解、37406历史；Kotlin侧存在 `EquipmentRefineCatalog.kt`、`EquipmentSlotCatalog.kt`、`GameDatabase.kt` 及相应协议handler/测试。需继续按 handler、字段、消耗顺序、事务边界逐项核对，配置文件存在不等于业务语义完全等价。
- 本轮源码ZIP扫描已完成；逐文件/逐方法C#清册、全部TSV引用图、DB字段迁移映射、日志与协议覆盖仍未全部闭环。登录认证不作为本轮开发目标。
- 本节记录本轮Actions失败和资源修复，不预先标记CI通过；修复后的Actions结果待回归。


## 2026-12-21：装备基础属性完整APK回退资源

- 原始来源：用户上传源码ZIP中的`ZxGame/bin/Debug/net8.0/data/all_conf/conf_Equipment.tsv`，20,068条装备记录、82列；本轮使用容器重新提取并解析。
- C#依据：`ZxGame/Equip.cs` 的装备属性读取及 `EQUIP_PANEL_KEY` 映射；仅映射源代码确认的11→10、711→710、71→70、91→90、111→110、121→120六类属性，并使用 `baseAttrSectionMin`，重复键累加，数组长度取两者较小值。
- APK资源：`data/equipment_attributes.bin.gz.b64`。以SN增量varint和六个uint16值压缩，仅包含16,693个实际含面板属性的装备SN；解压前含`ZXEA` magic和行数，运行时严格校验长度、varint、行数和尾随字节。原始TSV外部目录仍优先。
- Kotlin：`EquipmentAttributeCatalog.kt` 新增gzip/base64二进制回退解析；旧的简化TSV仅作为缺少新资源时的兼容回退。
- 回归：`EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows` 校验16,693条和源配置SN 342、201719119关键值；既有映射/重复属性/数组长度测试保留。
- 边界：这次只补齐穿戴面板所需基础属性，不代表conf_Equipment其余79列、随机属性、装备继承、宝石合成等玩法已迁移。CI及APK构建结果以本提交对应Actions为准。


## 2026-12-21：装备随机属性源表复核更正

- 本轮重新扫描 `/mnt/data/源码.zip`：7,044 entries / 6,730 files，CRC完整；C# 2,176、TSV 4,131、JSON 46、LOG 27、SQLite主库5；归档内Kotlin为0。
- 重新读取 `源码/ZxGame/EquipRandom.cs` 全部关键分支及Debug原始TSV。原始C#已有37415/37422/37424/37426/37428/37429/37431/37433处理代码；但当前Kotlin `GameTcpProtocolServer.kt` 尚未发现对应显式handler。
- 更正此前“conf_ItemCompose 0行”的错误表述：Debug `conf_ItemCompose.tsv` 实际5行，分别是203481→203482→203483→203484的气血药品合成链，以及203494→203495→203496的真气药品合成链；并非宝石合成目标。全部5个输入/产物SN在 `conf_Item.tsv` 中均为药品，故不能据此开放37415宝石合成。
- `conf_EquipmentRockN.tsv` 仍仅1行：SN 1103、nextSn 1103、自环；不能提供可用宝石升阶目标。故当前C#对37415/37422拒绝/空结果的业务边界仍有配置依据，但注释应准确写为“ItemCompose仅包含药品配方，不含宝石升阶配方”。
- 随机属性表：`conf_EquipmentAttributeSet.tsv` 24行，`conf_EquipmentAttribute.tsv` 72行；C#选择逻辑实际按装备位、品质、装备等级区间和属性数量/权重选择属性，现有Kotlin无装备quality/level独立字段，不能用“首行、固定档位”冒充完整等价。
- 重铸成本来源为 `conf_EquipmentAttribute.resetItem/resetItemNum`；源代码按第一条配置读取成本，2000×1及铜币1103×5000（后续档位铜币随等级变化）。现有C# handler的扣材料/扣铜币与role state写入不是一个数据库事务；Kotlin实现应改为SQLite事务原子提交，失败不应出现扣费/账本分裂。
- 继承表 `conf_EquipmentInheritance.tsv` 33行，其中type=1为强化等级8–20；材料200086、铜币成本依配置。元素继承配置参数200087存在，但C#当前该handler仅复制强化、宝石、随机属性账本，element参数没有独立元素等级账本迁移，Kotlin需明确保留该边界。
- 本轮仅完成源码/配置更正审计，未改运行时代码；最新分支HEAD核验后更新本清单。CI仍以commit `2d9177f0f99926d278ab81e96b67f65228a1f3d4` 的324/325结果为准，装备属性GZIP资源测试失败尚未修复。


## 2026-12-21：随机属性移植前置检查（数据库事务与TCP分发）

- 本轮重新执行 `/mnt/data/源码.zip` CRC全量校验：7,044 entries、6,730 files，`testzip()` 返回无损坏；扩展名计数：C# 2,176、TSV 4,131、JSON 46、LOG 27。重新读取 `源码/ZxGame/EquipRandom.cs`，不是沿用上轮摘录。
- 当前分支HEAD复核为 `c4c3d2859842b77e9263cb2cb0793dcc21b2060a`。重新读取 `GameTcpProtocolServer.kt` 与 `GameDatabase.kt`：TCP分发中尚无37415、37422、37424、37426、37428、37429、37431、37433处理分支；随机属性协议仍未移植。
- 数据库版本为22，已有 `role_equipment`（含quality/refine_level）、`role_inventory`、`role_currency`、`role_data`。注意：`loadRoleData/saveRoleData` 是独立读写方法，`saveRoleData` 自身没有事务；不能将“调用saveRoleData成功”视为扣材料、扣货币、待确认属性账本的原子提交。
- `GameDatabase.kt` 已有大量SQLite事务实现（本轮静态计数39处 `beginTransaction()`），因此可在数据库层新增单一事务方法，统一校验装备归属/材料库存/铜币余额，扣费并更新随机属性账本；不应在协议handler中串行调用现有非事务API造成部分成功。
- 建议随机属性账本使用独立role_data key并保存schemaVersion、装备itemId、当前属性、pending属性、重铸序号；初始化需幂等，重铸必须保证扣费和pending写入同一事务，37431 save=false只清理pending而不改变current。该结构是Kotlin设计建议，尚未实现，不代表原始C#持久化格式。
- 源码当前批次37429 handler依赖装备属性配置选择档位；而Kotlin角色装备模型确有quality/refine_level字段（本轮确认），后续应优先使用数据库真实字段，不再沿用“没有装备品质字段”的旧缺口描述；但装备等级是否等同原C#用于随机池的等级字段，仍需回到C#装备模型和TSV字段核实后决定。
- 本轮仅完成运行代码前置审查与缺口登记，未修改Kotlin代码，未触发Actions，未生成APK。当前基础属性GZIP测试失败仍待修复；不得以跳过测试或改断言方式绕过。


## 2026-12-21：EquipRandom.cs实现与注释差异复核

- 进一步逐行复核ZIP内 `源码/ZxGame/EquipRandom.cs`（不是仅按文件头部契约注释推断）：当前这份C#文件的实际 `EraPool` 实现并未完整调用注释提到的 `ItemMod.GetConfEquipmentAttribute`。它先按装备位置取 `conf_EquipmentAttributeSet` 的首条匹配行，再按 `conf_EquipmentAttribute.posGroup` 取首条匹配行，最后用 `AttributeValue1..5` 按 `tier` 选值；它没有在该方法中按quality或levelDn/levelUp过滤。
- 当前C#重铸档位为 `Rolls % 5 + 1`，每次重铸将该档位对应的值写入Pending；初始化固定取tier=1。也就是说，“完整随机池按品质/等级区间/权重抽取”是头部契约注释描述的上游逻辑，不是当前 `EquipRandom.cs` 的真实执行实现。Kotlin若要做到与此文件一致，应先复刻其确定性首行/tier行为；若要实现真正随机池，则属于超出当前文件的补全，需要额外直接检查 `ItemMod.cs`、`PartRandomAttr.cs` 和原始配置抽取规则。
- Kotlin数据库确实存在 `role_equipment.quality` 与 `refine_level` 字段；但当前TCP分发没有374xx随机属性handler。字段存在不等于C#随机属性处理已读取这些字段。先前“服务端模型缺少独立装备quality/level字段”的笼统说法应以数据库字段存在为准予以修正；仍需核实refine_level是否可映射源逻辑中的装备等级。
- C#当前37429成本函数 `EraResetCost` 只读取 `conf_EquipmentAttribute` 第0行的resetItem/resetItemNum；当前C#不是按装备实际档位选择成本。37433继承则按源装备强化等级查 `conf_EquipmentInheritance(type=1, level=refine)`。
- 本条用于纠正前两条审计记录中的过度概括：移植时必须区分“当前EquipRandom.cs已实现的行为”与“头部注释声称的上游系统行为”，不得把注释当成已执行算法。


## 2026-12-21：随机属性数据库原子持久化第一阶段

- 本轮重新扫描 `/mnt/data/源码.zip`：7,044 entries、6,730 files，CRC完整；C# 2,176、TSV 4,131、JSON 46、LOG 27、数据库文件5、Kotlin 0。重新读取 `源码/ZxGame/EquipRandom.cs` 作为本次数据库接口设计依据。
- 代码提交 `1bd9d7e76b0679fee11f9878f052f936af8b7938`：`GameDatabase.kt` 新增 `initializeEquipmentRandomAttr`、`rerollEquipmentRandomAttr`、`confirmEquipmentRandomAttr`、`loadEquipmentRandomAttr`。
- 初始化/重铸/确认均以SQLite事务保护；重铸事务中验证装备仍在穿戴栏、检查材料总数与铜币余额、按item_sn跨背包堆叠扣材料、扣1103货币并写入 `role_data/equip_random`，任何异常或余额不足均回滚。Pending写入与扣费在同一事务。
- 账本JSON沿用C#字段名 `Items/CurrentItemId/Keys/Confirmed/Pending/Rolls`，以便后续TCP handler对齐；当前尚未接入37428/37429/37431协议分发，亦未补齐配置池选择器。
- 限制/待补：数据库方法当前按C# handler的装备穿戴要求校验role_equipment；初始化只在Keys为空时写初始Confirmed；确认/放弃要求Pending非空。后续需要添加instrumented SQLite测试，覆盖材料不足/铜币不足回滚、跨堆叠扣除、重复初始化、确认与放弃。
- Actions：提交触发Android Test Server CI与Build Android Test Server App；提交时两项均为queued，最终结论待回查。此前基础属性GZIP资源测试失败仍是已知风险，本提交没有修复该资源。
- 本轮未触碰main；分支HEAD提交后核验为本次代码提交。没有宣称TCP协议已完成，也没有声称新APK已产出。


## 2026-12-21：装备继承 37433 第一阶段

- 每轮重新完整检查 `/mnt/data/源码.zip`：7,044 entries、6,730 files，`ZipFile.testzip()` 无损坏；C# 2,176、TSV 4,131、JSON 46、LOG 27、SQLite DB 5、Kotlin 0。重新读取 `源码/ZxGame/EquipRandom.cs` 与 `conf_EquipmentInheritance.tsv` 作为继承逻辑/成本来源。
- 新增 `EquipmentInheritanceCatalog.kt`，导入 type=1 的13档真实成本：refine 8–20、材料200086数量4/6/10/14/22/35/40/55/60/65/70/75/80、铜币100m/200m/300m/400m/500m（后续档均500m）；最低强化门槛8、材料SN200086来自 `conf_Param.tsv`。
- `GameDatabase.kt` 新增 `inheritEquipmentGrowth`：一个SQLite事务内校验目标/来源均为角色已穿戴装备且槽位不同，检查背包材料与1103余额，扣除材料/铜币，复制 `equip_grow` 源槽位账本到目标槽位、复制 `equip_random` 已确认属性（清空Pending、Rolls归零），更新目标 `role_equipment.refine_level`；任一失败回滚。
- `GameTcpProtocolServer.kt` 新增37433处理：按来源装备强化等级查成本、调用原子事务、同步材料/铜币变化、刷新装备槽位，返回37434空包。element=true目前仍不迁移元素等级，遵循源代码现有边界，不伪造元素数据。
- 新增 `EquipmentInheritanceCatalogTest.kt` 覆盖13档成本、门槛、铜币与无效等级；数据库事务的真实SQLite集成测试仍待补。
- 代码提交序列：`5fb865a9`（原子继承DB事务）、`50ca5877`（继承成本表）、`efc44914`（37433 TCP）、`fdf301db`（nullable growth-entry修正）、`c2ca5299`（成本单元测试）。当前分支HEAD核验为 `c2ca529938e5a669cf5d4aa4c9e436d5970f9af3`；main未修改。
- Actions 对当前HEAD：Android Test Server CI run `50664689868` 正在运行，协议合同检查已通过；Web注册回归测试进行中，全量单元测试和APK构建尚未开始。Build Android Test Server App run `50664689693` 处于pending。不得把queued/in_progress说成通过。
- 仍未解决：基础装备属性压缩目录之前有GZIP测试失败；本轮没有修复该资源。37415/37422宝石合成缺少权威合成目标；元素继承账本缺失。37433尚待CI全量测试和真实数据库回滚测试验证。


## 2026-12-21：宝石合成协议兜底补齐与CI失败定位

- 再次完整扫描 `/mnt/data/源码.zip`：7,044 entries / 6,730 files，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5、SQLite 0、Kotlin 0。
- 重新核对 `源码/ZxGame/EquipRandom.cs`：37415字段1为重复int64 itemId，必须4个正ID才算输入有效，但因 `conf_ItemCompose.tsv`没有宝石配方、`conf_EquipmentRockN.tsv`唯一行自环，仍按源实现返回37416{1=0,2=false}，不扣除宝石、不伪造产物；37422字段1为重复quality，源实现返回空37423 DAward，不扣材料、不伪造奖励。
- Kotlin新增37415/37422协议分支，使用兼容packed/unpacked编码的重复字段读取器，并写入服务端日志。提交：`92e2e3624be292aff6ad6575820c7f81bae2c972`。
- 之前提交 `c2ca5299` 的CI run `50664689868` 已失败：328 tests completed / 1 failed，唯一失败 `EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows`，抛出 `java.util.zip.ZipException`；其余327项通过。失败发生在完整测试阶段，协议合同检查和Web注册回归均通过。问题定位到 `src/main/assets/data/equipment_attributes.bin.gz.b64` 资源内容无效，而不是37433代码。
- 本地从源码包重新构建该资产的校验结果：源表20,068行、有效映射16,693行；payload 217,280 bytes，gzip 8,369 bytes，base64 11,160 chars；GZIP roundtrip成功，magic为ZXEA，样本SN342={90:57}、SN201719119={90:51}。重建文件在本轮容器 `/tmp/equipment_attributes.bin.gz.b64`，SHA256（含末尾换行）`0abbfe368986e4ef166ef4c3f950afb0de53f0255a2d4fa6b3f50b9ea7412a52`。注意：该重建文件尚未上传到GitHub，不能算已修复。
- 新CI run `50665019756` 对提交 `92e2e362` 正在运行：协议合同检查通过，Web注册回归运行中；全量测试和APK构建尚未开始。Build App run `50665019795` pending。不得提前声称成功。
- 分支HEAD本轮核验为 `92e2e3624be292aff6ad6575820c7f81bae2c972`；main保持 `80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。


## 2026-12-21：最新Actions结果复核

- 对提交 `92e2e3624be292aff6ad6575820c7f81bae2c972` 的Android Test Server CI run `50665019756` 已结束：协议合同检查成功、Web注册回归成功；全量单元测试失败，328项中327通过、1失败。唯一失败仍为 `EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows`，`EquipmentAttributeCatalogTest.kt:44` 抛出 `java.util.zip.ZipException`。Gradle日志已核实。
- 同一提交的APK workflow run `50665019795` 已成功：构建永久签名APK并更新私有预发布 `testserver-v0.5.39`，APK文件 `zx.server0.5.39.apk`，大小1,658,570 bytes；SHA256文件一并上传。Release页面 `https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.39`。该APK由92e2e362代码构建；全量单测未通过，不能视为完整验证版。
- Actions artifact未上传，因为仓库Actions artifact quota exhausted；APK通过私有测试Release上传。
- 本轮重新扫描源码包CRC通过（7,044 entries / 6,730 files）；本地重建资源经Python实际Base64 decode + GZIP decompress校验：base64 11,160 chars、gzip 8,369 bytes、payload 217,280 bytes，magic `ZXEA`，SHA256 payload `1ad306433d48bdca2e3356c647f33272501d5b95c006e8713f8193e17d59be8e`。GitHub资产当前blob仍为旧SHA `92b64bf2ea1afd65844e2913742e267ab8a2b0bf`，本轮未能将本地重建内容写入GitHub，故ZIP/GZIP单测阻塞仍未解决。
- 当前分支HEAD `e605aa0200aeaafe78d7cc02470cddc6edeb15c6`；main `80385e8f6719aac6ed9471ce919396eb6bda156d` 未修改。


## 2026-12-21：继续处理装备属性资源上传阻塞

- 再次完整CRC扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5；本轮重新扫描，不沿用旧结果。
- 重新核对分支HEAD为 `5ae70db51cbed0ae67a1cae5904d8b1819ff08e1`，main为 `80385e8f6719aac6ed9471ce919396eb6bda156d`。
- 复核CI run `50665019756`：协议合同、Web注册回归成功；全量测试失败，328项中327通过，唯一失败仍为装备属性GZIP资源测试（ZipException）。
- 复核APK workflow run `50665019795`：所有构建与签名步骤成功，私有测试Release `testserver-v0.5.39` 已发布，APK 1,658,570 bytes；Actions artifact因仓库配额耗尽未上传。此APK不是全量测试通过版。
- 本轮尝试通过Git blob API传输本地重建资源，但上传内容SHA与本地校验SHA不一致（远端临时悬空blob未写入tree/ref），因此没有替换正式资源，也没有触发新的CI。正式资源blob仍为 `92b64bf2ea1afd65844e2913742e267ab8a2b0bf`；资源问题继续列为阻塞，不能宣称修复。
- 本地重建文件仍在本轮执行容器 `/tmp/equipment_attributes.bin.gz.b64`，SHA256（含LF）`0abbfe368986e4ef166ef4c3f950afb0de53f0255a2d4fa6b3f50b9ea7412a52`；GZIP roundtrip通过。下一步需采用可校验的无损文件传输方式，核对Git blob SHA等于 `0feafc9402b302f84cb6377d03da8c6f14bb94e6` 后才更新正式分支。


## 2026-12-21：装备继承SQLite集成测试与最新CI复核

- 本轮重新扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5、Kotlin 0。该数据为本轮重新扫描结果。
- 新增 `EquipmentInheritanceDatabaseTest.kt`，覆盖成功继承、跨背包堆叠扣材料、成长与已确认随机属性复制、Pending清空、材料不足回滚、铜币不足回滚、非本角色装备拒绝。提交序列：`740915c2` 新增测试，`9561bc8a` 修正已消耗堆叠断言为行删除断言。
- 对提交 `9561bc8a15b3cff391d1a2490146448563532f43` 的CI run `50666022908` 已结束：协议合同检查成功、Web注册回归成功；全量测试332项中331通过、1失败。唯一失败仍为 `EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows`，在GZIP解压处抛出ZipException。新增继承数据库测试已编译并执行且未出现在失败项中；不能宣称全量测试通过。
- 同一提交的APK workflow run `50666022916` 成功，构建并签名APK成功。但workflow版本脚本仍输出 `testserver-v0.5.39` / version code 91，上传时覆盖了原有同tag的APK与SHA256SUMS资产，没有产生新的版本tag。Release链接仍为 `https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.39`。Actions artifact仍因仓库配额耗尽而跳过。APK构建成功不代表全量测试通过。
- 正式装备属性资源仍未替换：GitHub blob仍为 `92b64bf2ea1afd65844e2913742e267ab8a2b0bf`；本地已验证重建文件预期Git blob SHA `0feafc9402b302f84cb6377d03da8c6f14bb94e6`，但本轮跨工具传输尝试未完成（执行环境缺少Web Crypto API，未创建或更新远端文件）。因此GZIP阻塞继续存在。
- 分支HEAD本轮核验为 `9561bc8a15b3cff391d1a2490146448563532f43`；main保持 `80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。
- 后续优先级：解决装备属性资源的无损上传；调整APK版本递增逻辑，避免复用并覆盖同一测试Release；补充继承事务边界场景（铜币/材料扣除的精确回滚、无成长账本时的目标旧账本处理等）；继续补齐元素继承账本和宝石配方证据。


## 2026-12-21：测试APK版本递增修正

- 复核run `50666022916`的发布日志：workflow将APK上传到既有tag `testserver-v0.5.39`，并删除后重新上传同名APK和SHA256SUMS，说明静态版本号未递增会覆盖历史测试包。
- 已将 `android-test-server/app/build.gradle` 的versionCode从91提升到92，versionName从0.5.39提升到0.5.40，提交 `a60e4df108716444b6b76a86c3b3d91a30b24a56`。目标是下一次构建发布到新的 `testserver-v0.5.40`，避免再次覆盖0.5.39。
- 对该提交的CI run `50666490381` 与Build App run `50666490396` 已自动排队，结果待回查。当前不能声称v0.5.40已构建或发布。


## 2026-12-21：v0.5.40构建发布与资源测试复核

- 本轮重新扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5、SQLite 0、Kotlin 0。此为本轮重新扫描。
- APK workflow run `50666490396` 成功，发布新tag `testserver-v0.5.40`，APK `zx.server0.5.40.apk`，1,658,562 bytes；SHA256（GitHub release asset digest）`18a224b1f1c64c6102c8e5bcc615f5e52fb51d38100ca7b0dcae30501bd448c3`。下载：`https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.40/zx.server0.5.40.apk`。Release：`https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.40`。Actions artifact仍因仓库配额耗尽跳过，Release资产已成功。
- CI run `50666490381` 结束失败：协议合同检查成功、Web注册回归成功；全量单测332项中331通过、1失败。唯一失败仍为 `EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows`，GZIPInputStream在第44行抛出ZipException。新增装备继承SQLite集成测试通过。
- 本轮本地已再次确认重建资源长度11,161字节，SHA256 `0abbfe368986e4ef166ef4c3f950afb0de53f0255a2d4fa6b3f50b9ea7412a52`，Git blob SHA预期 `0feafc9402b302f84cb6377d03da8c6f14bb94e6`；跨工具无损传输仍未完成，远端资产没有更改。当前远端资源继续阻塞GZIP测试，不能宣称修复。
- 当前分支代码HEAD为 `a60e4df108716444b6b76a86c3b3d91a30b24a56`，本记录提交前分支HEAD核验为 `08c3d6ceb50d2476225c65a6bce82a3bcbd36285`；main保持 `80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。
- 后续优先级：无损替换装备属性压缩资源；在CI绿灯后发布独立版本；继续扩展继承事务回滚边界和装备属性系统。


## 2026-12-21：随机属性SQLite事务回归覆盖扩展

- 本轮重新扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5、SQLite 0、Kotlin 0。
- 对照 `源码/ZxGame/EquipRandom.cs` 与 `源码/ZxProtocol/Messages/CSEquipmentRandomAttrInit.cs`、`CSEquipmentRandomAttrReset.cs`、`CSEquipmentRandomAttrConfirm.cs`，核对37428初始化、37429重铸、37431确认/放弃字段与源逻辑。
- 新增 `EquipmentRandomAttrDatabaseTest.kt`：覆盖初始化不覆盖既有确认属性、重铸扣材料/铜币与Pending/rolls落库、材料不足回滚、铜币不足回滚、确认保存/放弃、非本角色装备拒绝。该测试已写入分支，等待Actions实际编译执行；提交本身不代表测试通过。
- 当前资源故障未修复：`equipment_attributes.bin.gz.b64` 远端内容仍导致ZipException；本地重建资源SHA256 `0abbfe368986e4ef166ef4c3f950afb0de53f0255a2d4fa6b3f50b9ea7412a52`，预期Git blob SHA `0feafc9402b302f84cb6377d03da8c6f14bb94e6`，跨工具无损上传仍待解决。
- v0.5.40 APK release已成功；最新CI 332项中331通过、1项GZIP资源失败。不得将新增加的随机属性测试记为已通过，须等待本次提交CI。
- main分支未修改；唯一写入分支仍为 `server-0.5.17-protocol-repair`。


## 2026-12-21：装备元素附加/摘除服务端移植

- 本轮重新扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5、SQLite 0、Kotlin 0。
- 根据 `源码/ZxGame/FashionGem.cs` 精确移植装备元素协议：37417读取itemId/elementSn，37418返回成功布尔；37419读取itemId，37420返回空包。
- 对照 `conf_EquipmentElementAttrN.tsv` 920行及 `conf_EquipmentElementN.tsv` 1,120行，源代码按表顺序取元素type首个level=1记录，并取slot=1、level=1成本：材料203567×1、货币1103×40、成功率6000/10000、摘除费用1103×40。支持源表首匹配的23种元素SN（203567–203589）。
- 新增 `EquipmentElementCatalog.kt`、SQLite原子附加/摘除方法、37417/37419处理器，以及6项 `EquipmentElementDatabaseTest`。数据库将元素和等级写入role_data(fashion_gem)，附加失败随机判定仍按源逻辑扣除材料/铜钱但不写入元素；材料/铜钱不足则整个事务不落库。
- 新增测试和代码已提交，仍须以CI执行结果为准；此前338项中337通过、GZIP资源测试1失败。
- 资源 `equipment_attributes.bin.gz.b64` 仍未修复；不能把当前分支视为全量CI通过。
- main分支未修改；唯一写入分支仍为 `server-0.5.17-protocol-repair`。


## 2026-12-21：本轮CI复核与FashionGem后续范围

- 重新全量检查 `/mnt/data/源码.zip`：157,250,197 bytes；7,044 entries；6,730 files；CRC无错误。扩展名计数：C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5、SQLite 0、Kotlin 0。
- 提交 `8b4c75e53cb8beda94a57db8c383dd7545ac489f` 的CI run `50667931145` 完成：344项测试，343通过，1失败。唯一失败 `EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows`，原因仍为 `equipment_attributes.bin.gz.b64` 的GZIP ZipException；本轮元素数据库新增测试通过。协议合同检查、Web注册回归均通过。
- 独立APK Build run `50667931085` 成功，v0.5.40 Release资产已更新：APK 1,667,974 bytes，SHA-256 `aafa52570d685db16b0effecb8e516a37e43b8b4b95e241311713baa876bca0b`。
- 再次核对 `FashionGem.cs` 原文：35520/35522 对应35521/35523；每套时装3个宝石槽；镶嵌同时消耗宝石和 `conf_FashionEnhance` level=1首项材料；拆卸可选消耗拆卸道具并返还宝石。当前Kotlin服务端尚未实现这两个时装宝石协议。
- 元素配置复核：`conf_EquipmentElementAttrN.tsv` 920行、23种元素type（203567–203589），均映射slotSn=1；`conf_EquipmentElementN.tsv` 1,120行，首个slot=1/level=1行配置材料203567×1、货币1103×40、成功率6000/10000、摘除费用1103×40。当前元素目录首级成本与此相符。
- GZIP资源尚未修复；不得标记全量CI通过。main分支未修改。


## 2026-12-21：装备属性资源切换为非压缩TSV测试

- 按用户要求取消装备属性GZIP资源读取路径：`EquipmentAttributeCatalog` 不再引用Base64/GZIPInputStream，也不再尝试加载 `equipment_attributes.bin.gz.b64`。
- 优先从本地CDN读取原始 `data/all_conf/conf_Equipment.tsv`，维持完整装备映射的源配置解析；只有CDN源表缺失时才尝试纯文本 `data/equipment_attributes.tsv`，并要求至少16,000件，避免误用当前仅含20条的测试占位资源。
- 新增纯文本TSV解析器与测试，替换原来触发ZipException的GZIP测试；验证SN342属性90=57、SN201719119属性90=51及重复属性键合并。
- 当前仓库内的 `equipment_attributes.tsv` 仍是小型占位表，不是完整源表；因此完整运行仍依赖已恢复的CDN `conf_Equipment.tsv`。不把占位表冒充全量数据。
- 本轮重新扫描 `/mnt/data/源码.zip`：6,730 files、7,044 entries，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5。
- 本提交CI待执行；GZIP资源历史损坏不再是该测试的执行依赖。main未修改。


## 2026-12-21：非压缩装备属性回归通过、时装宝石服务端移植

- 最新装备属性非压缩方案提交 `974f136d995ff97709850a88be520bfcf9925415` 的CI run `50668943341` 已成功：协议合同检查、Web注册回归、全量单元测试和debug APK构建步骤均成功；独立APK Build run `50668943388` 成功。旧GZIP资源不再是运行时/测试依赖。
- APK workflow仍复用静态tag `testserver-v0.5.40`，本轮资产摘要更新为 `d3f173968b01cd24acc3a8a4a42c222d2b56be31b343652c5a1ee41e5d1105fa`；本次代码提交同步将versionCode/versionName提升至93/0.5.41，下一轮构建将使用新tag。
- 对照本轮重扫的 `源码/ZxGame/FashionGem.cs`、`conf_FashionEnhance.tsv`（2,600数据行）及四个协议类，新增35520/35522时装宝石镶嵌/拆卸处理，返回35521/35523及DSingleFashion字段。
- 镶嵌使用配置按fashionSn匹配enhanceGroup、level=1的首项材料；与宝石一起在SQLite事务中预检/扣除，写入role_data(fashion_gem)的Gems/Enhance。拆卸支持可选useItemSn，事务扣道具、返还宝石并清空槽位。
- 新增FashionEnhanceCatalog解析器、FashionGem SQLite事务和回归测试，覆盖成功镶嵌、槽满、材料不足回滚、拆卸扣道具返还宝石、免费拆卸与非法槽位。
- 源码中luckSn字段被读取但未参与镶嵌计算，移植保持此行为；DSingleFashion field3按源WriteInt32Array非packed（unpacked repeated）编码。
- 本轮重新扫描 `/mnt/data/源码.zip`：6,730 files、7,044 entries，CRC无错误；C# 2,176、TSV 4,131、JSON 46、LOG 27、DB 5。
- 本提交CI待执行，尚不能将新增时装宝石测试记为通过。main分支未修改。


## 2026-12-21：装备宝石镶嵌/拆卸协议接线（37411/37413）

- **C#依据**：`ZxGame/EquipGrow.cs::HandleEquipGrow`。37411读取 `itemId/rockSn`，由装备实例反查装备位；宝石槽序号为当前已镶嵌数量+1；按 `conf_EquipmentSlotN(slotSn,level)` 读取成功率和货币成本；尝试失败仍消耗宝石与货币，成功才写入 `equip_grow.Slots[pos].Gems`。37413读取 `itemId/rockSlotIndex/useItemSn`；`removeCost/removeCostNum`校验并扣除拆卸道具；拆卸成功后移除对应宝石并按物品堆叠上限返还宝石；响应37414为空包。
- **Kotlin接线**：`GameTcpProtocolServer.kt` 新增37411/37413分支；通过 `EquipmentSlotCatalog` 读取真实槽位成本/概率/拆卸道具配置，`ItemRecoveryCatalog` 读取返还宝石的堆叠上限与品质；数据库使用已有 `inlayEquipmentGem/removeEquipmentGem` SQLite事务接口，响应物品变化、货币变化及原协议包。
- **测试**：新增 `EquipmentGemDatabaseTest.kt`，覆盖镶嵌成功、随机失败仍扣费、货币不足不扣宝石、拆卸扣道具返还宝石、非法道具/槽位无副作用。
- **限制**：缺少本轮设备端原版客户端实测；37408精炼、37404分解、37406精炼历史仍待完成/核验。


### GAP-020 — 装备属性非压缩资源完整打包
- **C#依据**：`ZxGame/Equip.cs` 的 `EquipAttrIndex`、`EQUIP_PANEL_KEY` 与面板属性计算；原始 `conf_Equipment.tsv`。
- **Kotlin对应**：`EquipmentAttributeCatalog.kt`、`assets/data/equipment_attributes.tsv`。
- **源码核对**：原始 Debug 配置 20,068 条装备；19,637 条具有基础属性数组；按 C# 六类面板属性映射得到 16,693 个装备 SN、17,756 条属性记录。映射键为 11→10、711→710、71→70、91→90、111→110、121→120。
- **当前状态**：进行中。仓库 APK 内置 TSV 仍只有 19 条数据，不能作为完整离线资源。已将加载门禁改为同时精确要求 16,693 个装备 SN、17,756 条 SN/面板键记录，并增加覆盖验证测试；该改动只会拒绝不完整资源，不代表资源已补齐。提交 dea6e92e 的CI和APK构建已成功。
- **待完成**：将用户提供的 231,931 字节非压缩 TSV 实际写入 assets，核对 16,693 个 SN 和 17,756 条记录，再执行 APK 离线资源加载测试与CI。


### 装备属性资源自动解包验证
- 已确认仓库保留旧文件 `equipment_attributes.bin.gz.b64`（11,160字符，GZIP原始长度标记217,280字节）。该文件与已核验的规范非压缩TSV（231,931字节）尚未证明相同。
- 新增GitHub Actions诊断工作流，解压并输出旧文件的SHA256、行数、表头和样例；只有确认结构及数据一致后才会替换APK资产，不盲目将旧压缩数据冒充完整资源。


- **追加核验**：旧 `equipment_attributes.bin.gz.b64` 实际执行解压时报 `BadGzipFile: CRC check failed`；因此该历史文件不可用于生成当前APK资源。GitHub诊断运行 `50672448926` 已证实此错误。完整规范TSV仍以从原始 `conf_Equipment.tsv` 计算得到的本地文件为准（SHA-256 `9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`）。


## 2026-12-21：APK内TSV资源保持非压缩

- 重新核验分支基线：85b74e9fbd415b165a9cfd1f598eb87a18a9b6d9；`main`保持`80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。
- 在 `android-test-server/app/build.gradle` 的 Android 资源配置中增加 `androidResources { noCompress 'tsv' }`，使最终APK中的TSV资产按原始字节存储，便于AssetManager直接读取并进行SHA/行数核验。
- 该改动只解决打包压缩策略；完整 `assets/data/equipment_attributes.tsv`（16,693个装备SN、17,756条属性记录）尚未写入仓库，因此不得将GAP-020标记为完成，也不能据此宣称APK已有完整属性资源。
- 当前源码包重新扫描：7,044 entries / 6,730 files，ZIP CRC通过；C# 2,176、TSV 4,131、DB 5、LOG 27。

## 2026-12-21：移除损坏的装备属性压缩包

- 已从仓库删除 `android-test-server/app/src/main/assets/data/equipment_attributes.bin.gz.b64`（原文件11,160字节，已确认GZIP CRC损坏）。
- 同时删除仅用于解码检查该损坏文件的 `.github/workflows/materialize-equipment-attributes.yml`，避免后续CI继续触碰该旧包。
- 已核对 `EquipmentAttributeCatalog.kt`：运行时代码只读取恢复CDN中的 `data/all_conf/conf_Equipment.tsv`，否则读取纯文本 `data/equipment_attributes.tsv`；没有 Base64/GZIP 解码或旧 `.bin.gz.b64` fallback。
- 当前纯文本 `equipment_attributes.tsv` 仍只有20条数据行，是占位资源；完整16,693 SN / 17,756条记录尚未入库。损坏压缩包删除不等于完整属性资源已补齐。
- 本轮重新扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，CRC通过；C# 2,176、TSV 4,131、DB 5、LOG 27。
- 删除前分支HEAD核验为 `cd8ac7e46d6f23aa6daeaeb352fe62499da47556`；`main`保持`80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。

## 2026-12-21：清理后CI/APK构建完成与非压缩资源实测

- 本轮重新扫描 `/mnt/data/源码.zip`：157,250,197 bytes，7,044 entries，6,730 files，ZIP CRC通过；C# 2,176、TSV 4,131、DB 5、LOG 27。
- 重新核验本地完整 `equipment_attributes.tsv`：231,931 bytes，17,756条记录、16,693个唯一装备SN、无重复SN/属性键，SHA-256 `9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`。
- 清理提交 `7d1b928a6944958e0f5feec5cfe2c3641fbf00d0` 的CI run `50674368480` 最终成功：协议合同检查、Web注册回归、完整单元测试、debug APK构建及artifact上传全部通过。
- 独立APK workflow run `50674368415` 成功，更新 `testserver-v0.5.43` Release资产：`zx.server0.5.43.apk`，1,677,545 bytes，GitHub asset digest `b21ebb34671a9f7772227e696a082bded0a999ec2704afc60a679480aebadfad`。Release地址 `https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.43`。
- 下载并检查CI artifact `zx-server-691` 中的debug APK：`assets/data/equipment_attributes.tsv` 使用ZIP STORED（compress_type=0，确为不压缩），但仅316 bytes/20条记录，SHA-256 `b54341312b9e10da78fba02365812734187689b82d29e371a3d43fc021d10d13`。这证明noCompress生效，但完整资源仍未打入APK。
- GAP-020继续保持进行中。远端占位TSV未覆盖；完整本地TSV已重新验证，但本轮未能通过当前GitHub文本接口把231,931字节文件无损传入仓库。
- 当前分支提交前HEAD核验为 `7d1b928a6944958e0f5feec5cfe2c3641fbf00d0`；`main`保持 `80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。


## 2026-12-21：完整装备属性数据接入构建流程（待CI验证）

- 本地完整原始 TSV 已再次核验：231,931 bytes，SHA-256 `9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`，17,756条属性记录、16,693个装备SN。
- 为适配GitHub文本blob接口，将原始TSV以XZ最高压缩级别封装为20,900字节（SHA-256 `139bfdd3e5101dd9c05dc354d6d2b07d8e7f96f1a633dfedcdcbce2b0fcc0b4a`），Base64分成4个源数据分片存入 `android-test-server/app/src/main/equipment-data/`。
- `app/build.gradle` 新增 `materializeEquipmentAttributes`：在 `preBuild` 前拼接分片、Base64解码、调用 `xz -dc` 还原 TSV，并强制校验231,931字节、SHA-256、17,757行及表头；生成目录作为 main assets source。
- 删除原20行占位 `src/main/assets/data/equipment_attributes.tsv`，避免与构建生成资源重复。`androidResources { noCompress 'tsv' }` 保留，目标是APK内完整TSV按ZIP STORED存储。
- 此改动提交后仍需等待CI和APK构建；只有构建日志验证完整SHA/行数，且解包APK确认16,693 SN/17,756条记录和ZIP STORED，才将GAP-020标记完成。
- 当前检查过的v0.5.43 CI APK（build 691）仍仅包含20行占位表；本次完整数据接入不能追溯性改变该旧APK。


## 2026-12-21：v0.5.43完整数据构建日志核验与APK内资源自动验收

- GitHub Actions APK构建日志已实际输出 `Verified complete equipment TSV: 16693 SNs, 17756 rows, SHA-256 9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`，随后 `:app:assembleDebug` 成功，Release资产已上传。此项证明构建前还原步骤真实运行成功；但该工作流尚未在上传前从APK ZIP中独立读取资产，因此APK内最终字节/ZIP压缩方式仍需自动验收。
- 新增 `.github/scripts/verify_equipment_apk.py`，直接读取APK ZIP并严格验证 `assets/data/equipment_attributes.tsv`：文件大小、SHA-256、UTF-8表头、17,756条记录、16,693个唯一SN、SN/属性键唯一性、数值合法性，以及ZIP STORED（未压缩）。
- 将该验收步骤加入APK发布工作流和CI工作流，确保验证失败时不会发布/上传APK。
- 应用版本提升到 `0.5.44` / versionCode `96`，避免继续覆盖v0.5.43历史测试包。
- v0.5.43 APK目前仅有构建日志证明生成完整源数据；在v0.5.44工作流通过APK ZIP验收之前，不将GAP-020最终关闭。


## 2026-12-21：修正完整属性资源切换后的单元测试路径

- 复核 `EquipmentAttributeCatalogTest.uncompressedTsvCatalogLoadsKnownEquipmentAttributes` 发现其仍读取已删除的旧占位文件 `src/main/assets/data/equipment_attributes.tsv`，会导致资源切换后的测试路径失效。
- 测试改为读取 `build/generated/equipment-attributes/assets/data/equipment_attributes.tsv`；Gradle对所有 `*UnitTest` 任务显式依赖 `materializeEquipmentAttributes`，保证测试执行前已还原并校验完整TSV。
- 该修复与APK内ZIP验收门禁一起纳入后续CI；未通过CI前不关闭装备资源缺口。
\n\n### GAP-020 — 完整装备属性 TSV 打包与运行时回退资源验收\n- **数据来源**：上传源码包 `ZxGame/bin/Debug/net8.0/data/all_conf/conf_Equipment.tsv`，依据 `ZxGame/Equip.cs` 的 `EQUIP_PANEL_KEY`、`EquipAttrIndex` 与 `baseAttrSectionMin` 提取。\n- **Kotlin对应**：`EquipmentAttributeCatalog.kt`；构建还原逻辑位于 `android-test-server/app/build.gradle`；APK验收脚本为 `.github/scripts/verify_equipment_apk.py`。\n- **数据状态**：本地完整TSV 231,931 bytes，17,756条记录，16,693个唯一装备SN，SHA-256 `9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`。XZ分片已入库，构建日志已证明完整数据还原成功。\n- **当前状态**：v0.5.43 APK工作流构建成功并上传，但当时尚无APK ZIP内容验收步骤。v0.5.44已加入发布前/CI APK校验，且修复单元测试读取旧占位文件的路径；等待最新CI与APK工作流完成。\n- **关闭条件**：CI与APK发布工作流均成功；APK ZIP内资源路径为 `assets/data/equipment_attributes.tsv`，字节数、SHA、行数、SN数及唯一性全部正确，ZIP压缩方式为STORED；运行时回退解析测试通过。\n

## 2026-12-21：v0.5.44 APK 内完整装备属性资源验收通过

- APK工作流 run `50676055470` 完成，正式签名构建、APK内资源验收、Release上传步骤均成功。
- 验收脚本直接读取生成APK的ZIP条目 `assets/data/equipment_attributes.tsv`，日志确认：231,931 bytes、17,756 rows、16,693 unique SN；SHA-256 `9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`；ZIP method STORED（未压缩）。
- Release `testserver-v0.5.44` 已发布，APK `zx.server0.5.44.apk`，1,909,157 bytes，GitHub asset digest `sha256:cc142af160506ddb6b190bbef9111a0a803cf82627b7e828b1a1456c332b942b`。下载页：https://github.com/wans0heng/jggj/releases/tag/testserver-v0.5.44
- 因此完整装备属性数据的构建还原与APK实际打包完整性验收已通过。后续 Android CI run `50676055469` 已 success，完整单元测试与Debug APK资源验收均通过（见下方GAP-020最终关闭记录）。
- 验证边界：CI runner已对发布前同一APK进行ZIP内容验收；未从Release HTTP端重新下载二进制做第二次独立验签/哈希比较。


## 2026-12-21：GAP-020 最终关闭记录

- Android Test Server CI run `50676055469`：success。协议合同回归、Web注册回归、完整单元测试、Debug APK构建、APK内完整装备资源验收、APK artifact准备/上传均成功。
- APK发布工作流 run `50676055470`：success。正式签名APK构建、同一APK的完整TSV ZIP验收、Release资产发布均成功。
- APK ZIP验收结果：`assets/data/equipment_attributes.tsv`，231,931 bytes，17,756条记录，16,693个唯一装备SN；SHA-256 `9954cefab7dfad285198dda57412ead22844fb13115219952e5d39093328ac29`；ZIP STORED未压缩。APK日志已直接输出PASS。
- v0.5.44 Release：`zx.server0.5.44.apk`，1,909,157 bytes，asset digest `sha256:cc142af160506ddb6b190bbef9111a0a803cf82627b7e828b1a1456c332b942b`。
- 因构建、单元测试、APK内资源完整性检查及Release发布均已通过，GAP-020关闭。边界：未进行真实客户端功能/战斗验证，该项仍由GAP-017等追踪。


## 2026-12-21：按原版 C# 校正线路/副本边界

- 已重新完整扫描 `源码.zip`（7,044 条目，CRC 检查通过），逐行核对 `ZxGame/Scene2.cs`、`DungeonReal.cs`、`DungeonQuery.cs`、`HostingSync.cs` 与 `conf_Scene.tsv`、`conf_Dungeon.tsv`。
- 原版 C# 的 `Scene2.HandleSceneAck(60043)` 对 `60044` 仅返回字段1/3/4均为0；并未生成线路列表。60058 在 `HostingSync.cs` 只增加托管切换计数，不执行场景切换。
- 原版 C# 的 `DungeonReal.cs` 实现31101等级/次数校验、进场次数账本、31103进本确认、31104一次性结算；`DungeonQuery.cs` 的61501明确返回 `status=NONE(-1)`，因为原版没有正在运行的副本实例/场景系统。
- `conf_Scene.tsv` 确实配置了普通场景线路参数（例如301 subline=15、roleLimit=500、isSwitchSubline=1、autoSubline=1；307 subline=3）；副本场景3000-等配置subline=1。但这些配置不代表原版C#已实现线路分配或实例隔离。
- 本次撤回此前 Kotlin 中自行推断的线路列表生成、线路广播隔离，以及非原版的实例注册表；后续按 C# 已有处理逐项移植，未在 C# 实现的真实切线/副本实例标记为缺口，不伪造完成。


## 2026-12-21：副本进入/次数/结算协议按 C# 开始移植

- **源码依据**：`ZxGame/GameConf.cs` 的 `Load()` 实际读取 `data/dungeons.tsv`，字段为 `sn/name/scene_id/min_level/max_level/max_times/type`；本表为28条运行时记录。原始 `conf_Dungeon.tsv` 的62条配置不是该服务端 `GameConf.AllDungeons` 的直接加载表，不能直接全量开放。
- **资源接入**：新增 `assets/data/dungeons.tsv`，逐行取自上传源码包 `ZxGame/data/dungeons.tsv`；新增 `DungeonCatalog.kt` 负责按原字段加载。
- **协议接线**：`GameTcpProtocolServer.kt` 已接入31101、31104、31113、61501。31101执行配置存在性、角色等级区间和每日次数校验；成功时依次发送31106（副本类型及次数）、31103（副本ID与毫秒时间戳）、31102（result），并发送31114刷新该副本次数。31104要求confirm=true且账本存在未结算进场凭证；凭证先持久化消费，成功才发100经验及1103货币500，空包/重复/伪造确认不发奖。61501按C#返回61502字段4=-1（NONE）。
- **持久化**：新增 `DungeonLedger`，使用现有SQLite `role_data` 的 `dungeon` 键，保留 `LastYmd/Used/Cleared/Settled` 字段；每日切换清理Used，结算按日期与副本SN去重。
- **未完成边界**：31113次数/配置过滤已接入，但通过状态暂回false；Kotlin尚未移植C#复用的 `boss_solo` / `SoloDungeonInfo` 账本。31107挑战塔信息也未移植。61501返回NONE不代表已实现副本场景运行时；真实副本地图切换、怪物/掉落实例均仍缺失。
- **验证状态**：代码与资源已推送到 `server-0.5.17-protocol-repair`；最新CI/APK工作流待完成，尚未宣称编译或测试通过。main未修改。


- **31113 口径补充**：已按 `DungeonQuery.cs` 与 `BossPersonal.cs` 分离两套配置：31101/31104 只使用 `data/dungeons.tsv` 的28条 `GameConf.AllDungeons`；31113 使用完整 `conf_Dungeon` 索引（62条），因此另加从原始 `conf_Dungeon.tsv` 精确提取的 `assets/data/dungeon_query.tsv`（仅保留查询所需的sn/maxTimes/type）。31113 的次数默认值取配置 maxTimes，并读取/跨日重置同名 `role_data(boss_solo)` 中的 `Times/Passed/TodayPassed/HistoryTime`，与 C# `SoloDungeonInfo` 字段口径一致；不把31101的普通进场次数账本混作扫荡次数。


- **31107 挑战塔查询补充**：新增从 `conf_TowerTrialDays.tsv` 最后一行提取的总层数上限（800），并接入 `role_data(challenge_tower)`。31107 返回历史最高层与今日最高层，按配置上限clamp；跨日重置今日层数、保留历史最高层。原版尚未证实挑战塔推进/通关上报触发点，因此当前账本默认0层，不自行伪造进度。


## 2026-12-21：个人首领信息与扫荡协议移植

- **32301 → 32302**：新增从原版 `conf_BossSolo.tsv` 提取的15条个人首领配置，并从 `conf_GameDaily(sn=12)` 读取每日总次数5；查询回包包含每日上限/已用次数，以及15条副本剩余次数、历史通关、今日通关和历史时间。
- **32303 → 32304**：按原版 `BossPersonal.cs` 实现副本SN、角色等级、单副本剩余次数、每日总次数校验；成功后扣减对应次数、更新Passed/TodayPassed/HistoryTime，并回传奖励条目。奖励严格从 `conf_Award.sureIGroupId` 与 `conf_AwardFix` 提取，本批15条首领配置只包含6条固定货币奖励。
- **防重复与原子性**：新增 `GameDatabase.commitRoleDataAndCurrencyDeltas`，在同一个SQLite事务中写入 `role_data(boss_solo)` 与货币增量；成功提交后才推送货币刷新和32304成功回包。避免先发奖后账本保存失败导致重复扫荡。
- **新增资源**：`boss_solo.tsv`（15条）、`boss_solo_daily.tsv`（每日上限）、`boss_solo_awards.tsv`（6条固定奖励）。全部来自上传源码包原始配置。
- **静态回归门禁**：`.github/scripts/check_protocol_contract.py` 增加副本/个人首领协议注册与配置行数断言。
- **纠正先前记录**：`data/dungeons.tsv` 实际为29条数据（不是28条）；31113当前已读取真实 `boss_solo` 的Times/Passed/TodayPassed/HistoryTime，不再是“通过状态暂回false”。
- **验证边界**：最近一次完整CI与APK构建（run 50679168121 / 50679168152）对应更早的提交 `240bbfbb`，两者均成功；本轮后续代码提交由GitHub连接器写入，尚未看到新CI运行记录，因此32301/32303与新增静态检查仍待新构建验证。不能把旧APK当作包含本轮新增功能的版本。


- **32301/32303实现核验**：`BossSoloCatalog` 使用15条 `conf_BossSolo`、`conf_GameDaily(sn=12)` 每日上限和 `conf_AwardFix` 的6条固定货币奖励；`BossSoloLedger.sweep` 与 `GameDatabase.commitRoleDataAndCurrencyDeltas` 在同一SQLite事务内提交剩余次数、通关状态、历史时间及货币奖励。日期字符串统一使用Locale.ROOT，避免设备语言影响跨日账本。
- **最新构建**：APK工作流 run `50680221554` 已成功，head SHA为 `2bd285ba3ad5797f10e10bd0483e791c9f21155d`，包含本轮副本、个人首领查询/扫荡及原子奖励事务代码；Release `testserver-v0.5.44` 的APK资产已更新。APK构建、签名、装备资源ZIP验收、Release上传均成功。
- **静态合同回归**：首次失败原因是检查脚本在错误文件中寻找SQLite方法；已将数据库检查指向 `GameDatabase.kt`。最新CI run `50680348217` 的协议合同检查现已通过，Web注册回归与完整单元测试仍在运行中。
- **分支边界**：当前功能代码HEAD为 `2bd285ba3ad5797f10e10bd0483e791c9f21155d`；`main`仍为 `80385e8f6719aac6ed9471ce919396eb6bda156d`，未修改。


## 2026-12-21 原版资源 HTTP 服务启动 GZIP 故障排查

- 用户日志确认：服务组件创建后，在启动阶段抛出 `ZipException: Corrupt GZIP trailer`，导致 TestServerService 的统一启动异常处理停止 HTTP、网关和 TCP 服务。
- 已核对 `GameTcpProtocolServer.start()` 的同步启动顺序：`QuestCatalog.load`、`ShopGoodsCatalog.load`、`ExchangeMoneyCatalog.load`、`ItemRecoveryCatalog.load`、`ProtocolReplyMap.load`。其中 Quest、ShopGoods、ItemRecovery、ProtocolReplyMap 均存在启动期 GZIP 解压；目前尚未证明是哪一个资产损坏。
- 已在 QuestCatalog、ShopGoodsCatalog、ItemRecoveryCatalog、ProtocolReplyMap 的 GZIP 读取处增加带资源路径的异常信息，便于下一次启动日志精确定位资产；本次提交仅为诊断增强，**不是资源修复**。
- 最新诊断代码提交：`ae1ecb86616be29166ff28bfa701c301f36f2c32`。需等待该提交的 CI 完成，并用新 APK 重现/确认具体资源路径后，再从原版 TSV 重新生成对应压缩资源并验证 GZIP trailer。
- 尚未确认的重点资源：`data/quests.tsv.gz.b64`、`data/quest_rewards.tsv.gz.b64`、`data/shop_goods.tsv.gz.b64`、`data/items_functional.tsv.gz.b64`、`data/items_full.tsv.gz.b64`、`data/protocol_map.tsv.gz.b64`。


## 2026-12-21 GZIP 启动故障定位增强（续）

- `TestServerService` 现记录三个明确启动阶段：原版资源 HTTP、登录网关 HTTP、游戏协议配置/TCP；启动异常同时输出最深层根因，避免仅凭“组件已创建”误判故障位置。
- 诊断资源路径的异常信息已加至 Quest、ShopGoods、ItemRecovery、ProtocolReplyMap 的 GZIP 读取处。
- 静态回归脚本增加对全部 `assets/data/*.gz.b64` 的 Base64 解码、GZIP 解压和 trailer CRC/ISIZE 校验；若某个资源损坏，CI 将打印准确文件名并失败。
- 当前 APK 构建（提交 `ae1ecb86616be29166ff28bfa701c301f36f2c32`）成功；CI仍在执行。包含启动阶段日志的后续提交为 `b34ae9ce3919ce6b337f1c0455f71c733e7619cf`，其构建/CI需单独等待。
- 当前尚未从用户设备日志确认具体损坏文件，也尚未重压资源；不得把诊断增强描述为已修复。


## 2026-12-21 已修复 GZIP 资源：award_rand

- CI run `50681580839` 的全量资源校验明确报错：`award_rand.tsv.gz.b64` 解压后 CRC check failed；其余已遍历到的资源此前通过至该文件。
- 已从同目录原始 `award_rand.tsv` 重新生成 GZIP+Base64。重建前核对原始 TSV Git blob SHA-1 为 `58ea6d5964aa29def0795ffbd89b01ea47928a5f`，与仓库原始 TSV 完全一致；原始内容3216字节，重新压缩551字节，Base64长度736。
- 在本地生成过程中执行 GZIP 解压往返校验，解压结果与原始 TSV 字节完全一致；新压缩包CRC/ISIZE由标准GZIP实现生成。
- 修复提交：`d8b63d845aadf681bfe877a5acad8b26f23e110a`。仍需等待新的CI全量GZIP扫描和APK构建，不能提前宣称设备启动已恢复。


## 2026-12-21 items_functional GZIP trailer 修复

- CI run `50681943352` 对 `items_functional.tsv.gz.b64` 报告 CRC mismatch。
- CI诊断确认 raw-DEFLATE 数据流可完整解压，损坏集中在GZIP trailer；脚本输出了从原始DEFLATE负载重新封装的候选GZIP Base64。
- 已从该次CI日志提取完整候选（8988个Base64字符）并更新资源，提交 `f0a488d4c52a62891baac7b1551a6a3cc5895459`。此修复保留原始DEFLATE解压内容，不改变TSV语义；等待下一轮全量CI复核。
- 诊断提交 `2865476` 的CI因资源CRC失败退出；没有跳过或关闭资源校验。
- 曾出现一次提取日志时间戳误写入文件（提交 `0f3f751`），已由 `f0a488d` 立即覆盖修正；后续验证以当前HEAD和CI为准。


## 2026-12-21 magic_cost GZIP 修复

- 在 `f0a488d` 修复后重新运行的 CI（run `50682097430`）确认 `items_functional.tsv.gz.b64` 已通过 Base64/GZIP trailer 完整性校验。
- 同一轮全量扫描随后发现 `magic_cost.tsv.gz.b64` 的 Base64/GZIP 数据异常；诊断确认 raw-DEFLATE 数据流可完整解压。
- 已从该轮 CI 日志提取重封装候选并更新 `magic_cost.tsv.gz.b64`，提交 `6a05ce8b3c954080fc7d9d48d1fb8e4b8e80001c`。等待下一轮全量校验。


## 2026-12-21：items_functional 完整数据源已收到并完成本地校验（GitHub接入待完成）

- 用户补充上传的 `items_functional.tsv.gz.b64` 已在容器内读取；文件10,097字节，Base64严格解码通过，GZIP解压通过。
- 解压内容为表头加2,991条功能投影记录；表头为 `sn/overlap/recover_key/recover_value/quality/hp_heal`，唯一SN为2,991个，无重复记录。解压TSV SHA-256：`1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91`。
- 原始数据应为2,991条；设备此前实测旧APK只解析到2,484条，缺少507条。新文件本地内容完整性检查通过，但尚未写入本分支，不能称为已修复APK。
- 当前分支HEAD核对为 `46fcef0ea105b6d66b88675dab5c3f07aa5b6a89`。由于当前GitHub文件写入接口需要把本地附件内容显式传入，而本轮附件无法直接从GitHub连接器读取，资源文件写入尚未完成；不提交不确定或截断的资源内容。
- **状态**：GAP-022 继续进行中。关闭条件仍为资源精确写入仓库、GitHub Actions全量校验/单测/APK构建通过、APK ZIP内确认2,991条记录，并由设备日志确认TCP监听成功。


## 2026-12-21：原始源码与功能资源逐行交叉验证

- 已在容器中读取 `源码.zip`、`source_extract/items.tsv` 与 `items_functional.tsv.gz.b64`。原始 `items.tsv` SHA-256 为 `41272c2b83dcd79781349447a7552d40a0314920914f7b58ed39e8ec33c976ad`，共2991条数据、2991个唯一SN，源表9列。
- 按 Kotlin `parseFunctionalItems` 的6列契约，从原始C#源表精确投影 `sn/overlap/recover_key/recover_value/quality/hp_heal`。投影结果SHA-256为 `1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91`。
- 用户提供的 `items_functional.tsv.gz.b64` 严格Base64解码、GZIP解压通过；解压内容SHA-256与上述投影完全相同，逐字节相等，表头+2991条、2991个唯一SN。压缩文件去除尾部换行后为10096字符，GZIP字节7571字节。
- C#语义交叉检查：`Item.cs` 用 `conf_Item.HpHeal` 计算回血；`ItemOps.cs` 读取 `conf_Item.Overlap` 约束生产产物叠加上限；Kotlin功能投影保留这两列，同时保留recover_key/recover_value/quality供NPC出售、分解及质量查询使用。
- **仓库状态仍未闭环**：当前分支HEAD为 `ebc9ba2496315244450c83ef3ab991fd49ed7085`，仓库中的资源仍为8988字符旧文件（blob `c6fff69271825512e30c6d99dd07e81762f606c4`）。本地验证通过不等于已写入GitHub；必须先精确替换资源，再跑Actions并检查APK内资源行数，最后由设备日志验证TCP服务启动。


## 2026-12-21：GAP-022 完整功能物品资源已精确入库

- **源数据核验**：从用户上传的 `源码.zip` 读取 `ZxGame/data/items.tsv`，源文件SHA-256为 `41272c2b83dcd79781349447a7552d40a0314920914f7b58ed39e8ec33c976ad`；源表2,991条、2,991个唯一SN。
- **投影核验**：用户上传的功能资源解压后为65,388字节，表头加2,991条数据；按 `sn/overlap/recover_key/recover_value/quality/hp_heal` 与C#源表逐SN逐字段比较，缺失/多余SN均为0，字段差异0；解压TSV SHA-256为 `1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91`。
- **压缩优化**：为降低Git提交体积，对相同TSV使用Zopfli重新生成GZIP+Base64；Base64文本7,052字符，严格解压后字节与原TSV一致，GZIP校验通过。
- **GitHub提交**：目标分支 `server-0.5.17-protocol-repair` 提交 `d21b1e383db2d97a37dfb3dfa0a8f088ad094a07`，替换 `android-test-server/app/src/main/assets/data/items_functional.tsv.gz.b64`；新blob `9eb04d46b8598d2e83739df17469cc391c6ea556`。提交后重新从GitHub读取，确认文件长度7,052字符，首尾与本地候选一致。
- **当前状态**：完整数据已入库，GAP-022转为待验证；尚未证明CI、APK ZIP资源及真机服务启动通过。下一步核对本提交触发的Actions，成功后解包APK确认资源解压为2,991条，再请设备安装验证TCP监听。
- **边界**：未修改 `main`，未降低运行时2,991条严格校验，未伪造/补齐记录。


## 2026-12-21：GAP-022 首轮 CI 与 APK 资源核验结果

- Android Test Server CI run `50707615618`：success。协议合同静态检查、Web注册回归、完整单元测试、Debug APK构建、装备属性APK验收及artifact上传全部通过。
- Android APK发布 run `50707615653`：success。正式签名构建、装备属性APK验收、v0.5.45 Release资产覆盖上传成功。Release APK为1,941,187 bytes，GitHub asset digest `sha256:b96f3a7fd58e40308afb4f70ce54d4a1e7a5f95950797859c6005a480efb6bdd`。
- 下载CI run artifact `17399405486` 并实际解包其中Debug APK：确认 `assets/data/items_functional.tsv.gz.b64` 存在，7,052字符；APK内资源Base64/GZIP解码成功，解压65,388 bytes，SHA-256 `1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91`，2,991条数据、2,991个唯一SN，表头正确。该Debug APK来自资源修复提交 `d21b1e3`。
- **补强门禁**：为避免以后只检查装备资源，已扩展 `.github/scripts/verify_equipment_apk.py`，现在同时校验APK内功能物品资源的Base64/GZIP、解压SHA、表头、2991行、2991唯一SN及字段数值；并让正式APK工作流在脚本变更时触发。代码提交 `abc83d5a1962cd34fc66d1a54f372fea7dd38d4b`、工作流提交 `99e7e8e231a84bca6866e8ecfb82d6f2fc784d89`。
- 新一轮CI run `50708011019` 与正式APK工作流 run `50708015702` 已触发/排队，需等待新增APK内物品数据验收门禁通过。
- **状态边界**：首轮Debug APK的物品资源ZIP验收通过；正式Release APK对应的新增物品验收门禁尚待本轮重跑。尚无设备日志证明服务端成功启动/TCP监听，因此GAP-022仍待真机验证，不关闭。


## 2026-12-21：GAP-022 最终构建门禁通过，等待设备启动验收

- Android Test Server CI run `50708011019`：success。协议静态检查、Web注册回归、完整单元测试、Debug APK构建及APK资源验收全部成功。
- 正式APK工作流 run `50708015702`：success。正式签名APK构建、装备属性与功能物品资源双重APK ZIP验收、Release上传全部成功。
- 正式APK验收日志明确输出：`PASS: functional item TSV SHA-256 1f67de24de8e7286d838c7c196f890d64339c88f6bfa560ae4e9f7be8bb6fc91`；这表示APK内资源解压后与原始C#投影逐字节一致，且2,991条/2,991唯一SN门禁通过。
- Release `testserver-v0.5.45` 已更新：`zx.server0.5.45.apk`，1,941,187 bytes，GitHub asset digest `sha256:e6d0b0b359820198294ee24e9d5728f2be821c9434f46981099a50fd94b15340`。下载地址：https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.45/zx.server0.5.45.apk
- 新增APK验收脚本和工作流触发条件提交：`abc83d5a1962cd34fc66d1a54f372fea7dd38d4b`、`99e7e8e231a84bca6866e8ecfb82d6f2fc784d89`；文档同步提交保留每轮验证证据。
- **当前结论**：旧APK 2,484条导致启动失败的资源缺口已在源码、GitHub资源、CI、正式签名APK ZIP验收层面修复。仍需用户设备安装该版本并提供启动日志，确认服务端完成协议配置加载且TCP监听成功；在真机证据到达前，GAP-022不关闭，也不宣称已能登录游戏。


## 2026-12-21：真机进入场景后的移动同步与61401消息观察

- 用户设备日志显示客户端持续发送 `60102`（payload 62 bytes），服务端持续返回 `60103`（payload 64 bytes），并记录角色位置连续变化、已回显并广播；这证明当前会话的移动输入收发路径已运行，但尚不能单凭单客户端日志证明其他玩家可见、移动停止/重连位置恢复或位置持久化正确。
- 同一时间段出现多次服务端 `60006`（payload 75 bytes）发送。当前证据只证明服务端发出该消息，尚未验证客户端解码和场景对象表现。
- 客户端发送 `30311` 后服务端返回 `30312`，符合当前心跳请求/响应路径；日志未提供payload字段，暂不扩展为其他业务结论。
- 客户端发送 `61401` 两次，均为0字节payload；当前运行时落入 `GameTcpProtocolServer.kt` 的通用未实现分支，随后发出0字节 `61402`。这是通用协议映射兜底响应，不代表61401业务处理器已移植。必须继续从原始C#源码/协议注册与客户端调用点核实61401语义、调用条件和61402响应结构，再决定是否实现；不得凭空填充响应字段。
- 客户端发送 `30311` 与 `61401` 以外，出现 `30311`、`30312` 心跳；日志中另有 `30311` 后不久出现 `30312`，当前没有异常断连证据。
- **状态**：移动输入回显/广播路径有真机日志证据；60006只确认服务端发送；61401/61402列为待源码核对的业务协议缺口。不得据此宣称完整场景同步或游戏功能已完成。
