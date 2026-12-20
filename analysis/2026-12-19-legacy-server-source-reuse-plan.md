# 2026-12-19：旧版 ZxGame 服务端源码借鉴方案

## 范围与证据

本报告基于用户上传的 `源码.zip` 中实际读取的 C# 文件，不把旧服务端行为等同于当前 Android Test Server 行为。

已核对：
- `ZxGame/GatewayHost.cs`
- `ZxGame/Login.cs`
- `ZxGame/RoleDb.cs`
- `ZxProtocol/Messages/CSLogin.cs`
- `ZxProtocol/Messages/SCLogin.cs`
- `ZxProtocol/Messages/CSCharacterLogin.cs`
- `ZxProtocol/Messages/SCCharacterLogin.cs`

## 值得借鉴的实现

### 1. TCP Protobuf 解码必须容忍新增字段

旧版 `Login.cs` 的 `HandleCSLogin` 不直接使用一个无法安全跳过未知字段的旧 MergeFrom 路径，而是逐个解析 tag，并按 protobuf wire type 0/1/2/5 消费字段；只提取 field 3 UID 和 field 4 token，其余字段正确跳过。源码注释记录了客户端 0.3.30 增加字段后，旧解析器因未知 tag 造成 read-past-limit 的问题。

借鉴到 Kotlin：
- 统一使用有边界检查的 Protobuf reader；
- 未知字段按 wire type 正确跳过；
- 拒绝非法 field number、非法 wire type、varint 溢出、长度越界和截断包；
- 对客户端新增字段保持向前兼容；
- 日志只记录 field number/wire type/长度，不记录 UID、token、密码或设备隐私值。

### 2. 登录成功、角色查询、角色进入世界必须分阶段

旧版实现展示了清晰的阶段边界：
- 30101 CSLogin → 30102 SCLogin；
- 30201 CSCharacterQuery → 30202 角色列表；
- 30203 CSCharacterCreate → 30204 创建结果；
- 30207 CSCharacterLogin → 30208 进入角色结果，随后发送角色数据/场景初始化。

借鉴到当前服务端：每个阶段都应有独立状态检查和明确错误响应，不能用“HTTP 200”或“30102 成功”推断角色列表和进入场景已经成功。

### 3. 角色查询和角色归属校验

旧版 `RoleDb.cs` 使用参数化 SQL 按 UID 查询角色；`Login.cs` 的 30207 在加载玩家状态、更新登录时间、注册在线会话前，检查角色记录存在且 `row.Uid == sess.Uid`。非本人角色拒绝（35005），不存在角色拒绝（35006）。

借鉴到当前服务端：
- 角色列表必须按已认证账号绑定的 UID/accountId 查询；
- 创建角色时从会话身份取账号，不接受客户端指定 owner；
- 角色登录前先验证角色存在、属于当前账号、未处于删除保护期；
- 校验失败必须在加载状态/落盘/注册在线前返回；
- 添加跨账号访问回归测试。

### 4. SQLite 持久化结构

旧版 `RoleDb.cs` 展示了角色主表及任务、背包、货币、装备、技能、限购、通用 role_data、server_data、删除保护期等分域持久化结构，并使用参数化查询、WAL、busy_timeout。它还特别避免 `SELECT *`，通过显式列顺序防止映射错位。

借鉴到当前 Android/Kotlin 实现：
- 保持账号表与角色表通过 accountId/UID 外键式绑定；
- 对每个查询显式列出字段，不依赖 SELECT *；
- 数据库迁移要可重复、可回滚或至少有版本保护；
- 角色创建、删除、进入世界、状态恢复分别做持久化回归测试；
- WAL/超时参数只在 Android SQLite 实际配置和测试通过后采用，不照搬桌面 .NET 参数。

## 不应照搬的旧版缺陷

- 旧 `GatewayHost.cs` 的 GET /login 默认 UID 为 `a12580`，直接回显 UID 并返回 ret=0/模拟 token，没有账号密码认证；不能移植到当前自建账号系统。
- 旧 `/rolelist` 固定返回空数组；当前应返回数据库中当前账号真实角色。
- 旧 `HandleCSLogin` 把 UID 缺失时设为 guest，并无条件返回 ResultCode=0；当前必须拒绝无效/未绑定账号身份，不能 guest 放行。
- 旧示例 token 是模拟字符串，不能作为认证凭据。
- 旧源码是桌面 C# 服务端，不包含当前客户端 LoginMod/ILProject/补丁入口；不能从它推断客户端登录按钮回调签名。

## 当前项目的实施顺序

1. 对照 `CSLogin.cs`、`SCLogin.cs`、`CSCharacterLogin.cs` 的真实字段定义，逐项审计 Kotlin 编码/解码。
2. 检查 Kotlin TCP frame reader 是否能安全跳过未知 Protobuf 字段；补齐 wire type、截断和越界测试。
3. 审计 30101→30102、30201→30202、30203→30204、30207→30208 的会话状态和错误响应。
4. 复核角色查询/创建/进入世界全链路的账号归属校验。
5. 再继续客户端账号密码桥接：原版账号密码输入框保持不变，由客户端将账号密码送入自建认证入口，服务端返回内部 UID；不得要求用户手填 UID，也不得把密码放进 GET query 或 TCP token 字段。

## 验收边界

本报告是对旧源码的静态分析和迁移建议，不代表以上项目已全部实现，也不代表真机已登录或进入游戏。每项落地后需以代码提交、自动化测试和设备实测分别记录。
