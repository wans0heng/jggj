# 2026-12-17 parseServerJson 字段顺序与元数据槽映射复核

## 本轮实际检查的输入

- GitHub Actions run 38 artifact：`17075929593`
- 已下载并解压实际 ZIP：`run38-serverdata-json-key-slots.zip`
- 核心文件：`server-data-manager-selection.txt`、`serverdata-json-key-slots.json`、`il2cpp/script.json`
- 原始 ARM64 Build ID：`bae1389691c47de697b63f1f1108ba7e33892ecc`

## 指令级读取顺序

`ServerDataMgr.parseServerJson(JsonData)` RVA `0xE79200` 中，JSON indexer 的读取顺序与目标对象偏移如下：

| 顺序 | JSON metadata usage 槽 VA | 读取指令位置 | 写入对象偏移 | dump.cs 字段 |
|---:|---:|---:|---:|---|
| 1 | `0x324B598` | `0xE792CC–0xE79308` | `+0x10` | id |
| 2 | `0x325909F8` | `0xE79334–0xE79364` | `+0x40` | whiteliststatus |
| 3 | `0x329608B0` | `0xE79368–0xE79398` | `+0x28` | port |
| 4 | `0x32640E70` | `0xE7939C–0xE793C4` | `+0x20` | ip |
| 5 | `0x32720FA8` | `0xE793C8–0xE793F0` | `+0x18` | name |
| 6 | `0x32570F70` | `0xE793F4–0xE7941C` | `+0x38` | platform |
| 7 | `0x32A00BD0` | `0xE79420–0xE79450` | `+0x30` | status |
| 8 | `0x328B3E8` | `0xE79454–0xE79484` | `+0x2C` | recommend |
| 9 | `0x32AB5F8` | `0xE79488–0xE794B0` | `+0x54` | isDebug |
| 10 | `0x32AC0B48` | `0xE794B4–0xE794F0` | `+0x48` | maintenanceNotice |
| 11 | `0x327A05F8` | `0xE794F4–0xE79528` | `+0x50` | type |
| 12（条件） | `0x32930DA8` | `0xE79534–0xE79564` | `+0x30` | status 再覆盖 |

说明：上表将每个槽与读取指令及目标字段写入偏移对应起来。除已完成字符串槽解析的字段外，不能仅凭字段语义把候选字符串当作已确认 JSON 键。

## 已确认的 JSON 键

Run 38 的 `serverdata-json-key-slots.json` 可从 ELF 静态文件映像读取三个槽：

- `0x324B598` → `sid`；指令链已证明该键转 int 并写入 `ServerData.id`。
- `0x328B3E8` → `recommend`；指令链写入 `ServerData.recommend`。
- `0x32AB5F8` → `debug`；指令链布尔转换后写入 `ServerData.isDebug`。

其余字段槽位位于非 file-backed 区域，当前静态 ELF 文件映像中无法读取运行时初始化后的指针值。这不表示这些字段没有键名，也不表示键为空。

## 字符串表候选与服务端覆盖情况

同一 `script.json` 的字符串表确实包含候选：
- `ip`、`port`、`name`、`platform`
- `whitelist`、`whitelistStatus`
- `status`、`maintenanceNotice`、`type`
- `serverId`、`serverIp`、`serverName`、`serverPort`、`serverLoadStatus`、`serverStatus`

但字符串表存在本身不等于这些字面量就是上述函数各槽的运行时值。需要运行时 metadata usage 初始化映射或设备侧 JSON/解析日志才能最终定名。

当前 0.5.11 的服务器条目已同时提供 `sid/id/serverId`、`ip`、`port`、`name`、`platform`、`status/serverStatus/serverLoadStatus`、`recommend`、`debug/isDebug`、`whiteliststatus/whitelistStatus`、`maintenanceNotice`、`type` 等兼容字段。因已确认的键都在，且候选字段也有别名覆盖，本轮不做未经证实的 JSON 字段替换。

## 下一步

1. 优先取得一次真实客户端请求/选服后的服务端日志，确认客户端是否发出 `GET /game/selectServerList`、是否收到列表并连接 `sid=1` 对应的 IP/port。
2. 若 TCP 19012 未收到连接，继续查 HTTP 列表解析和 `LoginMod_ConnectServer` 交接。
3. 若 TCP 已连接但没有 `CSLogin(30101)`，沿 `NetMod.Connect` 成功回调和状态分发继续追踪。
4. 若 30101 已到达，再按 30201/30202、30207/30208、30209/30210 的阶段核对响应。

不把 HTTP 200、列表 JSON 返回、TCP 监听或 APK 构建成功等同于真实客户端登录成功。
