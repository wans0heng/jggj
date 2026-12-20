# 2026-12-17 客户端补丁入口复核：当前扩展未接入选服生命周期

## 本轮直接检查的源码
本地已导出文件：
- `17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559.PatchEntry.cs`
- `17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559.ClientPatch.DiagnosticPatch.cs`
- `17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559.ClientPatch.Login.AccountDirectoryClient.cs`

## 源码确认
### PatchEntry
`PatchEntry.Initialize()` 只调用：
`PatchHost.Install(new DiagnosticPatch())`

### DiagnosticPatch 生命周期
现有扩展重写的登录/选择相关接口只有：
- `OnGatewayLogin(string json)` → 委托给 AccountDirectoryClient
- `ResetGatewayLogin()` → 重置账号目录和角色选择客户端
- `RewriteDirectoryUrl(string url)` → 改写目录请求 UID
- `PrepareCharacterQuery(object message, long selectedRoleID)`
- `ResolveCharacterSelection(object param)`

源码中没有选服列表完成、当前区服选择、登录面板进入按钮等回调的重写或安装逻辑。

### AccountDirectoryClient
仅从网关 JSON 中读取 `uid`，并在目录 URL 的 `uid` 参数为空时补入该 UID。它没有读取/设置 ServerDataMgr、没有选择 serverId，也没有发起 TCP Connect。

## 对下一步的影响
不能把现有 `DiagnosticPatch` 或 `AccountDirectoryClient` 当成自动选服已经实现。若在现有扩展框架中加入自动选服，需要先确认 PatchExtension 是否提供可用的 UI/消息事件 hook，或通过可支持的反射/IL hook 机制访问原版登录类；否则应在原版 ILProject 登录类中实现，而不是只改目录 UID。

目标行为仍按用户已确认的新需求：
- 单服、多服都自动建立有效默认选择；
- 最近登录可用服优先，其次推荐可用服，再其次首个可用服；
- 用户手动选择优先；
- 点击进入时对无效选择兜底；
- 空列表/全不可用时显示明确错误，不无限转圈。

## 本轮交付
本轮完成本地源码复核并上传记录；没有新增补丁、没有构建 APK、没有修改服务端 v0.5.15。
