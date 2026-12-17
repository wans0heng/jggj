# 2026-12-17 PatchExtension / PatchHost CLI 方法表首次成功提取

## 目标程序集与解析校验
文件：
`ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`

CLI 元数据：
- Metadata RVA `0x62E2EC`，文件偏移 `0x62C4EC`
- `#~` RVA/文件偏移 `0x62C558`
- `#Strings` 文件偏移 `0xA15688`
- `#Blob` 文件偏移 `0xBA0A7C`
- TypeDef 表 12,073 行；MethodDef 表 95,519 行
- Heap flags = 0x05，Strings/Blob 索引均为4字节，GUID索引2字节。

本轮手写读取器计算出的已知校验点：
- `GOEGame.Login.UI_LoginServer` TypeDef RID 9811
- 其 `OnClickEnterBtn` MethodDef RID 83049
- 解析得到 RVA `0x52E948`，与此前独立提取记录完全一致。

因此本轮 TypeDef / MethodDef 表偏移及行布局通过了已知 RID/RVA 校验。

## PatchExtension
- TypeDef RID：12071
- FieldList：63705
- MethodList：95467
- 方法范围：MethodDef RID 95467–95488（22项）

提取到的成员：
1. get_ApiVersion
2. Initialize
3. Dispose
4. Parse
5. OnRoleReady
6. HandleGM
7. HandleBoothOpen
8. HandleItemUse
9. OnItemTip
10. OnEquipmentFrame
11. PlayProfessionSkill
12. StopProfessionSkill
13. OnProfessionSkillEffect
14. HandleChatLink
15. BeforeSceneView
16. BlockNavigation
17. BlockSceneTransfer
18. BlockIdleRelocation
19. BlockAutomaticPickup
20. OnCameraInitialized
21. SaveCameraSettings
22. .ctor

其中 Initialize、Dispose、Parse、OnRoleReady、HandleGM、HandleBoothOpen、HandleItemUse、OnItemTip、OnEquipmentFrame、PlayProfessionSkill、StopProfessionSkill、OnProfessionSkillEffect、HandleChatLink、BeforeSceneView、BlockNavigation、BlockSceneTransfer、BlockIdleRelocation、BlockAutomaticPickup、OnCameraInitialized、SaveCameraSettings 的 MethodAttributes 为 `0x05C6`（Abstract + Virtual + NewSlot + Public）。它们是抽象虚方法槽，不是已经证明存在的选服回调。
`get_ApiVersion` 的属性标志为 `0x0DC6`；构造函数 RID 95488 RVA `0x62E7A6`。

**重要：PatchExtension 的完整方法表中没有任何名字直接表明 ServerList、SelectServer、LoginServer 或 EnterServer。** 这是基类方法名层面的证据；仍不能排除通用 Parse/Initialize 等接口内部转发其他事件。

## PatchHost
- TypeDef RID：12072
- MethodList：95489
- 方法范围：MethodDef RID 95489–95519（31项）

关键方法：
- Start RID 95498 RVA `0x62E9F0`
- OnLoaded RID 95499 RVA `0x62EB30`
- Install RID 95500 RVA `0x62EC60`
- OnTimeout RID 95501 RVA `0x62ECCC`
- ContinueStartup RID 95502 RVA `0x62Ece8`
- ReleaseLoader RID 95503 RVA `0x62ED34`
- Parse RID 95504 RVA `0x62ED5C`
- RoleReady RID 95505 RVA `0x62ED80`
- CameraInitialized RID 95506 RVA `0x62EDD0`
- SaveCameraSettings RID 95507 RVA `0x62EE20`
- HandleBoothOpen RID 95508 RVA `0x62EE70`
- HandleGM RID 95509 RVA `0x62EEC8`
- HandleItemUse RID 95510 RVA `0x62EF20`
- ItemTip RID 95511 RVA `0x62EF78`
- HandleChatLink RID 95512 RVA `0x62EFCC`
- BeforeSceneView RID 95513 RVA `0x62F024`
- BlockNavigation RID 95514 RVA `0x62F074`
- BlockSceneTransfer RID 95515 RVA `0x62F0CC`
- BlockIdleRelocation RID 95516 RVA `0x62F124`
- BlockAutomaticPickup RID 95517 RVA `0x62F17C`
- Log RID 95518 RVA `0x62F1D8`
- .cctor RID 95519 RVA `0x62F1E0`

本轮只提取方法名、RVA、属性标志和签名 blob 原始字节，尚未完整反汇编 PatchHost.Install 方法体，不能提前断言其分发实现细节。

## 自动选服影响
- 现有 PatchExtension 抽象虚方法列表没有专用选服方法槽。
- 现有扩展框架的公开抽象回调集合目前看来面向玩法/角色/场景，不包含登录区服选择。
- 下一步应反汇编 `PatchHost.Install`，确认是否有通用反射/名称约定/动态注册机制；同时检查 DiagnosticPatch 的 override 映射。
- 如果 Install 仅按上述抽象方法建立委托，则现有框架无法直接增加新的选服 override，需要修改框架/宿主或使用原版 ILProject 登录类的其他 hook 机制。

## 状态
本轮首次成功从 CLI 元数据提取 PatchExtension 与 PatchHost 方法表，并通过已知 OnClickEnterBtn RID/RVA 校验。未修改客户端/服务端，未构建 APK；服务端 v0.5.15 保持不变。
