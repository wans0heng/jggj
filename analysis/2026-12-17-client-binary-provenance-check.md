# 2026-12-17 原始客户端二进制来源一致性检查

## 目的

确认仓库现有 run15 IL2CPP 分析结果能否用于用户之前提供的 `sjkwj.zip`，避免把不同客户端构建的函数偏移和 JSON 字段映射混为一谈。

## 哈希对照

用户 `sjkwj.zip` 的既有归档记录：
- ARM64 `libil2cpp.so` SHA-256：`62f81e117a3c2c8389170ed0af3e5a88d4d42e60bc1abbdc3b9bfd4430bae5dc`
- 该归档为部分客户端文件，不含 `assets/bin/Data` 与 `ILProject.bytes`。

仓库 `docs/analysis-results/run15/input-sha256.txt` 记录的另一份分析输入：
- APK SHA-256：`0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`
- ARM64 `libil2cpp.so` SHA-256：`49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`
- `global-metadata.dat` SHA-256：`4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`

两份 `libil2cpp.so` SHA-256 不同，故 run15 的 RVA、反汇编和类型分析不能直接作为 `sjkwj.zip` 的证据。run15 的 `client-network-findings.md` 所述包身份为 `com.pwrd.zxback.laohu`、versionName `0.1.40`、versionCode `3`，也不能据此认定与用户归档是同一构建。

## 当前可得结论

- 可以继续沿用用户归档中已记录的配置文本、ARM64 库哈希和元数据存在性等事实。
- 不能把 run15 的 ServerDataMgr RVA 或 JSON 解析结论直接套到用户归档。
- 目前 GitHub 分支只保存了用户归档的分析记录/哈希，没有保存原始 `libil2cpp.so` 与 `global-metadata.dat` 二进制；Files 当前会话/Library 检索也未找到可直接读取的 `sjkwj.zip` 附件。
- 因此本轮没有足够的原始字节去对用户构建做新的反汇编，也不应编造 ParseServerConfig 的字段映射。

## 下一步的精确目标

一旦可读取与 SHA-256 `62f81e...` 对应的 ARM64 库和匹配 metadata，应只针对该构建：
1. 从 metadata 定位 `ServerDataMgr.ParseServerConfig`、`ParseRecommendConfig`、`ParseMyServerConfig` 的 method token/RVA。
2. 反汇编函数体，跟踪 JSON key 字符串交叉引用到字段写入偏移。
3. 同样追踪顶层数组/对象键、推荐服响应和分页响应的解析入口。
4. 将每个 JSON key 与 `ServerData` 字段逐一对应，再决定是否修改服务端。
5. 修改后才 bump 版本并构建；未通过同构建静态证据或真实客户端日志前，不宣称选服成功。

## 服务端决策

本次不改 `ClientGatewayProtocol.kt`，不发布 0.5.11。现有 `id/serverId/sid` 多别名属于未验证兼容尝试；在没有同构建解析证据前，随意替换字段会扩大不确定性。
