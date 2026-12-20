# 2026-12-17 ILProject 登录选服 MethodDef 精确定位

## 本轮突破
使用 PE/CLI 元数据表结构逐表计算行大小，成功将 TypeDef 的 MethodList 映射到 MethodDef。解析器读取 #~ 表中的全部有效表，计算结束位置与流结束位置仅差 2 字节（对齐/尾部填充待核），并成功定位目标登录类型与方法索引。

## 已定位的选服方法
程序集：`a9902510919229aa1a20578c3c96d037_ILProject`

### GOEGame.Login.UI_LoginServer
| MethodDef RID | 方法 | RVA |
|---:|---|---:|
| 83049 | OnClickEnterBtn | 0x0052E948 |
| 83050 | OnClickServerBtn | 0x0052E9F0 |
| 83056 | OnSelectMyServer | 0x0052EA90 |
| 83057 | OnRefreshSelectServer | 0x0052EAD0 |
| 83059 | OnSCLoginGateway | 0x0052EB9C |

### GOEGame.Login.UI_LoginServerList
| MethodDef RID | 方法 | RVA |
|---:|---|---:|
| 83073 | LoadMyServerCallback | 0x0052F154 |
| 83074 | LoadMyServer2Callback | 0x0052F248 |
| 83075 | LoadRecommendCallback | 0x0052F33C |
| 83076 | updateServerListData | 0x0052F3A8 |
| 83077 | updateMyServerData | 0x0052F43C |
| 83078 | updateServerData | 0x0052F494 |
| 83079 | RefreshMenu | 0x0052F4EC |
| 83080 | ShowMyServerList | 0x0052F608 |
| 83081 | ShowRecommendList | 0x0052F66C |

### 列表项类型
- `UIItem_ServerList.OnClickServerBtn` RID 82902 RVA `0x0052AC9B`
- `UIItem_ServerList.SetSelected` RID 82901 RVA `0x0052AC70`
- `UIItem_ServerList.OnRefreshServerList` RID 82904 RVA `0x0052AD84`
- `UIItem_MyServer.OnClickServerBtn` RID 82875 RVA `0x0052A891`

## 解析校验
- TypeDef RID 9811 = `GOEGame.Login.UI_LoginServer`
- TypeDef RID 9813 = `GOEGame.Login.UI_LoginServerList`
- TypeDef RID 9797 = `GOEGame.Login.UIItem_ServerList`
- TypeDef RID 9793 = `GOEGame.Login.UIItem_MyServer`
- MethodDef 行大小 18 bytes；TypeDef 行大小 20 bytes；索引宽度按实际表行数和 heap flags 计算。
- #~ 表计算末尾与流末尾差 2 bytes，所有目标类型名、方法名和 RID/RVA 均已能互相对应；仍需从方法体头和 IL 指令进一步验证行为。

## 证据边界
本轮已从元数据中可靠取得目标方法名、MethodDef RID 和 RVA，但尚未解码这些 RVA 指向的方法体指令。因此不能据此宣称已确认自动选服条件或回调顺序。

## 下一步
读取并解码上述方法体，优先检查 `OnClickEnterBtn`、`OnSelectMyServer`、`OnRefreshSelectServer` 和三个服务器列表回调；据此找出单服自动选服可复用的原生逻辑。

未修改客户端或服务端，没有构建 APK；服务端 v0.5.15 保持不变。