# 原始 C# 源码转换清册（持续增量）

最后扫描：2026-12-20（全量 ZIP 盘点与 Kotlin 树复核）  
源归档：用户上传的 /mnt/data/源码.zip  
GitHub 分支：server-0.5.17-protocol-repair

## 源码总量基线

本轮通过 zipfile 重新读取归档，不使用历史摘要代替源文件检查：

| 项目 | 数量 |
|---|---:|
| ZIP 条目 | 7044 |
| ZIP 内 C# 文件（含 bin/obj 生成物） | 2176 |
| C# 非 bin/obj 源码候选 | 2148 |
| ZxProtocol | 1991 |
| ZxGame | 160 |
| ZxUiShell | 17 |
| ZxGateway | 4 |
| ZxTools | 4 |
| 当前分支已跟踪 C# 文件 | 0 |
| 当前分支 Kotlin 主源码 | 75 |
| 当前分支 Kotlin 测试源码 | 45 |

注意：GitHub 中没有原始 C# 文件，不等于这些文件已转换。2176 个 C# 文件是后续逐文件核对的完整基线。现有 CONVERSION_LEDGER.md 记录了已处理批次，但尚未把2176个源文件全部逐一映射到Kotlin；未建立映射的文件均不能标记为已转换。

## 本轮逐文件映射

| C# 源文件 | 关键类型/方法/消息 | Kotlin目标 | 状态 | 验证/边界 |
|---|---|---|---|---|
| ZxGame/Shop.cs | HandleShopBuy(30361)、PushShopLimit(30381/30363)、HandleNpcSale(30343/30348) | GameTcpProtocolServer.kt、GameDatabase.kt、ShopGoodsCatalog.kt、ItemRecoveryCatalog.kt、NpcShopLedger.kt | 部分转换 | 已接入购买、限购、NPC出售/赎回/出售记录；出售/赎回已事务化；仍缺全量非商店物品回收价/堆叠配置及客户端验收 |
| ZxGame/GameConf.cs | GetGoods、GetItem、conf_ShopGoods与conf_Item加载 | ShopGoodsCatalog.kt、ItemRecoveryCatalog.kt、assets/data/shop_goods.tsv.gz.b64、shop_item_recovery.tsv.gz.b64 | 部分转换 | 444条商品；381个关联itemSn中导入271条正recoverValue；全量conf_Item和非商店物品overlap仍未导入 |
| ZxProtocol/Messages/CSShopBuy.cs | MessageID 30361；goodsSn=1、num=2、silent=3 | GameTcpProtocolServer.kt（Proto字段解析） | 已接入业务解析 | 尚无独立CSShopBuy Kotlin DTO |
| ZxProtocol/Messages/SCShopBuy.cs | MessageID 30362；goodsSn=1、num=2、result=3、silent=4 | GameTcpProtocolServer.kt（Proto响应构造） | 已接入业务响应 | 尚无独立SCShopBuy Kotlin DTO |
| ZxProtocol/Messages/CSQueryShopLimit.cs | MessageID 30381；空请求 | GameTcpProtocolServer.kt | 已接入 | 请求后返回30363 |
| ZxProtocol/Messages/SCSyncShopLimit.cs | MessageID 30363；repeated DGoodsBuyRecord field1 | GameTcpProtocolServer.kt | 已接入 | repeated嵌套结构已按字段号编码 |
| ZxProtocol/Messages/DGoodsBuyRecord.cs | goodsSn=1、times=2 | GameTcpProtocolServer.kt | 已接入内嵌编码 | 尚无独立Kotlin DTO |

## 已有历史映射（非本轮重新逐文件扫描）

以下文件在现有转换台账/GAP记录中有方法级或消息级证据；每个文件仍须按方法范围确认是否完整，不因列在此处就视为全文件转换：

| C# 文件 | 已登记范围 | 当前判断 |
|---|---|---|
| ZxGame/RoleDb.cs | 角色进度、位置/场景、背包、货币、装备、技能、限购、server_data快照读写 | 部分转换；若干业务协议接线及重启验收未完成 |
| ZxGame/State.cs | LoadPlayerState/SavePlayerState、新角色货币与初始药品 | 部分转换 |
| ZxGame/Login.cs | 角色登录、全量状态同步及初始化消息顺序 | 部分转换 |
| ZxGame/Magic.cs | HandleMagicLevelup消耗规则 | 已移植技能升级主要规则；客户端端到端仍待验证 |
| ZxGame/Scene.cs | HandleTransfer/TransferTo、位置与场景存档调用 | 部分转换；目前仅放行scene_301 |
| ZxGame/MoveState.cs | 移动状态与同步 | 部分转换，完整状态机未验收 |
| ZxGame/Combat.cs | 战斗、经验、击杀奖励调用链 | 部分转换；伤害公式与真实掉落仍有缺口 |
| ZxGame/GameConf.cs | 商品/技能/任务/怪物等配置入口 | 部分转换；配置域需逐项清点 |

## 本轮新发现与未覆盖项

1. Shop.cs 的真实购买handler之前未在Android Kotlin TCP switch中接入；本轮按原始字段和配置补齐30361购买、30381限购查询。
2. 商店购买数据层此前只有限购快照CRUD，没有扣币、发货、限购计数同事务闭环；本轮新增 purchaseShopGoods。
3. C# HandleShopBuy限制购买数量1..999、等级、biggestNumber和物品overlap；Kotlin按同一错误码返回。C#的ShopGoods.Bind字段在该HandleShopBuy/GiveItem路径没有被消费，不作为当前购买流程差异。
4. 尚未转换的Shop域消息包括30343 NPC出售及Shop.cs中其余交易、摆摊、拍卖等case；本轮不将整个Shop.cs标记为完成。
5. 本轮未将2176条文件路径全部逐行写入本文件；该总量是已验证的扫描基线。后续将按ZxGame、ZxProtocol、ZxUiShell、ZxGateway、ZxTools分批扩展逐文件映射，新增/删除源文件时重新扫描总数。

## 维护规则

- 每轮重新读取ZIP中央目录并核对总条目数、C#文件数、目录分布；不能只复述历史统计。
- 新增的C#源文件必须先登记，再转换；已有文件新增转换方法时更新该行范围。
- 状态只允许：not-started、partial、ported、verified、blocked。只有源文件方法范围、Kotlin映射和测试证据齐全才可标verified。
- 协议消息字段已接入内联handler，不代表独立DTO类也已转换；两者分别记录。
- 任何配置数据必须记录源TSV列号和输出资产路径；不确定的字段不得猜测。
- 每轮更新本清册、GAP_REGISTER.md和CONVERSION_LEDGER.md。


## 本轮验证补记

- Android Test Server CI run 50470914886：success；协议契约检查、Web注册回归、完整单元测试、debug APK构建均通过。
- 签名APK run 50470914895：success；签名构建与Release资产上传完成，覆盖更新 testserver-v0.5.21 的 zx.server0.5.21.apk。
- 该证据只证明当前提交编译与自动化测试通过，不等于原版客户端真机购买、扣款UI、限购红点和重登恢复已验收。


## 本轮NPC商店源文件映射

| C#源文件 | 方法/消息 | Kotlin目标 | 状态 | 缺口 |
|---|---|---|---|---|
| ZxGame/Shop.cs | HandleNpcSale(30343→30348) | GameTcpProtocolServer.kt、NpcShopLedger.kt、ItemRecoveryCatalog.kt | partial | RecoverValue只覆盖ShopGoods关联itemSn；非原子事务 |
| ZxGame/NpcShop.cs | HandleNpcShopReal(30353→30354、30336→30337) | GameTcpProtocolServer.kt、NpcShopLedger.kt | partial | overlap完整配置、事务原子性、客户端验收 |
| ZxProtocol/Messages/CSNPCShopSale.cs | 30343: bagType=1, itemIds=2, nums=3 | GameTcpProtocolServer.kt | ported handler | 尚无独立DTO |
| ZxProtocol/Messages/SCNPCShopSale.cs | 30348: success=1, award=2 | GameTcpProtocolServer.kt | ported handler | 尚无独立DTO |
| ZxProtocol/Messages/CSNPCShopRestore.cs | 30336: id=1, num=2 | GameTcpProtocolServer.kt | ported handler | 尚无独立DTO |
| ZxProtocol/Messages/SCNPCShopRestore.cs | 30337空响应 | GameTcpProtocolServer.kt | ported handler | 尚无独立DTO |
| ZxProtocol/Messages/CSNPCShopSaleRecords.cs | 30353空请求 | GameTcpProtocolServer.kt | ported handler | 尚无独立DTO |
| ZxProtocol/Messages/SCNPCShopSaleRecords.cs | 30354 repeated DItem field1 | GameTcpProtocolServer.kt | ported handler | DItem内联编码 |
| ZxGame/GameConf.cs | GetItem RecoverValue/Quality/Overlap | ItemRecoveryCatalog.kt、ShopGoodsCatalog.kt | partial | 仅381个ShopGoods关联itemSn；全量conf_Item未导入 |


### NPC商店事务化补记

- `GameDatabase.sellNpcItems` 在单事务内扣除多个持久化itemId物品、增加1103铜钱并写入npc_shop出售账本；任何溢出异常回滚整批。
- `GameDatabase.restoreNpcSale` 在单事务内校验出售记录和铜钱，恢复背包物品、扣除1103铜钱并减少出售账本；不足余额、超额赎回、堆叠空间不足均回滚。
- `GameTcpProtocolServer`改用以上原子API，仍以stateLock串行处理同一服务进程中的请求。



### 2026-12-19 NPC物品配置全量来源核对

- 新确认源文件 `ZxGame/data/items.tsv` 有2991条唯一记录，列映射为 `sn→Sn`、`overlap→Overlap`、`recover_key→RecoverKey`、`recover_value→RecoverValue`、`quality→Quality`，与 `GameConf.cs::ItemInfo` 初始化代码逐项一致。
- Kotlin `ItemRecoveryCatalog.kt` 和 `ItemRecoveryCatalogTest.kt` 已扩展到五列配置解析；`GameDatabase.sellNpcItems` 可接收源品质映射，`GameTcpProtocolServer.kt` 的赎回堆叠上限查询改为使用该Catalog。
- 完整2991行资产本轮尚未进入Android assets；运行时保留旧271行回收价资产兼容。当前数据覆盖不等于2991行已加载，状态仍为partial。


## 2026-12-19 本轮重新扫描与 Shop 域逐行复核

- 本轮重新打开上传的 `源码.zip` 并读取 ZIP 中央目录：7044 个归档条目、2176 个唯一 `.cs` 文件；按 C# 文件路径统计：ZxProtocol 1991、ZxGame 160、ZxUiShell 17、ZxGateway 4、ZxTools 4。SHA-256：`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 重新读取 `ZxGame/Shop.cs`、`ZxGame/NpcShop.cs`、`ZxGame/GameConf.cs`，并与分支中的 `GameTcpProtocolServer.kt`、`GameDatabase.kt`、`ShopGoodsCatalog.kt`、`ItemRecoveryCatalog.kt` 对照。
- 已有 Kotlin 真实业务处理范围：30361 商店购买、30381 限购查询、30343 NPC出售、30353出售记录查询、30336赎回；购买及NPC出售/赎回持久化使用 SQLite 事务。此次复核未发现需要重复实现的相同handler。
- 新确认原始 `Shop.cs` 中 30020 货币兑换、交易 32701/32705/32707/32709/32711/32714/32719/32721/32723、摆摊 37361/37367/37369/37371/37373/37375/37377/37379/37381/37383 等仍处于 C# 的 `DomainReply` 通用应答分支；该文件头注释声明本域有43条通用缺口。原始 `HandleShop` 对这些消息本身没有真实交易/兑换/摆摊业务逻辑，不能把通用应答转换成真实业务闭环。
- `GameConf.cs` 已有 `ExchangeMoneyRow` 配置模型及 `exchange_money.tsv` 读取（字段：sn、exchange、need、multiple），但 `Shop.cs` 的 30020 仍走通用应答；因此仅移植配置不等于完成货币兑换协议。需要继续寻找其它原始处理文件/调用链和客户端字段证据后再实现。
- 本轮不关闭 Shop 域缺口：完整 2991 条 items.tsv 尚未成为 APK 资产；交易/摆摊/拍卖/兑换真实业务仍未转换；NPC链路仍缺原版客户端回放。


## 2026-12-19：Exchange.cs 货币兑换 30020/30021 首次真实转换

- 本轮重新扫描 `源码.zip`：7044 ZIP 条目、2176 唯一 C# 文件，目录分布 ZxProtocol 1991 / ZxGame 160 / ZxUiShell 17 / ZxGateway 4 / ZxTools 4；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 新发现此前只按 `Shop.cs` 分发清单检查时遗漏了独立业务文件 `ZxGame/Exchange.cs`。该文件实际实现 `HandleExchange`：30020 请求字段1=sn、2=times、3=sequence；30021响应字段1=result、2=sequence、3=sn、4=times；配置读取 `GameConf.GetExchangeMoney`，余额不足返回2、配置不存在返回1。
- 源配置 `ZxGame/data/exchange_money.tsv` 唯一数据行为 `sn=1, exchange=1101, need=1102, multiple=1`。Kotlin新增 `ExchangeMoneyCatalog.kt` 与 `assets/data/exchange_money.tsv`，按源列读取配置。
- Kotlin新增 `GameDatabase.exchangeCurrency`，将扣除need货币和增加exchange货币合并为单个SQLite事务，余额不足不提交；协议handler接入30020并返回30021，成功时同步30344两种货币余额。字段序号按原始CS/SC Message WriteTo核对，并补充SourceProtocolContract记录。
- 新增 `ExchangeMoneyCatalogTest` 覆盖真实配置解析和非法配置过滤。当前尚未取得本次HEAD Actions结果，也未进行原版客户端兑换回放。
- 本转换仅覆盖30020/30021；不代表327xx交易、3736x摆摊或其他兑换域完成。


## 2026-12-19 — SecuritiesTrade.cs 源码协议登记（仅契约层）
- 原始证据：`ZxGame/SecuritiesTrade.cs::HandleSecuritiesTrade`；消息类位于 `ZxProtocol/Messages/CSDepositFunds.cs` 至 `SCQueryOrderRecord.cs`，覆盖 39101–39118。
- 已登记：18 个请求/响应消息及 `DFundsData`、`DSecurityTradeData`、`DOperationRecord`、`DDealRecord` 四种嵌套结构；新增 `SecuritiesTradeProtocolContractTest.kt` 锁定消息编号、重复字段和嵌套类型。
- **范围声明：目前只完成协议契约元数据与测试，不代表 391xx 运行时 handler、账户账本、挂单冻结/撤销、密码锁和记录查询已移植。**
- C# 业务语义已初步核对：1101 银元宝、1103 铜币；39101/39103 存取款，39105/39107 密码设置/解锁，39109/39115 盘口，39111/39113 挂单/撤单，39117 订单记录。成交撮合和超时规则仍需保留源码边界，不得自行补造。


## 2026-12-19 — UnionAuction.cs 协议登记（仅契约层）
- 原始证据：`ZxGame/UnionAuction.cs::HandleUnionAuction`；协议消息 `CSUnionAuctionList`/`SCUnionAuctionList`/`CSUnionAuctionBid`/`SCUnionAuctionBid`（31668–31671），嵌套 `DUnionAuctionItemInfo`。
- 已在 `SourceProtocolContract.kt` 登记四条消息和五字段拍卖标的信息；新增 `UnionAuctionProtocolContractTest.kt` 锁定请求字段、列表重复项和 `nowBidder` 并发令牌。
- **仅完成 wire contract；Kotlin 运行时拍卖业务未因此完成或接线。**


## 2026-12-19 — SecuritiesTrade.cs 领域账本初步移植
- 新增 `SecuritiesTradeLedger.kt`：覆盖钱庄账户、存/取款规则校验、密码设置/解锁、挂单冻结、撤单解冻、盘口按价格聚合、订单记录保留期过滤和 JSON 序列化/反序列化。
- 新增 `SecuritiesTradeLedgerTest.kt`：覆盖双货币存取、余额不足、密码锁、买卖挂单冻结、撤单退款、盘口、序列化和非法输入。
- 依原始 C# 边界，不实现自动撮合、不伪造成交记录、不自动超时结算。
- **尚未接入 GameTcpProtocolServer 39101–39118，也尚未连接 SQLite `server_data`/角色货币事务；当前是可测试的领域层移植，不代表客户端可调用。**


## 2026-12-19 — SecuritiesTrade.cs 运行时处理与持久化
- 在领域层基础上，`GameTcpProtocolServer.kt` 已接入39101–39118请求/响应：DFundsData重复字段解析、余额存取、密码设置/解锁、盘口查询/刷新、挂单冻结、撤单解冻、操作记录查询。
- `GameDatabase.commitSecuritiesTrade` 将证券账本JSON与角色货币增减写入同一SQLite事务；存款扣币与账本入账、取款账本扣减与角色货币入账不再分两步提交。事务失败时不保存账本变更。
- 专用锁串行化账本操作；成功存取款后按30344同步角色货币。
- 当前为源码转换/构建验证阶段，原版客户端真机回放尚未完成；不自动撮合、不生成成交记录、不擅自进行订单超时结算。

## 2026-12-19 — UnionReal.cs 基础成员关系运行时移植
- **源文件**：`ZxGame/UnionReal.cs`；状态键 `server_data(unions)`；基础协议31601–31619、31633–31634。
- **Kotlin实现**：`UnionMembershipLedger.kt`、`GameDatabase.commitUnionLedger`、`GameTcpProtocolServer.handleUnionMessage`。
- 建帮5000铜钱扣款和帮派账本落库原子提交；成员唯一性、申请者身份校验、帮主转交和空帮派删除已实现。
- JSON保留旧C#字段及未移植模块数据，避免本次基础功能覆盖帮派建筑/技能/副本等状态。
- APK编译通过；全量测试/原版客户端回放尚未验收。帮派拍卖依赖此成员映射，继续后续移植。



## 2026-12-20 每轮源码复扫记录与工作分支差异

- 本轮实际重读ZIP中央目录：7044个归档条目、2176个唯一C#文件；目录分布 ZxProtocol 1991 / ZxGame 160 / ZxUiShell 17 / ZxGateway 4 / ZxTools 4；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 当前工作分支 `server-0.5.17-protocol-repair` 文件树有 `UnionMembershipLedger.kt`、`UnionMembershipLedgerTest.kt`、`UnionAuctionProtocolContractTest.kt`；没有 `UnionAuctionLedger.kt` 或 `UnionAuctionLedgerTest.kt`。
- 独立分支 `feature/union-auction-ledger` 文件树包含 `UnionAuctionLedger.kt`、`UnionAuctionLedgerTest.kt`。这说明前一轮拍卖领域层已有独立分支产物，但未进入当前主工作分支；在完成差异审查和集成前，状态只能记为 branch-only / not-integrated。
- `UnionReal.cs` 现有Kotlin转换仅覆盖基础成员关系：建帮、申请/审批、离帮、踢人、我的帮派、帮派列表、成员列表。源文件其他管理入口及其依赖（任命/职位、改名、宣言、入帮规则、申请列表、建筑/技能/副本/红包等）尚未逐方法映射，不能标记该C#文件全量转换。
- `UnionAuction.cs` 当前Kotlin工作分支只登记了wire contract；31668/31670运行时请求处理、31669/31671真实响应、帮贡原子结算和邮件交付尚未在当前分支证明完成。
- 后续每轮按此流程：扫描ZIP文件清单→检查本分支源文件映射→先挑能直接转换的代码实现→转换中遇到可由源码证据修复的缺陷则修复→不能当轮完成的差异写入GAP与本清册→运行测试并记录真实CI状态。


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


## 2026-12-20：全量源码 ZIP 与当前 Kotlin 树逐项覆盖复核

### 归档完整盘点（本轮重新执行，不沿用旧统计）

- 归档：`/mnt/data/源码.zip`
- ZIP 条目：7044；唯一路径：7044；重复路径：0；`ZipFile.testzip()`：通过（返回None）。
- SHA-256：`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- 压缩数据总量：155,600,741 bytes；解压后总量：555,223,432 bytes。
- 扩展名分布：TSV 4131、CS 2176、无扩展名314、DLL89、SO60、CACHE49、JSON46、LOG27、PDB26、DYLIB20、EXE17、TXT17、EDITORCONFIG9、PROPS8、UP2DATE7、PS1 6、A 5、DB 5、TARGETS5、CSPROJ5、DB-SHM4、DB-WAL4、MD3、PNG3、BAK_1203 2、PFX1、BIN1、SLN1、ICO1、BAK_175434 1、CMD1。
- C# 项目分布（归档内全部文件）：ZxProtocol 1991、ZxGame 160、ZxUiShell 17、ZxGateway 4、ZxTools 4。排除路径段 bin/obj 中的28个生成文件后，源码候选2148：ZxProtocol 1985、ZxGame 150、ZxUiShell 11、ZxGateway 1、ZxTools 1。
- 归档中 Kotlin=0、Java=0；该 ZIP 是原始 C# 服务端/协议/配置资源包，不是 Kotlin 移植包。转换映射必须以 GitHub 当前分支为目标端。
- 本轮生成完整 7044 条路径/大小/扩展名/处理类别清单：`source_zip_inventory_2026-12-20.csv`（每条归档路径一行；不包含文件内容）。证书、数据库、WAL/SHM和日志只登记路径与大小，不抽取内容、不上传原件。

### 当前 GitHub 转换树盘点

- 分支：`server-0.5.17-protocol-repair`；审计基准 HEAD：`bd54a956cb6999aea46709868c140b2c9a8f97b6`。
- Kotlin 文件共120：主源码75、测试源码45；Java=0；分支跟踪的C#源码=0。
- Kotlin文件数不能与C#文件数直接相除作为转换率：多个C#协议/业务文件合并到`GameTcpProtocolServer.kt`、`GameDatabase.kt`、Catalog/Policy/Ledger等模块；必须按C#类型/方法/消息逐项映射，协议元数据不能算作运行时业务转换。
- **全量映射状态：未完成。** 2148个非构建产物C#源码候选尚未全部形成逐文件/逐方法映射；现有`CONVERSION_LEDGER.md`是已完成批次证据，不代表清册覆盖率为100%。

### 本轮核心业务源文件映射（怪物/队伍掉落）

| 原始 C# 路径 | 原始证据范围 | Kotlin 对应 | 当前状态 | 未关闭缺口 |
|---|---|---|---|---|
| `ZxGame/Combat.cs` | 击杀标记、RespawnAt、GrantKillRewards调用 | `GameTcpProtocolServer.kt`、`SceneMonsterRuntime.kt`、`CreatureDropCatalog.kt`、`SharedDropLedger.kt` | 部分转换 | 原始GrantKillRewards本身仍标注真实掉落TODO；Kotlin配置驱动抽取不等于复刻原版不存在的运行时抽取算法；货币/固定奖励/所有副作用仍需核对 |
| `ZxGame/Scene.cs` | 死亡怪物等待RespawnAt，且玩家距离出生点不超过100m才RespawnMonster | `SceneMonsterRuntime.kt`、`GameTcpProtocolServer.kt`、`MonsterAiPolicy.kt` | 主要生命周期已移植 | 运行时仍仅启用scene_301；302-306出生点/场景逻辑尚未接入；客户端对象刷新/广播仍需实测 |
| `ZxGame/Program.cs` | MON_RESPAWN_MS=25000、AI循环 | `SceneMonsterRuntime.kt`、`GameTcpProtocolServer.kt` | 已按明确常量移植 | 调度实现是多会话共享实体的Kotlin架构，不是C# Session.Mon/Session.Hp结构逐行翻译；仍需持续做并发/断线生命周期测试 |
| `ZxGame/Party.cs` | 30635设置handler；注释声明field11=PickFlag，但循环实际只处理1–4、8–10 | `PartyLedger.kt`、`GameTcpProtocolServer.kt` | 部分/语义待确认 | 原版C#运行时没有应用PickFlag field11的证据；Kotlin自由/轮流规则属于移植侧行为，不能声称已验证原版服务端语义 |
| `ZxProtocol/Messages/CSTeamSettings.cs` | 30635请求字段定义 | `GameTcpProtocolServer.kt`、`PartyLedger.kt`、`SourceProtocolContract.kt` | 协议字段已识别 | Kotlin内联处理并非独立DTO逐类移植；原版handler未消费field11 |
| `ZxProtocol/Messages/DDropItem.cs` | 掉落对象字段1–12，包括eligiblePickUpRoleIds | `SharedDropLedger.kt`、`GameTcpProtocolServer.kt` | 部分转换 | 字段6/7/8/10/12语义仍不可臆测；原版C#服务端没有设置eligiblePickUpRoleIds的运行时证据 |
| `ZxProtocol/Messages/SCSceneObjectEnterView.cs`、`DSceneUnit.cs` | 场景对象与掉落对象嵌套结构 | `GameTcpProtocolServer.kt`、`ScenePeerProtocol.kt` | 内联构造 | 尚无全部独立Kotlin DTO；需继续逐字段核对客户端表现 |

### 本轮发现与纠正

1. ZIP中2176个C#文件包括28个bin/obj生成文件；用于源文件转换盘点的非生成源码候选为2148。后续统计必须同时报告两种数字，避免把构建生成物算成待转换源码。
2. 现有Kotlin树为75个主源码+45个测试源码。此前清册中59+24为旧扫描数据，已更新；历史报告引用旧数值时应以本节新扫描为准。
3. 原始`Party.cs`的30635循环未消费field11；协议类`CSTeamSettings.cs`虽定义PickFlag，但字段存在不等于原版服务器使用。Kotlin轮流拾取策略保留为移植行为，PickFlag兼容性缺口仍开放。
4. 原始`DDropItem.cs`定义eligiblePickUpRoleIds等字段，但不能据字段定义推断原版服务器会填充或使用它们。Kotlin共享可见/指定领取机制需作为明确的服务端扩展记录。
5. 归档中存在1个PFX、5个DB、4个DB-WAL、4个DB-SHM及27个LOG扩展名文件；本轮只登记元数据，不读取/发布其内容。
6. 本轮尚未逐方法核对2148个源码候选；未列入映射表的文件不能标记为已转换。下一轮继续按项目拆分，优先完成ZxGame 150个业务源码的逐文件方法映射，再处理ZxProtocol 1985个协议源码。

### 本轮缺口状态（持续追踪）

- P1：2148个C#源码候选尚未完成逐文件/逐方法映射。
- P1：Party.cs 30635 field11 PickFlag原版服务端行为缺少证据；当前Kotlin策略为移植扩展。
- P1：共享掉落账本单字段4MB限制与超过5000条pending记录的极端容量边界尚未修复。
- P1：掉落记录持久化失败时异常传播/内存回滚边界尚未完成故障注入验证。
- P1：掉落记录保存、队伍游标保存、库存发奖分属多个事务，尚未形成单一原子提交；grantKey已保护背包重复发奖窗口，但生成/游标提交的完整恢复仍需测试。
- P2：scene_302–306场景出生点/场景运行时接入尚未完成。
- P2：DDropItem字段6/7/8/10/12及EligiblePickUpRoleIds原版运行时语义未确认。
- P2：原始Combat.cs真实掉落算法为TODO，货币/固定奖励和其他击杀副作用仍需按真实证据扩展。

- **最终Actions结果（提交 bd54a956）**：Android Test Server CI run `50554257978` completed/success；协议合同回归、Web注册回归、完整单测、Debug APK构建、校验和及测试APK上传全部成功。签名APK workflow run `50554257916` completed/success；永久签名构建及私有测试Release资产发布成功，artifact upload因仓库配额耗尽而跳过。

## 2026-12-20：ZxGame 150个业务源码文件的全量初筛（逐方法映射仍在推进）

本轮从`源码.zip`逐一读取全部150个非bin/obj的`ZxGame/*.cs`文件，生成本地文件级审计表：
`zxgame_source_method_audit_2026-12-20.csv`（150行；SHA-256 `e8d67fd9e5d12c50e18d7a944a66321b8a27dc3121d513820cba8b23a22f8117`）。
该表记录源文件路径、字节数、行数、协议case数量、DomainReply调用、注释声明缺口数、TODO标记、粗略方法名、候选Kotlin目标和审计状态。方法名提取使用静态正则初筛，可能包含语法边界误识别，不能作为编译级AST证据。

### 初筛统计

- ZxGame非生成源码：150个。
- 静态提取协议case：1096个。
- 含`DomainReply(...)`通用回包路径的文件：16个（其中Dungeon.cs和ProtocolMap.cs没有“缺口N条”注释）。
- 14个域文件显式注释的通用回包缺口合计609条；这些是原始C#文件自己的注释统计，不代表Kotlin分支当前仍有609条未实现。必须逐消息ID与Kotlin处理器对照后才能判断是否关闭。
- 含TODO/待实现/未实现标记的文件：4个。
- 重点文件映射：
  - `Combat.cs` → `GameTcpProtocolServer.kt`、`SceneMonsterRuntime.kt`、`MonsterAiPolicy.kt`、`CreatureCombatCatalog.kt`、`CreatureDropCatalog.kt`、`SharedDropLedger.kt`（部分转换；GrantKillRewards原始逻辑本身为TODO）。
  - `Scene.cs` → `GameTcpProtocolServer.kt`、`SceneMonsterRuntime.kt`、`SceneMonsterVisibility.kt`、`ScenePeerProtocol.kt`、`PositionSyncProtocol.kt`、`MoveSyncProtocol.kt`（scene_301主要生命周期已移植；302–306运行时未接入）。
  - `Party.cs` / `Team.cs` → `PartyLedger.kt`、`GameTcpProtocolServer.kt`（部分转换；PickFlag field11原版handler未消费）。
  - `Item.cs` → `GameTcpProtocolServer.kt`、`GameDatabase.kt`、`SharedDropLedger.kt`、`ItemEffectCatalog.kt`（拾取/背包幂等发奖路径已移植，其他物品handler仍需核对）。
  - `Bag.cs` → `GameTcpProtocolServer.kt`、`GameDatabase.kt`、`ItemRecoveryCatalog.kt`（原始17个case中只有30007专用逻辑，其余走DomainReply；Kotlin逐ID覆盖未完成）。
  - `Equip.cs` → `GameTcpProtocolServer.kt`、`EquipmentCatalog.kt`、`EquipmentAttributeCatalog.kt`（原始62个case走DomainReply；Kotlin逐ID覆盖未完成）。
  - `Social.cs` → `GameTcpProtocolServer.kt`、`PartyLedger.kt`、`UnionMembershipLedger.kt`（原始31个case走DomainReply；Kotlin逐ID覆盖未完成）。
  - `Role.cs` → `GameTcpProtocolServer.kt`、角色登录/角色DTO文件（原始73个case走DomainReply；Kotlin逐ID覆盖未完成）。
- 其他13个业务域文件的详细路径、粗略方法名和统计见上述150行CSV。未列出具体Kotlin目标的文件仍保持“待逐方法映射”，不推断为已转换。

### 重要判读限制

原始C#的`DomainReply`只是当前归档中服务端的通用回包兜底。Kotlin可能已经对部分相同消息ID实现专用处理，因此609不能直接作为Kotlin未实现数。下一步按消息ID逐条扫描Kotlin处理器，并核对响应字段与状态副作用；没有专用逻辑或测试证据的仍列为缺口。


## 2026-12-20：原子持久化修复的Actions最终验证

- 代码提交：`2f4c28e6562bb9e4a50fc1ff5e84a66a463a4805`。
- Android CI run `50554786890`：completed/success；协议合同检查、Web注册回归、完整单元测试、Debug APK构建、校验和及测试APK上传均通过。完整单元测试已通过，包含新增`saveServerDataBatchRollsBackAllRowsWhenSecondWriteFails`故障注入测试。
- 永久签名APK run `50554786972`：completed/success；永久签名APK构建和私有测试Release资产发布成功；Actions Artifact因仓库配额耗尽跳过。
- 原子边界：共享掉落账本和轮流拾取队伍游标通过同一SQLite事务写入；写入失败时数据库回滚，内存掉落账本恢复快照、队伍游标回滚。背包奖励仍由独立事务发放，依靠`inventory_grants`稳定grantKey保证重复请求不重复入包。
- 仍未关闭：共享掉落账本单字段4MB限制；SQLite完全不可用时掉落奖励会失败并抛出异常，调用层韧性/重试策略还需继续验证；掉落记录与背包发奖不是同一事务，但现有幂等键覆盖已确认的崩溃窗口。
- ZIP本轮重新全量扫描：7044条目、唯一路径7044、CRC通过、SHA256仍为`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。新清单`source_zip_inventory_2026-12-20-r2.csv`（7044条路径元数据）及ZxGame初筛审计表`zxgame_source_method_audit_2026-12-20.csv`保存在本轮对话文件输出中。


## 2026-12-20：原始 SQLite/WAL/SHM 与运行日志实读（本轮新增证据）

- 本轮重新扫描归档：7044 entries、7044 unique paths、0 duplicates、ZIP CRC通过；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。本轮实际隔离提取并读取5个`.db`、4个`.db-wal`、4个`.db-shm`、27个`.log`；未读取`.pfx`。所有原件仅在本地分析副本中使用，未上传原始数据库、日志或身份字段。
- 5个数据库均能通过SQLite只读检查，`PRAGMA integrity_check=ok`。其中Debug服务端库`源码/ZxGame/bin/Debug/net8.0/zx.db`含177个角色、226条背包记录、366条货币记录、2162条role_data、35条server_data；Release publish库含171个角色、223条背包记录、360条货币记录、2089条role_data、35条server_data。不同构建目录数据库是不同快照，不能相互覆盖或当成同一份库。
- 原始C#数据库表结构与Android Kotlin测试服务器数据库不是同一schema。原库主要为`roles(id,uid,name,profession_sn,level,xp,hp,mp,create_time,last_login,pos_x,pos_y,pos_z,scene_sn)`、`role_bag(role_id,item_id,sn,num,bag_type)`、`role_currency(role_id,key,value)`、`role_data(role_id,key,value)`、`role_equip`、`role_magic`、`role_quest`、`role_shop_limit`、`giftcodes`、`server_data(key,value)`；Kotlin侧为`accounts/roles/role_inventory/role_currency/role_data/server_data/inventory_grants`等。必须增加显式、事务化、可重复验证的旧库导入/字段映射；不能把原始数据库忽略后只创建空数据集，也不能把两个schema名称直接等同。
- 原始`server_data`中真实存在`parties`、`groups`、`unions`、`union_mail`等状态键；`parties` JSON包含Teams数组及LeaderId、TeamType、Members等字段。当前样本没有足够证据证明原版PickFlag运行时分配规则，不能仅凭该持久化结构推断自由/轮流拾取语义。
- 原始运行日志提供了可核实的场景行为证据：多份ZxGame日志出现`60003`场景怪物进入/增量同步、`60004`移除同步、`61306/61013`击杀、`60041`掉落对象；日志样本中存在掉落物品SN `203479`，部分旧日志记录怪物移除延迟约1.5秒，另有`[AI] ... respawn`记录。该日志是构建运行日志，不能替代C#源码对25秒复活常量和100m门控的权威证据；不同日志批次也可能对应不同版本/参数，不能把1.5秒移除延迟误读为复活时间。
- 日志样本的掉落行为证明旧运行版本确实向客户端发送地面掉落对象，但不能证明完整掉落概率、队伍分配、PickFlag、拾取权限或所有物品来源。原始`Combat.cs`中的真实奖励算法仍有TODO；Kotlin配置驱动掉落是移植侧实现，不得宣称已逐字复刻原版奖励算法。
- 本轮只输出脱敏结构与统计，不输出UID、角色名、密码散列、票据或完整业务JSON。原始数据库与日志未提交GitHub。


## 2026-12-20：旧 C# SQLite 导入器实现首版

- 新增 `LegacySqliteImporter.kt` 与 `LegacySqliteImporterTest.kt`。
- 导入器在目标库单事务内迁移角色/账号映射、等级经验生命法力、场景坐标、背包物品、货币、角色JSON状态、任务、装备、技能、限购、删除保护期及server_data；源库以只读方式打开，要求数据库旁保留WAL/SHM以读取已提交页。
- 通过`legacy_csharp_sqlite_v1`标记保证一次性导入；目标已有同键数据不被覆盖。缺少必需源表或中途失败时事务回滚。
- 自动化测试覆盖真实旧表名与列名的迁移、角色/背包/货币/位置/队伍状态保存、重复导入不重复写入、缺少必需表时回滚。
- 首版不导入网关凭证/密码哈希；原始背包和装备schema没有品质与分页字段，导入目标采用默认值；旧uid映射为client_uid不等于账号认证体系已兼容。正式切换前还需针对多版本旧库和WAL快照做兼容验证。


## 2026-12-20：Combat奖励与Party PickFlag源代码对照补充

- `ZxGame/Combat.cs`的`GrantKillRewards`注释明确指出真实掉落表链`conf_Creature.drop → conf_Award → conf_AwardRand`仍是TODO；当前C# handler实际采用按等级选药品的临时奖励、即时入包与保存。不要将临时逻辑描述为原版完整掉落算法。
- Kotlin `CreatureDropCatalog`已实现配置驱动的物品Award概率、随机组和物品权重抽取，但尚未覆盖/验证`conf_Award.money`与`roleExp`表达式（本六场景关联69条Award均使用taelBuff/expBuff、levelDiffExpRate、worldLevelExpRate变量），也未证明这些因子在服务端运行时如何计算。此项保留为Combat奖励移植缺口。
- 本轮六场景关联151种Creature中121种使用dropType=2，映射到69个存在的Award；randomType 0有47条、randomType 1有22条。关联Award无非零sureIGroupId或sureItemId1..10。
- 全部C#业务源码PickFlag引用只在`Party.cs`读取/回显`CSTeamSettings.PickFlag`；没有发现原版Combat击杀奖励或掉落领取算法。Kotlin轮流分配规则不能标为原版等价，直到获得运行时或其他权威证据。


## 2026-12-20：旧库早期Release schema兼容性发现

- 归档内五份SQLite快照全部通过只读 `PRAGMA integrity_check=ok`。其中 `ZxGame/bin/Release/net8.0/zx.db` 的 `roles` schema为 `id,uid,name,profession_sn,level,xp,hp,mp,create_time,last_login,pos_x,pos_y,pos_z`，确实没有 `scene_sn`；Debug和UI发布快照有 `scene_sn`。导入器必须按列存在性构造查询，缺失时回落到服务端默认入口场景301，不能直接SELECT不存在的列。
- 本轮已准备 `LegacySqliteImporter.kt` 与测试修订：通过PRAGMA table_info检测 `roles.scene_sn`，无列时使用 `301 AS scene_sn`；新增旧Release schema无scene_sn时仍可导入角色并将位置保存到场景301的测试。该修订等待本轮当前CI完成后提交。
- 原始数据库包含五个不同构建快照，不应互相覆盖；Debug ZxGame快照有177个角色，publish快照171个角色，且角色、背包、货币、role_data、server_data行数不同。五份均完整性检查通过，但尚未逐个执行Kotlin导入并做逐表对账。

## 2026-12-20：场景AI与复活扫描降负载

- `5e7cd41257b05535781374d0b91462fb79d25098` 将每个会话每轮对全场景刷新表的遍历改为遍历该会话当前可见的monster IDs；场景复活扫描改为只遍历 `SceneMonsterRuntime.deadSnapshots(sceneSn)` 返回的已死亡实体。实体快照仍在单实体锁下读取，HP/死亡/复活/AI共用原子状态锁。
- 新增测试覆盖deadSnapshots仅返回请求场景中的死亡实体，排除活体和其他场景实体。CI完整单元测试已通过；Debug APK步骤仍待完成状态确认。


## 2026-12-20 本轮补充：死怪索引与真实Release库复核

- 本轮ZIP复扫SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044条目、2148个非构建C#源码候选，CRC无错误。
- `a75f41651a658c609ad8bae09beaefddcd79cca0` 在 `SceneMonsterRuntime` 中维护 `deadSpawnIdsByScene` 并发集合。击杀时在实体锁内登记spawn ID；成功复活时在同一实体锁内移除。复活扫描仅枚举死亡索引中的ID，逐个重新校验实体dead状态，避免旧实现遍历全体entries后再过滤。
- 五个数据库快照连同各自WAL/SHM只读打开并执行 `PRAGMA integrity_check`，全部为ok。早期ZxGame Release schema没有roles.scene_sn，且该快照roles表为0行；Kotlin导入修复仍需由对应回归测试及后续真实快照导入验证。Debug ZxGame与publish快照分别177与171角色，不能混作同一数据快照。
- 本轮签名APK workflow run `50565837652` success；CI run `50565837657`协议合同检查通过，Web注册回归步骤尚未结束，完整单测和Debug APK步骤尚未开始。
- 原始Award链其他模块中发现 `BossPersonal.cs` 以 `sureIGroupId -> conf_AwardFix` 展开固定奖励；`BoxPrize.cs` 对随机组取最高baseWeight行仅是该宝箱模块的确定性保底实现，不能把它直接等同于普通Combat随机掉落规则。普通Combat的money/roleExp表达式仍未找到可证明的完整实现。


## 2026-12-20 本轮补充：Spawn分区索引与奖励证据边界

- 每轮重扫ZIP：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`，7044项，2148个非构建C#源码候选，CRC无错误。
- `a75f4165` 的死亡怪物ID索引完整CI run `50565837657` 已重跑success，签名APK run `50565837652` success。
- `d5ac07f9` 新增 `SceneMonsterSpawnIndex<T>`，在加载后一次性按sceneSn分区；`nearbySceneMonsters`只扫描目标场景的刷新点，转场可用性检查也走同一索引。其单测覆盖场景隔离、未知场景和空输入。新提交构建状态待Actions确认。
- 原始 `FunctionNotice.cs:94-110` 的 `FnReward` 读取 `conf_Award.roleExp` 和 `sureItemId1..10/sureItemNum1..10`，负数固定物品ID取绝对值并聚合数量；`FunctionNotice.cs:149-150` 发固定物品并调用AddExp。该证据只适用于FunctionNotice奖励流程，不足以证明Combat的货币、经验倍率或随机掉落规则。
- 301–306全量刷新点仍缺303=470、304=345、305=299、306=339，总计1453；301和302各自已完整接入。六场景数据完整性回归不可省略301。


## 2026-12-20 本轮增量审计：场景实体索引

- 原始ZIP本轮重新校验：SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044条目，2148个非构建C#源码候选，所有成员CRC通过。
- `SceneMonsterRuntime.snapshots(sceneSn)`原实现遍历全局ConcurrentHashMap entries并过滤场景。提交 `6f67ff5a` 添加每场景spawn ID成员索引，查询只迭代目标场景ID，并通过entries精确取回共享实体；新测试验证301/302隔离和未知场景为空。
- `d5ac07f9` 场景刷新点分区索引签名APK构建success；CI因后续提交并发取消在web注册测试阶段终止，非完整测试结果。
- 当前 `6f67ff5a` CI pending、签名APK in_progress，须等Actions完成后再确认。
- 303–306完整地图刷新点仍缺1453；301/302完整资源已接入。六场景数据完整性回归不可省略301。


## 2026-12-20：EquipGrow/EquipRandom/Item 逐方法复核

- 本轮重新读取源码ZIP并校验：7044个归档条目、2176个C#文件，CRC通过；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。
- `ZxGame/Equip.cs`：`HandleEquip`含穿脱装备handler；Kotlin `GameTcpProtocolServer.kt`已有37402/37403专用逻辑，其他62条case不能按文件整体标记已转换。
- `ZxGame/EquipGrow.cs`：`HandleEquipGrow`覆盖37408精炼、37411镶嵌、37413拆宝石、37404分解、37406精炼历史。Kotlin当前分支尚未发现这些消息的专用业务分支。
- `ZxGame/EquipRandom.cs`：`HandleEquipRandom`覆盖37415/37422宝石合成、37424方案切换、37426查询随机属性、37428初始化、37429重铸、37431确认、37433继承。源码注释称`conf_ItemCompose`为0行；但本轮核对的`ZxGame/bin/Debug/net8.0/data/all_conf/conf_ItemCompose.tsv`实际有5行，内容是药品升级配方（203481→203482等），不是宝石升阶配方。`conf_EquipmentRockN`只有1行且nextSn自环；37415/37422宝石合成仍没有可证明的升级目标，不能借用药品配方。元素继承账本也未建立，不能虚报完整迁移。
- `ZxGame/Item.cs::HandleItemUse`：30002按物品实例ID查找背包、扣数量、读取`GameConf.GetItem(sn).HpHeal`回血、回30003并存档。Kotlin `GameTcpProtocolServer.kt`已有对应HP恢复路径，但当前资产`item_hp_heal.tsv`只有11条正数回血规则，完整2991条items表尚未打包。
- 原始Debug数据表行数：`equipment.tsv`6108、`items.tsv`2991、`equip_refine.tsv`3520、`equip_slot.tsv`6400。当前APK中的`equipment.tsv`192条、`equipment_attributes.tsv`20条；回收目录仍是子集。
- 状态：Equip穿脱和Item回血为partial/已有专用handler；EquipGrow与EquipRandom运行时业务为not-started；全量配置资产导入为partial。该登记不代表本轮已完成资源上传或新业务代码提交。


## 2026-12-20：Item / Shop / Production / Gem handler全量盘点

- 本轮重新扫描ZIP（SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；7044 entries、2176 C# files、CRC 0 errors），仅以`ZxGame/bin/Debug/net8.0/data`数据快照计数。
- `ZxGame/Item.cs::HandleItemUse`：30002按物品实例ID扣背包，读取items.tsv的hp_heal列回复HP并回30003；Kotlin有对应逻辑，但当前APK仅`item_hp_heal.tsv`小型投影，尚未导入2991行items.tsv。
- `ZxGame/ItemOps.cs`：30040生产使用`conf_ProduceItem`校验角色等级、材料、产物是否为conf_Item真实物品和堆叠上限，再扣材料/发产物；该handler在Kotlin当前协议分发中未找到对应分支。仓库/安全锁类消息不能与物品生产混为一谈。
- `ZxGame/ItemExchange.cs`：40301兑换查询、40303兑换、40373直购查询、40371直购领取；依赖`conf_ItemExchangeAward`及其直购配置、`conf_AwardFix`奖励组和角色限次账本。Kotlin未发现对应专用分支。
- `ZxGame/Shop.cs`与`NpcShop.cs`：30336赎回、30353出售记录、30343 NPC出售、30361商店购买及其他商店协议；`conf_ShopGoods`444行，轻量`shop_goods.tsv`279行。Kotlin已有`ShopGoodsCatalog`只覆盖轻量子表，不能视为完整Shop.cs迁移。
- `ZxGame/EquipGrow.cs`：37408强化、37411镶嵌、37413拆宝石、37404分解、37406历史。37404已在Kotlin实现首版事务流程并有测试；其余仍未转换。
- `ZxGame/EquipRandom.cs`：37415/37422宝石合成、37424方案切换、37426查询随机属性、37428初始化、37429重铸、37431确认、37433继承。当前配置数据中`conf_EquipmentRockN`只有1行，`conf_ItemCompose`只有5行，必须严格遵循真实可用配置边界。
- `ZxGame/FashionGem.cs`：35520/35522时装宝石镶嵌拆除、37417/37419装备元素附加/摘除；依赖`conf_EquipmentElementN`1120行、`conf_EquipmentElementAttrN`920行等配置，Kotlin尚无对应专用分发。
- 关键资源计数：`conf_Item`17344、`conf_ProduceItem`2072、`conf_ItemExchangeAward`737、`conf_ShopGoods`444、`conf_Equipment`20068、`conf_EquipmentRefineN`9600、`conf_EquipmentSlotN`6400、`conf_EquipmentInheritance`33、`conf_EquipmentAttribute`72、`conf_EquipmentAttributeSet`24。
- 状态判定：物品使用=partial；装备分解=首版已转换；物品生产/兑换/直购、完整商店交易、装备强化/宝石、随机属性、装备继承、时装宝石/元素属性=not-started或partial（以对应协议为准）。后续以完整配置和可回滚事务为门槛，按协议逐项实现。


- 数据快照差异补充：`conf_ItemCompose.tsv`在本轮选定的`ZxGame/bin/Debug/net8.0/data/all_conf`中是5条药品升级配方；`EquipRandom.cs`中“0行”是该C#实现的注释/运行时预期，与此份打包数据存在差异。已按功能内容核对，5条均不是宝石合成目标，因此不改变37415/37422缺少宝石升级目标的结论。


## 2026-12-20：Item/ItemOps/ItemExchange/Shop 与全量资产复核（本轮）

- 本轮重新扫描 `/mnt/data/源码.zip`：7044个ZIP条目、6730个文件；`testzip()`无损坏；SHA-256 `d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`。原始文件 `ZxGame/Item.cs`、`ItemOps.cs`、`ItemExchange.cs`、`Shop.cs`均重新读取。
- 协议对照：`Item.cs::HandleItemUse` 的30002物品使用在Kotlin有专用分支；`ItemOps.cs::HandleItemOps` 的30040生产在当前 `GameTcpProtocolServer.kt` 未发现处理分支；`ItemExchange.cs::HandleItemExchange` 的40301、40303、40371、40373在Kotlin未发现专用分支。不得把Item使用已实现误算成生产/兑换已实现。
- `Shop.cs` 对照：Kotlin已有30361普通购买、30343 NPC出售、30336赎回、30353出售记录处理分支；这只代表这些消息有业务入口，不代表整个Shop.cs所有交易、货币兑换、摆摊、拍卖协议均已迁移。购买/NPC交易的配置完整度与原版语义仍需逐项核对。
- 物品源表 `ZxGame/data/items.tsv`：2991条数据、9列、140507 bytes、SHA-256 `41272c2b83dcd79781349447a7552d40a0314920914f7b58ed39e8ec33c976ad`；本轮本地确定性gzip输出SHA-256 `082ae6b049d9bbff0a42f9e66ea3071eb7b6a5726b77f08669dd4042dcbdedab`。源数据已验证可压缩/回读，但本轮未将该资产提交到GitHub，不能声称已打包进APK。
- 装备源表 `ZxGame/data/equipment.tsv`：6108条数据、7列、128802 bytes、SHA-256 `b20f6f2ca9a49d0343454c859758cc1f634121d8063b97624c9c9da2d8762527`。原始 `conf_Equipment.tsv` 为20068条、82列；按 `Equip.cs::EquipCombatBonus` 实际使用的 `baseAttr` 与 `baseAttrSectionMin`，只提取已证实key 11/711/71/91/111/121，并将面板key按C#注释规则减1，不扩展未证实属性。与6108条装备SN交集后得到5634条属性记录、覆盖5629个装备SN；该属性投影本轮仅在隔离环境生成，尚未提交/入APK。
- Kotlin资产加载缺口：`ItemRecoveryCatalog.kt` 已有读取 `items_full.tsv.gz.b64` 的路径和2991行校验，但当前分支树中没有该资产；`EquipmentCatalog.kt` 仍直接读取 `data/equipment.tsv`，`EquipmentAttributeCatalog.kt` 读取现有小型 `equipment_attributes.tsv`。因此解析器存在不等于完整资源已部署。
- 交易转换缺口：30040需要导入 `conf_ProduceItem`（Debug配置2072条）及完整物品目录；40303需 `conf_ItemExchangeAward`、`conf_AwardFix` 和原子材料/限次/发奖事务；40371需 `conf_DayDirectBuy`、`conf_AwardFix` 和原子限次/发奖；40301/40373查询也需配置与角色账本。当前没有提交这些handler或事务实现。
- 本轮仅完成源码/资源核对和缺口登记；未创建代码提交、未上传上述资源、未触发新Actions、未生成新APK。当前分支HEAD仍为 `0daa82a61dba2411048c84a885dc792ada5f8903`，该HEAD既有CI与APK构建success不能作为本轮资源或业务迁移的验证证据。
