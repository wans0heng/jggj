# 2026-12-18 全仓库分支、源码与 Actions 交叉审计

审计对象：`wans0heng/jggj` 全仓库；用户上传的 `源码.zip`；GitHub Actions 历史运行与工作流文件。
本轮基线：`server-0.5.17-protocol-repair` commit `8bdd1b4f17b8a6ee8d9280011495afac55128016`。

## 1. 分支与文件树清点

当前仓库共7个分支。逐分支递归读取Git tree（目录和文件均计入）：

| 分支 | 文件树条目 | workflow文件 | android相关文件 | analysis文件 |
|---|---:|---:|---:|---:|
| android-server-port-zx-source | 303 | 38 | 17 | 195 |
| feature/original-resource-update | 19 | 1 | 7 | 0 |
| main | 116 | 32 | 17 | 25 |
| server-0.5.1-tcp-diagnostic | 80 | 26 | 14 | 2 |
| server-0.5.2-client-test-gateway | 302 | 38 | 17 | 194 |
| server-0.5.17-protocol-repair（本轮提交前） | 286 | 36 | 37 | 161 |
| zx-android-server-standalone | 198 | 32 | 15 | 87 |

本轮在 `server-0.5.17-protocol-repair` 新增完整技能配置资产和加载器后，当前分支树为288条目。

### 分支关系与不能混淆的产物

- `server-0.5.17-protocol-repair` 是 Kotlin 游戏协议测试服务端，源码位于 `android-test-server/`，使用 0.5.17-r19 Release。
- `zx-android-server-standalone` 是另一条独立的 Android 服务端实现，源码位于 `zx-android-server-app/`，其清单中的 Activity 包名为 `net.zxgl.gameserver`，使用 `build-zx-android-server.yml` 和 `zx-android-server-0.1.0-build-*` Release。
- 两条分支的应用结构、工作流、版本线和APK不是同一个产品构建；不能把 standalone 分支的构建成功当作 Kotlin 游戏协议服已完成，也不能把其 APK 当作 r19 更新包。
- `main` 与 0.5.17 协议分支的内容也并非同一提交线。当前游戏协议开发应继续以 `server-0.5.17-protocol-repair` 为准，除非明确决定合并其他分支功能。

## 2. GitHub Actions 全历史盘点

GitHub API返回的历史运行总数：830。

- success：524
- failure：300
- cancelled：6

运行记录覆盖的主要工作流：
- `.github/workflows/build-test-server-app.yml`：315次
- `.github/workflows/build-zx-android-server.yml`：153次
- `trace-client-gateway-protocol.yml`：43次
- `trace-client-cdn-provider.yml`：48次
- `trace-resource-update.yml`：34次
- `trace-client-initallmsgtype.yml`：80次
- 其余包括APK分析、客户端反汇编、配置解密、Unity bundle解析、登录回调、TCP帧、DVector3、模块生命周期等工作流。

对当前 0.5.17 分支的19条失败运行逐项提取了失败步骤与编译错误摘要。主要类别：
- 多个连续提交在新文件与调用代码先后提交时发生短暂引用缺失（例如 EquipmentCatalog、EquipmentAttributeCatalog、ItemEffectCatalog、货币消息常量）。
- Kotlin ConcurrentHashMap 的 `contains` 语义警告被当作编译错误，后续改为明确的 key 查询。
- 装备、物品、角色创建等早期提交出现类型或空值错误，后续提交修复。
- 技能装配初版 `23e20010` 因 protobuf builder 不存在 `raw` 方法而失败，后续 `10d10f02` 改用字节拼接序列化，构建成功。
- 这些失败记录不能被隐藏或当作成功；判断当前可交付版本应以最新提交对应的成功构建和Release资产为准。

Actions workflow 的 build job 将 APK构建、签名、版本文件名、Release上传作为独立步骤。Actions artifact 上传被工作流显式跳过（仓库 artifact quota exhausted）；因此不能声称本轮保存了 Actions artifact，实际交付载体是 GitHub Release asset。

## 3. 用户上传源码包核对

`源码.zip` 可读取，含7044个文件，未压缩约555,223,432 bytes。

技能配置源文件：
- `源码/ZxGame/data/magic.tsv`：1815条数据行，字段为 sn、skill_id、level、max_level、require_level、name_id、init_unlock、skill_type。
- `源码/ZxGame/data/magic_cost.tsv`：878条数据行、439个group_id；每组两条货币记录，key分布为1103与1146。
- `源码/ZxGame/data/all_conf/conf_MagicUpgradeGroup.tsv`：439条组配置；其 level 字段在该包中均为1。
- `源码/ZxGame/GameConf.cs`：参考逻辑按 group_id、magic_cost.sn、magic_id 解析升级消耗组。
- `源码/ZxGame/Magic.cs`：32903请求读取field1 magicSn；32904结果码0/1/2/3；按当前等级找成本，显式0消耗免费；成功后推送32902技能快照。
- `CSMagicLevelup.cs`：32903 field1 int32 magicSn。
- `SCMagicLevelup.cs`：32904 field1 int32 result。

重要映射边界：
- magic.tsv 的槽位SN与 magic_cost 的升级SN、group_id、magic_id 不是统一编号空间。
- 默认技能槽SN 101、1201没有直接匹配的升级消耗组；不能为它们猜费用或强行套组。
- magic_cost 878行全部level=1，当前参考C#处理器以 max(level)+1 算等级上限，不能自行宣称多级消耗曲线已导入。
- 当前升级处理仍需客户端实发请求的 magicSn 样本或更多客户端调用链证据，验证请求键具体属于哪个编号空间，以及升级等级是否应同步到装配realSn。

## 4. 本轮实际代码变更

本轮在当前开发分支依次提交：
1. `97a663bb79e7836cd207625175077f60b0509cc3`：加入源 `magic.tsv` gzip+Base64 资产 `assets/data/magic.tsv.gz.b64`（13336字符）。
2. `aa5fee8752f7ddab5df647ebda59d84b401d960e`：把技能装配从手写27条白名单改为查询完整目录。
3. `8bdd1b4f17b8a6ee8d9280011495afac55128016`：新增 `MagicCatalog.kt`，运行时解压并校验1815行、拒绝重复SN和无效字段。

`MagicCatalog.kt`现按源配置提供技能SN、skillId、等级、maxLevel、requireLevel、initUnlock、skillType；32907装配校验与32902/32908技能快照读取统一走此目录。未知SN仍拒绝，不再把客户端传入值当作可信skillId。

## 5. 最新构建与APK

最新提交 `8bdd1b4f17b8a6ee8d9280011495afac55128016`：
- Actions Run：`50217671717`
- Workflow：Build Android Test Server App
- build job：success
- Build APK with permanent signature：success
- Add version to APK filename：success
- Publish APK as private test release asset：success
- Release tag：`testserver-v0.5.17-r19`
- APK：`zx-test-server-app-0.5.17-r19.apk`
- 大小：1,063,237 bytes
- SHA-256：`d2664803cb42992f80aa8465385d8b9e1088a8abcd55d6ff9dc1dcd375f1cb9f`
- 下载：https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.17-r19/zx-test-server-app-0.5.17-r19.apk

本轮中间提交 `aa5fee8752` 的 Actions 构建因加载器文件尚未进入该次提交树而失败；后续 `8bdd1b4f17` 同时包含资产、加载器和调用修改，最终构建、签名、Release上传成功。不能把中间失败记录改写成成功。

## 6. 当前边界与下一步

已完成：全仓库分支与工作流文件清点；830条Actions运行结果统计；当前0.5.17分支19条失败运行摘要复核；上传源码技能配置读取；完整magic.tsv资产导入；完整目录运行时加载器接入；最新APK构建、签名、发布成功。

仍未完成：
1. 尚未在Android设备上启动服务端并实测解压/解析1815条技能配置；构建成功只验证编译和打包。
2. 尚未抓取客户端真实32903请求，确定magicSn具体编号空间。
3. 尚未验证32903成功后，32902中哪个realSn应更新等级。
4. 32907装配校验当前已覆盖完整magic.tsv，但职业/技能解锁状态、initUnlock与技能学习状态还需按客户端规则进一步验证。
5. 尚未完成多人场景广播、完整登录模块、所有战斗AI和掉落玩法；不能称为完整可运营游戏服。
6. 尚未做客户端实机登录或进入游戏验证。

下一轮优先做：核对真实32903请求构造链、magicSn到realSn的映射，以及配置资产Android运行时完整解码；之后再做端到端测试。
