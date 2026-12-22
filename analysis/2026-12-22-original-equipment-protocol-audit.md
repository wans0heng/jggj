# 2026-12-22 原版装备资源与协议对照审计

## 审计依据与边界
- 原始归档：用户本轮提供的 `源码.zip`。
- 权威装备配置源：`源码/ZxGame/data/all_conf/conf_Equipment.tsv`。
- 权威装备槽位源：`源码/ZxGame/data/all_conf/conf_EquipmentPos.tsv`。
- 协议结构：`源码/ZxProtocol/Messages/CSPutOnEquipment.cs`、`CSTakeOffEquipment.cs`、`DEquipSlotInfo.cs`、`DEquipCommon.cs`、`DEquipInfo.cs`、`DRoleEquipInfo.cs`、`SCPutOnOrTakeOffEquipment.cs`。
- 不以 `源码/ZxGame/Equip.cs` 的穿戴业务逻辑作为Kotlin实现依据；只使用生成协议类的字段号、字段类型和消息ID。业务逻辑由Kotlin独立实现并单独测试。

## 原版配置核验
### conf_Equipment.tsv
- 大小：7,923,313 bytes。
- SHA-256：`7906c156acb90848dc50388571ef35235a37837d89a7d98cab7eecb81121ac6e`。
- 数据行：20,068。
- 装备SN唯一数：20,068。
- 表头第一列为 `# sn`；其余字段包含 `pos`、`useLevel`、`profession`、`quality`、`sex`、`tier`、`baseAttr`、`baseAttrSectionMin`、`baseAttrSectionMax`、附加属性、随机属性池、镶嵌槽、精炼上限等。
- `pos`分布：1=2,925；2=8,124；3=4,179；4=4,224；5=49；6=134；21=8；22=52；23=54；24=52；31=18；32=18；33=18；41=26；43=187。
- 样例SN 10000001：名称“测试剑1”，pos=1，baseAttr=[72,12,712,152]，min/max=[10000,1000,1000,10000]。
- 归档中Debug/Release有多份副本；Release副本大小2,344,327 bytes且SHA不同。不得误用Release缩减/处理后的副本替代权威源。

### conf_EquipmentPos.tsv
- 大小：940 bytes；SHA-256：`883ae717c71834b7c545b9999e93bd6a88b66a70e7fa4987a6be404f50deb8b4`。
- 实际表头为 `# sn equipType profession pic nameText`，共22条槽位映射，不能把它当成只有两列的文件。
- 22个槽位：11/21/31/41/51/61/62/211/221/231/241/251/311/321/331/411/421/431/441/451/461/511。
- 同一装备类型6映射到两个独立戒指槽61和62；穿戴请求省略槽位时，不能把类型6任意映射到某个戒指槽。
- 装备配置中实际存在数据的类型只有1,2,3,4,5,6,21,22,23,24,31,32,33,41,43。槽位映射存在不等于该类型有可穿戴装备数据。

## C#协议结构核对（仅协议，不采用业务逻辑）
| 消息/结构 | 字段 | 类型/含义 |
|---|---|---|
| CSPutOnEquipment 37402 | 1 | repeated int64 itemId |
| | 2 | repeated int32 pos/客户端槽位 |
| | 3 | optional EEquipSlot curEquipSlot |
| CSTakeOffEquipment 37403 | 1 | repeated int32 pos/客户端槽位 |
| | 2 | optional EEquipSlot curEquipSlot |
| EEquipSlot | 0/1 | Main/Sub |
| SCPutOnOrTakeOffEquipment 37401 | 1 | DEquipCommon |
| DEquipCommon | 1 | repeated DEquipSlotInfo |
| | 2 | optional EEquipSlot curEquipSlot |
| | 3 | repeated DIntKeyIntValue resonanceLevelCount |
| DEquipSlotInfo | 1 | slotId |
| | 2 | stateBits |
| | 3 | int64 itemId |
| | 4 | itemSn |
| | 5 | refineLv |
| | 6 | slotSettingType |
| DEquipInfo | 1..10 | quality、equipScore、totalScore、refineLv、serialTimes、rockSnList、elementSn、elementLv、randomAttr、serialElementTimes |
| DRoleEquipInfo | 1 | repeated DItem |
| | 2 | DEquipCommon |

## 当前Kotlin实现对照
- 37402读取字段1使用 `readRepeatedInt64Field`，字段2使用 `readRepeatedInt32Field`，并通过严格并行列表解析器校验数量、正数、重复值；协议基本类型与C#一致。
- 37403读取字段1为重复int32槽位列表，严格拒绝空列表、非正数、重复槽位和超限列表。
- 装备类型通过 `conf_Equipment.pos` 与 `conf_EquipmentPos.equipType` 对应，持久化的是客户端槽位SN，而不是装备类型。
- Kotlin的37401/37421快照当前写出DEquipSlotInfo字段1-5；没有写字段6 slotSettingType，也没有在DEquipCommon写字段2 curEquipSlot和字段3 resonanceLevelCount。
- Kotlin请求处理当前没有读取37402字段3或37403字段2的Main/Sub方案选择；数据库目前按角色+槽位保存单套装备。因此当前实现是单方案装备，不可声称支持Main/Sub双方案。
- DEquipInfo中的宝石、元素、随机属性等字段不应仅凭DEquipSlotInfo快照推断已完整支持；它们是单独装备实例信息结构，需要分别核实登录和同步链路。

## 重要限制
1. 原版完整装备TSV已在本轮上传归档中重新找到并验证，但尚未证明已进入GitHub分支、APK或运行时资源目录。
2. 现有APK中的 `equipment_attributes.tsv` 是属性投影，不是原版完整装备配置。
3. 槽位配置的22条映射不代表22个槽位都有可用装备记录。
4. 不依据存在问题的原版装备业务代码复制穿戴规则。
5. 任务系统冻结；本审计不修改任务代码。测试装备只允许发给角色ID 1；不修改main。

## 下一步
- 先解决原版完整TSV的GitHub交付与APK/服务端资源目录安装，再做真实资源加载测试。
- 明确Main/Sub方案的客户端请求行为和持久化设计后，再实现双方案；当前不得伪称已支持。
- 为37401/37421补充协议字节级测试，明确空槽位、slotSettingType、curEquipSlot、resonance字段的客户端实际需求。
- 单独验证背包扣除/返还、槽位快照、登录恢复、模型更新、属性刷新与战斗公式运行时接线。
