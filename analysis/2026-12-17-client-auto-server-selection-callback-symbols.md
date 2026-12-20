# 2026-12-17 自动选服继续分析：补充锁定登录面板回调

## 本轮实际检查
重新检查两份已修复 PE 头的 ILProject 程序集：
- `/mnt/data/netmod-analysis/ilproject-pe-repaired/script_lib_ILProject`
- `/mnt/data/netmod-analysis/ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`

两份程序集的 UTF-16 字符串表均命中以下登录 UI 符号：
- `UI-LoginServer.prefab`
- `UI-LoginServerList.prefab`
- `<UI_LoginPanel.OnClickEnterBtn>`
- `<UI_LoginPanel.OnSelectMyServer>`
- `<UI_LoginPanel.OnRefreshSelectServer>`
- `<UI_ChooseCharacter>.OnClickEnterBtn`
- 字符串 `LoginServer Show`

其中本轮重点新增确认：
- `UI_LoginPanel.OnSelectMyServer`：明确存在“我的服务器”选择相关回调符号。
- `UI_LoginPanel.OnRefreshSelectServer`：明确存在“刷新当前选择服务器”相关回调符号。

这两个回调名比单纯的 OnClickEnterBtn 更接近默认选服的实际触发路径。尤其应优先查 OnRefreshSelectServer 是否会在列表刷新/登录响应完成时设置当前选中服务器，及 OnSelectMyServer 是否复用同一选中逻辑。

## 证据边界
本轮只确认程序集字符串表中的符号存在，不等于已经恢复方法体或确认其行为。当前运行环境没有 ilspycmd、monodis、ildasm、dnlib、Mono.Cecil，也没有 dnfile/dncil Python 模块；尝试从 pip 安装解析库因环境无法解析外网域名而失败。因此暂时不能提供方法 token、IL 指令或准确调用顺序。

## 当前最值得验证的调用链
1. 登录/服务器列表数据加载完成。
2. `UI_LoginPanel.OnRefreshSelectServer` 是否选中推荐服或默认服。
3. `UI_LoginPanel.OnSelectMyServer` 是否更新 `ServerDataMgr.curServerData` 并驱动 UI。
4. `UI_LoginPanel.OnClickEnterBtn` 是否检查选中状态，并调用原始进入流程。
5. 连接动作是否最终通过 `Functions.Net.Connect(ip, port)` 进入 NetMod 状态机。

## 实施策略
目标仍是仅在“有效可连接服务器数量恰好为 1”时，触发原客户端的默认选服/确认逻辑；服务器数量为 0 时保留等待/错误提示；大于 1 时保留手动选择。不能只赋值 curServerData，也不能强制改 GameState。

## 状态
没有修改服务端 v0.5.15，没有生成客户端补丁或 APK。下一步需要可用的 .NET IL 反编译工具或原始 HybridCLR 热更新 DLL/调试符号，继续恢复上述三个方法体。
