# 2026-12-19 ILRuntimeHelper 加载链第一轮定点反汇编（Run 17）

## 证据
- GitHub Actions Run #50415742366：success。
- Artifact ID：`17278984217`，约 14.3 MB。
- 符号源：本次原 APK ARM64 `libil2cpp.so` + `global-metadata.dat` 的 Il2CppDumper 输出 `dump/dump.cs`；元数据 v27 / IL2CPP 27.1。Dumper仍输出保护文件警告，需结合原生指令交叉验证。
- 托管类型：`ILRuntimeHelper` TypeDefIndex 9682；状态机 `ILRuntimeHelper.<LoadDllCorroutine>d__14` TypeDefIndex 9681。

## 确认字段
`ILRuntimeHelper`：
- `ILName = "ILProject"`
- `httpClient` +0x10
- `dllStream` +0x18
- `pdbStream` +0x20
- `mDllBytes` +0x28
- `mPdbBytes` +0x30
- `assembly` +0x38
- `mLoadFinishAction` +0x40
- `dllLoader` +0x48
- `pdbLoader` +0x50
- `times` +0x58

状态机字段：
- `<>1__state` +0x10
- `<>2__current` +0x18
- `<>4__this` +0x20
- `<www>5__2` +0x28（类型为 UnityEngine.WWW）

## LoadILRuntimeDll -> LoadFromBundle
- `LoadILRuntimeDll(Action)` RVA `0xF084A0`。
- 反汇编显示：保存传入 callback 到 `this+0x40`（对应 `mLoadFinishAction`）；调用 `LoadMetaDataForAotAssemblies()` RVA `0xF07DE4`；随后 tail-branch 到 `LoadFromBundle()` RVA `0xF08514`。
- 因此此入口明确先准备 AOT metadata，再进入 bundle 加载路径；本轮未看到该入口直接拼 HTTP URL。
- `LoadFromBundle()` RVA `0xF08514` 创建编译器生成回调 `<LoadFromBundle>b__15_0(string, UnityEngine.Object)`（RVA `0xF08E10`），并经对象虚表间接调用资源加载接口；返回对象写入 `this+0x48`，即 `dllLoader`。此处是 loader 对象，不是 DLL byte[]。
- 该方法通过多个 TypeInfo 静态字段取得参数，但仅凭当前指令尚不能安全恢复具体 bundle 名称/asset key；也不能仅凭函数名断定加载来源一定是 CDN。

## FinishLoadDynamicDLL / Start
- `FinishLoadDynamicDLL()` RVA `0xF08768`；回调为 `<FinishLoadDynamicDLL>b__18_0()` RVA `0xF09070`、`b__18_1()` RVA `0xF0915C`。
- `Start()` RVA `0xF08B58`；`InitRuntime()` RVA `0xF08B54`。
- 原生 `Main.OnILAssemblyLoadFinish()` RVA `0x10CB3F4` 已确认调用 `Singleton<ILRuntimeHelper>.get_Instance()` 和 `ILRuntimeHelper.Start()`。
- 目前不能仅凭函数名或 Start 的薄包装确认程序集已经完成 Assembly.Load、ILRuntime AppDomain 初始化或入口脚本调用；需继续跟踪 `FinishLoadDynamicDLL`、两个回调和 WWW 状态机的 MoveNext。

## 下载/HTTP路径判断
- `ILRuntimeHelper` 同时有 `httpClient` 字段和 `WWW` 协程状态机，说明类型设计中存在 HTTP/WWW 相关路径。
- 但当前已获得的片段不足以证明主加载路径必然走 HTTP，也不足以确认 URL、文件名、CDN 子目录或缓存位置。
- `ILName="ILProject"` 是已确认程序集逻辑名称，不等同于服务器端实际文件名/下载URL。
- 不从历史 CDN root 的 403 推断程序集不存在；不猜测或批量请求未证实路径。

## 下一轮
1. 反汇编 `<LoadDllCorroutine>d__14.MoveNext()`，确认 WWW URL、下载条件、失败重试和版本字段。
2. 反汇编 `<LoadFromBundle>b__15_0`，确认 DLL/PDB asset 名、loader回调和 byte[]/stream填充。
3. 反汇编 `FinishLoadDynamicDLL` 与两个回调，定位 Assembly.Load、ILRuntime AppDomain.LoadAssembly、InitRuntime 和完成回调。
4. 提取原生 ELF 中 `ILProject`、`.dll`、`.pdb`、bundle 相关字符串，和指令/静态字段对应。
5. 最终建立加载源优先级：bundle、WWW远端、缓存/回退；只有找到明确字符串和调用链后才写实际路径。

本轮未构建 APK、部署服务端、进行客户端登录或真机测试；认证与 ticket 安全约束不变。
