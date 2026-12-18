# 转职 SN 到基础职业映射资产

日期：2026-12-18

来源：用户提供的 `源码.zip`，`源码/ZxGame/data/all_conf/conf_TransJob.tsv`。

Android 端装备简表 `equipment.tsv` 的 `profession` 字段是基础职业编号；角色数据中的 `profession` 当前存放转职 SN（默认 1001）。因此穿戴校验前必须通过本表映射。

本次从原始配置完整提取 21 条记录，字段为：

- `trans_job_sn`：conf_TransJob.sn
- `basic_job`：conf_TransJob.basicJob
- `trans_num`：conf_TransJob.transNum

关键映射：1001→1、2001→2、3001→3、4001→4。SN=1 映射 basicJob=0，表示初始/占位配置，不能解释成基础职业 1。

本次只增加原始配置映射资产和分析记录；尚未把它接入运行时代码。后续代码应对缺失 SN 返回 null，而不是默认职业 0 或放行职业限制装备。
