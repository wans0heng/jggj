# 2026-12-22 角色ID1普通传送符测试发放

## 已提交的代码改动

文件：`android-test-server/app/src/main/java/net/zxgl/testserver/GameDatabase.kt`

在 `ensureStarterInventory(roleId)` 的 `roleId == 1L` 分支中增加一次性发放：

- 角色：roleId=1
- 道具：itemSn=203310（普通传送符）
- 数量：500
- 品质：0
- 背包：bagType=1，pageId=0
- 原版配置堆叠上限：999（原始 conf_Item.tsv 的 overlapNum）
- grantKey：`role-1-world-map-teleport-talisman-203310-v1`

使用现有 `addInventoryItems` 事务与 `inventory_grants` 发放账本。登录初始化重复执行时，grantKey 会阻止重复发放；若角色已有同品质堆叠，会先补入已有堆叠，余量按999上限拆分。此次发放只针对角色ID1，不向其他角色发放。

## 生效条件

这不是直接修改用户设备中的SQLite数据库。需要构建并安装包含该提交的新服务端APK，然后角色ID1重新登录，初始化逻辑才会执行。当前尚未验证设备端数据库，也尚未确认新APK构建成功，因此不能声称500张已经实际到账。

## 传送问题排查继续方向

普通传送符203310是世界地图寻路资源，`conf_Item.tsv` 的 `overlapNum=999`。后续继续追查服务端 `PAID_TRANSFER` 对当前场景与副本实例的判定；本次发放改动不改变传送权限、不改副本限制。

## 边界

只改角色1登录初始化的测试物品发放；未改任务、道具配置、装备、传送规则或 main 分支。
