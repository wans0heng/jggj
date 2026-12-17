# 2026-12-17 原客户端移动同步符号初步恢复

## 证据来源
- Workflow run: 50073953312
- Commit containing extracted scan: 2e734c7 (workflow-generated)
- Branch: `server-0.5.2-client-test-gateway`
- APK SHA256: `0dd75f7b196127c6557a594441510554f4e2e4b28f321254561dcbbc54af8d3f`
- ARM64 `libil2cpp.so` SHA256: `49890e50e57c22108d0ef760dbd02832af9d11e6e6833fd4aaf08225f6d3c954`
- `global-metadata.dat` SHA256: `4f12715da172220099cec072cea98a36b8ba869b4c8af5d2a7d3dea2a64e88fd`

## 已恢复的移动同步类方法签名
扫描到 `GOEngine.Implement.GOEEntityMoveToSync`，其中：

- `OnSyncMove(Vector3 pos, Vector3 velocity, Vector3 faceDir, int moveType, double svrTime)`，Address decimal 31005172 / RVA-like address `0x1d919f4`
- `OnSyncStop(Vector3 stopPos, Vector3 faceDir, int moveType, double clientTime)`，Address 31005484 / `0x1d91b2c`
- `TryDequeuePacket(double now)`，Address 30999296 / `0x1d90300`
- `OnDequeueMovePacket(double now, MoveSyncPacket packet)`，Address 31003528 / `0x1d91388`
- `OnDequeueJumpPacket(double now, MoveSyncPacket packet)`，Address 31003688 / `0x1d91428`
- `OnJumpStop(MoveSyncPacket packet, double now)`，Address 31004360 / `0x1d916c8`
- `get_MoveProxyActor()`，Address 30997392 / `0x1d8fb90`
- `GOEActorEntity.OnSyncMove(Vector3 pos, Vector3 velocity, Vector3 faceDir, int moveType, double svrTime)`，Address 23463976 / `0x1660828`

## 输入控件线索
- `ETCJoystick.OnMoveStartHandler`, `OnMoveSpeedHandler`, `OnMoveHandler`, `OnMoveEndHandler` 均存在。
- `ETCDPad`、`ETCTouchPad` 也存在同类事件。
- 当前扫描命中的主要是这些UnityEvent类型构造器，不足以证明摇杆回调具体调用了哪个角色移动方法。

## 当前可得结论
1. 客户端有一条明确的移动同步消费路径：`MoveSyncPacket`队列 → `TryDequeuePacket` → `OnDequeueMovePacket/OnDequeueJumpPacket` → 移动逻辑。
2. 移动同步数据至少在消费接口层包含位置、速度、面向方向、移动类型和服务器时间；停止接口包含停止位置、面向方向、移动类型和客户端时间。
3. 这组签名更直接证明客户端具备接收/消费同步移动状态的逻辑；**不能据此认定它就是客户端向服务端发送的请求格式**。
4. 仍未恢复 `MoveSyncPacket` 自身字段布局、消息号、protobuf类型、客户端摇杆事件到网络发送的调用链。
5. 服务端仍没有可确认的移动消息handler，不能据此实现猜测字段的解析或位置保存。

## 下一步
对上述方法地址在同一Build ID/同一SHA256二进制上做ARM64反汇编，恢复 `MoveSyncPacket` 字段访问、队列入队点和网络层调用；同时从 `CS*` / `Send*` 方法索引反查客户端上行移动消息。完成前不修改服务端协议。
