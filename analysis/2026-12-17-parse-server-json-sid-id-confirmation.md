# 2026-12-17 parseServerJson 的 sid → id 指令级复核

## 本轮复核对象

- 目标：原始 ARM64 构建，Build ID `bae1389691c47de697b63f1f1108ba7e33892ecc`
- 来源：GitHub Actions run 38 artifact `17076315616`，文件 `server-data-manager-selection.txt`
- 复核函数：`ServerDataMgr.parseServerJson(JsonData)`，RVA `0xE79200`

## 纠正此前的错误判断

此前主分支报告第 47 节曾写“ServerData.id 来自函数参数，未观察到 JSON indexer 读取 sid”。重新按 ARM64 指令顺序核对后发现，这个结论遗漏了函数最前面的第一次 JsonData 读取，现予以更正。

### sid → ServerData.id 的完整指令链

1. `0xE792CC`：加载 metadata usage 槽 VA `0x324B598`。
2. `0xE792D0`：从该槽取出 JSON key 引用，作为参数传给 JsonData indexer。
3. `0xE792E0`：调用 JsonData indexer（RVA `0x23E7578`），从当前 server JSON 对象读取该键对应的值。
4. `0xE792F8`：调用整数转换路径（RVA `0x15B25A0`），结果放入 `w21`。
5. `0xE79304–0xE79308`：把该整数作为参数传给 `ServerDataMgr.GetServerData(int)`（RVA `0xE795F4`）。
6. 若对象不存在，`0xE79330` 将 `w21` 写入 ServerData 对象偏移 `+0x10`；该偏移由 dump.cs 确认为 `ServerData.id`。

run 38 的静态槽位扫描已将 `0x324B598` 的槽内指针值解析为 ScriptString `sid`（字符串地址 `0x3398B58`）。结合该槽在函数体中的实际读取位置与后续整数转换/对象写入，可以确认：

**JSON 键 `sid` → `ServerData.id`。**

因此当前 `ClientGatewayProtocol.serverEntry()` 返回 `sid` 是有原始 ARM64 指令依据的，不再只是别名兼容猜测。

## 其他字段的证据等级不变

- `recommend` → `ServerData.recommend`：已确认。
- `debug` → `ServerData.isDebug`：已确认。
- `name/ip/port/areaCode/whitelistStatus/status/serverStatus/serverLoadStatus/maintenanceNotice/type`：对应读取指令和目标对象写入偏移可定位，但除已有明确字符串槽匹配外，尚未把每个非 file-backed metadata usage 槽还原成确切 JSON 字符串；仍需继续解析 metadata usage 初始化/重定位信息。
- `ServerData.id` 不应再列为未知字段；第 47 节中关于 sid 未使用的描述已被本报告纠正。

## 对 0.5.10 的影响

现有服务器列表条目包含 `sid`，且 `recommend/debug` 两个字段也与已确认映射一致。本轮没有发现需要修改服务端 JSON 的已证实错误，因此不改服务端代码、不发布 0.5.11。
