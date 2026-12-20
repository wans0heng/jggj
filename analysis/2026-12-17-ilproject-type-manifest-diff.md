# 2026-12-17 ILProject 类型清单差异核查

## 检查对象
- `77eb65ae9af4eecc.types.txt`
- `aecc4ac7d9ecc4a0.types.txt`
- 对应修复 PE 文件：
  - `a9902510919229aa1a20578c3c96d037_ILProject` SHA-256 `77eb65ae9af4eeccc41b566dd36954028d6362aef235b27f49f4867a5b7089d6`
  - `script_lib_ILProject` SHA-256 `aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`

## 差异结果
两份类型清单分别包含 11,469 与 11,484 个 Class 条目。逐行 diff 显示第二份清单只在末尾多出 15 个类型：
- `GOEGame.PcMountFlight.FlightAvoidance`
- `GOEGame.PcMountFlight.FlightBoundary`
- `GOEGame.PcMountFlight.FlightClient`
- `GOEGame.PcMountFlight.FlightClient+FlightState`
- `GOEGame.PcMountFlight.FlightClient+<>c__DisplayClass36_0`
- `GOEGame.PcMountFlight.FlightControls`
- `GOEGame.PcMountFlight.FlightGroundSync`
- `GOEGame.PcMountFlight.FlightMotion`
- `GOEGame.PcMountFlight.FlightNavigation`
- `GOEGame.PcMountFlight.FlightNavigation+Route`
- `GOEGame.PcMountFlight.FlightNetwork`
- `GOEGame.PcMountFlight.FlightProtocol`
- `GOEGame.PcMountFlight.FlightPacket`
- `GOEGame.PcMountFlight.FlightWorld`
- `GOEGame.MaintenanceReconnect`

## 对自动选服分析的意义
两份程序集都包含完全相同的登录选服类型集合，包括：
- `GOEGame.Login.UI_LoginServer`
- `GOEGame.Login.UI_LoginServerList`
- `GOEGame.Login.UIItem_ServerList`
- `GOEGame.Login.UIItem_MyServer`
- 对应的 Base 类型以及 `UI_LoginServer+<>c`、`UIItem_ServerList+<>c__DisplayClass9_0` 闭包类型。

因此，第二份程序集相对第一份的新增类型集中在飞行/维护重连模块；目前没有证据显示登录选服类型有版本差异。不能仅凭类型清单推断两个程序集的登录方法体完全相同，方法体仍需单独提取比较。

## 方法体提取状态
当前运行环境未发现 `dotnet`、Mono、ILSpy、monodis 等 CLI 反编译工具；已有反编译源码目录只导出了 HostingServer 命名空间，没有导出 GOEGame.Login 类。此前临时 CLI 元数据解析器未能正确覆盖所有表，不能可靠生成 MethodDef/RVA/IL body。

## 下一步
- 在不依赖系统安装反编译器的前提下，继续检查现有提取工具/缓存和 PE CLI 元数据布局。
- 优先获取 `UI_LoginServer`、`UI_LoginServerList`、`UIItem_ServerList` 的 MethodDef 列表与方法体。
- 保持服务端 v0.5.15 不变；没有方法体证据前不制作猜测性客户端补丁。

## 交付
本轮仅做静态类型清单差异核查，没有修改 APK 或服务端代码。
