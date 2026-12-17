# 2026-12-17 ILProject 选服方法体提取：修正 fat method header 解析

## 本轮关键修正
此前只读了 fat method header 的第一个 DWORD，并错误地把 header flags/maxstack 混成代码长度，导致报告中出现 3076 bytes 的错误长度。本轮按 ECMA-335 fat method header 结构修正：
- +0：FlagsAndSize（含 header 大小）
- +2：MaxStack
- +4：CodeSize
- +8：LocalVarSigTok

重新读取后，目标方法体长度均为合理值，且方法体边界能连续对应到下一个已知方法 RVA。

## 已提取的真实 IL 方法体
程序集：`a9902510919229aa1a20578c3c96d037_ILProject`

| 方法 | RVA | IL CodeSize |
|---|---:|---:|
| UI_LoginServer.OnClickEnterBtn | 0x0052E948 | 156 |
| UI_LoginServer.OnSelectMyServer | 0x0052EA90 | 49 |
| UI_LoginServer.OnRefreshSelectServer | 0x0052EAD0 | 102 |
| UI_LoginServer.OnSCLoginGateway | 0x0052EB9C | 131 |
| UI_LoginServerList.LoadMyServerCallback | 0x0052F154 | 230 |
| UI_LoginServerList.LoadMyServer2Callback | 0x0052F248 | 230 |
| UI_LoginServerList.LoadRecommendCallback | 0x0052F33C | 95 |
| UI_LoginServerList.updateServerListData | 0x0052F3A8 | 136 |
| UI_LoginServerList.updateMyServerData | 0x0052F43C | 74 |
| UI_LoginServerList.updateServerData | 0x0052F494 | 73 |
| UI_LoginServerList.RefreshMenu | 0x0052F4EC | 270 |
| UI_LoginServerList.ShowMyServerList | 0x0052F608 | 87 |
| UI_LoginServerList.ShowRecommendList | 0x0052F66C | 97 |
| UIItem_ServerList.SetSelected | 0x0052AC70 | 31 |
| UIItem_ServerList.OnRefreshServerList | 0x0052AD84 | 262 |

## 初步 IL 控制流观察
- `OnClickEnterBtn` 方法体现在已完整提取为 156 bytes；开头包含读取实例字段、与 null/false 比较、条件分支和字符串/方法调用，说明进入按钮不是单纯直接 Connect。
- `OnSelectMyServer` 只有 49 bytes，包含调用其他方法、读取实例字段并进行条件判断，后面调用另一个方法；需要解析 token 才能确定其具体职责。
- `OnRefreshSelectServer` 102 bytes，开头先调用两个方法并将一个字段写回实例，随后有条件分支；该方法是优先分析对象。
- `LoadMyServerCallback` 与 `LoadMyServer2Callback` 的 IL CodeSize 和指令前缀相同，可能为相似的列表回调实现，但尚未逐字节比较完整方法体。
- `OnClickServerBtn`（UIItem_ServerList）是 tiny body，IL CodeSize 11 bytes；其指令包含对实例方法的调用，是列表项选择入口候选。

## 证据边界
本轮已真正从 PE 中提取方法体字节，不再只是元数据 RID/RVA。尚未完成所有 metadata token 的解析和完整 CIL 反汇编，因此暂时不把 token 对应方法名、字段名或实际业务动作写成确定结论。尤其不能仅凭当前字节断言默认选服是否已触发 Connect。

## 下一步
1. 解析 IL 指令中的 MemberRef、MethodSpec、Field、UserString token。
2. 反汇编 OnRefreshSelectServer 与 OnSelectMyServer，恢复字段写入和调用关系。
3. 对比列表项 OnClickServerBtn 与登录面板回调，找出人工选择路径。
4. 只在单个有效服条件下复用原流程；多服保持手动选择。

没有修改客户端或服务端，没有构建 APK；服务端 v0.5.15 保持不变。
