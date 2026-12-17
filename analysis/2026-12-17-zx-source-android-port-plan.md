# Zx 服务端 Android 移植分支：启动评估

日期：2026-12-17

## 分支目的

在不影响现有 Android 测试服务端和 v0.5.16 APK 的前提下，建立独立分支，评估并逐步把用户提供的 Zx C# 游戏服务端移植为 Android 可运行服务端。

分支：android-server-port-zx-source

## 已检查的源码结构

用户上传的 源码.zip 包含：
- ZxGame：约 150 个 C# 业务源文件，TCP 游戏服入口、会话、登录、角色、场景、战斗、任务、背包、社交、活动等。
- ZxProtocol：独立 net8.0 协议工程，约 1,942 个 Messages 源文件。
- ZxGateway：独立网关工程。
- ZxUiShell：Windows WinForms 管理界面。
- ZxTools：配置导出/辅助工具。
- 大量 TSV 配置和构建产物。

## Android 移植可行性初判

### 可优先复用
- ZxGame.csproj 目标框架是 net8.0，没有声明 Windows 专属 UI 依赖。
- ZxProtocol.csproj 目标框架是 net8.0，可作为独立协议层复用。
- 游戏服网络入口使用 .NET TcpListener/Socket/NetworkStream，属于可移植网络API。
- 主要持久化入口集中在 RoleDb.cs，使用 Microsoft.Data.Sqlite；需验证 Android ABI 原生 SQLite 依赖。
- 主游戏服入口为 ZxGame.Program.RunServerCore()。

### 不能直接搬入 Android 的部分
- ZxUiShell 是 net8.0-windows + WinForms，不能作为 Android 管理界面直接运行。
- ZxTools 应继续在开发机上用于配置导出，不必打入手机服务端。
- Windows 单文件发布脚本、EXE 启动器、PFX 证书及 bin/obj/publish 构建产物不应直接移植。
- AdminTool 当前绑定 IPAddress.Loopback，若要在 Android 上远程管理，必须重新设计访问控制；不能简单开放到公网。
- 网关会自动探测网卡并默认模拟器地址 10.0.2.2，Android 真机部署必须改成明确的监听/对外地址配置。
- Android 后台运行需要前台服务、通知、网络权限、启动/停止生命周期和断线清理；不能直接照搬无限循环控制台进程。

## 推荐移植路线

1. 保留 C# 业务核心：先将 ZxProtocol、ZxGame 编译目标迁移到 Android 可用的 .NET 目标，避免把约 1,900 个协议消息类和大量业务逻辑全部重写成 Kotlin。
2. 新建 Android Host：新增 .NET for Android Host（或独立 Android 前台服务宿主），负责前台服务生命周期、端口配置、日志、数据目录和启动/停止。
3. 隔离 Windows 壳：不移植 WinForms；GM 管理界面暂时关闭或替换为仅本机/受认证的 Android 管理页。
4. 处理 SQLite：验证 Microsoft.Data.Sqlite / SQLitePCLRaw 在目标 Android ABI（arm64-v8a 优先）可加载，数据库放 Android 应用私有目录。
5. 拆分监听器配置：TCP 游戏端口、HTTP 网关端口、GM 端口分别配置；默认不暴露 GM 端口。
6. 构建和验证：先做 arm64-v8a 编译，再做 APK 安装/启动、端口监听、客户端登录、选区、角色列表、角色登录、进入场景、重启后数据恢复测试。

## 安全与仓库卫生

- 原始压缩包约 150 MB，包含构建产物和 gateway.pfx。本分支不应直接上传整个压缩包。
- 不上传 PFX/私钥、数据库中的真实账号数据、日志、bin/obj、发布目录或签名材料。
- 只筛选必要的源文件、项目文件和配置表；提交前检查凭据、证书和个人数据。
- 现有 Android v0.5.16 和原有分支保持不变。

## 第一阶段验收标准

- [ ] 确认源码依赖清单及 Windows-only API 使用点。
- [ ] 建立 Android Host 工程和前台服务生命周期。
- [ ] ZxProtocol 在 Android 目标下编译。
- [ ] ZxGame 核心在 Android 目标下编译。
- [ ] SQLite 在 arm64-v8a 真机环境正常读写。
- [ ] 游戏 TCP 端口与网关端口可监听。
- [ ] 客户端完成登录、角色列表、角色登录和进入场景。
- [ ] 角色、背包、任务状态重启后可恢复。

## 当前状态

- 已创建独立分支。
- 已完成源码结构与项目目标框架初查。
- 尚未导入整个源码包、尚未修改游戏逻辑、尚未构建 Android APK、尚未进行真机客户端测试。
- 下一步先筛选安全的源码文件并验证 .NET Android + SQLite 兼容性。
