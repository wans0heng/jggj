# 服务端专注轮次审计（2026-12-20）

本轮暂停客户端工作，只推进Android服务端。



## 2026-12-20：服务端专注轮次——ZIP复扫、掉落映射与持久化优化

- 本轮重新逐条读取 `/mnt/data/源码.zip` 并计算SHA-256：`d1bd4c2bf46473c5e5ad4734e783a46e1d3ffbacc73cea7b994515035df99aaf`；157,250,197 bytes；7044条目、7044唯一路径、0重复，全部CRC通过。C#共2176，其中排除bin/obj后2148个源码候选；项目分布：ZxGame 150、ZxProtocol 1985、ZxUiShell 11、ZxGateway 1、ZxTools 1。
- 重新核对六场景源表：服务端怪物刷新点301=465、302=458、303=522、304=435、305=383、306=425，合计2688。当前Android资源仍是301/302全量，303=52/522、304=90/435、305=84/383、306=86/425入口样本；缺全图点1453。此轮没有把入口样本冒充全图，也没有关闭GAP-004。
- 对原始 `ZxGame/Combat.cs` 重新做奖励链核对：`GrantKillRewards`明确注释真实 `conf_Creature.drop → conf_Award → conf_AwardRand` 尚为TODO，现有C# handler用等级药品兜底、即时入包并保存。Kotlin `CreatureDropCatalog`已有基于配置表的随机物品抽取，但不是原始Combat方法的逐行移植。
- 对六场景151种怪物配置做数据关联：121种使用 `dropType=2` 且配置了有效Award ID，共69个不同Award，全部可在conf_Award找到；Award的 `randomType` 分布为0类47条、1类22条；本六场景关联的69条Award均有 `money=taelBuff*levelDiffExpRate*worldLevelExpRate` 与 `roleExp=expBuff*levelDiffExpRate*worldLevelExpRate`表达式。现有Kotlin掉落目录只处理随机物品组，尚未实现/验证上述货币和Award角色经验表达式及其Buff、等级差、世界等级因子。六场景关联Award没有非零 `sureIGroupId` 或 `sureItemId1..10`。
- 对原始 `ZxGame/Party.cs` 全文及C#源码PickFlag引用复核：业务代码只在 `CSTeamSettings` 更新/回显 `PickFlag`；没有找到原版击杀奖励或拾取分配算法。因此Kotlin轮流拾取行为是当前服务端实现，不应宣称已由C#源码证明等价；GAP-PartyPickFlag保持开放。
- 代码提交 `26698aec9d7324e608e635e6bf9c6df206d26213`：`GameDatabase.saveSharedDropLedgerBatch`由全表delete/reinsert改为按dropId比较后增量insert/update/delete；新增触发器审计测试，验证相同快照零行写入、只新增/删除对应行。
- Android CI run `50564603321` completed/success：协议合同检查、Web注册回归、完整单元测试、Debug APK构建、校验和及Artifact上传全部成功；Artifact `zx-server-573`，1,483,281 bytes。此为Debug测试APK，不代表永久签名Release已重新发布。
- 本轮未完成303–306全量资产接入，未完成2148个C#候选逐方法映射，未完成旧库五份快照逐个真实导入；上述均继续开放。原始ZIP、数据库、WAL/SHM和日志未上传GitHub。
