# 2026-12-19 网页注册自动分配六位数字 UID

## 目标
按用户确认，网页注册不再把客户端 UID 生成为 `web:<username>`，改为服务端自动分配唯一的六位数字 UID，并在注册成功页面显示，供玩家保存并用于临时的“账号 + 密码 + UID”登录流程。

## 已修改
- `GameDatabase.registerWebAccountWithUid()` 在 SQLite 事务内使用 SecureRandom 生成 100000–999999 范围的六位数字 UID，检查 `accounts.client_uid` 唯一性后与用户名、PBKDF2 密码验证材料一起写入数据库。
- 保留原 `registerWebAccount()` Boolean 兼容入口；网页注册改用返回 UID 的新入口。
- 注册接口成功响应新增 `uid` 字段；页面显示“游戏 UID：xxxxxx”，提示玩家保存。
- 网关登录参数校验收紧为严格六位数字 UID；仍要求用户名、密码和 UID 三项，并且UID必须与密码验证通过后的账号记录完全一致。
- 数据库版本升级到14；旧版本中 `web_username` 非空且 UID 为 `web:<username>` 的网页账号在迁移时获得新的六位数字 UID。账号ID、密码hash、角色外键和角色数据均保留。
- 新增登录参数测试，拒绝非数字、少于六位或多于六位的 UID。

## 重要边界
这里分配的是**本测试服自己的数字账号 UID**，不是第三方 SDK 平台 UID，也不代表已验证真实平台身份。登录仍依赖账号密码验证与数据库内的UID精确匹配；UID不能单独登录，不能通过登录请求覆盖绑定。网页注册页面当前仍使用 HTTP，建议仅在可信私人局域网环境测试，不要复用其他网站密码。

## 验证状态
- GitHub源码更新和提交已完成。
- Android Test Server CI run 50454677572（代码 head `750a7058ad4be5ca6eb692b200cd31abb5bd82a2`）已成功：协议回归、网页注册回归、全量单元测试、Debug APK、checksum 和 Actions artifact upload 均通过。Artifact：`zx-server-0.5.21-ci-223`，SHA-256 `ef0074ec0aa15d6a850c7f327e12b3c9a02cf76c67e28cfc2e1abd98f71f5d7f`。
- Android APK build run 50454677615 已成功；Release `testserver-v0.5.21` 已更新，APK `zx.server0.5.21.apk`（1,218,935 bytes），SHA-256 `3543d42346b257ba5869fb5bec52eb40eed9ae378abfc57448808cb53019b222`。Actions artifact 因仓库额度不足跳过，但 Release APK 已发布。
- 尚未在设备上实际打开注册页面、注册账号或执行真实客户端登录；尚未验证原客户端 HTTP Header、角色流程和进入场景。

## 相关提交
- GameDatabase UID生成与数据库迁移：`37cde5781e07808a425a7fa3777ee172a9f8d16c`
- 注册页面显示UID：`e82eabc13af8160eda1aa4a43f12eae9c44df21a`
- 登录UID格式限制：`9aae0064455e214cec7853f1ee93e57797ce7f95`
- 六位数字UID回归测试：`d7e84b2ca68681383ef99dbcad74bc8323e73eb0`
- 注册页面换行修正：`750a7058ad4be5ca6eb692b200cd31abb5bd82a2`
