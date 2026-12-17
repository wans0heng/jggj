# 2026-12-17 自动选服 UI 资源定位

## 新发现：区服 UI 资源已在客户端脚本包中
检查本地导出的 Unity TextAsset：
- `/mnt/data/netmod-analysis/unity-analysis/exports/script_lib_ILProject`
- 类型：PE32 / Mono .NET assembly，资源大小约 12.9 MB
- 来源：`script_lib.bundle` 内 TextAsset `ILProject`

对该程序集进行 Unicode/ASCII 字符串扫描，明确命中：
- `UI-LoginServer.prefab`
- `UI-LoginServerList.prefab`
- `<UI_LoginPanel.OnClickEnterBtn>`
- `<UI_ChooseCharacter>.OnClickEnterBtn`
- `<OnRefreshServerList>b__0`
- `<IsHaveSelect>b__0`
- `<CheckSelect>b__0`
- `defaultSelect2`

这比之前仅有 ServerDataMgr 原生类名更进一步：已锁定登录主面板和区服列表预制体名称，以及登录面板的 OnClickEnterBtn 编译生成方法名。当前还没有从 ILProject 反编译出完整方法体，因此不能声称已确认按钮具体调用链。

## 当前判断
用户截图“本机协议测试服”界面不选区服持续转圈，结合程序集字符串，下一步应聚焦：
1. `UI_LoginPanel.OnClickEnterBtn`：登录主面板进入按钮处理。
2. `UI-LoginServer.prefab` 与 `UI-LoginServerList.prefab`：确认区服展示/选择 UI 绑定。
3. `IsHaveSelect`、`CheckSelect`、`defaultSelect2`：区服选择校验/默认选择相关闭包。
4. 比较登录面板与区服列表的事件委托，确认是否必须经过区服列表的选择事件才设置 ServerDataMgr.curServerData。
5. 追踪区服点击回调最终是否执行 `Functions.Net.Connect(ip, port)`。

## 已确认的原生状态边界
- ServerDataMgr.curServerData offset 0x30。
- SetSelectServerData(ServerData) RVA 0xE7AB68，仅写入 this+0x30。
- IsHaveMyServer RVA 0xE7AB70 检查 MyServerDatas (offset 0x18) 的 Count 是否大于 0。
- Functions.Net.Connect 委托参数为 IP 和 port。
- 仅设置 curServerData 不等于发起 TCP 连接。

## 限制与下一步
当前环境没有可用的 ILSpy/monodis 命令行反编译器，尚未恢复 ILProject 的方法体。下一步需要用可用的 .NET 元数据/IL 解析方式提取：
- declaring type
- method body IL
- method token / RVA
- prefab event binding（若包含在资源中）
再把 OnClickEnterBtn、CheckSelect、defaultSelect2 与原生 Net.Connect/NetMod.Connect 关联。

没有修改服务端、没有生成客户端补丁、没有发布 APK。现有手动选择区服可用流程保持不变。
