# 2026-12-20 源码 ZIP 全量盘点与转换缺口报告

## 归档扫描

- 文件：用户上传的`源码.zip`
- 条目：7044；唯一路径：7044；重复：0；ZIP CRC：通过
- SHA256：`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`
- 解压总字节：555,223,432；压缩总字节：155,600,741
- 扩展名：TSV 4131、CS 2176、无扩展名314、DLL89、SO60、CACHE49、JSON46、LOG27、PDB26、DYLIB20、EXE17、TXT17、EDITORCONFIG9、PROPS8、UP2DATE7、PS1 6、A5、DB5、TARGETS5、CSPROJ5、DB-SHM4、DB-WAL4、MD3、PNG3、BAK_1203 2、PFX1、BIN1、SLN1、ICO1、BAK_175434 1、CMD1。
- C#项目计数：ZxProtocol 1991、ZxGame 160、ZxUiShell17、ZxGateway4、ZxTools4；剔除28个bin/obj生成文件后，2148个源码候选分别为1985/150/11/1/1。
- 归档内Kotlin=0、Java=0。

## GitHub目标树

- 分支：`server-0.5.17-protocol-repair`
- 审计HEAD：`bd54a956cb6999aea46709868c140b2c9a8f97b6`
- Kotlin：120（主源码75、测试45）；C# tracked 0。
- 不计算简单文件数量转换率；一个Kotlin聚合handler可承载多个C#协议文件，必须逐类型/方法建立映射。

## 核心映射（本轮目标：怪物/共享掉落）

| C# | Kotlin | 状态 | 缺口 |
|---|---|---|---|
| ZxGame/Combat.cs | GameTcpProtocolServer.kt、SceneMonsterRuntime.kt、CreatureDropCatalog.kt、SharedDropLedger.kt | 部分转换 | C# GrantKillRewards真实掉落为TODO；货币/固定奖励/所有副作用仍未确认 |
| ZxGame/Scene.cs | SceneMonsterRuntime.kt、GameTcpProtocolServer.kt、MonsterAiPolicy.kt | 主要生命周期已移植 | 当前只启用scene_301；302–306运行时场景接入未完成 |
| ZxGame/Program.cs | SceneMonsterRuntime.kt、GameTcpProtocolServer.kt | 常量与调度语义已移植 | Kotlin采用共享实体架构，不是C# Session.Mon/Session.Hp逐行复制 |
| ZxGame/Party.cs | PartyLedger.kt、GameTcpProtocolServer.kt | 部分/语义待确认 | 30635注释说field11是PickFlag，但handler实际未处理field11 |
| ZxProtocol/Messages/CSTeamSettings.cs | PartyLedger.kt、GameTcpProtocolServer.kt、SourceProtocolContract.kt | 字段已识别 | 协议字段存在不等于原版handler应用；独立DTO不全 |
| ZxProtocol/Messages/DDropItem.cs | SharedDropLedger.kt、GameTcpProtocolServer.kt | 部分转换 | field6/7/8/10/12和eligiblePickUpRoleIds原版服务端语义未证实 |

## 当前缺口

1. 2148个C#非构建产物源码候选未全部逐文件/逐方法映射（P1）。
2. PickFlag field11在原版Party.cs handler中未应用，Kotlin轮流分配语义待权威证据（P1）。
3. 共享掉落账本仍为单个4MB server_data字段，pending记录极端容量风险未解决（P1）。
4. 持久化失败时SharedDropLedger内存状态回滚/异常恢复未完成（P1）。
5. 掉落记录、PartyLedger游标、背包grantKey分属多个SQLite事务，完整崩溃点恢复未故障注入（P1）。
6. scene_302–306运行时出生点和逻辑未接入（P2）。
7. DDropItem部分业务字段语义未知，不可臆测（P2）。
8. C# Combat.cs真实掉落算法本身为TODO，不能声称完整复刻（P2）。

## 本轮变更与验证

- 代码提交：`bd54a956cb6999aea46709868c140b2c9a8f97b6`（轮流拾取游标先peek，掉落保存成功后commit；失败回滚内存游标）。
- CI run 50554257978：completed/success；协议合同回归、Web注册回归、完整单测、Debug APK构建、校验和及测试APK上传全部成功。
- 签名APK run 50554257916：completed/success；永久签名构建和私有测试Release资产发布成功；Actions artifact upload因仓库配额耗尽而跳过。
- 完整路径清单：`source_zip_inventory_2026-12-20.csv`，7044行，仅含路径和元数据，不含任何文件内容。
- 敏感文件：1 PFX、5 DB、4 DB-WAL、4 DB-SHM、27 LOG；仅登记元数据，不读取内容或上传原件。
