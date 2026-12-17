# 2026-12-17 PatchExtension 方法提取：本轮证据边界复核

## 本轮实际检查
目标文件：
`/mnt/data/netmod-analysis/ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`

文件识别结果：PE32、Intel 80386、Mono/.NET assembly，3 sections。

重新读取类型清单上下文（第 11455–11480 行）确认：
- `GOEGame.Patching.PatchExtension` 位于 RID 顺序对应的类型清单第 11468 行；
- `GOEGame.Patching.PatchHost` 紧随其后，第 11469 行；
- 两个类型位于 GOEGame.Login 相关类型之后、GOEGame.PcMountFlight 类型之前。

对当前已导出的 `ilproject-decompiled` 目录执行全文检索：
- 只命中两份 `.types.txt` 中的类型名；
- 没有命中对应 `.cs` 反编译源码或方法日志；
- `.selected-types.txt` 也没有这两个类型的成员展开。

## 本轮结论
本轮没有成功提取 PatchExtension / PatchHost 的 TypeDef RID、MethodList、MethodDef 签名或方法体。类型清单位置只说明类型名称存在，不等于已经知道其方法表。

因此不能据此断言：
- PatchExtension 的虚方法集合；
- PatchHost.Install 的注册/分发方式；
- 自动选服是否可通过现有 PatchExtension override 实现。

## 下一步的具体动作
下一轮应先复用 CLI 元数据解析器，从目标程序集的 #~ 表中取得 TypeDef 行，并用已知类型/方法（例如 GOEGame.Login.UI_LoginServer 的 OnClickEnterBtn，MethodDef RID 83049、RVA 0x0052E948）交叉校验表布局。校验通过后才读取 PatchExtension 和 PatchHost 的 MethodList、MethodDef、签名 blob 与方法体。

本轮不更改客户端、不构建 APK、不修改服务端 v0.5.15。
