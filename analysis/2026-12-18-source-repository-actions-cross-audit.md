# 2026-12-18 源码、仓库与 GitHub Actions 交叉审计

分支：`server-0.5.17-protocol-repair`
审计基线：`77de5a34f53bfe8302dc4e0f749d164446c9e6e3`
依据：用户本轮上传的 `源码.zip`、当前分支 Kotlin 源码、已有 analysis 文档、Actions workflow 与 run/job logs。

## 1. 客户端/服务端源码协议确认

上传源码中的协议类再次确认：
- `CSLogin` = 30101；字段1 SnId、2 ServerId、3 Uid、4 Token，后续字段包含 Version、OS、ServiceCode、设备标识等。
- `SCLogin` = 30102；字段1 ResultCode、2 ResultReason、3 BanEndTime、4 ServerTime、5 TimeZone。
- `CSCharacterLogin` = 30207；字段1为角色 ID。
- `SCCharacterLogin` = 30208；字段1 Result、2 BanEndTime、3 ServerTimeZone。
- `SCInitRoleBaseData` = 30209；`SCInitRoleDetailData` = 30210。
- `SCPutOnOrTakeOffEquipment` = 37401；`SCSceneRoleUpdate` = 60025。

`源码/ZxGame/Login.cs` 中的参考服务器实现：
- 30101 手动按 protobuf wire type 解析字段，取 field 3 UID 与 field 4 Token；当前代码把 Token 写入日志并回 30102 成功，没有验证 Token。
- 30207 会校验角色存在、角色归属当前 UID、删除保护期；成功后恢复玩家状态与装备上限。
- 登录成功依次发送 30208、30209、30210，再按登录爆发序列发送场景和其他初始化消息。
- 进入场景构造时，参考实现把 `EquipSnapshot(sess)` 传入 `BuildEnterScene(...)`，说明装备数据在参考实现中还参与 60001 场景角色结构，而不仅仅是独立装备栏消息。

## 2. 当前 Kotlin 仓库实现核对

当前 `GameTcpProtocolServer.kt`：
- 30101 只读取 field 3 UID，建立/读取本地测试账号并返回 30102；field 4 Token 仍未验证。此缺口与既有 `2026-12-17-cslogin-token-field-and-tcp-validation-gap.md` 一致，不能称为真实账号认证。
- 30207 使用 `findOwnedRole(accountId, roleId)` 校验角色归属；成功后恢复角色数据。
- 角色登录当前发送顺序：30208 -> 30209 -> 30210 -> 装备物品 30001（bagType=3）-> 37421 装备栏快照（仅装备非空时）-> 61351 属性快照 -> 61306 HP 快照 -> 货币/引导 -> 60001 场景进入。
- 30103 重连读取 field 3 UID、field 12 humanId，校验账号与角色归属；成功后重算装备 HP 上限，发送重连结果，再补发 61351 与 61306。对应提交 77de5a3。
- `EquipmentAttributeCatalog.kt` 读取 `assets/data/equipment_attributes.tsv`；当前文件只有16件装备、20条属性行。客户端原始配置已核实的全量可映射数据仍未进入该文件。
- 当前登录与重连的 HP 计算只应用已导入的 panel key 10（HP 上限）数据。不能据此声称全部装备面板属性和模型外观已经与原版一致。

## 3. GitHub Actions 实际状态

提交 `77de5a34f53bfe8302dc4e0f749d164446c9e6e3` 的 run：
- Run ID：`50211396774`
- Workflow：Build Android Test Server App
- Job：`build`，结论 success
- Gradle APK 构建成功，Release asset 上传成功。
- Release：`testserver-v0.5.17-r19`
- APK：`zx-test-server-app-0.5.17-r19.apk`
- 文件大小：1,029,488 bytes
- 下载地址：https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.17-r19/zx-test-server-app-0.5.17-r19.apk
- Actions artifact upload 步骤被显式禁用（workflow 注释为仓库 artifact quota exhausted）；当前可验证交付物是 Release asset，不是 Actions artifact。

最近 Actions 列表中，77de5a3 及 1efe8b9、254129c、6742604、a0624e1 等提交的 Build Android Test Server App 均成功。成功只证明该分支 APK 可构建并发布，不证明客户端实机完成登录或进入游戏。

## 4. Actions 分析工作流审查

仓库已有 `.github/workflows/analyze-client.yml`、`trace-client-gateway-protocol.yml`、`trace-client-tcp-real.yml` 等分析工作流。
- gateway/TCP trace 工作流从固定 Release asset ID `885431640` 下载原始客户端 APK 包，再按固定 ARM64 地址反汇编；这些地址和结论必须绑定该客户端构建版本，不能自动套用到其他版本。
- `analyze-client.yml` 中 JADX 反编译步骤当前标记为 `if: false`，因此该工作流即使成功也不会执行该段 DEX 反编译。
- 当前最近 Actions run 列表主要是 APK 构建工作流；不能把构建 run 当成上述客户端分析工作流的执行记录。
- 分析工作流输出使用短期 Actions artifact（部分配置为7天），长期分析结论应落入 `analysis/` 文档并注明源版本、commit 与限制。

## 5. 高优先级安全审查发现

当前公开仓库树包含 `android-test-server/signing/release-keystore.b64`，构建 workflow 又从仓库文件恢复同一 Android release keystore，并在 workflow YAML 中设置固定签名口令。也就是说，发布签名私钥材料和口令不应继续被视为秘密。本文不复制口令或私钥内容。

影响：
- 任何能读取公开仓库的人都可能取得签名私钥材料；这会破坏该签名身份的保密性。
- 仅把口令改成 GitHub Secret 不足以补救已公开的 keystore；必须生成新 keystore 并重新建立发布签名流程。
- 更换签名会影响已安装旧签名 APK 的覆盖升级；测试设备可能需要先卸载旧版或另行安排迁移。
- 在轮换前，不要把该签名身份用于正式发布或其他敏感应用。

## 6. 下一步工作顺序

1. 先处理签名密钥暴露：确认测试设备升级策略后，轮换 keystore；新私钥只存 GitHub Actions Secrets/受控存储，不提交仓库。
2. 按原始客户端 `EquipSnapshot(sess)` 与 `BuildEnterScene` 继续核对 Kotlin 60001 的装备角色结构，验证 37421 与 60001 是否都满足客户端订阅。
3. 解决全量装备属性数据导入：用上传源码的真实 `equipment.tsv` 与 `conf_Equipment.tsv` 生成数据，保留来源、字段映射和逐行校验；禁止人工占位。
4. 继续追踪 CSLogin.Token 的客户端赋值来源，并在有可信认证来源后实现 token 与 TCP 账号会话绑定；当前 UID-only 测试路径应明确标为测试模式。
5. 增加可复现的协议测试：30101/30207/30103、30210 装备实例、37421 槽位、61351 属性、61306 HP；最后才进行设备端登录/场景验证。

## 7. 验证边界

本轮完成静态源码与仓库/Actions 交叉审计并记录。未更改游戏协议实现代码，未运行真实 Android 客户端登录，也未证明已经进入游戏。
