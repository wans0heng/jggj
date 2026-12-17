# 2026-12-17 自动选服继续：两份 ILProject 的符号交叉核对

## 本轮实际检查
对已修复 PE 头的两份程序集分别执行 UTF-16 字符串扫描：
- `script_lib_ILProject`
- `a9902510919229aa1a20578c3c96d037_ILProject`

两份程序集均同时命中以下字符串：
- `<UI_LoginPanel.OnClickEnterBtn>`
- `<UI_LoginPanel.OnRefreshSelectServer>`
- `<UI_LoginPanel.OnSelectMyServer>`
- `<UI_ChooseCharacter>.OnClickEnterBtn`
- `LoginPanel_OpenServerList`
- `LoginServer Show`
- `Request_ServerList` / `Recv_ServerList`
- `Request_MyServerList` / `Recv_MyServerList`
- `Request_RecommendServerList` / `Recv_RecommendServerList`
- `ServerList_SelectServer`
- `UI-LoginServerList.prefab`
- `serverLists`

## 本轮新增价值
确认热更新程序集不只有 UI 回调名称，还包含服务器列表请求/接收和选服事件命名：
1. 普通服务器列表：Request_ServerList / Recv_ServerList
2. 我的服务器列表：Request_MyServerList / Recv_MyServerList
3. 推荐服务器列表：Request_RecommendServerList / Recv_RecommendServerList
4. 区服点击选择：ServerList_SelectServer
5. 登录面板刷新当前选择：OnRefreshSelectServer

这将后续追踪范围缩小到服务器数据回包与 UI 选择回调之间的衔接，而不是继续盲目搜索网络连接层。

## 证据边界
以上均为程序集字符串表证据，只能证明符号/字符串存在，不能单独证明调用顺序或默认选服行为。尝试自行解析 CLI 元数据表时发现该程序集包含大量元数据表，当前临时解析器尚未正确覆盖所有表布局，因此未获得可靠 MethodDef token/RVA/IL body；不把临时解析结果当作事实。

## 下一步
- 对比两个 ILProject 的版本差异，确认是否为相同程序集的重复导出或不同构建。
- 解析 ILProject 的完整 CLI metadata tables（含所有前置表）后，再提取 MethodDef 与 IL body。
- 若 prefab 对象序列化数据可从 bundle 解出，检查 LoginServerList 的按钮/列表事件绑定。
- 最终仍以单服时复用原版选服回调为目标，多服保留人工选择；服务端 v0.5.15保持不变。

本轮没有修改客户端/服务端，没有生成 APK。
