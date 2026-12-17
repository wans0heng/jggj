# 2026-12-17 PatchExtension / PatchHost 方法表提取进度

## 本轮复核到的直接证据
目标程序集：
`/mnt/data/netmod-analysis/ilproject-pe-repaired/a9902510919229aa1a20578c3c96d037_ILProject`
文件大小：12,850,688 bytes；PE32、Mono/.NET程序集。

类型清单：
`ilproject-decompiled/aecc4ac7d9ecc4a0.types.txt`
- 第 11468 行：`Class GOEGame.Patching.PatchExtension`
- 第 11469 行：`Class GOEGame.Patching.PatchHost`

两份 ILProject 类型清单均存在这两个类型名。

## 本轮工具环境检查
重新检查当前执行环境：
- `dnfile`、`dncil`、`pefile`、`lief`、`construct`、`pythonnet` 均不可导入。
- 系统路径及常见缓存目录未找到 `dotnet`、`ilspycmd`、`monodis`、`ildasm` 可执行文件。
- 当前导出的 `selected-types.txt` 没有提供 PatchExtension/PatchHost 的方法成员明细；现有反编译源码目录也没有这两个类型的源码文件。

## 当前结论
已确认两个类型位于 ILProject 类型元数据清单，但本轮尚未成功提取其 TypeDef RID、MethodList 范围、MethodDef 名称/签名或方法体。不能据此声称已发现选服扩展点，也不能给出任何猜测的 override 签名。

## 下一步技术路径
需要继续用自写 ECMA-335 CLI metadata reader 完成以下表解析，并先用已知登录类 RID/RVA 作校验：
1. #~ stream 的 valid/sorted mask 与各表行数；
2. TypeDef 表行布局及 FieldList/MethodList；
3. MethodDef 表名称、签名 blob、RVA、Flags；
4. TypeDef.Extends 与 MethodImpl/InterfaceImpl（如有）；
5. 提取 PatchExtension、PatchHost、DiagnosticPatch 对应方法体并解析调用 token。

如果手写解析器不能通过已知 RID/RVA 校验，则停止输出猜测结果，继续修正表布局。

## 状态
本轮完成文件与工具环境复核，没有成功得到方法表；没有修改客户端/服务端，没有构建 APK。服务端 v0.5.15 保持不变。
