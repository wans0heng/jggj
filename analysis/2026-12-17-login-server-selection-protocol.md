# 2026-12-17 客户端登录、选服、角色选择协议恢复

## 本轮结果

已从 UnityFS 的 `script_lib.bundle` 提取出未经过 UTF-8 重编码的原始 TextAsset，并修复 PE/CLR 头后用 ILSpy 成功生成大部分 ILProject 源码。可复现的完整反编译产物来自 Actions run `49944186086`，artifact `17065253225`。原始程序集 SHA-256：

`aecc4ac7d9ecc4a0855f0a12bc170d1b1a8a74918e96c6f60a4ade1d9f2e556f`

虽然 ILSpy 的整项目模式最后仍报告部分类型枚举时的 `Read out of bounds`，但已经生成了登录流程、登录消息、角色消息和选服 UI 等关键源码。本报告所列内容均来自这些生成源码和 APK 的 `global-metadata.dat` 字符串。

## 一、已确认的登录消息 ID

来自 `GOEGame.Message.MsgILDef`：

| 方向 | 消息 | ID |
|---|---|---:|
| C→S | CSLogin | 30101 |
| S→C | SCLogin | 30102 |
| C→S | CSAccountReconnect | 30103 |
| S→C | SCAccountReconnectResult | 30104 |
| S→C | SCSendQueueInfo | 30105 |
| C→S | CSCancelLoginLineUp | 30106 |
| C→S | CSCharacterQuery | 30201 |
| S→C | SCCharacterQuery | 30202 |
| C→S | CSCharacterCreate | 30203 |
| S→C | SCCharacterCreate | 30204 |
| C→S | CSCharacterDelete | 30205 |
| S→C | SCCharacterDelete | 30206 |
| C→S | CSCharacterLogin | 30207 |
| S→C | SCCharacterLogin | 30208 |
| S→C | SCInitRoleBaseData | 30209 |
| S→C | SCInitRoleDetailData | 30210 |
| S→C | SCKick | 30216 |

`MsgILParser` 的 switch 也将 30102、30104、30105、30202、30204、30206、30208 等 ID 映射到对应 SC 消息类型。

## 二、CSLogin（30101）字段结构

来自 `GOEGame.Message.CSLogin.WriteTo/MergeFrom`：

| Protobuf 字段号 | 字段 | 类型 |
|---:|---|---|
| 1 | snId | string |
| 2 | serverId | string |
| 3 | uid | string |
| 4 | token | string |
| 5 | version | string |
| 6 | os | string |
| 7 | serviceCode | string |
| 8 | mac | string |
| 9 | seed | int64 |
| 10 | deviceId | string |
| 11 | serviceId | string |
| 12 | ip | string |
| 13 | channelUid | string |
| 14 | deviceUuid | string |
| 15 | platform | string |
| 16 | mediaid | string |
| 17 | language | string |
| 18 | udid | string |
| 19 | deviceModel | string |
| 20 | deviceSys | string |
| 21 | deviceRam | string |
| 22 | platformOS | int32 |
| 23 | LOGIN_VIDEO_PATH | string（仅常量非空时写入） |

客户端 `LoginMod.OnCSLogin()` 当前反编译结果显示 SDK 分支条件为常量 `false`，实际走非 SDK 分支，先设置：
- `SnId = GameConfig.CHANNEL`
- `Uid = LoginMod.Account`
- `Token = PlayerPrefs["login.ticket"]`
- `DeviceId = ""`
- `ServiceId = GameConfig.SERVICE_ID`

随后统一设置：
- `Mac`：设备 MAC 为空则传空字符串
- `Version = GameConfig.VERSION_SHOW`
- `ServerId = selectedServer.id.ToString()`
- `Os = SystemInfo.operatingSystem`
- `Seed = DateTime.Now.Ticks`
- `ChannelUid = GetChannelUid()`
- `DeviceUuid = GetOrCreateDeviceId(SnId)`

最后发送 `Net.Send(CSLogin)` 并启动登录超时计时器。非 SDK 分支没有显式设置字段 7、12、15–22；字段 8、9、13、14 会由后续公共代码设置。字段 23 由消息类在常量非空时附加。

## 三、SCLogin（30102）响应

| Protobuf 字段号 | 字段 | 类型 |
|---:|---|---|
| 1 | resultCode | int32 |
| 2 | resultReason | string |
| 3 | banEndTime | int64 |
| 4 | serverTime | int64 |
| 5 | timeZone | int32 |

`LoginMod.OnSCLogin` 的行为：
- `resultCode == 0`：更新服务器时间，然后立即发送空消息 `CSCharacterQuery (30201)`。
- `resultCode == 35013`：关闭连接并显示维护提示。
- `resultCode == 35005`：清除选服状态、移除连接并返回登录 UI。
- `35009/35010` 且有封禁结束时间：显示带时间的服务器通知。
- 其他非零结果：显示服务器错误通知。

## 四、角色列表和角色登录

### CSCharacterQuery / SCCharacterQuery

- `CSCharacterQuery`：ID 30201，无字段，发送空 Protobuf body。
- `SCCharacterQuery`：ID 30202，字段 1 为 repeated `DCharacter`。

### DCharacter 字段

来自 `GOEGame.Message.DCharacter.WriteTo/MergeFrom`：

| 字段号 | 字段 | 类型 |
|---:|---|---|
| 1 | id | int64 |
| 2 | name | string |
| 3 | characterSn | int32 |
| 4 | profession | int32 |
| 5 | level | int32 |
| 6 | surviveTime | int64 |
| 7 | diy | DCharacterDiy message |
| 8 | combatPoint | int64 |
| 9 | equips | repeated int32 |
| 10 | exteriors | repeated DExterior |
| 11 | exteriorPrioritys | repeated DExteriorPrioriry |
| 12 | dressSelect | DDressSelect message |
| 14 | lastLoginTime | int64 |
| 15 | deleteOverTime | int64 |
| 19 | wearShowPriority | DWearShowPriority message |
| 20 | weaponRefineLv | int32 |
| 21 | backSkinSn | int32 |
| 22 | aureoleSn | int32 |
| 23 | magicTitleSn | int32 |
| 24 | aureoleWeaponSn | int32 |
| 25 | faceId | int32 |
| 26 | hairId | int32 |
| 27 | equipInfos | repeated DEquipInfo |
| 28 | fashionVisible | bool |

字段 13、16–18 在当前类的序列化实现中没有使用，不应自行补齐。

### CSCharacterLogin / SCCharacterLogin

- `CSCharacterLogin (30207)`：字段 1 `id`，int64，必填。
- `SCCharacterLogin (30208)`：
  - 字段 1 `result` int32（必填）
  - 字段 2 `banEndTime` int64
  - 字段 3 `serverTimeZone` int32

角色选择后 `LoginMod.OnCSCharacterLogin(id)` 先初始化红点模块和该角色 DB，再发送 `CSCharacterLogin`。角色列表响应到达后，客户端保存 `CharactersList`；若本地 `selectRoleId` 命中某角色，会将该角色移到列表首位。选择角色前还会调用 `getVersion`，并检查返回版本是否等于 `GameConfig.VERSION_SHOW`。

## 五、网关 HTTP 登录与选服 UI 流程

### 网关登录请求

`LoginMod.OnCSLoginGateway(uid, serviceId, token)`：
1. 调用 `PatchHost.ResetGatewayLogin()`。
2. 设置 `Account = uid`。
3. 调用 `GameConfig.GetLoginUrl(uid, serviceId, token)`。
4. 将原 URL 前缀 `https://lb.zxgl.net/game/login` 替换为 `http://127.0.0.1:19011/login`。
5. 用 `Main.LoadWebFile` 请求并回调 `OnSCLoginGateway`。

`OnSCLoginGateway` 解析 JSON 的 `ret`：
- `ret > 0`：按 103、104、35013 或通用错误处理。
- `ret <= 0`：设置 `IsLoginGW=true`，读取 `cdk` 写入 `GameConfig.cdkCallbackUrl`，读取 `token` 写入 PlayerPrefs 的 `login.ticket`，将完整 JSON 交给 `ServerDataMgr.SetSelectServerData(val)` 和 `PatchHost.GatewayLogin(json)`，最后显示服务器登录 UI；若有 `ts` 字段则读取。

因此，网关 JSON 成功响应至少明确涉及 `ret`、`cdk`、`token`，并可选 `ts`；服务器连接数据由 `SetSelectServerData(val)` 进一步读取，具体字段仍需追踪该 IL2CPP 类实现。

### 服务器列表 UI

`UI_LoginServerList`：
- 进入服务器列表时请求 `GetRoleList(uid, serviceId)`，响应读取 `ret`、`errMsg`、`roleList`、`serverNum`。
- 推荐服列表调用 `GetRecommendList(uid, serviceId)`，读取 `serverLists`。
- 选择服务器分页时调用 `GetServerListUrl(offset, pageSize, uid, serviceId)`，响应交给 `ServerDataMgr.ParseServerConfig`。
- `UIItem_ServerInfo` 点击服务器后调用 `SetSelectServerData(serverData)`，关闭列表并刷新选服 UI。
- `UI_LoginServer.OnClickEnterBtn` 要求已有选中服务器且用户协议已同意，然后调用 `OnCSGetServerMaintenanceInfo(serverData.id)`。

## 六、从 global-metadata.dat 确认的 HTTP URL 模板

以下是元数据字符串池中的原始模板（参数顺序按模板保留）：

- `getVersion?serviceId={1}&version={2}`
- `login?serviceId={1}&uid={2}&version={3}`
- `login?serviceId={1}&uid={2}&version={3}&token={4}`
- `getARecommendServer?serviceId={1}&uid={2}&version={3}`
- `roleList?serviceId={1}&uid={2}&version={3}`
- `serverMaintenanceInfo?serviceId={1}&serverId={2}&uid={3}&clientIp={4}`
- `recommendServerList?serviceId={1}&uid={2}&version={3}`
- `selectServerList?serviceId={1}&offset={2}&pageSize={3}&uid={4}&version={5}`

CDN 资源 URL 字符串：
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/version.json`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/recommend.json`
- `https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/servers-{2}.json`

APK `sjkwj/config.txt` 中当前本地测试配置的 `SERVER_LIST_HOST` 是 `http://127.0.0.1:8787/game/`。这与 LoginMod 中显式替换登录/维护/版本 URL 到 `127.0.0.1:19011` 是两个不同配置路径，不应混为一个端口。

## 七、当前尚未解决的关键点

1. `ServerDataMgr.SetSelectServerData(JsonData)`、`ParseRecommendConfig`、`ParseServerConfig` 是 IL2CPP/native 侧实现，尚未从 ILProject 源码中恢复。需要通过 ARM64 `libil2cpp.so` + `global-metadata.dat` 定位方法和字段，确认网关 JSON 里的 IP、端口、sid、name、status 等键。
2. `GameConfig` URL builder 也属于 native/IL2CPP 侧，当前 URL 模板已从 metadata 确认，但还需定位参数格式化实现，确认 base host、serviceId、uid、version 和 offset/pageSize 的实际拼接。
3. `PatchHost` 会异步加载 `ClientPatch.bytes` 并反射加载 `ClientPatch.PatchEntry.Initialize`；其扩展可以覆盖 `OnGatewayLogin`、`RewriteDirectoryUrl`、`PrepareCharacterQuery`、`ResolveCharacterSelection` 和 `Parse`。必须从 Unity 资源中继续找出 `ClientPatch.bytes`，因为它可能改变网关数据、HTTP URL 或角色列表处理。
4. 原生 TCP 消息头仍按已确认的 8 字节 framing：4 字节大端总长度 + 4 字节大端消息 ID + Protobuf body。当前已确认登录消息 ID 和 Protobuf 字段，尚未完成服务端实际响应数据的运行时验证。

## 八、后续任务

- 从 Unity 资源清单/所有 assets 中定位 `ClientPatch.bytes`，提取并反编译它。
- 用 Il2CppDumper 或 metadata/RVA 分析恢复 `ServerDataMgr`、`GameConfig` 的 native 方法。
- 把网关 JSON 的必要键、选服 HTTP 返回结构、选中服 IP/port 与 TCP connect 之间连起来。
- 根据已确认的协议生成可直接用于服务端的登录与选角消息定义，并对照运行时抓包验证。
- 保持本报告与原始导出 artifact 一起作为 GitHub 项目记录；不要猜测未恢复的字段名或消息 ID。


## 九、可复现源码产物

- 完整 ILProject 反编译产物：Actions run `49944186086`，artifact ID `17065253225`。
- 按类型逐个反编译的登录协议源码产物：Actions run `49945091938`，artifact ID `17066193400`。此轮对 `GOEGame.LoginMod`、`GOEGame.Message.MsgILDef`、`MsgILParser`、登录消息类型、`DCharacter`、选服 UI 和 `ILNetworkMod` 的逐类型反编译全部成功，目标文件的 ILSpy 日志均为空。
- 逐类型提取使用真实类型名，例如 `GOEGame.LoginMod`，而不是命名空间猜测 `GOEGame.Login`。
- 下一轮提取工作流 commit：`22b710dc9bec1ef9acce99fdb324ca9769590422`。


## 十、角色进入游戏阶段的后续消息

补充检查 `LoginMod` 的处理器后，确认角色登录成功后还不能只停在 `SCCharacterLogin`：

- `SCSendQueueInfo (30105)` 字段 1 `order` int32、字段 2 `queueLength` int32、字段 3 `minutes` int32。若 order<0 客户端关闭连接并显示服务器繁忙；否则打开排队 UI。
- `SCInitRoleBaseData (30209)`：
  - 1 `human`：DHuman message
  - 2 `serverOpenTime` int64
  - 3 `serverCurrTime` int64
  - 4 `serverTimeZone` int32
  - 5 `worldLevel` int32
  - 6 `centerServerWorldLevel` int32
  - 7 `downloadAward` int32
  - 8 `worldCreatureLevel` int32
  - 9 `centerWorldCreatureLevel` int32
  - 10 `resourceDownloadAward` repeated int32
  - 11 `payBackUrl` string
- `DHuman` 的主要字段：1 id int64、2 name string、3 characterSn int32、4 profession int32、5 level int32、6 magicInfo DMagicInfo、7 repeated DAura、8 createTime int64、9 dressSelect DDressSelect、11 hp float、12 mp float、13 xp float、14 repeated DIntKeyIntValue equips。
- `SCInitRoleDetailData (30210)` 含 relogin、gameFlag、equipComm、qigongInfo、unionLoginInfo、petBattleInfo、functionOpen、power、payInfo、redPoint、dressSelect、firstLogin、connectedCenterServer 等多个可选字段，序列化字段号范围最高到 66。具体字段号和类型应以该类的 WriteTo/MergeFrom 为准。

`LoginMod.OnSCInitRoleBaseData` 收到 30209 后会切换到游戏状态 5，初始化服务器时间和角色基础数据，并直接访问 `Human.Id/Name/Level`；因此实际响应必须包含 `human`，仅发空的 30209 不足以进入游戏。`LoginMod.OnSCInitRoleDetailData` 收到 30210 后会更新红点、帮会、充值、战力、首次登录等状态，并最终设置 `IsInitRole=true`。

所以当前可验证的完整关键顺序为：

1. HTTP 网关登录成功（JSON）。
2. 选择服务器，检查维护状态并请求版本。
3. TCP 发送 `CSLogin(30101)`。
4. 收到 `SCLogin(30102, resultCode=0)`。
5. 发送 `CSCharacterQuery(30201)`。
6. 收到 `SCCharacterQuery(30202, characters[])`。
7. 客户端选择角色，发送 `CSCharacterLogin(30207, id)`。
8. 服务端继续下发 `SCCharacterLogin(30208)` 及角色初始化消息 `SCInitRoleBaseData(30209)`、`SCInitRoleDetailData(30210)`；排队时可能先/期间下发 `SCSendQueueInfo(30105)`。

第 8 步中各初始化消息的先后与是否全部必发，仍需结合服务端运行时或抓包确认；上面是客户端注册和处理器所证明的消息集合，不把未验证的时序当成事实。


## 十一、角色选择阶段的 PatchHost 回调

进一步核对 `LoginMod.OnSCCharacterQuery` 与 `UI_ChooseCharacter.OnShow`：

- 收到 `SCCharacterQuery` 后，客户端先调用 `PatchHost.PrepareCharacterQuery(obj, selectRoleId)`。若扩展返回 true，客户端会把 `selectRoleId` 清零，随后继续使用消息对象里的角色列表。
- 客户端按本地 `selectRoleId` 搜索 `DCharacter.Id`，命中后把对应角色移动到 `CharactersList[0]`。
- 当前状态为登录态时，角色列表非空进入状态 3（选角）；空列表进入状态 4（创角）。
- `UI_ChooseCharacter.OnShow(param)` 在显示界面前调用 `PatchHost.CharacterSelection(param)`，扩展可改变初始选中角色索引。
- `LoadVersionByLogin(roleId)` 先访问 `getVersion`；若 JSON 解析失败，代码会继续发送 `CSCharacterLogin(roleId)`；若 ret>0 则显示错误并停止；若版本不一致则要求重启；否则发送 30207。

因此 `ClientPatch.bytes` 不只是可选的 URL 改写点：它还可能介入角色列表响应和角色选择默认项。要完整复现原客户端的角色选择行为，必须确认该资源是否存在、是否安装扩展，以及扩展是否覆盖这些回调。


## 十二、IL2CPP 原生元数据转储进展

ARM64 原生层的 Il2CppDumper 已成功完成解析（Actions run `49946086015` 的步骤 4 已成功）：
- Metadata Version：27，自动调整为 IL2CPP 27.1
- CodeRegistration：`0x323F3A8`
- MetadataRegistration：`0x3240820`
- 日志有 `WARNING: find JNI_OnLoad` 和 `ERROR: This file may be protected`，但随后继续完成 `Dumping`、`Generate struct`、`Generate dummy dll`。
- Dumper 原程序在输出完成后会调用 `Console.ReadKey`，无控制台时抛异常。工作流已加输出文件检查并对该后置退出码作容错，保留成功生成的 dump。

下一步从 `dump.cs` 精确定位 `ServerDataMgr`、`GameConfig`、`NetMod`、`TcpClient` 等类的方法 RVA，再把字段访问和 URL 构造逻辑对应到 ARM64 指令。


## 十三、ClientPatch.bytes 已在 APK Unity 资源中找到

对 APK 中全部候选 `.assets/.bundle/.bytes` 容器进行扫描后，找到名为 `ClientPatch` 的 TextAsset。原始脚本数据均以 PE/MZ 头 `4D 5A 90 00 03 00 00 00` 开始，说明它们是嵌入的 .NET 程序集，不是普通文本。有效候选如下：

| Bundle 文件 | 原始脚本大小 | SHA-256 |
|---|---:|---|
| `05916a93c4...b48fd1a74aacbbe4c878324f401cbbbe.bundle` | 266,752 | `55bc628ba1fc7b22d64e5346a83cdfd6b63eba1b95e44f5214d976ba35df254d` |
| `45e56708da93_cbbd2f810a608d3453c20a9ca1b77028.bundle` | 394,240 | `fc9fd32cb10817e2f0410971d4f4576dc44992a9569a068c56af21f8f2eb34ee` |
| `5fb91181da1b_6dcbb00251bec2309b893674dcfe0e03.bundle` | 348,160 | `37220fb8b0dd15fdba230d16f88d3c9c7dbe3c16d0b88186cf8c9ed06a39ac65` |
| `640b03386db8_bf2f5b107fa7ae2a130313315fed7ca1.bundle` | 393,728 | `30655febe9781b7bc0272d8617aa0641ffee2ae1440bd4642b478e74430bce3b` |
| `67ef0ec44e0a_67ddf38d16ad03643a0d58b5d1f5f8d7.bundle` | 387,584 | `17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559` |
| `803e501e6f47_patch_lib.bundle` | 395,264 | `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b` |
| `d855f7238381_5d6a376f57d42c8f0c156de04665f858.bundle` | 395,264 | `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b` |

最后两项 SHA-256 相同，是同一程序集的重复副本。至少存在六个不同版本/变体；不能在反编译前假设它们行为一致。特别是 `patch_lib.bundle` 已明确包含 395,264 字节的 ClientPatch 程序集。

本轮资源扫描 run：`49945312927`，artifact ID：`17066164799`。该 artifact 同时包含全部原始 extra 容器，体积约 1.75 GB；后续工作流已改为只上传扫描导出的 ClientPatch 原始 TextAsset 和报告，避免重复上传整个 APK 资源集。

## 下一步：反编译所有唯一 ClientPatch 变体

按 SHA-256 去重后，逐个反编译六个不同程序集，重点读取：
- `ClientPatch.PatchEntry.Initialize`
- `PatchHost.Install(PatchExtension)` 对应的具体扩展类型
- `OnGatewayLogin`
- `RewriteDirectoryUrl`
- `PrepareCharacterQuery`
- `ResolveCharacterSelection`
- `Parse`

这将决定网关 JSON 是否被改写、目录 URL 是否被替换、角色查询是否被伪造/过滤，以及是否注册了额外消息类型。


## 十四、ServerDataMgr 原生 JSON 字段已确认

Il2CppDumper 的 `dump.cs` 已定位 `GOEGame.ServerDataMgr` 和 `ServerData`。方法 RVA：

| 方法 | RVA |
|---|---:|
| `parseServerJson(JsonData)` | `0xE79200` |
| `parseServerData(JsonData)` | `0xE79670` |
| `ParseServerConfig(JsonData)` | `0xE797D0` |
| `ParseRecommendConfig(JsonData)` | `0xE79BA8` |
| `ParseMyServerConfig(JsonData)` | `0xE79DCC` |
| `GetSelectServerData()` | `0xE7A7C4` |
| `SetSelectServerData(JsonData)` | `0xE7A7CC` |
| `SetSelectServerJson(JsonData)` | `0xE7AB44` |

### ServerData 字段布局

| 字段 | 类型 | 对象偏移 |
|---|---|---:|
| id | int | 0x10 |
| name | string | 0x18 |
| ip | string | 0x20 |
| port | int | 0x28 |
| recommend | int | 0x2C |
| status | int | 0x30 |
| platform | string | 0x38 |
| whiteliststatus | int | 0x40 |
| maintenanceNotice | string | 0x48 |
| type | int | 0x50 |
| isDebug | bool | 0x54 |

### parseServerJson 使用的 JSON 键

ARM64 字符串字面量引用确认以下键：

- `sid` → `ServerData.id`
- `name` → `ServerData.name`
- `ip` → `ServerData.ip`
- `port` → `ServerData.port`
- `recommend` → `ServerData.recommend`
- `serverStatus` → 初始 `ServerData.status`
- `serverLoadStatus` → 当 `serverStatus >= 1` 时覆盖 `ServerData.status`
- `areaCode` → `ServerData.platform`
- `whitelistStatus` → `ServerData.whiteliststatus`
- `maintenanceNotice` → `ServerData.maintenanceNotice`
- `type` → `ServerData.type`
- `debug` → `ServerData.isDebug`

这与之前 CDN 推荐服 JSON 中出现的 `sid/ip/port/recommend/status` 相吻合，但这里确认了客户端真正读取的完整字段名；其中 `status` 与 `serverStatus/serverLoadStatus` 不是同一个键。

### SetSelectServerData(JsonData) 使用的网关 JSON 键

反汇编确认它读取：
- `lastLoginServerSId`：定位/复用最后登录服务器记录。
- `serverStatus`：更新选中服务器状态。
- `serverName`：更新选中服务器名称。
- `debug`：更新选中服务器的 debug 标记。
- `serverNum`：更新 `ServerDataMgr.MaxServerCount`。
- `result`：继续读取其内部的 `status`；当当前状态值达到相应条件时，内部 `result.status` 会覆盖选中服务器状态。

因此，网关响应不只是简单的 `ret/cdk/token`；`SetSelectServerData` 还要求处理 `lastLoginServerSId/serverStatus/serverName/debug/serverNum/result.status` 这组服务器选择数据。实际返回 JSON 是否所有键都必需，仍取决于客户端分支和 null 检查，不能把每个键都标记成必填。

### 服务器列表响应键

`ParseServerConfig` 的反汇编读取 `offset` 和 `serverLists`，当 `serverLists` 类型不正确时会走“服务器列表类型错误”异常分支。`ParseRecommendConfig` 同样使用 `serverLists`。分页接口应返回 `serverLists` 数组，而不是自行命名为 `servers`。


## 十五、GameConfig 的 base URL 与端口分流

IL2CPP dump 确认 `GameConfig.SERVER_LIST_HOST` 是所有 URL 模板的第 0 个参数（`{0}`）。对应的 native 方法 RVA：

- `GetVersionUrl()`：`0xF4B220`
- `GetLoginUrl(uid, serviceId, token)`：`0xF4B310`
- `GetRoleList(uid, serviceId)`：`0xF4B5E0`
- `GetRecommendList(uid, serviceId)`：`0xF4B76C`
- `GetARecommendServer(uid, serviceId)`：`0xF4B8F8`
- `GetServerListUrl(offset, pageSize, uid, serviceId)`：`0xF4BA84`
- `GetServerMaintenanceInfo(serviceId, serverId, uid)`：`0xF4BCB0`

`GetLoginUrl` 根据 token 是否为空，分别使用带 token / 不带 token 的模板。其余 URL 模板的参数顺序与 metadata 字符串一致。

`GetServerMaintenanceInfo` 的第四个模板参数 `clientIp` 并不是公开方法参数；ARM64 反汇编显示该方法内部调用本地 IP 获取函数（RVA `0x1892D9C`）并将结果加入格式化参数。

反编译源码还确认了客户端的 URL 分流：

| 请求 | 客户端处理 |
|---|---|
| 网关 `login` | `GameConfig.GetLoginUrl(...).Replace("https://lb.zxgl.net/game/login", "http://127.0.0.1:19011/login")` |
| 版本 `getVersion` | Replace 到 `http://127.0.0.1:19011/getVersion` |
| 维护 `serverMaintenanceInfo` | Replace 到 `http://127.0.0.1:19011/serverMaintenanceInfo` |
| 角色列表 `roleList` | `PatchHost.DirectoryUrl(GameConfig.GetRoleList(...))` |
| 推荐服 `recommendServerList` | `PatchHost.DirectoryUrl(GameConfig.GetRecommendList(...))` |
| 分页服务器列表 `selectServerList` | `PatchHost.DirectoryUrl(GameConfig.GetServerListUrl(...))` |
| 推荐服务器 `getARecommendServer` | `PatchHost.DirectoryUrl(GameConfig.GetARecommendServer(...))` |

因此，`127.0.0.1:19011` 是登录/版本/维护 API 的单独本地重写目标；`SERVER_LIST_HOST`（当前 config.txt 为 `127.0.0.1:8787/game/`）用于目录/选服 API，且还会经过 `PatchHost.DirectoryUrl`。这两个端口不能合并成一个接口服务。


## 十六、roleList API 的完整字段层级

`UI_LoginServerList.LoadMyServerCallback` 确认响应顶层：
- `ret`：非 0 时读取 `errMsg` 并显示错误。
- `roleList`：传入 `ServerDataMgr.ParseMyServerConfig`。
- `serverNum`：转换为整数并写入 `ServerDataMgr.MaxServerCount`。

ARM64 `ParseMyServerConfig` 进一步确认每个 `roleList[]` 项目包含嵌套 `role` 对象：

### `roleList[i].role` 内部键

| JSON 键 | MyServerData 字段 | 类型 |
|---|---|---|
| id | RoleId | int64 |
| accountId | AccountId | int64 |
| profession | Profession | int32 |
| name | ActorName | string |
| level | Level | int32 |
| headIcon | HeadId | int32 |
| isForbid | IsForbid | bool |
| lastLoginTime | LastLoginTime | int64 |
| forbidTime | ForbidTime | int64 |
| forbidReason | ForbidReason | string |

`HeadFrameId` 在该解析函数中没有看到赋值指令，不能假设 API 必须提供它。

### `roleList[i]` 外层服务器键

| JSON 键 | ServerData 字段 |
|---|---|
| serverId | id |
| serverName | name |
| serverIp | ip |
| serverPort | port |
| serverStatus | status（初始） |
| status | 在当前状态条件满足时覆盖 status |

因此角色列表接口实际需要的是 `roleList` 数组，每项的角色信息放在 `role` 子对象中；服务器连接信息则放在同一项的外层。客户端并不是从角色对象本身读取服务器 IP/端口。

`ParseServerConfig` 读取 `offset` 和 `serverLists`，并用 offset/10 计算页索引后把每项解析为 ServerData；`ParseRecommendConfig` 读取 `serverLists` 数组。


## 十七、便于对照服务端实现的 JSON 结构草图

以下只列客户端已读取的键；`...` 表示客户端可能还读取其他字段，不代表可以省略必需数据。

### 服务器分页列表（selectServerList）

```json
{
  "offset": 0,
  "serverLists": [
    {
      "sid": 1,
      "name": "服务器名称",
      "ip": "主机地址",
      "port": 18086,
      "recommend": 1,
      "serverStatus": 0,
      "serverLoadStatus": 0,
      "areaCode": "intl",
      "whitelistStatus": 0,
      "maintenanceNotice": "",
      "type": 0,
      "debug": false
    }
  ]
}
```

字段名称来自 `ServerDataMgr.parseServerJson` 的 JSON 字符串引用；其中 `serverLoadStatus` 仅在初始 `serverStatus >= 1` 时覆盖最终 status。

### 最近登录服务器 / 我的服务器（roleList）

```json
{
  "ret": 0,
  "errMsg": "",
  "serverNum": 1,
  "roleList": [
    {
      "role": {
        "id": 10001,
        "accountId": 20001,
        "profession": 1,
        "name": "角色名",
        "level": 1,
        "headIcon": 1,
        "isForbid": false,
        "lastLoginTime": 0,
        "forbidTime": 0,
        "forbidReason": ""
      },
      "serverId": 1,
      "serverName": "服务器名称",
      "serverIp": "主机地址",
      "serverPort": 18086,
      "serverStatus": 0,
      "status": 0
    }
  ]
}
```

### 网关登录成功响应（部分键）

```json
{
  "ret": 0,
  "cdk": "",
  "token": "",
  "ts": 0,
  "lastLoginServerSId": "1",
  "serverStatus": 0,
  "serverName": "服务器名称",
  "debug": false,
  "serverNum": 1,
  "result": {
    "status": 0
  }
}
```

这些是根据客户端读取路径拼出的结构示意，不是服务端实际抓包样本；字段是否可缺省仍要按各方法的 null 检查逐一验证。实际服务端返回的 IP/端口字段由服务器列表数据填充，不能把示意值照抄到生产配置。


## 十八、ClientPatch 实际加载和登录扩展行为已反编译

### Host 加载条件

`GOEGame.Patching.PatchHost` 源码确认：
- 资源名：`ClientPatch.bytes`
- 程序集名：`ClientPatch`
- 入口类型：`ClientPatch.PatchEntry`
- 入口方法：静态公开 `Initialize()`
- Host API 版本：18
- 加载超时：15 秒
- `PatchHost.Install` 要求扩展的 `ApiVersion == 18`，否则拒绝安装。

`patch_lib.bundle` 中找到的程序集 SHA-256 为 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`，其 `PatchEntry.Initialize` 创建并安装 `DiagnosticPatch`，`DiagnosticPatch.ApiVersion == 18)，与 Host 完全匹配。其他候选变体分别出现 API 17、11、9，不能直接视为当前 Host 会加载的版本。

### AccountDirectoryClient：网关 UID 如何传给目录接口

`DiagnosticPatch.OnGatewayLogin(json)` 调用 `AccountDirectoryClient.OnGatewayLogin`：
1. 清空旧 gatewayUID。
2. 解析网关 JSON。
3. 只有 `ret` 的字符串值为 `"0"` 且存在 `uid` 时，保存并 Trim 该 UID。
4. `RewriteDirectoryUrl(url)` 只在 URL 有 query 且包含 `uid=` 参数时处理；若原 uid 解码后为空，才把 gatewayUID URL-encode 后填进去。
5. 若 URL 中已有非空 uid，则原样返回，不覆盖。

因此当前兼容的网关 JSON 成功响应还应包含 `uid`。这是 PatchHost 的目录 URL 补全逻辑，不是 `CSLogin.uid` 字段的替代；两个 UID 传递路径要区分。

### CharacterSelectionClient：默认角色选择规则

- `PrepareQuery(message, roleID)` 只接受 `SCCharacterQuery`，保存原先选中的 roleID 并返回 true。
- 该 true 会使原始 `LoginMod.OnSCCharacterQuery` 把 selectRoleId 清零，避免基础逻辑先移动角色列表。
- `ResolveIndex(param)` 随后选择：
  1. 如果 param 已是有效列表索引，保留 param；
  2. 否则查找保存的 roleID，命中就返回该角色索引；
  3. 未命中则选未删除角色中 `LastLoginTime` 最大的一个；
  4. 没有可用角色时返回索引 0。
- 回调执行后会清空暂存的 selectedRoleID。

### ClientPatch 自带的登录后诊断消息

`DiagnosticPatch.OnRoleReady()` 在角色进入游戏场景后，如果当前状态为游戏态、已完成角色进入、HumanID>0、TCP 状态为 4 且 `Net.Send` 可用，会自动发送一次 `CSClientPatchTest (65001)`。发送间隔限制 6 秒，等待回复 10 秒；超时只记录日志，不会回滚角色登录。

`CSClientPatchTest (65001)`：

| 字段号 | 字段 | 类型 | 默认值 |
|---:|---|---|---|
| 1 | Sequence | int32 | 0 |
| 2 | Text | string | `"test"` |
| 3 | PatchVersion | string | `"1.7.1"` |

`SCClientPatchTest (65002)`：

| 字段号 | 字段 | 类型 |
|---:|---|---|
| 1 | Sequence | int32 |
| 2 | Text | string |
| 3 | ServerTime | int64 |

回复校验必须满足：Sequence 与请求一致、Text 为 `"test"`、ServerTime>0。服务端可回显 Sequence/Text，并填入正数服务器时间。该消息不是基础登录阶段的必需握手，但如果不响应，客户端会记录 `test reply timeout`。

### 其他扩展消息

当前兼容的 DiagnosticPatch 还在 `Parse` 中识别自定义服务端消息 ID：
`65011, 65021, 65031, 65041, 65051, 65061, 65071, 65081, 65091, 65101)，分别对应交易、药瓶、副本、宝箱、装备回收、市场、装备血炼、商店兑换、帮会通知、装备升级等模块状态；另有 65002 为上面的测试回复。它们是扩展功能消息，不应混进基础登录消息表。基础进入游戏只需优先处理自动发出的 65001/65002。


### 确认当前 ClientPatch 的 bundle 来源

`bundlemap.map.txt` 中有明确映射：

`patch_lib.bundle : 5d6a376f57d42c8f0c156de04665f858.bundle`

APK 中对应候选文件为 `d855f7238381_5d6a376f57d42c8f0c156de04665f858.bundle`，其中 ClientPatch 原始程序集 SHA-256 正是 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`。因此它不是仅凭名称猜测的候选，而是 bundlemap 明确标记的 `patch_lib.bundle` 资源，且程序集 API 18 与当前 PatchHost 匹配。

ClientPatch 反编译产物：Actions run `49946731206`，artifact ID `17066214615`。


## 十九、维护状态检查的实际响应结构

`LoginMod.OnCSGetServerMaintenanceInfo(serverId)` 在进入 TCP 登录前执行：
- 生成 `GameConfig.GetServerMaintenanceInfo(serviceId, serverId, Account)` URL。
- 将 `https://lb.zxgl.net/game/serverMaintenanceInfo` 替换为 `http://127.0.0.1:19011/serverMaintenanceInfo`。
- 再调用 `PatchHost.DirectoryUrl(url)`，因此 ClientPatch 的 gateway UID 补全逻辑也会应用于该请求。
- 请求成功后才继续 `getVersion` 检查。

响应 JSON：
- 顶层 `ret`：若大于 0，读取 `errMsg` 并显示。
- 顶层 `inWhiteList`：可选 bool，缺省按 false。
- 顶层 `serverInfo`：对象，客户端读取其中 `serverStatus` 和可选 `maintenanceNotice`。
- 若 `serverInfo.serverStatus == 0` 且 `inWhiteList == false`，显示维护通知并停止继续连接。
- 否则请求 `getVersion`，版本匹配后才会继续角色登录流程。

维护接口 URL 的 `clientIp={4}` 是 metadata 中的模板参数；当前 dump.cs 方法签名是 `GetServerMaintenanceInfo(int serviceId, int serverId, string uid)`，第四个模板值由 native 方法内部提供，具体来源尚需检查该方法反汇编。


### 端口重写的条件说明（重要修正）

前述 `Replace(..., "http://127.0.0.1:19011/...")` 是对完整官方 URL 前缀的字符串替换，不是无条件指定端口。只有当 `GameConfig.SERVER_LIST_HOST` 使生成 URL 以 `https://lb.zxgl.net/game/...` 开头时，才会改到 19011。

当前 `sjkwj/config.txt` 明确给出的值是：

`SERVER_LIST_HOST = http://127.0.0.1:8787/game/`

若运行时实际使用的仍是这个值，则上述 Replace 不会命中，login/getVersion/serverMaintenanceInfo 也会继续走 8787 的 `/game/` 路径；不能仅凭 Replace 源码就认定当前 APK 一定访问 19011。只有在 `SERVER_LIST_HOST` 被其他配置覆盖成官方域名时，才会转成 19011。

另外，当前兼容的 `AccountDirectoryClient.RewriteUrl` 只补齐空的 `uid` query 参数，不改 hostname 或 port。因此它不会把 8787 改成 19011。需要进一步检查启动时 config 加载/覆盖顺序，才能确定实际运行时 base URL。


### ParseConfig / ParseVersionConfig 对 SERVER_LIST_HOST 的影响

补充检查原生 `GameConfig.ParseConfig`（RVA `0xF49B74`）与 `ParseVersionConfig`（RVA `0xF4ABD8`）：
- `ParseConfig(configTxt)` 确实读取 `SERVER_LIST_HOST` 键并写入静态字段 `GameConfig.SERVER_LIST_HOST`（字段偏移 0x0）。
- `ParseVersionConfig(jsonStr)` 读取 `ret`、`version`、`updateUrl`；成功时更新 `VERSION_SHOW` 和 `UpdateUrl`，没有更新 `SERVER_LIST_HOST` 的指令。
- 因此就当前已提供的 `config.txt` 而言，`SERVER_LIST_HOST=http://127.0.0.1:8787/game/` 会作为 URL builder 的实际 base host 保留；`Replace("https://lb.zxgl.net/game/...", "http://127.0.0.1:19011/...")` 不会命中，除非其他启动路径在 ParseConfig 后另行改写该静态字段（目前尚未发现这种写入）。

这把端口结论收紧为：在当前配置未被其他代码覆盖的前提下，登录、版本、维护和目录 URL 都从 8787/game/ 起始；19011 只是官方域名配置下的条件替换目标，不能视为当前 APK 一定会访问的端口。


## 二十、网关选中服务器与 IP/端口填充的先后关系

`SetSelectServerData(JsonData)` 通过 `lastLoginServerSId` 调用 `GetServerData(id)`。若 map 中尚无该 ID，会创建一个 ServerData 占位对象，并填入 id、serverName、serverStatus、debug；该方法本身不从网关 JSON 填 IP/port。

随后 `ParseMyServerConfig(roleList)` 对每个角色项读取外层 `serverId`，再次调用 `GetServerData(serverId)`。如果之前由网关创建了相同 ID 的占位对象，就会复用该对象并填入：
- `serverName` → name
- `serverIp` → ip
- `serverPort` → port
- `serverStatus/status` → status

因此 `curServerData` 若指向同一个对象，也会随着 roleList 解析而得到 IP/port。若账号没有角色，则服务器列表 UI 走推荐服列表；`ParseRecommendConfig(serverLists)` 会把推荐列表里的服务器资料写入 ServerData map。

`UI_LoginServerList.OnShow` 首先请求 roleList；有我的服务器时显示 MyServerList，没有时切换到推荐服务器列表。用户选中某个 `UIItem_MyServer/UIItem_ServerInfo` 后，调用 `SetSelectServerData(serverData)`，确保当前选择引用的是含 IP/port 的完整对象。

这解释了为什么网关 JSON 里的 `lastLoginServerSId` 主要用于定位/创建选中服务器占位对象，而实际 TCP 连接地址来自 roleList 或 recommendServerList 的服务器条目。按正常 UI 流程，应该先加载/选择服务器资料，再点击进入；只靠网关 JSON 无法构造 TCP IP/port。


## 二十一、端到端客户端顺序（合并所有已恢复代码）

1. SDK/账号层拿到 uid、serviceId、token 后调用 `OnCSLoginGateway`，通过 HTTP 请求 `login`。
2. 网关成功 JSON 返回 `ret/cdk/token/uid` 等字段；客户端保存 ticket，`SetSelectServerData` 按 `lastLoginServerSId` 创建或复用 ServerData 占位对象，PatchHost 保存 gateway uid。
3. 显示 `UI_LoginServer`。打开服务器列表后，`UI_LoginServerList.OnShow` 请求 `roleList`；`ParseMyServerConfig` 把角色和服务器的 `serverIp/serverPort` 写入 ServerData。没有我的服务器时，UI 切换到推荐列表，`recommendServerList` 的 `serverLists` 也会填充 ServerData。选择某条服务器记录后更新 curServerData。
4. 点击进入后请求 `serverMaintenanceInfo`。若维护状态不允许且不在白名单，停止；否则请求 `getVersion`。版本不匹配则提示重启；匹配后调用 `ConnectToServer(serverData)`。
5. `ConnectToServer` 设置 debug 和连接超时，再执行 `Net.Connect(serverData.ip, serverData.port)`。
6. TCP 建连成功后发送 `CSLogin(30101)`；收到 `SCLogin(30102, resultCode=0)` 后立即发送空 `CSCharacterQuery(30201)`。
7. 收到 `SCCharacterQuery(30202)` 后由 PatchHost/CharacterSelectionClient 处理默认角色索引；用户确认角色时，再次请求 `getVersion`。
8. 版本通过后发送 `CSCharacterLogin(30207, id)`；收到成功 `SCCharacterLogin(30208)` 后，服务端还需下发角色基础/详细初始化消息 `SCInitRoleBaseData(30209)`、`SCInitRoleDetailData(30210)`。
9. 角色进入游戏态后，当前 ClientPatch 会自动发送一次 `CSClientPatchTest(65001)`；建议服务端回 `SCClientPatchTest(65002)`，回显 sequence/text 并填正数 serverTime。

这是客户端代码所证明的正常链路。第 8 步 30209/30210 的精确到达顺序仍需运行时抓包或服务端代码确认；第 9 步是当前 API 18 ClientPatch 的附加诊断，不属于基础协议的登录握手。


## 二十二、角色初始化消息的最小客户端要求

对 `HeroMod.InitRoleBaseData` 和 Protobuf `IsInitialized` 进一步检查：

### SCInitRoleBaseData (30209)

- `SCInitRoleBaseData.IsInitialized` 只检查：若存在 Human，则 `Human.IsInitialized` 必须为 true。
- `DHuman.IsInitialized` 只检查：若存在 MagicInfo，则 `MagicInfo.IsInitialized` 必须为 true。
- 但 `LoginMod.OnSCInitRoleBaseData` 在处理过程中无条件读取 `Human.Id`、`Human.Name`、`Human.Level` 并写入 PlatformSDK，因此实际响应必须包含 Human，且至少提供：
  - field 1 `id` int64
  - field 2 `name` string
  - field 5 `level` int32
- 为让角色模型/职业配置正常初始化，还应提供有效的：
  - field 3 `characterSn` int32（客户端用它查 `ConfCharacter`）
  - field 4 `profession` int32（客户端用它查 `ConfTransJob`）
- 基础时间字段：
  - field 2 `serverOpenTime` int64
  - field 3 `serverCurrTime` int64
  - field 4 `serverTimeZone` int32
  由 LoginMod 直接传给 `ServerTimeMod.InitServerTime`。

### SCInitRoleDetailData (30210)

- `SCInitRoleDetailData.IsInitialized` 只遍历并检查 `bag`（field 1）和 `useInfo`（field 4）中每个嵌套对象的 IsInitialized；没有任何标量 required 字段。
- LoginMod 的处理器即使在这些可选字段缺省时，也会继续设置 `IsInitRole=true`。它无条件读取 `Power`（field 19，缺省 0）和 `FirstLogin`（field 37，缺省 false）；其他 RedPoint、UnionLoginInfo、PayInfo、FirstRecharge、ConnectedCenterServer 等均有 Has 检查。
- 因此从“让 LoginMod 的 30210 handler 通过并置 IsInitRole=true”这个窄目标看，空的 SCInitRoleDetailData 在 protobuf 初始化检查层面可通过；但游戏功能模块可能依赖其可选字段，空包不等于完整游戏数据。

### 角色初始化后的额外客户端请求

收到 30210 后，若 `GameSDK.Rid` 非空，客户端会发送 `CSResetRegistrationId (30231)`，字段 1 `RegistrationId` string。该请求用于上传 JPush Registration ID，不是角色登录成功的前置条件。


## 二十三、ARM64 InitAllMsgType 原生追踪进度（2026-12-17）

- 原始 APK 的 Il2CppDumper 输出再次确认 GOEGame.TcpClient.InitAllMsgType(FieldInfo[] fields, List<string> ignoreOutputType) 位于 RVA 0xFAAA9C；同一类型字段还确认了 msgTypeMap、ignoreMsgId、mReceivePackageIL 等运行时结构。
- 首次追踪工作流成功完成了原始 ARM64 库和 metadata 提取，但 RVA 提取脚本使用了错误的正则转义，产物中的反汇编文件只有错误提示，不能作为反汇编结论。
- 已修正 .github/workflows/trace-client-initallmsgtype.yml 的正则，修复提交：2f2f544639e537415b58af19cc03a4c90ad88a70。新的 Actions run 49950618593 已启动；当前状态为下载原始客户端归档，尚未产出新的反汇编结果。
- 因此目前可以确认函数 RVA，但尚未从这次原生反汇编验证完整反射注册逻辑，也尚未由该函数产出新的消息 ID / 类型映射。此前已知的登录消息 ID 仍按既有证据记录，不能把本次未生成的反汇编当作二次验证。


## 二十四、InitAllMsgType 原生 ARM64 反汇编确认（2026-12-17）

修复 RVA 提取正则后，Actions run 49950618593 成功生成反汇编 artifact 17069961919。该 artifact 中 `initallmsgtype-disassembly.txt` 包含真实方法入口 0xFAAA9C，方法范围约到 0xFAAC9C；不再是先前错误的空反汇编。

结合原生指令与 Il2CppDumper 字段布局，可确认：
- `TcpClient` 实例字段 `msgTypeMap` 位于 +0x10，类型 `Dictionary<int,string>`；`ignoreMsgId` 位于 +0x18，类型 `HashSet<int>`。
- 参数 x1 是 `FieldInfo[] fields`，参数 x2 是 `List<string> ignoreOutputType`；函数遍历字段数组。
- 对每个字段调用反射取值，并检查其字段类型是否为 `Int32`；非 Int32 字段不会作为消息 ID 注册。
- 将静态 Int32 值作为消息 ID；值为 -1 的字段跳过，已经存在于 `msgTypeMap` 的重复 ID 不再添加。
- 对有效字段，取得字段名并写入 `msgTypeMap`，即注册关系是 `消息 ID -> 静态 Int32 字段名`。
- 若字段名命中 `ignoreOutputType` 列表，则对应 ID 会加入 `ignoreMsgId`。因此该参数实际是按消息字段名配置“忽略输出/日志”的 ID 列表，而不是改变消息解析类型的白名单。

该原生函数负责注册 ID 到名称的映射，不会从 `InitAllMsgType` 本身生成 Protobuf 类型或字段定义。实际 Protobuf 解析由独立消息解析器处理；因此这次反汇编确认了注册算法，但没有凭空增加新的消息 ID，也不能代替恢复 ILProject 中的消息定义与 Parser switch。

Artifact：original-arm64-initallmsgtype-trace（ID 17069961919）；修复脚本提交：2f2f544639e537415b58af19cc03a4c90ad88a70。


## 二十五、脚本消息目录覆盖与角色握手字段复核（2026-12-17）

从已恢复的 `GOEGame.Message/MsgILDef.cs` 与 `MsgILParser.cs` 逐项统计：
- `MsgILDef` 共 1,561 个 `public const int` 消息常量，其中 681 个 CS、880 个 SC。
- `MsgILParser` 有 879 个 `case ID -> new SCMessage()` 分支；879 个分支均能在 MsgILDef 中找到相同 ID/名称。
- 唯一未出现在 MsgILParser switch 的 SC 常量为 `SCClientPatchTest=65002`；该消息由当前 API 18 ClientPatch 的自定义消息解析路径处理。
- 因此基础脚本解析器实际覆盖 879/880 个 SC 消息常量。这个统计来自完整反编译文件的逐项正则核对，不表示所有消息均已逐个完成字段审计。

登录握手消息复核：
- `CSCharacterLogin=30207`：field 1 `id` int64；`IsInitialized` 要求 `hasId=true`，故客户端发送端必须设置角色 ID。
- `SCCharacterLogin=30208`：field 1 `result` int32 为唯一 required 字段；field 2 `banEndTime` int64、field 3 `serverTimeZone` int32 可选。
- `SCCharacterQuery=30202`：重复 field 1 `characters`，元素类型 `DCharacter`；外层 `IsInitialized` 始终 true，空列表在 Protobuf 层可解析，但不能据此认定 UI 会允许空角色直接进入。
- `DCharacter` 本身 `IsInitialized` 始终 true；可选字段中，field 1 `id` int64、field 2 `name` string、field 3 `characterSn` int32、field 4 `profession` int32、field 5 `level` int32、field 14 `lastLoginTime` int64 是角色列表/选择流程最值得优先提供的字段。其余字段包括外观、装备、战力、删除倒计时等。

这次字段复核进一步明确了最小握手请求/响应的序列化约束；但角色列表页面的完整 UI 依赖与创建角色流程仍需继续检查。


## 二十六、实际 CSLogin 填充方式与首次创角分支（2026-12-17）

从 LoginMod.OnCSLogin 的反编译源码确认，SDK 分支在当前程序集里是字面常量 `false`，实际执行的是非 SDK 登录分支：
- `CSLogin.snId = GameConfig.CHANNEL`。
- `uid = LoginMod.Account`（由网关登录调用时传入的 uid）。
- `token = PlayerPrefs["login.ticket"]`（由成功的 HTTP login JSON 的 `token` 字段写入）。
- `deviceId = ""`，`serviceId = GameConfig.SERVICE_ID`。
- 分支外继续填充 `mac`（无 MAC 时空字符串）、`version = VERSION_SHOW`、`serverId = 当前选择区服 id 字符串`、`os = SystemInfo.operatingSystem`、`seed = DateTime.Now.Ticks`、`channelUid = GetChannelUid()`（反射读取 PlatformSDK.qdUid，取不到为空）、`deviceUuid = GetOrCreateDeviceId(snId)`（持久化生成的设备标识）。
- 该非 SDK 分支没有设置 SDK 专用的 udid/platform/platformOS/mediaid/language/deviceModel/deviceSys/deviceRam/ip/serviceCode 等字段。CSLogin 的消息字段均可选；上述字段才是当前代码路径实际发送的重点。

HTTP 网关成功响应的客户端消费逻辑也已确认：`ret <= 0` 时设置 `IsLoginGW=true`；`cdk` 写入 `GameConfig.cdkCallbackUrl`；`token` 写入 PlayerPrefs `login.ticket`（缺失则空字符串）；整个 JSON 交给 `ServerDataMgr.SetSelectServerData` 和 `PatchHost.GatewayLogin`；随后显示服务器登录 UI。这里并没有在 LoginMod 里直接强制读取 uid 字段，uid 由调用时传入的 Account 保存；ClientPatch 的 GatewayLogin 另行读取成功响应中的 uid 用于 URL 补齐。

首次登录/无角色分支：`OnSCCharacterQuery` 将 `characters` 缺失视为空列表；当前登录态下列表 Count>0 进入 States 3（选角），Count==0 进入 States 4（创角）。因此如果要支持新账号，服务端不能只做角色查询和角色登录，还必须支持创角：
- `CSCharacterCreate=30203` 字段：1 name string、2 characterSn int32、3 characterDiy message、4 faceId int32、5 hairId int32；客户端构造请求时都会赋值这些属性。
- `SCCharacterCreate=30204`：field 1 result int32 是 required；field 2 character 为 DCharacter。客户端 `result != 0` 显示错误；`result == 0` 时会立即访问 `Character.Id`、`Character.Name`、`Character.Level`，把角色加入本地列表并调用 `LoadVersionByLogin(Character.Id)`。因此成功响应必须携带可用的 Character 对象，至少含 id/name/level，且应含有效 characterSn/profession 以便后续选角模型初始化。
- `SCCharacterQuery=30202` 返回空列表会进入创角界面，不会直接进游戏；返回一个或多个 DCharacter 才会进入选角界面。

该发现补足了首次账号登录路径：服务端若不预置角色，就必须实现 30203/30204 创角握手；只支持已有角色账号不能覆盖首次登录用户。


### 角色登录成功码再确认

`LoginMod.OnSCCharacterLogin` 的实际分支是 `if (Result <= 0) return;`，只有 Result>0 才按封禁/异常错误码处理。因此 `SCCharacterLogin(30208)` 的正常成功响应应为 `result=0`；该 handler 本身不会在 result=0 时启动场景，而是等待后续 `SCInitRoleBaseData(30209)` 和 `SCInitRoleDetailData(30210)`。其中 30209 handler 进入游戏态（States 5）并初始化角色基础数据；30210 handler 最后设置 `LoginMod.IsInitRole=true`。这进一步确认 30209/30210 才是进入游戏的初始化关键消息。


## 二十七、Actions run 23 复核：ClientPatch 变体差异与原生选服证据（2026-12-17）

Actions run `49959182365` 已完成，job `153989905601` 所有步骤成功；artifact `17071659923`（`original-client-gateway-protocol-flow`，52,859,993 bytes）已下载并逐项检查。该轮包括 ARM64 选服/URL 构造反汇编、Unity 资源 ClientPatch 扫描、六个唯一程序集的定向 ILSpy 反编译，以及 PatchEntry/扩展实现提取。

### ClientPatch 六个唯一程序集的登录钩子审计

按 SHA-256 去重后，发现六个唯一 ClientPatch 程序集。六个均有对应的 DiagnosticPatch 提取结果，其中五个版本明确实现以下登录/选角扩展：
- `OnGatewayLogin(json)` → `AccountDirectoryClient.OnGatewayLogin(json)`
- `RewriteDirectoryUrl(url)` → `AccountDirectoryClient.RewriteUrl(url)`
- `PrepareCharacterQuery(message, selectedRoleID)` → `CharacterSelectionClient.PrepareQuery(...)`
- `ResolveCharacterSelection(param)` → `CharacterSelectionClient.ResolveIndex(...)`

第六个变体（SHA-256 `55bc628ba1fc7b22d64e5346a83cdfd6b63eba1b95e44f5214d976ba35df254d`）的定向反编译中，DiagnosticPatch 只提取到自定义 `Parse` 实现，没有上述四个登录/选角钩子。其余五个登录钩子变体 SHA-256：
- `17893e0dca179e5e27876805f1e8958046ecbc20b6e34b1b000b260e52624559`
- `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`
- `30655febe9781b7bc0272d8617aa0641ffee2ae1440bd4642b478e74430bce3b`
- `37220fb8b0dd15fdba230d16f88d3c9c7dbe3c16d0b88186cf8c9ed06a39ac65`
- `fc9fd32cb10817e2f0410971d4f4576dc44992a9569a068c56af21f8f2eb34ee`

差异边界：五个实现登录钩子的变体并非完全相同；例如部分 DiagnosticPatch.ResetGatewayLogin 还会重置 AutoBattleTargetGuard、LegacyDamageClient、TaskItemClient 等额外模块。当前证据只能确认这些程序集变体存在以及各自提取到的钩子，尚未确认客户端运行时究竟从哪个 bundle 选中/加载哪一份。因此服务端最小登录流程不应依赖某个特定 Patch 变体才成立；但若复刻原客户端目录 UID 补齐和选角默认项行为，仍需确定运行时实际加载版本。

### 原生选服和 URL 构造材料复核

artifact 同时包含 `server-data-manager-selection.txt`（ARM64 原生反汇编，覆盖 `0xE79200–0xE7ABxx` 相关方法）和 `gameconfig-api-url-builders.txt`（覆盖 `0xF4B220–0xF4C0xx`）。与本报告第十四、十五节的恢复结果交叉核对一致：
- ServerData 的字段布局仍为 id/name/ip/port/recommend/status/platform/whiteliststatus/maintenanceNotice/type/isDebug；选服 JSON 使用 `sid/name/ip/port/recommend/serverStatus/serverLoadStatus/areaCode/whitelistStatus/maintenanceNotice/type/debug`。
- 网关 JSON 的 ServerDataMgr 分支读取 `lastLoginServerSId/serverStatus/serverName/debug/serverNum/result.status`；这些键是否必需取决于具体分支和空值检查，不能全部标记为必填。
- 分页服务器列表及推荐服配置读取 `serverLists`，并非自行定义的 `servers`。
- GameConfig 的目录请求 URL 由 `SERVER_LIST_HOST` 与 metadata 中的模板拼接；登录、角色列表、推荐列表、分页选服、维护查询分别对应本报告第十五节所列 RVA。维护查询内部还会获取本机 IP 作为 `clientIp` 参数。

本轮没有恢复新的 TCP 消息 ID，也没有运行时登录抓包；现有 30101/30102、30201/30202、30207/30208、30209/30210 定义保持不变。下一项最有价值的工作是追踪 Unity 资源加载逻辑，确认六个 ClientPatch 变体的实际选择条件，并把网关返回的选服数据一路追到 NetMod.Connect(ip, port) 的参数来源。


## 二十八、当前 APK 的 ClientPatch 运行时映射确认与 TCP Connect 参数入口（2026-12-17）

本轮直接核对 run 23 artifact 中的 `runtime-payloads/bundlemap.map.txt`、`runtime-payloads/asset-candidate-manifest.json` 和 `clientpatch-scan/clientpatch-candidates.json`，把当前运行资源与六个候选程序集关联起来：

- bundle map 原文包含 `patch_lib.bundle:5d6a376f57d42c8f0c156de04665f858.bundle:260491:0`。
- APK 资源清单确认 `assets/patch_lib.bundle` 与 `assets/5d6a376f57d42c8f0c156de04665f858.bundle` 的文件 SHA-256 相同，均为 `9c010bec1c64d0f168e4d12ea11e379cdfbdd12d9f1153e88d7843516bbcc5ba`，大小 260,491 bytes。
- 两个容器中的 `ClientPatch` TextAsset 原始脚本 SHA-256 均为 `17b1635fb6faf655ec9fc9bda1b4c44fbdc4e84724b639c3624336d4a35bb19b`，大小 395,264 bytes。
- 这份程序集反编译出的 `PatchEntry.Initialize` 会安装 `DiagnosticPatch`；其实现包含 `OnGatewayLogin`、`RewriteDirectoryUrl`、`PrepareCharacterQuery`、`ResolveCharacterSelection`，与此前确认的 UID 缓存和角色选择逻辑一致。

因此，当前 APK 的 bundle map 明确指向的 patch_lib 资源对应 SHA 为 `17b1635f…bb19b` 的 ClientPatch 变体；其他五个变体属于扫描到的候选资源，不能再视为当前 patch_lib 映射目标。这个结论确认的是资源映射目标，不等同于设备运行时已完成加载/执行验证。

### TCP Connect 参数入口

从 `dump.cs` 确认 `GOEGame.NetMod.Connect(string ip, int port)` RVA 为 `0x12CE18C`，它把两个参数交给 `GOEGame.TcpClient.Connect(string ip, int port)`（RVA `0xFACC74`）。在 ARM64 入口处：
- x0 为 TcpClient 实例；
- x1 为 ip 字符串；
- w2 为 port；
- 函数将 ip 引用写入 TcpClient 对象偏移 `0x90`，port 写入偏移 `0x98`，随后启动连接状态处理和异步连接流程。

结合 `ServerData` 布局（ip 偏移 `0x20`、port 偏移 `0x28`），已确认客户端 TCP 连接最终使用的参数形态就是选中服务器对象的 IP 字符串和端口整数。不过 `LoginMod` 的 ILProject 调用点没有在本轮产物中恢复，故尚不能声称已从源代码层证明具体调用处读取这两个字段；下一轮将专门反汇编 NetMod.Connect、连接成功/失败回调，并继续追踪调用桥接与选服状态切换。

本轮没有新增登录消息 ID，也没有运行时连接/登录抓包。服务端仍需提供与当前选服返回数据一致的 ip/port，并实现此前确认的 TCP 握手消息。


## 二十九、Actions run 24：NetMod TCP 连接回调与 PatchEntry 入口复核（2026-12-17）

Actions run `49960165120`（run number 24）已成功完成，job `153993185968` 全部步骤成功；artifact `17073177380`（`original-client-gateway-protocol-flow`，52,873,004 bytes，SHA-256 `591d55357e38e1fc3b721d139c95c0fd452fcb4435e61cc45d4100988c6eb57f`）已下载并检查。本轮新增可读文件包括 `netmod-connect-lifecycle.txt`、`server-data-manager-selection.txt` 和六份 PatchEntry 定向反编译源码。

### PatchEntry 实际入口

六个唯一 ClientPatch 程序集的 `PatchEntry.Initialize()` 反编译结果一致：均调用 `PatchHost.Install(new DiagnosticPatch())`。这证明每个候选程序集都以 DiagnosticPatch 作为安装入口；结合第二十八节已确认当前 bundle map 指向 SHA-256 `17b1635f…bb19b` 的变体，当前资源映射目标也具有该安装入口。但这仍是静态程序集证据，不代表设备运行时已验证 PatchHost 成功加载并执行。

### TCP Connect 与连接成功回调

本轮 ARM64 反汇编复核了以下链路：

- `NetMod.Connect(string ip, int port)` RVA `0x12CE18C` 从 NetMod 实例偏移 `0x18` 取出 TcpClient 实例，然后将原始参数继续交给 `TcpClient.Connect(string ip, int port)` RVA `0xFACC74`；该包装层没有改写 ip/port。
- `TcpClient.Connect` 入口按 AArch64 调用约定接收 x1=ip 字符串、w2=port，并将其分别保存到 TcpClient 对象偏移 `0x90`、`0x98`，随后进入连接状态/异步连接处理。此项与第二十八节的 ServerData ip/port 字段布局相互吻合。
- `NetMod.onTcpClientConnected()` RVA `0x12CE70C` 会先清零 NetMod 的重连计数，然后根据当前状态值选择两个回调槽位之一（对象偏移 `0x18` 或 `0x20`）并调用对应委托。由此确认连接成功后存在状态相关的回调分发；但本轮反汇编没有直接证明该委托的具体订阅者就是 `LoginMod.OnCSLogin`，也没有在该方法内看到直接构造/发送 `CSLogin(30101)` 的指令。
- `NetMod.onTcpClientConnectFailed()` RVA `0x12CE798` 是独立失败回调，包含重连计数/延迟处理路径；它不能作为成功登录的证据。

### 当前结论与未闭合点

目前可确认：选服对象提供 ip/port → `NetMod.Connect(ip, port)` 原样转交 → `TcpClient.Connect` 保存参数并启动连接 → 成功回调按状态分发委托。尚未闭合的关键一跳是：哪个委托订阅者在何种状态下调用 `LoginMod.OnCSLogin` 并发送 `CSLogin(30101)`。本轮没有新增核心消息 ID，也没有运行时 TCP 抓包或真实登录验证。

下一轮应继续追踪 `NetMod.Init` 中成功/失败委托的绑定对象、登录模块对连接事件的订阅，以及选服确认后触发 `NetMod.Connect` 的上游调用点；目标是把上述状态分发具体映射到 `CSLogin(30101)`，而不是仅凭方法名称推断。


## 三十、run 24 产物审计：ILProject 反编译步骤的脚本缺陷与修复（2026-12-17）

对 run 24 artifact 的完整文件清单复核后，发现该轮虽然成功上传了 ClientPatch 反编译源码，但没有生成 `ilproject-decompiled` 目录。其 `ilproject-pe-repaired/repair-manifest.json` 将两份原始 ILProject（`script_lib_ILProject` 与 `a9902510919229aa1a20578c3c96d037_ILProject`）标记为 `ambiguous-PE-signature`，并返回空命中列表。

进一步直接检查 artifact 中的原始字节，确认两份文件均为有效 PE 布局：DOS 头的 `e_lfanew=0x80`，且 `0x80` 处确实是 `PE 00 00`；CLR metadata 签名 `BSJB` 也存在。失败原因不是 ILProject 文件损坏，而是 workflow Python 脚本把 PE 签名比较写成了匹配字面反斜杠的 `b"PE\\\\0\\\\0"`，而不是 Python 空字节转义 `b"PE\\0\\0"`，导致合法签名被误判。

已修复 workflow `.github/workflows/trace-client-gateway-protocol.yml` 中两处 PE 签名比较，并提交 commit `b592bf3623f7880dfb14596006d20b5444b9b2b2`；随后重新 fetch 回读，确认两处比较均已变为正确的 `b"PE\\0\\0"`。该提交会触发下一轮 Actions，目标是重新生成 ILProject 定向反编译结果，从而追踪 LoginMod 与 NetMod 的连接事件订阅。修复提交本身不代表 ILProject 已成功反编译，必须等下一轮 artifact 验证。


## 三十一、run 25：NetMod 初始化时绑定 TcpClient 成功/失败委托（2026-12-17）

对 run 25 的 `netmod-connect-lifecycle.txt` 与 `login-connect-callchain-index.txt` 做了二次核对，补充确认：

- `TcpClient` 有两个 Action 属性：`OnSocketConnect`（对象偏移 `0x78`）和 `OnSocketConnectFailed`（偏移 `0x80`）；`SessionIndex` 位于 `0x88`，`mIP` 位于 `0x90`，`mPort` 位于 `0x98`。
- `NetMod.Init()`（RVA `0x12CD8C8`）在初始化过程中构造委托对象，并分别写入 TcpClient 的 `0x78` 和 `0x80` 两个回调槽位。这证明成功/失败回调不是临时查找，而是在 NetMod 初始化阶段绑定到 TcpClient。
- `TcpClient.NetStatus` 枚举值已从 dump.cs 确认：None=0、Connect=1、ConnectTimeout=2、Connected=3、Network=4、Close=5、Exception=6、ErrorBeginConnect=7、ErrorEndConnect=8、ErrorBeginRead=9、ErrorEndRead=10、ErrorBeginWrite=11、ErrorEndWrite=12。
- `NetMod.onTcpClientConnected()`（RVA `0x12CE70C`）读取当前 NetMod 状态，并在两组回调字段（偏移 `0x18` / `0x20`）中选择一个执行；这两个字段属于 NetMod 的状态回调分发槽，不是 TcpClient 的 Action 属性本身。

本轮静态证据仍未解析出 `NetMod.Init` 构造的两个委托各自指向的具体方法名，也未直接证明成功回调最终发送 `CSLogin(30101)`。因此仍需通过修复后的 ILProject 定向反编译，或对委托构造时加载的 MethodInfo 指针做元数据映射，确认具体订阅者与登录发送点。


## 三十二、run 25：回调目标方法的 MethodInfo 元数据地址已定位（2026-12-17）

本轮重新解析 run 25 artifact 内的 `il2cpp/script.json`，核对 `ScriptMetadataMethod` 表。该表为 NetMod 两个回调方法提供了可直接用于 ARM64 静态数据交叉引用的 MethodInfo 元数据地址：

- `Method$GOEGame.NetMod.onTcpClientConnectFailed()`：MethodInfo 地址 `0x3372FF8`，对应本机方法 RVA `0x12CE798`。
- `Method$GOEGame.NetMod.onTcpClientConnected()`：MethodInfo 地址 `0x3373000`，对应本机方法 RVA `0x12CE70C`。
- 相邻元数据项也与 dump.cs 对应：`NetMod.Send` 在 `0x3372FF0` → RVA `0x12CE380`，`NetMod.Connect` 在 `0x3372FD0` → RVA `0x12CE18C`。

这补齐了“方法 RVA ↔ MethodInfo 静态元数据地址”的映射锚点，下一步可在原生代码的 ADRP/LDR 全局数据引用中搜索 `0x3372FF8` / `0x3373000` 对应的槽位，进一步识别委托构造时传入的 MethodInfo。注意：当前拿到的是元数据表地址映射，不是已确认的委托订阅调用点；不能据此推断回调触发后必然发送 `CSLogin(30101)`。

### run 26 执行状态复核

run `49961007020`（job `153995987354`）的资源扫描和 ClientPatch 定向反编译步骤均已完成；`Extract PatchEntry and extension implementations` 仍处于 in progress，上传步骤尚未开始，artifact 列表仍为空。该轮暂时没有可用于验证 ILProject 反编译结果的新产物。job 日志下载接口返回 BlobNotFound，故不能据此判断该步骤具体卡在哪条命令或报错。


## 三十三、run 25：NetMod.Init 中两个委托构造点的全局槽位（2026-12-17）

重新逐条检查 `netmod-connect-callbacks.txt` 的 `NetMod.Init` 反汇编后，确认两个委托构造点各自读取不同的 IL2CPP 全局槽位：

- 第一处：`0x12CDA78` 通过 `ADRP x8, 0x3280000` + `LDR x8, [x8,#0x2F8]` 读取全局槽位 `0x32802F8`，随后 `LDR x2,[x8]` 取出 MethodInfo 参数并调用委托构造函数 `0x16FDBF0`；构造结果写入 TcpClient `+0x78`（`0x12CDA98`）。
- 第二处：`0x12CDAA8` 通过 `ADRP x8, 0x32A9000` + `LDR x8,[x8,#0x928]` 读取全局槽位 `0x32A9928`，同样解引用后构造委托；构造结果写入 TcpClient `+0x80`（`0x12CDAC8`）。

与 script.json 的方法元数据表交叉核对，目标方法的 MethodInfo 元数据地址分别为 `0x3373000`（`onTcpClientConnected`）和 `0x3372FF8`（`onTcpClientConnectFailed`），其方法 RVA 分别为 `0x12CE70C` 和 `0x12CE798`。当前证据已把“两个回调字段”缩小到两个确定的全局槽位，但仅凭反汇编文本还不能证明槽位 `0x32802F8` 与 `0x32A9928` 各自存放上述哪一个 MethodInfo；需要读取 ELF 对应数据段中的指针值才能完成一一映射。也不能将其误写为已确认的登录发送调用点。

### 本轮 Actions 复核

run `49961007020` 仍为 `in_progress`；job `153995987354` 的第 11 步 `Extract PatchEntry and extension implementations` 仍在执行，后续报告上传步骤 pending，artifact 列表为空。该轮日志下载仍不可用，因此不对卡住原因作推断。


## 三十四、run 25：回调委托构造指令级复核与数据段读取任务（2026-12-17）

重新从 artifact 的原始 `netmod-connect-callbacks.txt` 提取完整指令窗口，校准前一节的地址描述：

- 成功回调构造序列从 `0x12CDA78` 开始：`ADRP x8, 0x3280000`、`LDR x8,[x8,#0x2F8]`，即访问全局槽位 VA `0x32802F8`；`LDR x2,[x8]` 取出第二参数后，在 `0x12CDA90` 调用委托构造函数 `0x16FDBF0`；返回委托对象写入 TcpClient 对象 `+0x78`（`0x12CDA98`）。
- 失败回调构造序列从 `0x12CDAA8` 开始：`ADRP x8, 0x32A9000`、`LDR x8,[x8,#0x928]`，即访问全局槽位 VA `0x32A9928`；`LDR x2,[x8]` 取出第二参数后，在 `0x12CDAC0` 调用同一委托构造函数；返回委托对象写入 TcpClient 对象 `+0x80`（`0x12CDAC8`）。

这两组指令确认了委托构造顺序、槽位 VA、委托构造函数调用点及最终字段写入位置。script.json 中对应的 MethodInfo 元数据项仍为 `onTcpClientConnectFailed`（元数据地址 `0x3372FF8`、方法 RVA `0x12CE798`）与 `onTcpClientConnected`（元数据地址 `0x3373000`、方法 RVA `0x12CE70C`）；但当前 artifact 不含原始 ELF 数据段，尚不能把两个全局槽位的内存初始值与这两个元数据项做最终一一匹配。

为避免猜测，已在 workflow 新增 `Inspect NetMod callback MethodInfo global slots` 步骤：从原始 ELF64 的 PT_LOAD 段映射 VA `0x32802F8`、`0x32A9928`、`0x3372FF8`、`0x3373000`，导出文件偏移和 8 字节初始值（若地址属于零填充段则明确标记）。该步骤由 commit `c5a63d8a6d7e6dff9e0035f69ce76e05f8847462` 触发 run `49962619428`，当前 queued，尚无结果。


## 三十五、run 27：ELF 数据段读取步骤的首轮失败与修复（2026-12-17）

run `49962619428` 的前置 APK 下载、IL2CPP dump 和反汇编均成功；新增的 `Inspect NetMod callback MethodInfo global slots` 步骤失败。已读取真实 Actions job log，确认失败原因是 workflow Python 检查 ELF magic 时将字节转义写成了双反斜杠形式，导致对有效 ELF 文件的头部校验失败（日志输出 `expected ELF64 little-endian libil2cpp.so`）。这不是 APK 或 ELF 文件损坏，也没有产生 callback slot 数据文件。

已将检查改为逐字节比较：`b[0] != 0x7f or b[1:4] != b"ELF"`，避免 YAML/Python 字符串转义歧义。修复提交 `657cd7ca65485f7da555f1cbc1d50cedf626ac6a`，回读确认后触发 run `49962911710`，当前 queued。只有该轮成功产出 `netmod-callback-global-slots.json` 后，才会报告全局槽位的真实指针值。


## 三十六、run 28 的 ELF 回调槽位检查已通过（数据待 artifact）

修复后的 run `49962911710` 已通过第 6 步 `Inspect NetMod callback MethodInfo global slots`，说明 ELF64 文件头校验和 PT_LOAD 地址映射脚本至少已成功执行。当前 job 进入第 8 步 `Preserve candidate runtime payloads for structural analysis`；第 6 步的标准输出尚无法通过 Actions job-log API 读取（日志服务返回 BlobNotFound），且 workflow 尚未到 artifact 上传阶段。因此目前只能确认“检查步骤通过”，不能提前断言四个 VA 的实际指针值或成功/失败回调映射。待 artifact 生成后读取 `netmod-callback-global-slots.json` 核对。


## 三十七、run 28 后续资源扫描进度

再次轮询 run `49962911710`：步骤 6（ELF callback global slots）成功；步骤 7（runtime inventory）、步骤 8（runtime payload preservation）、步骤 9（UnityFS bundle parse）也均成功。当前步骤 10（Unity asset containers 中的 ClientPatch/login resource scan）正在运行，步骤 11–13 尚未开始，artifact 仍为空。该轮最终报告/产物上传前，暂不将扫描结果视为完整。run `49961007020` 仍停在 PatchEntry/extension extraction，未见新进展。


## 三十八、run 28 的 ClientPatch 提取进度（再次轮询）

run `49962911710` 的步骤 10（Unity asset scan）和步骤 11（Decompile unique ClientPatch assemblies）现已完成；步骤 12（Extract PatchEntry and extension implementations）正在执行，步骤 13（Upload private report）尚未开始，artifact 仍为空。步骤 6 的 ELF 槽位检查继续保持 success。run `49961007020` 仍在同一个 PatchEntry/extension extraction 步骤，尚未生成 artifact。当前没有可据以确定四个槽位具体指针值的新文件，不能把步骤 success 等同于解析结果已人工核实。


## 三十九、修复 PatchEntry 提取阶段长时间不结束的问题

再次检查 run `49962911710` 与 `49961007020`，两者都停在 `Extract PatchEntry and extension implementations`，且 artifact 为空。检查 workflow 后发现该步骤会对 ILProject/ClientPatch 做程序集类型列表和逐类型 ILSpy 反编译，原先没有单次反编译超时和类型数量上限，可能导致长时间运行。已给类型列表命令加超时、给逐类型反编译增加 25/30 秒超时，并限制优先反编译类型数量；PatchEntry 单独保留优先提取并设置 45 秒上限。相关 workflow 修订已提交并回读验证（`dc8af277`、`0bae861e`）。最新触发的 run `49963528612`，当前状态 `in_progress`，将验证有界提取是否能产出完整 artifact。


## 四十、run 49960320505 artifact 实际下载核验：PatchEntry 与区服选择原生路径

本轮下载并解压仓库现有 Actions artifact（artifact ID `17073739241`，run `49960320505`，约 52.95 MB），逐项检查反编译源码与 ARM64 反汇编，得到以下结果：

- `PatchEntry.Initialize()` 只有一条安装路径：`PatchHost.Install((PatchExtension)(object)new DiagnosticPatch())`。入口类本身不负责网关 HTTP 登录或 TCP 连接，而是把运行期扩展注册给 PatchHost。
- `DiagnosticPatch.ApiVersion` 返回 17；`Initialize()` 注册扩展消息回复处理，并初始化 Trade、Market、Bottle、EquipmentSalvage、Blood、EquipmentUpgrade、Dungeon、ShopExchange、Ranking、TaskItem 等模块。它实现 `OnGatewayLogin`、`ResetGatewayLogin`、`RewriteDirectoryUrl`、`PrepareCharacterQuery`、`ResolveCharacterSelection` 等补丁回调，并将目录/角色选择逻辑委托给 `AccountDirectoryClient` 与 `CharacterSelectionClient`。
- `DiagnosticPatch.Parse` 解析扩展消息 ID 65002、65011、65021、65031、65041、65051、65061、65071、65081、65091、65101。这些属于 ClientPatch 扩展协议 ID，不是基础登录消息 30101/30201。
- `OnRoleReady()` 在角色就绪后重新注册回复处理并调用各功能模块的 RoleReady；仅在尚未自动发送且 `SendTest()` 成功时触发测试消息。该扩展覆盖登录后的角色就绪阶段，但不替代基础登录握手。
- `server-data-manager-selection.txt` 确认 `ServerDataMgr.SetSelectServerData` 的 ARM64 原生入口 RVA 为 `0xE79200`。函数先校验输入对象非空，再通过多次反射属性/字段访问取值，填充服务器配置对象；可见写入包括对象偏移 `+0x10`、`+0x40`、`+0x28`、`+0x20`、`+0x18`。当前反汇编未保留全部反射目标字段名，不能仅凭偏移将它们标注为 IP、端口或服务器 ID。

限制：该 artifact 不含 `netmod-callback-global-slots.json`，也不含原始 `libil2cpp.so` 数据段副本，故无法给出全局槽位 `0x32802F8` / `0x32A9928` 的实际初始指针值。它也没有完整 ILProject 定向 C# 反编译输出，`SetSelectServerData` 的字段语义仍需结合元数据字符串/字段访问器确认。本节只记录已读取证据，不把 Actions 步骤 success 当成分析结果。


## 四十一、run 30：NetMod 成功/失败回调全局槽位已完成指针映射

本轮 run `49963528612` 已成功结束（conclusion=success），artifact ID `17074693504`，大小约 62.7 MB。已实际下载并读取其中 `netmod-callback-global-slots.json`，完成此前缺失的槽位值核验：

| TcpClient 回调字段 | NetMod.Init 读取的全局槽位 | 槽位内 64 位值 | 对应 MethodInfo 元数据 | 目标方法 |
|---|---:|---:|---:|---|
| `OnSocketConnect`（对象 +0x78） | `0x32802F8` | `0x3373000` | `0x3373000` | `GOEGame.NetMod.onTcpClientConnected`（RVA `0x12CE70C`） |
| `OnSocketConnectFailed`（对象 +0x80） | `0x32A9928` | `0x3372FF8` | `0x3372FF8` | `GOEGame.NetMod.onTcpClientConnectFailed`（RVA `0x12CE798`） |

数据来自 ELF64 PT_LOAD 映射后的文件内容：
- VA `0x32802F8` → 文件偏移 `0x32702F8`，原始 8 字节 `00 30 37 03 00 00 00 00`，小端解析为 `0x3373000`。
- VA `0x32A9928` → 文件偏移 `0x3299928`，原始 8 字节 `F8 2F 37 03 00 00 00 00`，小端解析为 `0x3372FF8`。

因此此前“成功/失败回调各自指向哪个 NetMod 方法”的疑点已经闭合：成功槽位确实指向 `onTcpClientConnected`，失败槽位确实指向 `onTcpClientConnectFailed`，不是反向绑定。该结果只确认 TCP 连接事件回调目标，不代表已确认 `onTcpClientConnected` 的上游订阅者随后一定发送 `CSLogin(30101)`；登录握手发送点仍需继续追踪。

### run 30 其他产物核验

- ClientPatch 的 `PatchEntry`、`DiagnosticPatch` 源码已成功提取，ILSpy 的 PatchEntry 日志为空。
- ILProject 反编译产物中存在 `HostingServer.*` 类型源码，login-hits 只命中 `CSLogin`、`SCLogin`、`CSCharacterQuery`、`SCCharacterQuery` 的类型清单；本 artifact 没有生成 `LoginMod`、`ServerDataMgr` 或 `NetMod` 的 C# 文件。因此不能把该轮描述成已恢复这些客户端类的完整 C# 实现。
- 原生反汇编文件 `server-data-manager-selection.txt`、`netmod-connect-callbacks.txt` 和上述 callback JSON 已在 artifact 中实际检查；`ServerDataMgr.SetSelectServerData` 的字段名语义与 `CSLogin` 触发调用链仍是待办。

本轮 artifact 与证据已验证；下一步将围绕 `NetMod.onTcpClientConnected` 的调用者/状态分发继续追踪，并把 `SetSelectServerData` 的反射字段访问还原为 JSON 键名。


## 四十二、区服解析方法 RVA 校正：区分 parseServerJson 与 SetSelectServerData

进一步对 run 30 artifact 的 `login-connect-callchain-index.txt` 方法索引逐行核对，发现前一节/早期记录中曾把 `0xE79200` 误称为 `SetSelectServerData(JsonData)`。现更正为以下准确映射：

| 方法 | RVA |
|---|---:|
| `ServerDataMgr.parseServerJson(JsonData)` | `0xE79200` |
| `ServerDataMgr.parseServerData(JsonData)` | `0xE79670` |
| `ServerDataMgr.ParseServerConfig(JsonData)` | `0xE797D0` |
| `ServerDataMgr.GetSelectServerData()` | `0xE7A7C4` |
| `ServerDataMgr.SetSelectServerData(JsonData)` | `0xE7A7CC` |
| `ServerDataMgr.SetSelectServerJson(JsonData)` | `0xE7AB44` |
| `ServerDataMgr.SetSelectServerData(ServerData)` | `0xE7AB68` |
| `ServerDataMgr.GetServerData(int)` | `0xE795F4` |

因此，之前对 RVA `0xE79200` 反汇编的分析实际针对单条服务器 JSON 解析函数 `parseServerJson`，不能直接归属给设置当前选中服务器的 `SetSelectServerData(JsonData)`。后续需要单独导出 `0xE7A7CC`（JSON 入口）、`0xE7AB44`（选中服务器 JSON 设置）以及 `0xE79670`（服务器数据对象解析）三个函数的完整指令窗口，再按 IL2CPP metadata usage / JsonData 字符串访问还原字段键名。

本次校正来自 artifact 中带方法名的 dump.cs 索引，不是对运行逻辑的猜测。旧段落中把 `0xE79200` 关联为 `SetSelectServerData` 的描述应以本节映射为准。


## 四十三、NetMod.onTcpClientConnected 的状态分发逻辑（run 30 原始 ARM64 指令复核）

重新逐条检查 artifact 中 RVA `0x12CE70C` 的函数体，确认该方法本身不是直接构造或发送 `CSLogin(30101)` 的简单包装函数，而是先清理 NetMod 的重连计数，再根据一个上层网络状态值选择回调委托：

- `0x12CE748`：将 NetMod 对象 `+0x20` 清零（该字段在 dump.cs 中为 `reconnectTimes`）。
- `0x12CE750–0x12CE770`：从全局对象链读取状态整数到 `w10`。
- `0x12CE770–0x12CE778`：计算 `w10 - 2` 并与 2 比较；无符号范围判断使状态值 2、3、4 进入第一分支。
- `0x12CE77C–0x12CE780`：第一分支把委托对象地址设为状态对象 `+0x18`。
- `0x12CE784`：其他状态选择状态对象 `+0x20`。
- `0x12CE788–0x12CE794`：以空参数调用所选委托（尾分支到通用委托 Invoke 路径 `0x15A32A4`）。

这把成功连接后的下一跳进一步缩小为“上层状态对象的两个回调之一”，但当前反汇编窗口尚未将状态对象的具体类型、状态枚举名称和两个委托的订阅者映射出来。因此不能将状态 2/3/4 擅自命名为登录态，也不能断言该分支就是 `CSLogin` 发送点。

下一步重点：
1. 利用新增的全 ELF 直接分支交叉引用扫描，找出谁调用 `NetMod.Connect`、`NetMod.Send` 和 `onTcpClientConnected`；同时注意委托调用不一定表现为对目标方法的直接 BL。
2. 从 `0x12CE70C` 的全局对象引用反向映射 IL2CPP metadata usage，识别状态对象和 `+0x18/+0x20` 两个回调的字段名。
3. 沿委托构造 / 订阅点继续追踪，确认其中哪一个最终进入 `LoginMod.OnCSLogin` 或调用 `Events.Net.CSLogin`。

本节依据 run 30 artifact 的 `netmod-connect-callbacks.txt` 指令窗口与 dump.cs 字段定义；没有把尚未识别的状态字段或委托订阅者写成既定事实。


## 四十四、run 34：区服 JSON 解析中的元数据访问槽位与字符串候选

本轮实际下载并解压 run 34 artifact（run ID `49964882214`，artifact ID `17076315616`），核对 `server-data-manager-selection.txt`、`il2cpp/script.json` 和 `dump.cs`。

### 已确认的解析入口

- RVA `0xE79200` 对应 `ServerDataMgr.parseServerJson(JsonData)`，不是 `SetSelectServerData(JsonData)`。
- RVA `0xE79670` 对应 `ServerDataMgr.parseServerData(JsonData)`。
- `parseServerJson` 在 `0xE792CC–0xE79524` 连续读取多个 JsonData 值；多处采用相同的 IL2CPP 反射/索引器调用序列：从全局元数据槽取成员引用、调用 JsonData 对象的虚方法（`blr x9`），再把返回值转换为整数或字符串并写入 ServerData 对象。
- 在该函数的反汇编窗口中识别到的全局元数据槽 VA 包括：`0x3279C48`、`0x324B598`、`0x32AB5F8`、`0x328B3E8`、`0x32A00BD0`、`0x329608B0`、`0x32AC0B48`、`0x32930DA8`、`0x32570F70`、`0x32640E70`、`0x32720FA8`、`0x325909F8`、`0x327A05F8`。这些是需要从 ELF 数据段读取的元数据槽地址，当前尚未把每个槽的指针值与具体 JSON 键逐一对应。

### 字符串表中发现的区服键候选

`script.json` 的 `ScriptString` 表含有以下与区服对象相关的字面量（这里仅记录字符串表存在，不把它们误当成已经确认的字段映射）：

- `ip`、`ipString`、`port`
- `recommend`、`debug`
- `maintenanceNotice`
- `whitelist`、`whitelistStatus`
- `status`
- `serverId`、`serverIp`、`serverName`、`serverPort`、`serverLoadStatus`、`serverStatus`
- `serverLists`、`serverNum`

其中部分字面量可能属于 HTTP 响应处理、日志或其他模块；必须以全局元数据槽的实际指针值与 `ScriptString.Address` 匹配后，才能将其归属到 `parseServerJson` 的某个读取位置。

### 对 Run 34 交叉引用文件的质量说明

Run 34 的 `native-login-connect-xrefs.txt` 只有 7 条零计数汇总，没有直接分支上下文，也没有间接调用列表。复核 workflow 版本后确认该轮运行的是旧版正则扫描器；因此这些零计数不能作为“没有直接调用者”的证据。后续已改成按反汇编指令分词解析目标地址，并收集 `blr` 间接调用指令。修正版本由 Run 36 及之后的 run 验证；在新 artifact 出来前，不对直接调用数量作结论。

### 下一步

已在 workflow 增加 `Resolve ServerData JSON metadata key slots` 步骤，从原始 ELF 读取上述槽位的 64 位初始值，并尝试与 `ScriptString.Address` 匹配；输出为 `serverdata-json-key-slots.json`。修正后的脚本使用 `output/il2cpp/script.json` 作为字符串表来源，提交 `f67dda34` 已回读验证。目标是把 `ServerData.id/name/ip/port/status/recommend/whiteliststatus/maintenanceNotice/type/isDebug` 的对象字段布局，落实到实际 JSON 键名，而不是凭字段名猜测。


### `parseServerJson` 的字段写入顺序（已由指令直接确认）

逐条对照 RVA `0xE79200` 的指令与 `ServerData` 的 dump.cs 字段偏移，可以确认其 JSON 读取结果按以下顺序写入对象（这里只给出写入偏移，不提前命名 JSON 键）：

| 读取序号 | 写入对象偏移 | dump.cs 字段 |
|---:|---:|---|
| 1 | `+0x10` | `id` |
| 2 | `+0x40` | `whiteliststatus` |
| 3 | `+0x28` | `port` |
| 4 | `+0x20` | `ip` |
| 5 | `+0x18` | `name` |
| 6 | `+0x38` | `platform` |
| 7 | `+0x30` | `status` |
| 8 | `+0x2C` | `recommend` |
| 9 | `+0x54` | `isDebug` |
| 10 | `+0x48` | `maintenanceNotice` |
| 11 | `+0x50` | `type` |
| 12（条件读取） | `+0x30` | 再次写入 `status` |

第 12 次读取只有在前面写入的 `status >= 1` 时发生，并覆盖 `+0x30` 的先前值。这说明客户端对有状态区服可能再取一个状态值覆盖初始状态；其 JSON 键名仍要由槽位指针解析确定。该表是“读取顺序 → 对象字段”的指令级映射，不是 JSON 键名映射。


### Run 37 的槽位提取失败原因

Run 37（`49965806555`）已执行到新增的 JSON 元数据槽提取步骤后失败。读取真实 Actions 日志确认：脚本试图读取 `work/il2cpp/script.json`，但 Il2CppDumper 实际将 `script.json` 写在 `output/il2cpp/script.json`。这是 workflow 路径错误，不是 ELF 地址或字符串表数据错误。已将读取路径修正为 `output/il2cpp/script.json` 并回读验证（commit `f67dda34`）；Run 38 是修正后的验证轮次，尚待该步骤产物。


## 四十五、run 36：parseServerData 的两个上层调用点已确认

Run 36 artifact（artifact ID `17076248122`）中的全 ELF 直接分支扫描输出 715 行。对两处命中 `0xE79670` 的上下文，结合 dump.cs 的函数边界，确认：

- `ParseServerConfig(JsonData)`（RVA `0xE797D0`）在其区服列表循环中调用 `parseServerData(JsonData)`（RVA `0xE79670`）；返回的 ServerData 对象随后按服务器 ID 写入当前列表/映射结构。
- `ParseRecommendConfig(JsonData)`（RVA `0xE79BA8`）也在推荐区服列表循环中调用同一 `parseServerData(JsonData)`，并将解析后的 ServerData 参与推荐区服列表和映射更新。
- 因此分页区服列表与推荐区服列表复用同一条单服务器对象解析路径；实际字段 JSON 键名仍由 `parseServerJson(JsonData)` 的全局元数据槽解析决定。

Run 36 的直接分支计数：`parseServerData` 两处；`NetMod.Connect`、`NetMod.Send`、两个 NetMod TCP 回调、`SetSelectServerData(JsonData)` 和 `SetSelectServerJson` 均为零处直接分支引用。扫描器已输出大量 `blr` 行，但当前 artifact 只保留前 500 条且按地址顺序截取，不能把它们直接当成登录调用链。下一轮改为从 ELF 数据段搜索 NetMod 方法对应的 MethodInfo 指针引用，缩小委托绑定/间接调用范围。


## 四十六、run 38：区服 JSON 元数据槽中已解析出的键名

Run 38 artifact（run ID `49965826486`，artifact ID `17075929593`）中的 `serverdata-json-key-slots.json` 已成功生成。把 ELF 数据段中槽位的 64 位值与同一轮 `script.json` 的 `ScriptString.Address` 对照后，得到三项直接匹配：

| parseServerJson 读取槽 VA | 槽内指针值 | 对应字符串 | 置信度 |
|---|---|---|---|
| `0x324B598` | `0x3398B58` | `sid` | 直接指针匹配；尚未在字段读取指令中定位其用途 |
| `0x32AB5F8` | `0x3395020` | `debug` | 直接指针匹配 |
| `0x328B3E8` | `0x3398278` | `recommend` | 直接指针匹配 |

第一个槽 `0x3279C48` 指向 `0x3343728`，但该地址未匹配到 `ScriptString`，暂不命名。其余九个槽在 ELF 文件映射中属于非 file-backed 区域，artifact 的静态槽读取脚本无法读取运行时初始化后的值；这不是“空字符串”或“没有 JSON 键”，而是静态文件映像的限制。

进一步逐条核对 `parseServerJson` 的字段读取指令后，只有两项可以直接映射：
- 元数据槽 `0x328B3E8` 在函数体中被读取后，JsonData indexer 的返回值最终写入 `ServerData+0x2C`，因此 JSON 键 `recommend` → `ServerData.recommend`。
- 元数据槽 `0x32AB5F8` 在函数体中被读取后，返回值经过布尔转换并写入 `ServerData+0x54`，因此 JSON 键 `debug` → `ServerData.isDebug`。

`sid` 虽然是 `0x324B598` 槽内指针匹配到的字符串，但目前没有在字段读取指令中定位该槽的实际用途，**不能**将其映射到 `ServerData.id` 或 `whiteliststatus`。对象 `id`（`+0x10`）在该函数中来自传入的服务器 ID 参数/查找逻辑，而不是目前已证实的 `sid` JSON 读取。剩余字段仍需动态元数据初始化表或运行时观测才能定名。


## 四十七、进一步复核 parseServerJson：区服 ID 并非当前已证实的 JSON 键

对 Run 38 的 `server-data-manager-selection.txt` 中 `0xE79200–0xE7957C` 完整函数体重新逐条对照后，确认了一个重要边界：

- `ServerData.id`（对象 `+0x10`）在函数前段由参数 `w21` 提供：先调用 `GetServerData(id)` 查找；若对象不存在则创建对象，并将 `w21` 写入 `+0x10`。因此本函数的这个 ID 值来自调用者参数，不是本函数中已观察到的 JSON indexer 读取。
- JSON indexer 的字段读取顺序从 `+0x40`（whiteliststatus）开始，后续读取 port、ip、name、platform、status、recommend、debug、maintenanceNotice、type，并在 status 满足条件时再次读取 status。
- 目前只有 `recommend` 和 `debug` 两个元数据槽既能在 ELF 静态数据中解析成字符串，又能在函数体中定位到对应 indexer 读取及对象写入：`recommend` → `+0x2C`；`debug` → `+0x54`。
- `sid` 是另一个初始化槽内的有效字符串指针，但在该函数体的字段读取路径中尚未找到对应使用点，不能据此把 `sid` 指派给任何 ServerData 字段。

这项复核进一步收紧了键名映射的证据标准：只有“槽地址在函数体中的实际读取位置 + JSON indexer 调用 + 目标对象写入偏移”三者吻合，才记为已确认字段映射。


## 四十八、run 40：NetMod 四个 MethodInfo 均找到两处静态指针引用

Run 40（run ID `49966323583`，artifact ID `17076987096`）的 `netmod-methodinfo-pointer-xrefs.json` 成功产出。扫描完整 ELF 文件后，四个目标 MethodInfo 均各找到两处 64 位指针引用：

| 方法 | MethodInfo VA | 引用位置（文件偏移） | 可确认的用途 |
|---|---:|---|---|
| `NetMod.Connect` | `0x3372FD0` | `0x43D090`、`0x325C980` | 第二处映射到 VA `0x326C980`，槽用途未定 |
| `NetMod.Send` | `0x3372FF0` | `0x476198`、`0x326FAD8` | 第二处映射到 VA `0x327FAD8`，槽用途未定 |
| `NetMod.onTcpClientConnectFailed` | `0x3372FF8` | `0x4F35C8`、`0x3299928` | 第二处映射到 VA `0x32A9928`，与 TcpClient 失败回调字段绑定一致 |
| `NetMod.onTcpClientConnected` | `0x3373000` | `0x4779F8`、`0x32702F8` | 第二处映射到 VA `0x32802F8`，与 TcpClient 成功回调字段绑定一致 |

这里最重要的是后两项：MethodInfo 扫描独立找回的两个数据槽，分别与此前从 TcpClient 构造函数反汇编确认的回调字段完全吻合：
- `TcpClient.OnSocketConnect`（对象偏移 `+0x78`）→ 全局槽 `0x32802F8` → `NetMod.onTcpClientConnected`。
- `TcpClient.OnSocketConnectFailed`（对象偏移 `+0x80`）→ 全局槽 `0x32A9928` → `NetMod.onTcpClientConnectFailed`。

这构成了“MethodInfo 指针 → 全局委托槽 → TcpClient 回调字段”的独立交叉验证。Connect 和 Send 的第二个引用槽分别为 `0x326C980`、`0x327FAD8`，目前还没有足够的反汇编上下文给它们命名；四个方法各自第一个低文件偏移引用（`0x43D090` 等）也暂不归类。**这些指针引用本身不等于找到了 Connect/Send 的业务调用者，更不能据此认定 CSLogin 的发送入口已定位。**

Run 40 同时重新验证了 ServerData 元数据槽结果：静态文件映像可读的三个槽仍分别解析为 `sid`、`debug`、`recommend`，其余槽位位于非 file-backed 区域，无法由当前静态扫描直接还原。

## 四十九、run 41：NetMod MethodInfo 引用定位完成，引用落在重定位/GOT 数据而非直接调用指令

Run 41（run ID `49967155235`）成功，artifact ID `17076993357`，已下载并检查。新增文件 `netmod-methodinfo-reference-context.txt` 给出四个方法的引用位置所属 ELF section：

| 方法 | MethodInfo VA | 引用位置 | section | 结论 |
|---|---:|---:|---|---|
| `NetMod.Connect` | `0x3372fd0` | file `0x43d090` / VA `0x43d090`；file `0x325c980` / VA `0x326c980` | `.rela.dyn` / `.got` | 是重定位/GOT数据引用，不是当前扫描器找到的BL调用点 |
| `NetMod.Send` | `0x3372ff0` | file `0x476198` / VA `0x476198`；file `0x326fad8` / VA `0x327fad8` | `.rela.dyn` / `.got` | 同上 |
| `NetMod.onTcpClientConnectFailed` | `0x3372ff8` | file `0x4f35c8` / VA `0x4f35c8`；file `0x3299928` / VA `0x32a9928` | `.rela.dyn` / `.got` | 与此前失败回调委托槽映射一致 |
| `NetMod.onTcpClientConnected` | `0x3373000` | file `0x4779f8` / VA `0x4779f8`；file `0x32702f8` / VA `0x32802f8` | `.rela.dyn` / `.got` | 与此前成功回调委托槽映射一致 |

关键修正：这次上下文提取没有得到Connect/Send的可执行指令调用点。两个候选地址 `0x326c980`、`0x327fad8` 都是 `.got` 中的数据槽；`0x43d090`、`0x476198` 位于 `.rela.dyn`。因此不能把它们称为业务调用者，也不能据此认定CSLogin发送入口。回调两个GOT槽继续与此前TcpClient对象字段+0x78/+0x80的委托目标交叉吻合。

### Run 41 的 ClientPatch 资源扫描结果

扫描并去重后发现6个不同SHA256的ClientPatch程序集，大小分别为266752、348160、387584、393728、394240、395264字节。多个版本均含 `PatchEntry.Initialize -> PatchHost.Install(new DiagnosticPatch())`，并能定位到网关UID缓存、目录URL改写、角色查询准备/角色选择等扩展入口。当前扫描结果证明资源中存在多个版本，不能将不同哈希版本当作同一构建；需要按资源来源和程序集哈希分别比较。

扫描输出 `clientpatch-scan/clientpatch-candidates.json` 中出现大量 `object_error: a bytes-like object is required, not 'str'`，说明部分Unity资产对象解码存在工具兼容性问题。这些错误不能解释为资源中没有更多ClientPatch；后续需修复扫描器对象读取/解码路径后重扫。

### 当前判断

- NetMod成功/失败回调委托目标已确认。
- Connect/Send MethodInfo指针目前只定位到重定位/GOT数据槽，真实调用者仍未找到。
- 还没有证据证明已定位 `CSLogin(30101)` 的构造与发送点。
- 下一步优先：修复Unity资产扫描的bytes/string类型错误并为6个ClientPatch哈希建立版本差异；同时改进IL2CPP MethodInfo/GOT使用点追踪，沿NetMod.Connect和NetMod.Send的间接调用路径继续找上游调用者。


## 五十、纠正：parseServerJson 的 sid → ServerData.id 已由完整指令链确认

此前第 47 节写道 `sid` 槽未在字段读取路径中使用，因此不能映射到 `ServerData.id`。重新检查 run 38 artifact 的完整指令窗口后，确认该判断遗漏了函数最前面的第一次 JsonData indexer 读取，现正式更正。

目标函数：`ServerDataMgr.parseServerJson(JsonData)`，RVA `0xE79200`。

完整证据链：
1. `0xE792CC` 加载 metadata usage 槽 VA `0x324B598`。
2. `0xE792D0` 从槽中读取 JSON key 引用。
3. `0xE792D8–0xE792E0` 将该 key 传给 JsonData indexer（RVA `0x23E7578`）。
4. `0xE792F8` 将返回值转成整数，结果进入 `w21`。
5. `0xE79304–0xE79308` 将该整数传给 `GetServerData(int)`（RVA `0xE795F4`）。
6. 若对象不存在，`0xE79330` 将 `w21` 写入 ServerData 对象偏移 `+0x10`，该偏移在 dump.cs 中对应 `ServerData.id`。

Run 38 的 `serverdata-json-key-slots.json` 已将槽 `0x324B598` 的指针值 `0x3398B58` 解析为字符串 `sid`。所以三段式证据成立：

**`sid` → JsonData indexer → int 转换 → GetServerData(id) / ServerData.id。**

结论：`sid` 是服务器目录单项 JSON 中的 ID 键，映射到 `ServerData.id`。此前第 47 节“不能将 sid 指派给任何字段”的句子已被本节取代。

其他字段的严格证据等级不变：目前 `recommend` → `ServerData.recommend`、`debug` → `ServerData.isDebug` 也有槽位字符串与函数体写入路径的直接交叉证据；`name/ip/port/platform/whitelistStatus/status/maintenanceNotice/type` 等其余键仍需解析非 file-backed metadata usage 槽，不能只凭字符串池候选定名。

证据来源：run 38 artifact ID `17075929593` 中的 `server-data-manager-selection.txt` 与 `serverdata-json-key-slots.json`；原始 ARM64 Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`。
