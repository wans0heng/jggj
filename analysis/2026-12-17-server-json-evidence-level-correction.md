# 2026-12-17 区服 JSON 字段证据等级校正（基于原始 ARM64 构建）

## 构建一致性

本报告采用原始 ARM64 Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc` 与匹配 metadata v27。其 `libil2cpp.so` SHA-256 为 `62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`，与用户 `sjkwj.zip` 归档记录一致。

主要依据：`main` 分支 `analysis/2026-12-17-login-server-selection-protocol.md` 的区服解析章节，以及 run 38/40/41 对应的 ELF/metadata 槽位核对记录。

## 已确认的解析入口和顶层结构

- `parseServerJson(JsonData)`: RVA `0xE79200`
- `parseServerData(JsonData)`: RVA `0xE79670`
- `ParseServerConfig(JsonData)`: RVA `0xE797D0`
- `ParseRecommendConfig(JsonData)`: RVA `0xE79BA8`
- `ParseMyServerConfig(JsonData)`: RVA `0xE79DCC`
- `SetSelectServerData(JsonData)`: RVA `0xE7A7CC`

`ParseServerConfig` 与 `ParseRecommendConfig` 都遍历 `serverLists`，并调用同一 `parseServerData` 单项解析路径。分页响应还读取 `offset`。因此列表顶层使用 `serverLists`、分页响应提供 `offset` 有直接反汇编依据。

`ServerData` 对象字段布局：
- id +0x10
- name +0x18
- ip +0x20
- port +0x28
- recommend +0x2C
- status +0x30
- platform +0x38
- whiteliststatus +0x40
- maintenanceNotice +0x48
- type +0x50
- isDebug +0x54

## 必须保留的证据等级修正

早期区服分析摘要曾把多个字符串池候选直接写成完整 JSON 键映射；随后 run 38 的槽位与函数体交叉核对收紧了结论。后续实施必须以更严格的交叉核对为准：

**目前在 `parseServerJson` 中完成“元数据槽字符串 → 函数体读取位置 → JsonData indexer → ServerData 字段写入”三段式验证的只有：**
- `recommend` → `ServerData.recommend`（+0x2C）
- `debug` → `ServerData.isDebug`（+0x54）

以下不能宣称已完成映射：
- `sid` 虽在静态槽位中匹配到字符串，但尚未在该函数体中定位其实际使用点，不能宣称 `sid → ServerData.id`。
- `ServerData.id`（+0x10）在 `parseServerJson` 前段由参数传入，随后用于 `GetServerData(id)` 查找/创建；不是该函数中已证实的 JSON indexer 读取。
- `name/ip/port/platform/status/whitelistStatus/maintenanceNotice/type/serverStatus/serverLoadStatus` 目前仍是字符串池或调用链中的候选键/外层接口键，尚未全部完成槽位与字段写入的直接交叉证明。
- `serverStatus` 和 `serverLoadStatus` 的早期描述应视为候选语义，除非对应读取槽和指令再次得到验证。

## 已恢复的其他 HTTP 结构

### 网关登录 JSON

`SetSelectServerData(JsonData)` 的读取路径涉及：
- `lastLoginServerSId`
- `serverStatus`
- `serverName`
- `debug`
- `serverNum`
- `result.status`

此外，API 18 ClientPatch 的 `AccountDirectoryClient` 只有在 `ret == 0` 且存在 `uid` 时才缓存 gateway UID，供后续目录 URL 的空 `uid` 参数补全。因此网关成功 JSON 当前实现保留 `ret/cdk/token/uid` 以及选服字段是合理的。

### roleList

`UI_LoginServerList` 读取顶层 `ret/errMsg/roleList/serverNum`。每个 `roleList[]` 项目包含嵌套 `role` 对象，角色字段包括 `id/accountId/profession/name/level/headIcon/isForbid/lastLoginTime/forbidTime/forbidReason`；外层服务器字段候选为 `serverId/serverName/serverIp/serverPort/serverStatus/status`。

当前测试服务端返回空 `roleList`，这会让没有已有角色的流程转向推荐服列表；这不是一个已有角色账号的完整 MyServerData 测试样本。

## 对当前 0.5.10 服务端的影响

当前 `ClientGatewayProtocol.serverEntry()` 已提供：
- `sid`、`name`、`ip`、`port`
- `recommend`、`debug`
- `status`、`serverStatus`、`serverLoadStatus`
- `areaCode`、`whitelistStatus`、`maintenanceNotice`、`type`

其中只有 `recommend`、`debug` 已达到上述三段式字段映射证据标准；其他键先保留为兼容候选，不据此宣称客户端必然解析成功。当前实现没有明显缺失已确认的这两个单项字段。

网关响应已有 `lastLoginServerSId/serverStatus/serverName/debug/serverNum/result.status/uid`。目录接口已有 `serverLists` 与 `offset`。这些实现与当前已恢复的接口形状一致，但仍未经过真实客户端运行时验证。

## 决策

- 不因本轮静态证据直接改动区服 JSON 字段，不发布 0.5.11。
- 下一步若要继续纯静态分析，应优先恢复 `parseServerData` 和剩余非 file-backed metadata usage 初始化/重定位信息，定位 ID 参数来源以及 name/ip/port 等字段对应的真实键。
- 真实客户端日志仍是验证当前列表解析、选中服务器 IP/port 填充和 TCP Connect 参数的必要证据；HTTP 200 不等于选服成功。
