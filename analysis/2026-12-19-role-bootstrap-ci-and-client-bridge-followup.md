# 2026-12-19：30209/30210 角色初始化与当前登录爆发复核、CI验收

## 本轮自动化构建验收

- Android Test Server CI run 50458516908（run #243）最终完成并 success，head 为 5e9b615223d337bab374cbbd54d4d6b6df5ec0e4。
- 已通过协议合同回归、网页注册回归、全量单元测试、Debug APK 构建、checksum 准备及测试 APK 上传。
- CI artifact：zx-server-0.5.21-ci-243，artifact ID 17298065705，SHA-256 d2dd4f7e39342a99fd055a1403105dcd18dbc27de8a774a40b7454e65f49210c。
- APK build run 50458516842（run #573）最终 success：永久签名 key 恢复/创建、签名 APK 构建、版本化 APK、私有 Release 资产发布全部成功。Actions artifact 因仓库额度耗尽跳过。
- Release testserver-v0.5.21 已更新，资产 zx.server0.5.21.apk，大小 1,221,239 bytes，GitHub asset SHA-256 6a065dab5c46af5f2ca3bbab07d89d2f7533ffffd5382f2634d03b5012ef7f36。
- 下载地址：https://github.com/wans0heng/jggj/releases/download/testserver-v0.5.21/zx.server0.5.21.apk

## 30209 / 30210 静态字段复核

再次对照上传的 源码/ZxGame/Build60001.cs 与当前 GameTcpProtocolServer.kt：

- 30209 内层 Human：field 1 roleId、2 name、3 characterSn=1、4 profession、5 level=1、6 MagicBlock、8 createTime、9 DressSelect、11 HP=150、12 MP=120、13 XP=0；外层 field 1 human、2 serverOpenTime、3 serverCurrTime、4 timezone=8、5/6 worldLevel=90、8/9 creatureLevel=1。当前 Kotlin 字段号及固定默认值一致；serverOpenTime 使用 now-86400000，serverCurrTime/createTime 使用当前 Unix 毫秒，与 C# 调用点一致。
- 30210：四种背包配置、22个装备槽各两种 mode、qigong/union/pet/mail、27项功能开放、13组冷却（含 -1 无限）、power、title、pay、dress、firstLogin、relationProtect、vigor、mission/recharge/marriage字段均逐项一致。
- Proto.Writer 对负数 int32 使用 sign-extended varint；与 C# 的 long -1 varint字段编码语义一致。
- 本轮没有发现 30209/30210 新的字段号或默认值差异，因此未对这两条消息作无证据修改。

## 角色进入世界仍有实质差异

- 当前 Kotlin 30207 成功后发送 30208、30209、30210，随后按当前数据库状态发送背包、装备、属性、HP、经验/货币、技能、30301、33902、60001，再发初始怪物和可能的位置恢复。
- 上传的 C# Login.cs 还会在 30210 后重放 s2cRef 参考包序列，按原顺序替换当前角色身份相关数据，并补发参考序列中的多个系统初始化包；当前 Kotlin 尚未证明与该完整参考序列等价。
- C# 参考序列中 60001/60013/40001/37814/32802/32814/33902/31027/40122 等消息各有专门处理；当前 Kotlin已有部分等价实现，但并非完整逐包覆盖。应继续按请求触发条件和客户端消费者逐条核对，不能把所有参考包盲目重放。
- 60026 仍应等待客户端发出 60002（CSSceneObjectsInView）后再回；当前实现保持此顺序。

## 客户端账号桥接状态（未闭环）

- 当前已审计 ClientPatch 只缓存成功网关响应中的 UID，并在目录 URL 缺 UID 时补 UID；它不提交原版账号密码，也不改动已有 UID。
- LoginMod 构造 CSLogin field 3/4 并经 Functions.Net.Send 发送；Native NetMod.Send 到 TcpClient.Send 的底层路径已确认，但 Functions.Net.Send 的实际委托绑定和选服后 LOGIN 状态迁移仍未确认。
- 当前 APK 的角色列表调用及 HTTP Authorization header 注入点仍未在现有证据中定位；不得假设原版客户端自动附加 Bearer。
- 用户要求的当前测试模式为免票据，服务端不应恢复短期票据校验；客户端账号密码仍需通过安全的 POST 登录桥接，不得放入 GET query 或 TCP token字段。
- 不能把当前仅修改 SERVER_LIST_HOST 的 build-local-client-patch workflow 描述成已经完成 LoginMod patch。

## 验证边界

上述结果是源码静态核对、GitHub Actions 自动化测试和 Release 元数据核验。未在 Android 真机安装该 APK，未验证网页注册后原版客户端真实登录、选区、角色列表、角色创建或场景进入成功。测试服玩法仍不完整。
