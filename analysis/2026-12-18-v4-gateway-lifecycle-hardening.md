# v4 网关角色列表与 Android 停服生命周期修复

日期：2026-12-18
工作树：`zx-android-server-integration`

## 本轮对照依据

- `server-0.5.2-client-test-gateway` 分支的 `ClientGatewayProtocol.kt`、`GameTcpProtocolServer.kt`、`GameDatabase.kt` 与登录/角色持久化架构审查。
- `feature/original-resource-update` 分支的 `OriginalUpdateProtocol.kt`、`ResourceCatalog.kt`、`AppFileManager.kt`。
- 当前 C# 整合版 `GatewayHost.cs`、`RoleDb.cs`、`ServerForegroundService.cs`。

## 已确认的协议事实

1. Kotlin 测试网关 `/login` 使用 `zx-local-test-ticket`，是独立测试桩；当前 C# `GatewayHost` 返回 `zxlt2|uid|issuedAt|expiresAt|...`，并由 `Login.cs` 的 CSLogin / 重连路径校验。两种 token 不兼容，不应混用。
2. Kotlin HTTP 角色列表 JSON 根字段为 `ret`、`errMsg`、`serverNum`、`roleList`；角色项包含 `roleId`、`id`、`name`、`characterSn`、`profession`、`level`、`sid`。当前 C# 网关也返回这些主要字段。
3. Kotlin 登录响应将选中服务器字段放在 `/login` 根对象中；当前 C# 登录根对象已包含 `sid/id/serverId/name/type/areaCode/recommend/serverLoadStatus/whitelistStatus/maintenanceNotice/ip/port`。
4. `feature/original-resource-update` 分支提供真实文件服务、HEAD/GET、Range/206、Accept-Ranges，以及仅在运营者提供清单时原样提供 opaque manifests 的实现。它不是当前 C# Gateway 的现有能力，不能据此声称资源更新已接入。
5. 资源清单字段由资源目录实际文件计算 MD5/大小；recommend/inside/bundle map 等 opaque manifests 不应凭空生成。

## 本轮修改

### `ZxGame/GatewayHost.cs`

- `/roleList` 对空白 UID 直接返回空角色列表，不再把空 UID 交给 `RoleDb.ListByUid` 查询。
- 保留按 UID 查询角色的参数化 SQL 路径；不改变既有角色 JSON 字段。

### `zx-android-server-app/ServerForegroundService.cs`

- 新增共享的 `StopRuntimeAsync` / `StopRuntimeCoreAsync` 停服任务。
- 显式 stop 与 Android `OnDestroy` 都触发同一个 runtime 异步停服流程，避免 `OnDestroy` 只取消 CTS、却不等待/触发游戏核心清理。
- 停服任务完成后才释放 CTS；重复触发复用同一任务。

### `tests/branch_integration_static_checks.py`

- 新增空 UID 角色列表隔离检查。
- 新增 Android `OnDestroy` 异步停服触发和停服任务复用检查。

## 验证

- 静态检查：20/20 通过。
- 本机未发现 `dotnet` 或 `csc`，因此本轮未能进行 C# 编译。
- 未生成 APK，未进行 Android 真机/模拟器测试。

## 尚未完成 / 风险

1. 当前 C# Gateway 仍未移植 `OriginalUpdateProtocol` 的资源 HTTP 服务；`/getVersion` 的 `updateUrl` 仍为空，原始 CDN 更新链路未完成。
2. 尚未拿到同版本客户端所有 HTTP 请求的完整运行时抓包，登录与角色列表字段仍需真机请求验证。
3. 当前本地 `zxlt2` token 是协议测试票据，不是生产签名认证；HTTP UID 仍不能证明真实账号身份。
4. `GatewayHost.Start()` 仍以 fire-and-forget 启动监听，游戏核心 Ready 不等于 HTTP Gateway 已成功 bind；需进一步改为可 await 的启动与就绪确认。
5. Android 生命周期修改尚未经过编译和设备停服/重启压力测试。
