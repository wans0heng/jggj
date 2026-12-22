# 2026-12-22 普通传送符 203310 与世界地图寻路传送链路

## 核心结论

普通传送符（itemSn=203310）不是通过背包点击“使用”发送 `CSItemUse(30002)`。原版客户端把它作为世界地图/寻路“立即飞行”资源，在 `NPCMod.Transfer` 中检查库存，再走 `TransferMod.GoToTaregtScene`，最终发送 `CSTransfer(30366)`。

因此，排查“普通线路使用普通传送符却提示副本内不能传送”，必须检查世界地图寻路传送入口和当前场景许可，不能继续追查回城符 `*gotomap` 或普通背包使用协议。

## 原版配置证据

原始资源 `源码/ZxGame/data/all_conf/conf_Param.tsv`：

- `PATHFINDING_MAP_ITME_SN = 203310,1`
- `PATHFINDING_MAP_FREENUM = 0`
- `PATHFINDING_MAP_MONEY_NUM = 1103,10000`
- `PATHFINDING_MAP_JINDING_SHOPSN` 为空

客户端 `NPCMod.cs`：

- `_itemSn` 读取 `PATHFINDING_MAP_ITME_SN` 的第一个值。
- `CanFreeFly()` 返回 `HeroDataMod.Inst.FreeFlyTimes < MaxTimes || ItemMod.Inst.GetItemNum(_itemSn) > 0`。
- `MaxTimes` 读取免费次数参数（VIP/特权可能增加次数）。
- `Transfer(sceneSn,pos,transferType,...)` 在满足 `CanFreeFly()` 后调用 `TransferMod.Inst.GoToTaregtScene(...)`。
- 若没有免费次数和传送符，才进入货币/购买提示分支。
- 本函数没有直接发送 `CSItemUse(30002)`；物品数量检查与传送消息发送分开执行。

客户端入口 `UI_MainMiniChatAndFunctionBtn.OnClickFlyImmediatly`：

- 读取 `ItemMod.GetItemNum(203310)`。
- 若持有物品且首次提示仍开启，弹出 `UI-TeleportTip`。
- 确认后调用 `NPCMod.TransferImmediatly()`。
- 若已有确认偏好或无物品，也会调用 `TransferImmediatly()`，后续由 `CanFreeFly` 和付费分支判断。

## 消息链路

`NPCMod.Transfer` -> `TransferMod.GoToTaregtScene` -> `TransferMod.OnCSTransfer`：

- `TransferClientType.PaidTransfer` 被映射为 `TransferType.PAID_TRANSFER`。
- 目标列表写入目标 sceneSn 和坐标（x/y/z 各乘100后取整）。
- 最后发送 `CSTransfer`，消息号30366。

注意：`TransferMod.GetIsTransfer(sceneSn)` 的参数虽名为目标sceneSn，但实际检查的是 `SceneMod.Inst.SceneConf.isTransfer`，即**当前所在场景**。如果当前场景配置错误地为0，会在客户端发送30366之前显示key 133006（“当前场景不可以传送”）并拦截。这个判断并没有检查普通传送符库存，也没有根据lineId/dungeonInstanceId判定副本。

## 目前能够确认与不能确认的事项

已确认：
1. 普通传送符203310用于世界地图寻路/立即飞行资源检查。
2. 这条路径最终走付费传送类型 `PAID_TRANSFER`，不是背包使用协议。
3. 客户端发送30366前存在当前场景 `isTransfer` 检查。
4. 普通场景配置应与副本实例分开；当前场景场景配置错误是客户端拦截的一个明确可能性。

尚未确认：
1. 服务器当前登录角色实际所在的 sceneSn、lineId、dungeonInstanceId，以及运行时读取的 `isTransfer` 值。
2. 服务器收到30366后，`PAID_TRANSFER` 分支是否将普通线路错误识别为副本。
3. 传送符扣除/免费次数扣除的服务端实际时机与响应。
4. 用户实际看到的提示是否确实是key 133006；原始本地化资源没有“副本内不能传送”这一完全相同的文案。

## 下一步定位顺序

1. 查服务端 `PAID_TRANSFER` 分支：当前场景、lineId、dungeonInstanceId与目标场景校验。
2. 查服务器发送30367失败响应的原因码，以及成功时60001场景切换。
3. 对照客户端日志确认一次失败操作是否发送30366；若没有发送，优先检查客户端当前 `SceneConf.isTransfer`、`PatchHost.BlockSceneTransfer()` 和组队跟随拦截。
4. 在有运行时证据前不放宽副本限制、不改道具配置、不改任务系统。

## 变更边界

本报告只追加只读审计结论。没有修改游戏业务代码、道具配置、任务系统或 main 分支。
