# 免票据模式下恢复账号重连

日期：2026-12-19
分支：`server-0.5.17-protocol-repair`

## 协议依据

既有协议分析记录 `analysis/2026-12-18-v0.5.17-protocol-port-reconnect-logout.md` 已确认 CSAccountReconnect (30103) 字段3为 UID、字段12为 HumanId（角色ID）；SCAccountReconnectResult (30104) 字段1/4/5/6分别为 ResultCode、ServerTime、TimeZone、Serverid。原实现曾验证账号存在、角色归属及本地服归属。

## 本次改动

在用户要求暂时关闭登录票据后，恢复重连的 UID 兼容路径：
- 按六位数字 UID 查询启用账号；
- 按 field 12 读取角色ID，并使用 `findOwnedRole(accountId, roleId)` 确认角色归属当前账号及默认测试服；
- 拒绝不存在/停用账号、无效角色或处于删除宽限期的角色；
- 成功时绑定当前连接的 accountId/roleId，并返回 30104 成功响应；
- 不要求、不生成、不校验任何票据。

失败结果沿用已记录的源协议错误码：账号无效 35005；角色无效 35006。

## 验证边界

源码修改已提交，需以 GitHub Actions 全量测试和 APK 构建为准。没有设备实测；重连后完整场景状态恢复仍需客户端实测验证。
