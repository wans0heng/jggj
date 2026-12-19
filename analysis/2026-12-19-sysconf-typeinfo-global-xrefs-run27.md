# 2026-12-19 SysConf TypeInfo全库交叉引用扫描（Run 27）

## Run结果
- GitHub Actions Run #50418150402（Run #27）：success。
- Artifact ID：17279688137；SHA-256：efa8087c8dea4c7b6f252098a1781ee67c07b133d5cd35a47938665563267221。
- 对原客户端ARM64 libil2cpp.so执行全库llvm-objdump指令扫描，收集引用0x3269000、0x3278000、0x3267000页的ADRP序列。

## SysConf两个TypeInfo槽位的交叉引用
Run26已确认 SysConf.cctor RVA 0x15A5114：
- 0x15A512C/0x15A5130：ADRP 0x3269000 + LDR [x0,#0x28]，即TypeInfo槽位0x3269028。
- 0x15A5138/0x15A513C：ADRP 0x3278000 + LDR [x0,#0xED0]，即TypeInfo槽位0x3278ED0。

Run27全库扫页后，未发现其他代码位置以同样ADRP+偏移组合直接引用这两个精确槽位；当前能定位到的直接引用仍集中在SysConf.cctor内。这能确认第一槽位由SysConf.cctor作为目标类初始化引用，但不能仅凭该扫描推断第二槽位的托管类名。

## 其他同页引用不能混为一谈
全库输出中还存在大量对0x3269000/0x3278000页其他偏移的引用，例如0x3269C88、0x3278D78等。它们是不同TypeInfo槽位，不能把页地址相同误判为SysConf或BUNDLEMAP_FILE_SERVER来源类。

## 结论
- SysConf类型身份已由dump.cs TypeDefIndex 8507和cctor RVA对应关系确认。
- BUNDLEMAP_FILE_SERVER仍由第二个TypeInfo槽位所指类的static_fields[0]赋值。
- 第二个TypeInfo槽位0x3278ED0的托管类名、字段名及初始化URL仍未解析。
- GAME_RES_URL仍未找到可靠写入点。
- 下一步需要从metadata registration/typeInfo table建立槽位到TypeDef的映射，或追踪相应初始化类的加载注册链；不能用字符串猜测替代。

未执行登录、设备测试、APK构建或服务端部署。
