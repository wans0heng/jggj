#!/usr/bin/env python3
"""Static protocol regression checks for the Android test server.

These checks do not replace device testing. They guard known client-contract
field mappings against accidental edits while the server is being repaired.
"""
from pathlib import Path
import re
import sys

SOURCE = Path("android-test-server/app/src/main/java/net/zxgl/testserver/GameTcpProtocolServer.kt")
text = SOURCE.read_text(encoding="utf-8")

def require(condition: bool, message: str) -> None:
    if not condition:
        print(f"FAIL: {message}")
        sys.exit(1)
    print(f"PASS: {message}")

require("private const val CS_MAGIC_CAST = 61001" in text, "61001 CSMagicCast ID is registered")
require("private const val CS_CAST_FIRE = 61011" in text, "61011 CSCastFire ID is registered")
require("private const val SC_CAST_FIRE = 61012" in text, "61012 SCCastFire ID is registered")
require("private const val CS_SYNC_DIRECTION = 61367" in text, "61367 direction sync ID is registered")

# Verify the shared handler keeps the distinct field layouts of the two client messages.
require("Proto.readBytesField(body, if (isFire) 3 else 6)" in text,
        "caster position: 61011 field 3 / 61001 field 6")
require("Proto.readBytesField(body, if (isFire) 4 else 3)" in text,
        "caster direction: 61011 field 4 / 61001 field 3")
require("if (isFire) null else Proto.readVarintField(body, 4)?.toInt()" in text,
        "61001 actualMagicSn is sampled from field 4")

# Guard against silently treating the two magic identifiers as one without evidence.
handler_start = text.find("fun handleCast(body: ByteArray, isFire: Boolean)")
require(handler_start >= 0, "shared cast handler exists")
handler_end = text.find("\n            }", handler_start)
handler = text[handler_start:handler_end if handler_end >= 0 else len(text)]
require("magicCombatConfigs[magicSn]" in handler,
        "current damage/cooldown config key remains explicitly visible for review")
require("actualMagicSn" in handler,
        "actualMagicSn remains visible in cast diagnostics")

# Direction synchronization must remain a distinct incoming message path.
require("CS_SYNC_DIRECTION" in text and "currentDirX" in text and "currentDirY" in text and "currentDirZ" in text,
        "61367 direction state is retained separately from movement packets")

print("All static protocol regression checks passed.")
