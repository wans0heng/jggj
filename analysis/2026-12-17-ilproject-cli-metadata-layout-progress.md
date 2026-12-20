# 2026-12-17 ILProject CLI 元数据结构核验

## 本轮实际进展
对修复 PE 头后的 `a9902510919229aa1a20578c3c96d037_ILProject` 直接解析 PE/CLI 目录与 CLR Metadata Root，确认它是可识别的 .NET/CLI PE32 程序集，不是简单的原始加密数据块。

### PE/CLI 结构
- PE32，机器类型 i386，3 个节：`.text`、`.rsrc`、`.reloc`
- CLI Header RVA：`0x2008`，文件偏移 `0x208`
- Metadata RVA：`0x62e2ec`，文件偏移 `0x62c4ec`
- Metadata 大小：`0x6148d8`
- CLR 元数据版本字符串：`v4.0.30319`
- 元数据流：`#~`、`#Strings`、`#US`、`#GUID`、`#Blob`

### 元数据表规模（#~）
当前表头解析确认：
- TypeDef（表 2）：12,073 行
- Field（表 4）：63,720 行
- MethodDef（表 6）：95,519 行
- Param（表 8）：58,937 行
- MemberRef（表 10）：20,880 行
- CustomAttribute（表 12）：10,155 行
- GenericParam（表 42）：277 行
- GenericParamConstraint（表 44）：104 行

这说明程序集具有完整的 CLI 元数据表结构，下一步应按 ECMA-335 的表布局计算 TypeDef/MethodDef 行偏移，再将选服类型映射到方法名、签名和 RVA。

## 当前限制与证据边界
本轮尚未完成所有前置元数据表的行大小计算，因此没有可靠提取 `UI_LoginServer` 的 MethodDef 行、RVA 或 IL body。不能把表行数当作方法逻辑证据。此前两份程序集的登录类型清单一致，但方法体仍未提取。

## 下一步
- 完成所有有效元数据表的 row-size / coded-index width 计算。
- 解析 TypeDef 的 MethodList 起始索引，定位 `GOEGame.Login.UI_LoginServer`、`UI_LoginServerList`、`UIItem_ServerList`。
- 解析相应 MethodDef 的 RVA、名称、签名与方法体。
- 若方法体有效，再分析单服默认选择能否安全复用原确认回调。

本轮没有修改客户端或服务端，没有构建 APK；服务端 v0.5.15 保持不变。
