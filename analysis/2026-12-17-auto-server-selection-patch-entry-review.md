# 2026-12-17 自动选服补丁入口复核

## 本轮检查
重新检查本地 `clientpatch-decompiled/sources` 下全部 PatchEntry 与登录相关源码，确认当前已有客户端补丁入口均只安装 `DiagnosticPatch`；现有 AccountDirectoryClient 仅处理网关登录返回的 uid 和 URL uid 参数，CharacterSelectionClient 处理角色选择相关逻辑。

## 本轮确认
- 当前已导出的 PatchEntry 没有安装自动选服扩展。
- AccountDirectoryClient 不负责区服选择，也没有设置 ServerDataMgr.curServerData。
- 现有补丁源码不能作为自动选服已经实现的证据。
- 自动选服仍需基于已提取的原版回调链实施，而不是把 UID/角色选择补丁误当作选服补丁。

## 与原版回调链的衔接
已确认原版 `OnSelectMyServer` -> `OnRefreshSelectServer` -> 条件满足时 `OnClickEnterBtn`。
但两个关键 MemberRef token `0x0A002FBC`、`0x0A002FBD` 和字段 `0x0400CEE9`、`0x0400CEEB` 尚未解析为名称/签名。本轮没有足够证据决定应在列表回调、网关回调还是进入按钮前置检查处安装补丁。

## 推荐补丁策略（待 token 解析后实施）
1. 在区服列表数据加载完成的回调中确定默认项：最近登录可用服优先，其次推荐可用服，再其次首个可用服。
2. 通过原版刷新/选择回调更新客户端内部选择状态。
3. 在进入按钮路径增加兜底：若当前选择无效，先执行默认选择，再调用原版进入按钮；若仍无可用服，显示明确错误，不连接空地址。
4. 保留用户手动切换优先权，避免列表刷新覆盖用户主动选择。
5. 防止重复进入回调/重复 Connect；对列表加载中、加载失败、空列表分别处理。

## 交付状态
本轮仅复核现有客户端补丁源码；没有新增客户端补丁、没有构建 APK、没有修改服务端 v0.5.15。
