# Zx 独立 Android 服务端应用

日期：2026-12-17

## 用户明确要求

- 不使用现有 testserver v0.5.16 APK 或其 Android 应用工程作为底座。
- 重新生成一套独立 Android 服务端 App。
- 与旧测试服务端分开开发、分开包名、分开数据目录、分开版本号和发布产物。
- 新应用以用户提供的 Zx C# 游戏服务端源码为业务基础。

## 独立开发位置

Git 分支：zx-android-server-standalone
基于仓库 main 创建，不基于 server-0.5.2-client-test-gateway。

新应用建议目录：zx-android-server-app/
建议独立 applicationId：net.zxgl.gameserver（最终以项目现有命名检查后确定）。
建议独立数据库：zx_game_server.db，放在 Android 应用私有目录。
版本从 0.1.0 开始，不沿用 0.5.16 版本号。

## 明确禁止的复用方式

- 不复制 v0.5.16 的 APK、Kotlin 服务端实现或旧版测试协议处理器作为新应用主体。
- 不复用旧应用的 applicationId、数据库文件、偏好设置、服务生命周期或版本号。
- 不覆盖或删除旧 v0.5.16 分支、tag、release 和 APK。

## 新应用技术路线

- 先尝试保留 ZxGame + ZxProtocol 的 C# 业务核心。
- 建立独立 .NET for Android Host，以 Android 前台服务承载 TCP 游戏服与 HTTP 网关。
- 不移植 Windows WinForms 管理壳、Windows EXE 发布流程和开发工具 UI。
- 单独适配 Android 文件目录、网络监听、通知、生命周期、日志和配置。
- 单独验证 Microsoft.Data.Sqlite / SQLitePCLRaw 在 arm64-v8a 上的加载与读写。
- 若部分依赖不支持 Android，再只针对该依赖做替换，不预先重写全部游戏业务逻辑。

## 独立验收

1. 新项目能单独构建 APK。
2. 安装时与旧测试服务端并存，不覆盖旧 App。
3. 启动 Android 前台服务并监听游戏 TCP、HTTP 网关端口。
4. 客户端登录、选区、角色列表、角色登录、进入场景。
5. 角色、背包、任务等状态可持久化并在重启后恢复。
6. 单独发布新 APK 与 SHA256；不修改 v0.5.16 release。

## 当前状态

- 已创建独立分支，基于 main。
- 已记录独立 App 的隔离要求。
- 尚未导入/移植 C# 源码、尚未建立 Android Host、尚未构建 APK、尚未真机测试。
