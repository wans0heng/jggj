# 2026-12-22 原版道具全量配置与运行时覆盖审计

## 结论

道具配置确实存在与装备资源相似的“完整原版配置未进入 APK”问题，但不能把所有道具异常都归因于这一点。

本次直接检查了用户提供的 `源码.zip` 和当前分支 APK assets：

- 原版 `源码/ZxGame/data/all_conf/conf_Item.tsv`：17,344 条数据行（含表头共 17,345 行），65 列，4,599,378 bytes，SHA-256 `f324237ffa2bf60c857eaa67dc17ca42b0f08b087368f1f5d86b34094aed3cbc`。
- 当前 APK 资源 `data/items_functional.tsv.gz.b64` 解压后：2,991 条筛选后的功能物品行，字段只有 `sn/overlap/recover_key/recover_value/quality/hp_heal`。
- 当前 APK 没有 `data/items_full.tsv.gz.b64`，也没有原版 `all_conf/conf_Item.tsv`。
- `ItemRecoveryCatalog.loadConfigs()` 因此实际走 `parseFunctionalItems()` 分支，而不是 `parseFullSourceItems()`；其余兼容回退更不完整。
- 当前 `parseFullSourceItems()` 本身也把行数固定为 2,991，因此它解析的是一个 2,991 行投影，不是原版 17,344 行全量表。函数名和注释容易造成“已接入全量原版配置”的误解。

## 已确认的运行时边界

- `ItemEffectCatalog` 另外读取独立小型映射表：HP/MP全恢复、定时恢复、固定奖励礼包、称号解锁等。这些映射是逐项核验的功能子集，不代表全量 `useEffect` 已实现。
- 当前已知支持的物品效果仅限代码显式接入的类别。未知 `useEffect` 不应仅凭物品配置存在就当作可用。
- 原版 `conf_Item.tsv` 的 `useEffect` 非空记录并不等于全部可安全执行；每一种效果仍需识别对应客户端请求、服务端状态变更、协议同步和持久化语义。
- 任务相关效果保持冻结；本审计没有修改任务系统。

## 资源数据核验

原版 `conf_Item.tsv` 的关键列包括 `sn`、`overlapNum`、`recoverMoney`、`itemQuality`、`type`、`itemDirectlyUse`、`useEffect`、`potionNum` 等。当前功能投影不包含完整的名称、类型、直接使用标记和原始效果表达式，因此不能承担原版物品目录的权威数据角色。

当前完整原版表统计：
- 唯一物品 SN：17,344（已从原版表逐行核验）。
- 非空 `useEffect` 记录：180 条（以原始字段不是 `[]` 计数）。
- `itemDirectlyUse=1`：7 条。
- 这些统计仅说明配置覆盖面，不代表 180 种效果都应在本服务端启用。

## 后续修复要求

1. 将原版 `conf_Item.tsv` 与装备表一起纳入单一权威配置资源包；构建阶段校验字节数、SHA-256、表头、列数、数据行数和唯一 SN。
2. APK 中保留完整原版表（不压缩 TSV 以供 AssetManager 读取，或使用经过校验的确定性压缩资产）；不得把 2,991 行功能投影冒充完整目录。
3. `ItemRecoveryCatalog` 从完整原版表建立基础物品索引；已有功能投影只作为经验证的效果扩展，不覆盖原始配置字段。
4. 按 `useEffect` 分类生成覆盖报告：已实现、明确拒绝且不扣物品、待分析。未知效果默认拒绝。
5. 对每类启用效果补齐数据库事务、背包同步、属性/状态同步、断线重登和失败回滚测试。
6. 只在自动化测试通过后交付 APK；真机测试状态单独标记。

## 本次状态

- 本次仅完成原版数据与当前 APK 资源/加载代码的核验；没有声称完整物品目录已接入。
- 本次没有修改任务系统，也没有照搬 C# 物品业务逻辑。
- 装备资源接入构建 run `50958478803` 已成功；全量 Android CI run `50958485169` 的完整单元测试通过，Debug APK 构建当时仍在运行，最终结论以该 run 完成后的结果为准。
