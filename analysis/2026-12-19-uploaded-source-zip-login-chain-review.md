# 2026-12-19 源码.zip 登录/选区链路复核

## 范围与文件来源

本报告基于用户本轮上传的 `源码.zip` 静态检查。压缩包约 150 MB，包含 7,044 个条目，展开内容约 0.52 GB。主要可读源码位于：

- `源码/ZxGame/GatewayHost.cs`
- `源码/ZxGame/Login.cs`
- `源码/ZxGame/Program.cs`
- `源码/ZxGame/RoleDb.cs`
- `源码/ZxProtocol/Messages/CSLogin.cs`
- `源码/ZxProtocol/Messages/CSAccountReconnect.cs`
- `源码/ZxGateway/Program.cs`

全量文件名检索没有发现 `ClientPatch`、`ILProject`、`LoginMod`、`PatchHost` 或 `PatchExtension` 对应文件，也没有可供直接修改的 Android 客户端工程。因此这份压缩包是游戏服务端/网关/协议源码与运行数据，不是此前缺失的客户端补丁源码。它能帮助确认服务端契约，但不能单独完成客户端登录按钮或SDK回调的注入。

## 已确认的链路事实

### 1. 网关 GET /login 是模拟响应，不是账号密码认证

`ZxGame/GatewayHost.cs` 的 `Respond()`：

- 先从 query 读取 `uid`；缺少时默认使用 `a12580`（约第 181-184 行）。
- 命中 `/login` 时直接构造 `ret:0` 响应，UID原样回显，并构造一个模拟 token（约第 188-198 行）。
- 该分支没有读取用户名/密码，也没有查询账号数据库或核验账号归属。
- `/rolelist` 直接返回空数组 `roleList:[]`（约第 203-204 行）。

因此，若当前测试服实际运行的是这份 GatewayHost，HTTP 200 或 JSON `ret=0` 仅表示模拟网关接受了请求；它不代表账号已通过认证。没有传 UID 时会落到默认值，后续身份也会错误。角色列表 HTTP 接口在该实现中固定为空。

### 2. TCP CSLogin 接受 UID 字段并无条件回成功

`ZxGame/Login.cs` 的 `HandleCSLogin()`：

- 手工解析 protobuf wire type，字段3读作 UID，字段4读作 token（约第 75-105 行）。
- 将字段3赋给 `sess.Uid`；缺失时赋值为 `guest`（约第 108-110 行）。
- 随后无条件返回 `SCLogin.ResultCode=0`（约第 111-115 行）。
- 该方法没有验证 UID 是否对应已注册账号，也没有验证 token。

协议定义 `CSLogin.cs` 同样确认字段3为 UID、字段4为 token（字段tag 26/34）。

### 3. TCP 角色查询是数据库查询，UID不匹配会得到空角色列表

`HandleCharQuery()` 调用 `RoleDb.ListByUid(sess.Uid)`，再构造并发送 30202 角色列表。消息分发中 30101→`HandleCSLogin`、30201→`HandleCharQuery`、30203→`HandleCharCreate`、30207→`HandleCharLogin`（`Program.cs` 约第 328-342 行）。

这意味着：即使网关登录显示成功，只要它给 TCP 会话的 UID 与角色表中绑定的 UID 不一致，30201 就会查到零个角色。该链路能解释“HTTP登录看似成功、但选区/角色列表不正确”的一类问题；它本身不能证明用户设备当前错误码1的唯一成因。

### 4. 重连协议字段和归属校验

`CSAccountReconnect.cs` 确认 field 3 是 UID、field 12 是 HumanId。服务端 `HandleAccountReconnect()` 会读取这两个字段，按 HumanId 查角色，再核对 `row.Uid == uid`，不匹配返回 35005，角色不存在/删除保护期返回 35006；通过后才绑定会话（`Login.cs` 约第 473-507 行）。这是比首次 `CSLogin` 更严格的角色归属校验。

## 网关日志的只读统计

压缩包内的 `ZxGateway/bin/Debug/net8.0/gateway_requests.log` 有 830 行；只统计路径和 query key 名，不复制任何 query 值：

- `/getVersion` 350 次、`/login` 191 次、`/serverMaintenanceInfo` 100 次、`/recommendserverlist` 61 次、`/rolelist` 60 次。
- 常见请求形状包括 `serviceId+version`、`uid+version`、`serviceId+uid+version+token`、`serverId+serviceId+uid`。

日志记录的是历史运行请求，不能当作本轮设备实时日志，也不能证明账号密码已经传到网关。

## 对当前 Android 自建服务端任务的结论

1. 这份源码确认了原版网关形状和 TCP UID传递，但其旧 GatewayHost 不能直接作为“账号+密码→数据库UID”的实现。
2. 正确桥接仍应由客户端当前账号/密码输入触发自建账号密码认证；认证成功后由服务端返回该账号绑定UID，再把UID传给原有选区/角色流程。不得要求用户手输UID，也不要把密码放进 GET query 或 TCP token字段。
3. 若运行时实际采用 Android Test Server 的 `ClientGatewayProtocol.kt`，应以该仓库实现和设备请求日志为准，不能把本 ZIP 的旧桌面网关代码误认为 Android 网关当前行为。
4. 当前 ZIP 不含客户端补丁源码，下一步客户端工作仍需取得/定位真实客户端运行时程序集或补丁入口；这份 ZIP 已提供服务端协议交叉证据，但没有新增可安全确认的客户端 override 签名。

## 文件安全注意

压缩包包含 `gateway.pfx` 证书容器，以及带完整请求 query 的网关日志。报告没有复制证书、日志原文或任何 query 值，也不应把这些文件原样提交到公共 GitHub。若该 PFX 是真实仍在使用的私钥证书，应按已暴露处理并轮换/撤销。

## 验证状态

本报告为源码静态检查与日志脱敏统计，不是设备实测。未声称原版客户端已完成账号密码登录、选区或进入游戏。
