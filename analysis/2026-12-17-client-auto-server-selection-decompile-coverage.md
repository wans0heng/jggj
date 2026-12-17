# 2026-12-17 自动选服继续：反编译目录与登录类覆盖情况

## 本轮检查对象
本地目录：
- `/mnt/data/netmod-analysis/ilproject-decompiled`
- 类型清单：`77eb65ae9af4eecc.types.txt`
- 另一份程序集的类型清单：`aecc4ac7d9ecc4a0.types.txt`

## 确认到的类型
类型清单包含以下登录/选服类型：
- `GOEGame.Login.UI_LoginServer_Base`
- `GOEGame.Login.UI_LoginServerList_Base`
- `GOEGame.Login.UIItem_ServerList_Base`
- `GOEGame.Login.UIItem_MyServer_Base`
- `GOEGame.Login.UIItem_ServerInfo_Base`
- `GOEGame.Login.UI_LoginMain_Base`
- `GOEGame.Login.UI_LoginServer`
- `GOEGame.Login.UI_LoginServerList`
- `GOEGame.Login.UIItem_ServerList`
- `GOEGame.Login.UIItem_MyServer`
- `GOEGame.Login.UI_LoginMain`

这确认选服逻辑所属类型确实存在于程序集元数据/类型清单中，不再只是字符串表命中。

## 反编译源码覆盖检查
对目录文件名按两份程序集哈希前缀统计：
- `77eb65ae9af4eecc`：80 个 .cs、81 个 .log
- `aecc4ac7d9ecc4a0`：80 个 .cs、81 个 .log

但两组 .cs 文件均没有任何 `GOEGame.Login.*` 登录/选服类源码；现有导出源码覆盖的是其他类型（可见样本主要是 HostingServer）。因此，当前不能从该目录读取 `UI_LoginServer` / `UI_LoginServerList` 方法实现，也不能声称已恢复默认选服回调。

## 本轮结论
1. 已从类型清单确认选服相关类名和类型存在。
2. 现有反编译导出没有覆盖这些类。
3. 下一步应补齐这几个类型的 MethodDef/IL 方法体，或找到覆盖登录命名空间的完整反编译产物；优先级：
   - `UI_LoginServer.OnRefreshSelectServer`
   - `UI_LoginServer.OnSelectMyServer`
   - `UI_LoginServer.OnClickEnterBtn`
   - `UI_LoginServerList` 的列表点击/确认方法
   - `UIItem_ServerList` 的点击事件绑定

## 交付状态
本轮仅做本地证据核查并记录；没有修改客户端、没有修改服务端 v0.5.15、没有构建或发布 APK。
