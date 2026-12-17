# 2026-12-17 自动选服关键调用链：已解析 CIL MethodDef token

## 本轮实际完成
重新从程序集文件读取并验证了此前提取的原始方法体。PE 节映射后，RVA 对应的文件偏移均落在 `.text` 节；fat method header 的 CodeSize 与方法体字节长度一致。

本轮解析了关键 CIL 指令中的 MethodDef token（0x06xxxxxx），不再只记录原始字节。

## 已确认的直接调用关系

### UI_LoginServer.OnSelectMyServer（RID 83056，RVA 0x0052EA90）
方法体中有明确指令：
- `call 0x06014471` → MethodDef RID 83057，即 `UI_LoginServer.OnRefreshSelectServer`
- 随后读取实例字段 `0x0400CEE9` 并进行 null/false 条件分支
- 在通过条件的分支中，`call 0x06014469` → MethodDef RID 83049，即 `UI_LoginServer.OnClickEnterBtn`
- 然后返回

因此可以确认：`OnSelectMyServer` 会先调用 `OnRefreshSelectServer`，并在条件满足时复用 `OnClickEnterBtn`。这是目前找到的原版“选择我的服务器后刷新选择，再走进入按钮”的直接链路。

### UI_LoginServer.OnRefreshSelectServer（RID 83057，RVA 0x0052EAD0）
已确认方法体开头：
- 调用 MemberRef token `0x0A002FBC`
- 对返回对象调用 MemberRef token `0x0A002FBD`
- 将结果写入字段 token `0x0400CEE9`
- 随后读取该字段并进行条件判断，分支中包含字符串日志和调用
- 后段还读取字段 `0x0400CE4E`、`0x0400CE4D`，并调用 MethodDef token `0x0600850D`，最后经由 `0x06008462` 继续调用

MemberRef/Field token 的名称与签名尚未全部解析，因此不把它们臆断为具体业务字段或 API。

### UI_LoginServer.OnClickEnterBtn（RID 83049，RVA 0x0052E948）
已确认它读取字段 token `0x0400CEE9` 并先做空值检查；空值分支包含日志调用并提前返回。随后还检查另一个字段 token `0x0400CEEB`，并执行其他条件和调用。
这说明进入按钮有前置状态检查，不是简单无条件调用 Connect。

### UI_LoginServer.OnSCLoginGateway（RID 83059，RVA 0x0052EB9C）
方法体中也调用了 `OnSelectMyServer`（token `0x06014471` 在本方法体对应位置为直接 call），说明网关登录回调会复用选服回调链；本方法完整业务逻辑仍需结合 MemberRef/Field token 名称继续解析。

## 对单服自动选服的意义
现在已有证据表明，原版选服流程包含一个可复用的组合：
1. `OnRefreshSelectServer` 刷新当前选择字段；
2. `OnSelectMyServer` 检查刷新后的选择状态；
3. 条件满足时调用 `OnClickEnterBtn`。

这比直接给 `ServerDataMgr.curServerData` 赋值更接近原版用户点击路径。仍不能直接建议无条件调用它：必须先解析 `OnRefreshSelectServer` 中两个 MemberRef 的真实含义，并确认单服数据源/列表项已完成初始化。

## 证据边界与下一步
- MethodDef token → 方法名映射由本程序集 TypeDef.MethodList/MethodDef RID 对应关系确认。
- MemberRef 与 Field token 仍未完整命名；当前只陈述原始 token 和 CIL 调用/写字段事实。
- 下一步解析 `0x0A002FBC`、`0x0A002FBD`、`0x0400CEE9`、`0x0400CEEB` 的名称/签名，并分析 `OnSCLoginGateway` 调用时机。
- 仅在单一有效区服、列表/数据已加载且原版状态检查通过时考虑复用回调；多区服保留人工选择。

没有修改客户端或服务端，没有构建 APK；服务端 v0.5.15 保持不变。
