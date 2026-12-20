# 装备随机属性与继承源配置审计

日期：2026-12-21
来源：用户提供的 `源码.zip`，以 `源码/ZxGame/data/all_conf/` 与 Debug 构建配置为交叉核对依据。
目标分支：`server-0.5.17-protocol-repair`

## 本轮归档完整性

- ZIP：7,044 entries / 6,730 files
- CRC：完整检查通过（bad_crc=None）
- C#：2,176
- TSV：4,131
- JSON：46
- LOG：27

## 原始 C# 业务实现

文件：`源码/ZxGame/EquipRandom.cs`

- 37415：四个宝石 itemId 输入；当前 C# handler 回 37416，字段1=0、字段2=false，不扣材料、不发产物。
- 37422：一键合成质量列表；当前 C# handler 回空 37423。
- 37424：回 37425，字段1为装备公共数据。
- 37426：空请求，回 37427，包含当前 itemId 和已确认属性键值。
- 37428：请求字段1为 itemId；初始化随机属性账本并记录当前 itemId。
- 37429：请求字段1为 itemId；扣重铸材料与铜币，生成待确认属性并回 37430。
- 37431：请求字段1=itemId、字段2=save；确认或放弃待确认属性，回 37432。
- 37433：请求字段1=目标装备 itemId、字段2=来源装备 itemId、字段3=element；按继承配置扣材料和铜币，转移强化、宝石及随机属性账本，回空 37434。

## 配置实测

| 配置 | 源数据行数 | 关键发现 |
|---|---:|---|
| conf_EquipmentAttributeSet.tsv | 24 | positionSn 覆盖 0、2、3、7、8、9、10、11 |
| conf_EquipmentAttribute.tsv | 72 | posGroup 为 1000、2000、3000；重铸消耗数组首档为 [2000,1103] / [1,5000] |
| conf_EquipmentInheritance.tsv | 33 | type=1 有13档，强化等级8至20 |
| conf_ItemCompose.tsv | 5 | 存在通用物品合成记录，不能直接视为宝石升阶目标表 |
| conf_EquipmentRockN.tsv | 1 | 唯一记录 nextSn=1103，自环，不能据此推导有效宝石升阶目标 |
| conf_EquipmentRockRemakeN.tsv | 42 | quality取值0、2、3、4、7 |

继承 type=1 档位：
- level 8：200086 ×4，铜币 100000000
- level 9：200086 ×6，铜币 200000000
- level 10：200086 ×10，铜币 300000000
- level 11：200086 ×14，铜币 400000000
- level 12：200086 ×22，铜币 500000000
- level 13–20：材料数量依次为35、40、55、60、65、70、75、80；铜币均为500000000

conf_Param：
- Equipment_Inheritance_Mini_Strengthen=8
- Equipment_Inheritance_Mini_Strengthen_item=200086
- Equipment_Inheritance_Mini_element_item=200087
- Equipment_Inheritance_Mini_element_item 是元素继承配置，不等于已存在元素等级账本。

## Kotlin 当前覆盖核对

目标文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt`

- 当前有 37402/37403 穿脱、37404 分解、37406 精炼历史、37408 强化、37411 镶嵌、37413 拆宝石处理。
- 尚未发现 37415/37422/37424/37426/37428/37429/37431/37433 对应显式业务分支。
- `GameDatabase.kt` 已有通用 `loadRoleData/saveRoleData`，且装备成长状态使用 `equip_grow`；随机属性可采用独立 role_data key，但必须将材料扣除、铜币扣除、待确认属性写入设计成可恢复的原子事务，不能照搬 C# 先扣后写而留下失败窗口。
- 当前服务端装备模型缺少独立装备 quality/level 字段。原始 C# 的随机属性池会按装备位、品质、等级区间选组；不能把 C# 代码中的“首档/固定 tier”当成完整随机算法。

## CI 与资源状态

当前 HEAD：`2d9177f0f99926d278ab81e96b67f65228a1f3d4`

- Android Test Server CI run 50661651124：失败；325项中324项通过，失败项为 `EquipmentAttributeCatalogTest.bundledCompressedCatalogContainsAllSourceMappedEquipmentRows`，GZIP 解压抛出 ZipException。
- Build Android Test Server App run 50661651007：成功，但该 APK 是当前失败资源修复前的构建，不代表本轮新 APK。
- 仓库 `equipment_attributes.bin.gz.b64` 当前 Blob SHA：`92b64bf2ea1afd65844e2913742e267ab8a2b0bf`。
- 本地从完整 Debug conf_Equipment.tsv 重建的资源已在独立环境通过 Python gzip 与 Java GZIPInputStream 校验；本轮尚未成功写回该文件，因此不能将资源修复或 CI 通过标记为完成。

## 后续移植顺序

1. 修复并回归装备基础属性压缩资源。
2. 设计随机属性持久化结构与原子扣费事务。
3. 实现 37428 初始化、37429 重铸、37431 确认/放弃，再实现 37426 查询。
4. 实现 37433 继承；元素继承须先补元素等级账本和 200087 消耗规则。
5. 37415/37422 继续按原 C# handler 的拒绝/空响应语义处理，除非找到真正的宝石升阶目标与调用链。
