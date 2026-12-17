# 2026-12-17 ILProject 方法表定位尝试（未取得可靠选服 RVA）

## 本轮操作
重新运行本地 CLI 元数据解析器，直接读取：
`/mnt/data/netmod-analysis/ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`

解析器再次确认：
- PE32 / CLI Header 可定位
- Metadata Root 与 `#~`、`#Strings`、`#US`、`#GUID`、`#Blob` 流可定位
- #~ 表头可读出 TypeDef 12,073、Field 63,720、MethodDef 95,519
- 本次表起始偏移计算结果：
  - TypeDef：文件偏移 6,477,716
  - Field：6,670,884
  - MethodDef：7,053,204
  - #Strings：10,573,448，大小 1,106,604

## 未完成与重要限制
尝试遍历 TypeDef 与 MethodDef 并解码名称时，解析任务在当前环境中超时；因此还没有验证 TypeDef.MethodList 到 MethodDef 的映射是否正确，也没有取得任何可用的选服方法 RVA 或 IL body。

上述偏移是当前脚本依据已读表头和简化表布局计算的中间结果，不应直接作为补丁定位依据。后续必须先验证各表行大小、索引宽度、TypeDef/MethodDef 关联，再输出方法列表。

## 下一步
- 对字符串堆做一次性解码/缓存，避免重复扫描；
- 分阶段校验 TypeDef/MethodDef 行解析，抽样核对已知类型和方法；
- 只有抽样一致后，才提取 UI_LoginServer 与 UI_LoginServerList 的方法 RVA/IL body。

未修改客户端或服务端，没有构建 APK；服务端 v0.5.15 保持不变。
