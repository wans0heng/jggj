# 装备职业字段与测试角色职业映射核查

日期：2026-12-18

## 本轮结论

本轮继续检查用户提供的 `源码.zip` 中装备数据和职业配置。确认不能直接把装备配置中的 `profession` 与当前 Kotlin 测试角色的 `TEST_PROFESSION=1001` 比较；现有证据显示二者存在语义/编号层级差异，必须先厘清原始运行时 `Session.ProfessionSn` 的赋值来源。

## 客户端/服务端源数据核查

来源文件：

- `源码/ZxGame/data/equipment.tsv`
- `源码/ZxGame/data/all_conf/conf_Equipment.tsv`
- `源码/ZxGame/data/all_conf/conf_TransJob.tsv`
- `源码/ZxGame/data/all_conf/conf_Character.tsv`
- `源码/ZxGame/GameConf.cs`
- `源码/ZxGame/Equip.cs`

### 简化装备表

`equipment.tsv` 表头：

```text
sn pos use_level profession quality sex tier
```

实际记录 6,108 条，profession 分布：

| profession | 条数 |
|---:|---:|
| 0 | 312 |
| 1 | 4,404 |
| 2 | 464 |
| 3 | 464 |
| 4 | 464 |

GameConf.cs 从此文件加载装备简表，字段含义为装备 SN、部位、使用等级、职业、品质、性别和阶级。原版 EquipInfo.Profession 对应此处的整数，不是直接读取 conf_Equipment 中的 transJob 字段。

### 完整装备表

`conf_Equipment.tsv` 有 20,068 条记录，主要字段包括：

- pos / useLevel / profession / sex
- changeToModelPartSn
- baseAttr / baseAttrSectionMin / baseAttrSectionMax
- transJob 及其名称/文本

其中 profession 分布为 0、1、2、3、4；transJob 是独立字段，不能把两者混为一谈。

### 职业配置

`conf_TransJob.tsv` 中存在 transJob SN 1001，其 basicJob=1。角色配置 `conf_Character.tsv` 的可创建角色记录包含 transJob 列表 `[1001,1102,1103]`。因此 1001 是转职 SN，而装备简表 profession=1 是另一层职业编号。

## 原版服务端穿戴限制

`Equip.cs` 的原始判断为：

```csharp
if (eq.Profession != 0 && eq.Profession != sess.ProfessionSn) continue;
```

这意味着要正确实现 Kotlin 端校验，必须确认原始服务端运行时 `sess.ProfessionSn` 到底保存 basicJob（例如 1）还是转职 SN（例如 1001）。仅凭当前 Kotlin 常量 `TEST_PROFESSION=1001` 和装备表数据，无法证明原始 Session 使用哪一种编号。

## 当前实现状态与安全边界

- 37403 脱装请求、装备持久化、背包返还通知和 37401 装备快照已实现。
- 37402 穿戴请求尚未实现。
- 尚未导入 6,108 条简表或 20,068 条完整装备表到 Android assets。
- 尚未实现装备属性重算（61351 / 60013）和模型外观广播（60025）。
- 在职业映射没有证据前，不应简单把 profession=1 与 1001 比较，也不应完全跳过职业校验。
- 后续穿戴处理还需按原版逻辑验证等级、性别、部位、背包 itemId 与 itemSn 一致性，以及替换旧装备时背包/装备事务和通知顺序。

## 下一步

从原版 Session 创建、角色登录和转职初始化代码中追踪 `ProfessionSn` 赋值，确认它对应 basicJob 还是 transJob SN；之后导入配置并实现 37402。再基于完整装备配置的 baseAttrSectionMin 计算属性加成，发送 61351、60013，并按 changeToModelPartSn 构建 60025 外观更新。
