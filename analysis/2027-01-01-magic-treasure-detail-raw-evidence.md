# 2027-01-01 — 法宝详情关联补充证据（原始配置审计产物）

来源：GitHub Actions run `53125713559`，artifact `original-passive-skill-attribute-audit`，artifact SHA-256 `09178e380187de745cbab4c5d11fd7a68ad674fb3ea3d1f658cecdd809ee67a9`。本次直接检查了该 JSON 产物，而不是仅依据先前摘要。

## 直接证据

### 八卦神掌法宝技能 Wrapper

原始 `conf_MagicWrapper` 中：

- `10000101`：skillId=100001、level=1、skillType=5、job=0、activeSkills 非空、passiveSkills 为空。
- `10000102` 至 `10000106` 同属 skillId=100001 的不同等级，均 job=0，passiveSkills 为空。
- 因此法宝技能 100001 的六个已导出等级 Wrapper 都没有引用 `conf_MagicPassiveEffect` 被动列表；不能从它们的详情链推导出鬼王技能4602的属性加成。

### 鬼王被动链

- `conf_MagicWrapper` 的 `460201/460202/460203` 分别属于 skillId=4602，job=4。
- 三个 Wrapper 的 `passiveSkills` 分别引用对应的被动效果。
- `conf_MagicPassiveEffect` 的三个被动效果 attrId 解码均为 `3161`，attrBaseValue 分别解码为 float 1、2、3。
- 这是清楚的职业被动技能链，和法宝技能100001 Wrapper不相连。

### 八卦神掌公式与战斗配置

- `conf_Formula.sn=10000101` 确实读取 `attacker.attr(3160)`，并乘以0.03。
- `conf_Formula.sn=10000121` 的公式仍为常数 `10`，语义未确认。
- `conf_Magic.sn=10000101` 的 `castActName` 是 `fqc_baguashenzhang_fb.act.txt`，`effectId1=10000101`、`effectId2=10000121`，第二效果延迟2000ms。
- 公式读取3160与技能 Wrapper 的被动列表是不同配置路径，不能因为二者都和八卦神掌相关就把鬼王4602被动合并进来。

## 对此前判断的收敛

现在可明确排除一个假设：**原始法宝技能详情链（100001）没有声明关联鬼王被动4602。** 如果客户端技能详情显示了其它职业被动效果，优先怀疑详情展示取错了职业技能列表/Wrapper，或客户端与服务端配置版本/解码规则不一致，而不是认为这是法宝技能本身的被动。

## 仍未完成

- 当前 artifact 是原始配置数据库的被动技能审计，不是用户手机当前客户端运行时属性表的哈希证明。
- 还没有从客户端 ILProject 的 EProp/属性访问器方法体确认 `attrId=3161` 到 `attr(3160)` 的映射规则。
- 还没有将客户端 config.bundle 与0.5.138服务端APK内实际打包数据库逐项比对。
- 为追踪客户端访问器，本次扩展了 `inspect-scriptlib-magic-treasure.yml` 的 IL 类型筛选关键词（加入 EProp、Attribute、AttrItem、RoleAttr、FightAttr、MagicPassiveEffect、ConfAttribute），提交 `a367b849bef8abce8d9f800df2406dd0df38f7e8`。该分支的 push 未产生可见 workflow run，因此不能声称已获得新的客户端 IL 结果。

## 结论

目前有直接配置证据证明：法宝技能100001的 Wrapper 无被动，鬼王技能4602的被动明确 job=4 且写入3161；八卦神掌公式另行读取3160。任何将4602的3161属性值直接灌入所有职业、或直接把3161当作3160的实现，均缺少依据。生产逻辑继续保持不变，等待客户端 IL 与配置版本比对。
