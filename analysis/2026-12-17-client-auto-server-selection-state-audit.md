# 2026-12-17 客户端自动选服继续分析：ServerDataMgr 状态核验

## 本轮核验范围
基于本地原版 ARM64 IL2CPP dump 与 libil2cpp.so 反汇编：
- `/mnt/data/netmod-analysis/il2cpp/dump.cs`
- `/mnt/data/netmod-analysis/server-data-manager-selection.txt`
- `/mnt/data/netmod-analysis/netmod-connect-lifecycle.txt`
- `/mnt/data/netmod-analysis/tcpclient-connect-state-machine.txt`

## 已确认的原生行为

### ServerDataMgr
dump.cs 中 GOEGame.ServerDataMgr 的字段：
- Recommends：offset 0x10
- MyServerDatas：offset 0x18
- serverMap：offset 0x20
- loadPageList：offset 0x28
- curServerData：offset 0x30

方法 RVA：
- GetSelectServerData：0xE7A7C4
- SetSelectServerData(JsonData)：0xE7A7CC
- SetSelectServerJson(JsonData)：0xE7AB44
- SetSelectServerData(ServerData)：0xE7AB68
- IsHaveMyServer：0xE7AB70

反汇编核验：
- GetSelectServerData 直接读取 this+0x30。
- SetSelectServerData(JsonData) 调用 parseServerJson，再把返回对象写入 this+0x30。
- SetSelectServerJson(JsonData) 调用 parseServerJson，再把返回对象写入 this+0x30。
- SetSelectServerData(ServerData) 仅执行 `str x1, [x0, #0x30]` 后返回；它只赋值，不会发起网络连接，也不触发 UI 回调。
- IsHaveMyServer 读取 this+0x18 的 MyServerDatas；若列表非空则读取 List.Count，并返回 Count > 0。它检查的是“我的服务器列表”，不是 curServerData 是否已选中。

因此，“我的服务器列表为空”和“当前区服对象未设置”是不同状态，不能用 IsHaveMyServer 代替当前选服判定。

## 连接流程边界
已知：
- GOEGame.Functions.Net.Connect 的委托类型为 SafeAction<string,int>，参数为 IP 与端口。
- NetMod.Connect RVA 0x12CE18C。
- NetMod.onTcpClientConnected RVA 0x12CE70C。
- TCP 建连成功后 onTcpClientConnected 会根据 NetMod 状态判断是否触发 CSLogin。
- 仅调用 ServerDataMgr.SetSelectServerData 不足以进入 TCP 连接流程。

## 本轮尚未确认
当前 dump.cs 中没有直接命名为 ServerList/ServerSelect/EnterGame 的业务 UI 类型；现有搜索只定位到 ServerDataMgr 与通用网络回调。还没有拿到“进入游戏”按钮事件处理函数的完整调用链，也没有证据支持直接 patch Net.Connect 或绕过状态机。

## 下一步
1. 从 Unity AssetBundle/脚本资源中定位登录入口与区服选择 UI 预制体、事件绑定及按钮回调。
2. 追踪区服点击回调的 IL2CPP 方法/委托绑定，确认其是否同时设置 curServerData、更新 NetMod 状态并调用 Functions.Net.Connect。
3. 对比“未选择区服转圈”和“手动选择后可进入”的客户端日志/请求差异；优先寻找选服点击时触发的唯一动作。
4. 只有唯一有效测试服时才考虑自动调用原有选服回调；多服保留人工选择。
5. 不改动当前可手动进入的 v0.5.15 服务端；当前没有生成或发布客户端补丁。

## 结论
目前已证明 ServerDataMgr 的选中对象赋值与 TCP 连接是分离的；截图中的转圈不能仅凭当前证据归因于 curServerData 为空。下一关键目标是恢复区服 UI 按钮回调及其网络状态转换。
