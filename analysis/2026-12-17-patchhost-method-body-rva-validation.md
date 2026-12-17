# 2026-12-17 PatchHost.Install 方法体读取异常：暂停语义反汇编

## 本轮复核对象
程序集：`ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`

此前提取报告记录：
- PatchHost.Install RID 95500，RVA `0x62EC60`
- PatchHost.Parse RID 95504，RVA `0x62ED5C`
- PatchHost.Start RID 95498，RVA `0x62E9F0`
- PatchHost.OnLoaded RID 95499，RVA `0x62EB30`

## 本轮实际读取结果
按 PE32 的 `.text` section 映射（VirtualAddress `0x2000`，PointerToRawData `0x200`）将上述 RVA 转换为文件偏移后，读取到的字节不能形成一致、可信的 CLI 方法体：
- Install 位置的头部按 fat method header 解释时，头部大小字段和 CodeSize 组合出异常大的方法体长度，超出对该单一方法的合理预期；当前不能把后续字节直接当作 Install IL。
- Parse 位置首字节为 `0x02`，无法按合法 tiny/fat method header 解释为一个有效方法体。
- Start / OnLoaded 位置呈现 tiny header + 单字节 `nop`，缺少可见的正常方法终止指令，进一步说明不能仅凭当前 RVA 列表进行反汇编。

## 结论与纠正
此前 PatchHost 方法表报告中的方法名/RVA可作为待核对的元数据提取结果，但本轮未能证明这些 RVA 已正确对应可直接读取的 IL 方法体。上一报告中“Install RVA 已定位”的表述需要限定为“提取到候选 RVA”，不能理解为 Install 方法体已成功解码。

目前不能说明 Install 是反射扫描、委托绑定还是显式分发；也不能据此判断它是否有通用动态回调注册能力。

## 下一步
1. 回到 MethodDef 原始表行，逐项核对 RID 95498–95519 的 RVA 原始 DWORD、Flags、ImplFlags、Name、Signature。
2. 核对 PE Section RVA/raw 映射和 CLI MethodDef RVA 是否落在有效节范围。
3. 用已知可正常解码的 UI_LoginServer.OnClickEnterBtn（RID 83049 / RVA 0x52E948）验证同一读取流程；同时读取其头部、CodeSize 和 IL 终止指令。
4. 只有校验通过后，才重新提取 Install/Parse 方法体并解析调用 token。

本轮没有修改客户端或服务端，没有构建 APK；服务端 v0.5.15 保持不变。
