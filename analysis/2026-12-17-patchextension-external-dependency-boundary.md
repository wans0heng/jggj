# 2026-12-17 PatchExtension 基类定位：当前输入 DLL 的边界

## 本轮实际检查
检查了本地 `clientpatch-decompiled/input/*.dll` 六个客户端补丁程序集，以及对应的类型清单和导出源码。

### 可确认
- 六个 DLL 的类型清单中均只导出了 ClientPatch 自身类型；没有 `GOEGame.Patching.PatchExtension` 或 `PatchHost` 的定义类型。
- `PatchEntry` 源码明确引用 `GOEGame.Patching` 命名空间，并调用 `PatchHost.Install((PatchExtension)new DiagnosticPatch())`。
- `DiagnosticPatch` 声明继承 `PatchExtension`，因此基类是外部依赖，不是当前这些 DLL 内定义的类型。
- 对当前 `/mnt/data/netmod-analysis` 范围内的 DLL/SO/数据文件做字节字符串检索，没有定位到包含该符号定义的独立二进制。
- 本轮环境仍没有可用的 ILSpy/monodis/dotnet 命令行反编译工具。

## 结论
目前不能从 ClientPatch 自身 DLL 还原 PatchExtension 的完整虚方法表，也不能证明 PatchExtension 是否包含未被 DiagnosticPatch 使用的选服回调。之前的“缺少基类源码”结论得到进一步确认，但基类所在程序集仍未定位。

## 下一步最有效的输入
需要从客户端 APK/运行目录中取得定义 `GOEGame.Patching` 的依赖程序集（可能是独立托管 DLL、HybridCLR 热更新程序集或宿主提供的元数据）。应以程序集引用表和运行时加载清单定位，不能仅凭命名猜测文件名。

在拿到该依赖前，不编造 override 签名，不做客户端补丁，也不碰服务端 v0.5.15。
