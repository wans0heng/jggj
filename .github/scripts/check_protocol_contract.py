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
    ('Message(61001, "CSMagicCast"', "Kotlin 源码协议目录含 CSMagicCast"),
    ('Message(61011, "CSCastFire"', "Kotlin 源码协议目录含 CSCastFire"),
    ('Message(61012, "SCCastFire"', "Kotlin 源码协议目录含 SCCastFire"),
    ('Message(61367, "CSChangeDirection"', "Kotlin 源码协议目录含 CSChangeDirection"),
    ('v(4, "actualMagicSn")', "61001 field 4 名称正确"),
    ('Message(60009, "CSSynchronizePosition"', "60009 同步位置协议已迁移"),
    ('Message(60102, "CSCharacterControllerMoveInput"', "60102 摇杆移动协议已迁移"),
    ('Message(60104, "CSCharacterControllerMoveStop"', "60104 移动停止协议已迁移"),
    ('Field(5, "clientTime", WireType.FIXED64)', "60102 clientTime 为 fixed64"),
    ('Field(4, "clientTime", WireType.FIXED64)', "60104 clientTime 为 fixed64"),
    ('m(3, "casterPosition", "DVector3")', "61011 field 3 为施法位置"),
    ('m(4, "casterDirection", "DVector3")', "61011 field 4 为施法方向"),
]:
    require(token in catalog, label)

# 61012 is intentionally limited to its four source-defined fields.
# Locate the exact Message(...) declaration so adjacent entries cannot
# contaminate this field check.
import re

def message_block(message_id: int) -> str:
    match = re.search(rf'Message\\({message_id},\\s*"[^"]+"', catalog)
    require(match is not None, f"Kotlin 协议目录包含消息 {message_id}")
    start = match.start()
    next_message = re.search(r'\\n\\s*Message\\(', catalog[match.end():])
    end = match.end() + next_message.start() if next_message else len(catalog)
    return catalog[start:end]

cast_fire_reply = message_block(61012)
require('m(4, "casterPosition", "DVector3")' in cast_fire_reply and
        "casterDirection" not in cast_fire_reply,
        "61012 不添加源码未定义的方向字段")


# Login and character message schemas migrated from their C# WriteTo methods.
for token, label in [
    ('Message(30101, "CSLogin"', "30101 登录请求定义已迁移"),
    ('Message(30102, "SCLogin"', "30102 登录响应定义已迁移"),
    ('Message(30201, "CSCharacterQuery"', "30201 角色查询请求定义已迁移"),
    ('Message(30202, "SCCharacterQuery"', "30202 角色查询响应定义已迁移"),
    ('Message(30207, "CSCharacterLogin"', "30207 角色登录请求定义已迁移"),
    ('Message(30208, "SCCharacterLogin"', "30208 角色登录响应定义已迁移"),
    ('m(1, "characters", "DCharacter", repeated = true)', "角色列表 field 1 为重复 DCharacter"),
    ('"DCharacter" to listOf(', "DCharacter 嵌套数据结构已登记"),
    ('m(21, "deviceRam", "string"), v(22, "platformOS")', "登录请求末尾字段 21/22 保持原始编号"),
]:
    require(token in catalog, label)

print("所有静态协议回归检查通过。")
