# 2026-12-17 PatchExtension 追查补充：完整派生类回调面与基类缺口

## 本轮复核修正
此前报告把 DiagnosticPatch 的 override 描述得过窄。本轮重新逐行检查实际反编译源码后，确认当前较新版本的 DiagnosticPatch 还重写了多项玩法/场景回调，例如：
- `OnRoleReady`
- `HandleBoothOpen`
- `PrepareMagicUpgrade`
- `PrepareTreasureSkills`
- `TreasureSkillBonus` / `TreasureItemBonus`
- 自动战斗相关回调（在较新 ApiVersion 版本中）
- `OnCameraInitialized`
- `BeforeSceneView`
- `BlockNavigation` / `BlockSceneTransfer` / `BlockIdleRelocation`
- `BlockAutomaticPickup`
- `HandleGM`
以及此前记录的网关登录、目录URL、角色查询、角色选择和消息解析接口。

因此，准确结论不是“派生类只重写少数几个接口”，而是：派生类实现了相当多游戏玩法扩展点，但当前导出的源码中仍未看到区服列表加载、当前区服对象选择或登录面板进入按钮回调。

## PatchExtension / PatchHost 基类追查结果
- 所有当前可用的 ClientPatch DLL 中都能看到 `PatchExtension`、`PatchHost` 相关字符串引用。
- 但当前导出的 sources/types 只包含 PatchEntry、DiagnosticPatch 和若干 ClientPatch 子模块；没有 PatchExtension 或 PatchHost 的基类实现源码。
- GitHub 仓库代码搜索未找到这两个符号的源码。
- 因此目前无法从可见材料列出 PatchExtension 的完整虚方法表，也不能断言框架绝对没有选服相关扩展点。
- 不应猜测新的 override 名称或签名。

## 实施判断
当前可确认的是：现有 DiagnosticPatch 没有使用选服回调。下一步需要取得定义 PatchExtension/PatchHost 的框架程序集或运行时反射导出其类型成员，再决定能否用现有框架挂接选服。若基类没有对应扩展点，则需要评估 Harmony/IL hook 或修改原版 ILProject 登录类的路线。

## 状态
本轮仅做源码与程序集字符串复核并上传记录；未修改客户端、未构建 APK、未改服务端 v0.5.15。
