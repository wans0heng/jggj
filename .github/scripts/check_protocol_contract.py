#!/usr/bin/env python3
"""Static regression checks for source-derived protocol contracts."""
from pathlib import Path
import sys

SERVER = Path("android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt")
CATALOG = Path("android-test-server/app/src/main/java/net/zxgl/testserver/SourceProtocolContract.kt")
server = SERVER.read_text(encoding="utf-8")
catalog = CATALOG.read_text(encoding="utf-8")

def require(condition: bool, message: str) -> None:
    if not condition:
        print(f"失败：{message}")
        sys.exit(1)
    print(f"通过：{message}")

# Existing tested server paths must retain their message IDs and distinct layouts.
for token, label in [
    ("private const val CS_MAGIC_CAST = 61001", "61001 CSMagicCast 已注册"),
    ("private const val CS_CAST_FIRE = 61011", "61011 CSCastFire 已注册"),
    ("private const val SC_CAST_FIRE = 61012", "61012 SCCastFire 已注册"),
    ("private const val CS_SYNC_DIRECTION = 61367", "61367 原地转向已注册"),
]:
    require(token in server, label)

require("Proto.readBytesField(body, if (isFire) 3 else 6)" in server,
        "施法位置字段：61011 field 3 / 61001 field 6")
require("Proto.readBytesField(body, if (isFire) 4 else 3)" in server,
        "施法方向字段：61011 field 4 / 61001 field 3")
require("if (isFire) null else Proto.readVarintField(body, 4)?.toInt()" in server,
        "61001 actualMagicSn 从 field 4 读取")
require("magicCombatConfigs[magicSn]" in server,
        "现有伤害/冷却逻辑仍使用已验证的 magicSn 键")
require("actualMagicSn" in server,
        "actualMagicSn 仍保留诊断记录")
require(all(x in server for x in ("currentDirX", "currentDirY", "currentDirZ")),
        "61367 方向状态仍独立保存")

# SourceProtocolContract.kt is a Kotlin metadata conversion of the original
# ZxProtocol WriteTo contracts; it does not alter runtime packet handling.
for token, label in [
    ('id = 61001', "Kotlin 源码协议目录含 CSMagicCast"),
    ('id = 61011', "Kotlin 源码协议目录含 CSCastFire"),
    ('id = 61012', "Kotlin 源码协议目录含 SCCastFire"),
    ('id = 61367', "Kotlin 源码协议目录含 CSChangeDirection"),
    ('v(4, "actualMagicSn")', "61001 field 4 名称正确"),
    ('m(3, "casterPosition", "DVector3")', "61011 field 3 为施法位置"),
    ('m(4, "casterDirection", "DVector3")', "61011 field 4 为施法方向"),
]:
    require(token in catalog, label)

# 61012 is intentionally limited to its four source-defined fields.
cast_fire_reply = catalog.split('id = 61012', 1)[1].split('id = 61367', 1)[0]
require('m(4, "casterPosition", "DVector3")' in cast_fire_reply and
        "casterDirection" not in cast_fire_reply,
        "61012 不添加源码未定义的方向字段")

print("所有静态协议回归检查通过。")
