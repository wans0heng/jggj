# 2026-12-17 PatchExtension 可见扩展点盘点（选服能力边界）

## 检查对象
本地反编译源码：
`clientpatch-decompiled/sources/17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559.ClientPatch.DiagnosticPatch.cs`

## 当前 DiagnosticPatch 明确重写的扩展点
- `ApiVersion`
- `Initialize()`
- `Dispose()`
- `OnGatewayLogin(string json)`
- `ResetGatewayLogin()`
- `RewriteDirectoryUrl(string url)`
- `PrepareCharacterQuery(object message, long selectedRoleID)`
- `ResolveCharacterSelection(object param)`
- `Parse(int messageId, ICodedInputStream input)`

此外，初始化时注册的是自定义消息 65002 的回复处理器，并初始化若干玩法客户端模块。

## 结论（严格限定于可见派生类源码）
当前已导出的 DiagnosticPatch 实现没有重写选服列表完成、ServerDataMgr 当前服设置、登录区服选择、登录面板进入按钮等回调。结合 PatchEntry 只安装 DiagnosticPatch，可以确认现有补丁没有通过这些可见扩展点实现自动选服。

但这还不能证明 PatchExtension 基类绝对不存在其他可重写方法：基类定义/完整元数据尚未成功导出。本报告不把“当前派生类没有使用”扩大为“框架一定不支持”。

## 实施判断
在决定补丁落点前，必须进一步获取 PatchExtension 的完整基类方法签名与 PatchHost.Install 的分发逻辑。若没有选服专用扩展点，再评估反射访问原版对象或在原版 ILProject 登录类加补丁。不能在缺少基类契约证据时虚构 override 名称。

## 本轮状态
- 完成本地可见 override 清单盘点。
- 未修改客户端或服务端。
- 未构建/测试 APK。
- 服务端 v0.5.15 保持不变。
