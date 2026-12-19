# Il2CppDumper 异常根因与伪终端修复

日期：2026-12-19  
仓库：`wans0heng/jggj`  
分支：`server-0.5.17-protocol-repair`

## 结论

Run #50414771330 的符号映射阶段退出码 134，并非 IL2CPP 解析失败。artifact 中的 `dumper.log` 明确显示：

- Metadata Version 27 初始化成功；
- IL2CPP 文件初始化、relocations 应用成功；
- 自动识别 Il2Cpp Version 27，并切换到 27.1；
- CodeRegistration = `0x323f3a8`；
- MetadataRegistration = `0x3240820`；
- `Dumping... Done!`；
- `Generate struct... Done!`；
- `Generate dummy dll... Done!`；
- 最后在 `Console.ReadKey()` 抛出异常，因为进程没有可用控制台或 stdin 被重定向。

因此，Dumper 已完成主要 dump 生成步骤，失败发生在程序退出前等待按键的交互环节。之前将其归类为“工具处理崩溃”不够精确；现在已确定根因是 CI 非交互环境与工具 ReadKey 行为不兼容。

## 修复

工作流安装 `util-linux`，使用 `script` 创建伪终端运行 Il2CppDumper，并向伪终端输入换行，满足末尾 ReadKey。保留日志输出、失败诊断 artifact 和后续符号提取步骤。

修复提交：`d41fd4167e69983470c9a455a7f6ff911ed2d454`。

## 验证状态

- 原始 APK 下载和提取：成功。
- Il2CppDumper 主要 dump 生成：从日志确认成功。
- 符号抽取脚本：此前未执行，因为 ReadKey 异常中断了 shell 步骤。
- 伪终端修复：已提交，等待 Run #50414960737。
- 尚未确认 AssetMod 托管字段/方法名；须等待新 artifact。
- 不代表客户端已修改、APK 已构建、服务端已部署或真机登录通过。
