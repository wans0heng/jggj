package net.zxgl.testserver

import android.content.Context
import kotlin.math.roundToLong

/**
 * Resolves the original client's two-layer PK configuration:
 * conf_Scene.pkmode -> conf_PkModeSet.available/initial, then
 * CSChangePkmode.pkModeSelected -> conf_PKModeSelected.sn -> pkSn.
 */
internal object PkModeCatalog {
    private val knownModeBits = setOf(1, 2, 4, 8, 16, 32, 64)

    data class ScenePolicy(
        val sceneSn: Int,
        val modeSetSn: Int,
        val availableMask: Int,
        val initialMode: Int,
        val hasPkLine: Boolean,
        val protect: Boolean
    ) {
        val availableModeCount: Int get() = Integer.bitCount(availableMask)
        val canSwitchMode: Boolean get() = availableModeCount >= 2
        fun canSwitchMode(roleLevel: Int, protectLevel: Int): Boolean =
            canSwitchMode && (!protect || roleLevel > protectLevel)
    }

    data class Selection(
        val selectedSn: Int,
        val pkSn: Int,
        val isSect: Boolean,
        val isWhite: Boolean,
        val isRed: Boolean
    )

    data class ResolvedSelection(
        val scenePolicy: ScenePolicy,
        val selection: Selection,
        val modeBit: Int
    )

    fun scenePolicy(context: Context, sceneSn: Int): ScenePolicy? {
        if (sceneSn <= 0) return null
        val scene = OriginalClientConfigCatalog.row(
            context, "conf_Scene", "sn=?", arrayOf(sceneSn.toString())
        ) ?: return null
        val modeSetSn = (scene["pkmode"] as? Number)?.toInt() ?: return null
        if (modeSetSn <= 0) return null
        val modeSet = OriginalClientConfigCatalog.row(
            context, "conf_PkModeSet", "sn=?", arrayOf(modeSetSn.toString())
        ) ?: return null
        val available = (modeSet["available"] as? Number)?.toInt() ?: return null
        val initial = (modeSet["initial"] as? Number)?.toInt() ?: return null
        if (available <= 0 || initial !in knownModeBits || (available and initial) == 0) return null
        return ScenePolicy(
            sceneSn = sceneSn,
            modeSetSn = modeSetSn,
            availableMask = available,
            initialMode = initial,
            hasPkLine = ((scene["hasPkLine"] as? Number)?.toInt() ?: 0) != 0,
            protect = ((modeSet["protect"] as? Number)?.toInt() ?: 0) != 0
        )
    }

    fun selection(context: Context, selectedSn: Int): Selection? {
        if (selectedSn !in 1..8) return null
        val row = OriginalClientConfigCatalog.row(
            context, "conf_PKModeSelected", "sn=?", arrayOf(selectedSn.toString())
        ) ?: return null
        val pkSn = (row["pkSn"] as? Number)?.toInt() ?: return null
        if (pkSn !in knownModeBits) return null
        return Selection(
            selectedSn = selectedSn,
            pkSn = pkSn,
            isSect = ((row["isSect"] as? Number)?.toInt() ?: 0) != 0,
            isWhite = ((row["isWhite"] as? Number)?.toInt() ?: 0) != 0,
            isRed = ((row["isRed"] as? Number)?.toInt() ?: 0) != 0
        )
    }

    fun selections(context: Context): List<Selection> {
        val result = mutableListOf<Selection>()
        OriginalClientConfigCatalog.query(
            context, "conf_PKModeSelected",
            arrayOf("sn", "pkSn", "isSect", "isWhite", "isRed")
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val selectedSn = cursor.getInt(cursor.getColumnIndexOrThrow("sn"))
                val pkSn = cursor.getInt(cursor.getColumnIndexOrThrow("pkSn"))
                if (selectedSn !in 1..8 || pkSn !in knownModeBits) continue
                result += Selection(
                    selectedSn = selectedSn,
                    pkSn = pkSn,
                    isSect = cursor.getInt(cursor.getColumnIndexOrThrow("isSect")) != 0,
                    isWhite = cursor.getInt(cursor.getColumnIndexOrThrow("isWhite")) != 0,
                    isRed = cursor.getInt(cursor.getColumnIndexOrThrow("isRed")) != 0
                )
            }
        }
        return result
    }

    fun initialSelection(context: Context, policy: ScenePolicy): Selection? =
        initialSelection(policy.initialMode, selections(context))
            ?.takeIf { resolve(policy, it) != null }

    fun resolve(policy: ScenePolicy, selection: Selection): ResolvedSelection? {
        if (selection.selectedSn !in 1..8 || selection.pkSn !in knownModeBits) return null
        if ((policy.availableMask and selection.pkSn) == 0) return null
        return ResolvedSelection(policy, selection, selection.pkSn)
    }

    fun initialSelection(
        initialMode: Int,
        candidates: Collection<Selection>
    ): Selection? = candidates
        .asSequence()
        .filter { it.pkSn == initialMode }
        .minByOrNull { it.selectedSn }

    fun protectLevel(context: Context): Int? {
        val row = OriginalClientConfigCatalog.row(
            context, "conf_Param", "sn=?", arrayOf("RROTECT_LEVEL")
        ) ?: return null
        val raw = row["value"]
        val level = when (raw) {
            is Number -> raw.toInt()
            is String -> raw.toIntOrNull()
            else -> null
        } ?: return null
        return level.takeIf { it >= 0 }
    }

    fun switchCooldownMs(context: Context): Long? {
        val row = OriginalClientConfigCatalog.row(
            context, "conf_Param", "sn=?", arrayOf("PKMODE_SWITCHE_CD")
        ) ?: return null
        val raw = row["value"]
        val seconds = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.toDoubleOrNull()
            else -> null
        } ?: return null
        return parseSwitchCooldownMs(seconds.toString())
    }

    fun parseSwitchCooldownMs(rawSeconds: String?): Long? {
        val seconds = rawSeconds?.toDoubleOrNull() ?: return null
        if (!seconds.isFinite() || seconds <= 0.0 || seconds > 600.0) return null
        return (seconds * 1000.0).roundToLong().takeIf { it > 0L }
    }

    fun isSwitchCooldownActive(nowMs: Long, lastSwitchAtMs: Long, cooldownMs: Long): Boolean {
        if (lastSwitchAtMs <= 0L || cooldownMs <= 0L) return false
        // Treat a wall-clock rollback as still inside cooldown; subtraction avoids addition overflow.
        return nowMs < lastSwitchAtMs || nowMs - lastSwitchAtMs < cooldownMs
    }

    fun resolve(context: Context, sceneSn: Int, selectedSn: Int): ResolvedSelection? {
        val policy = scenePolicy(context, sceneSn) ?: return null
        val selection = selection(context, selectedSn) ?: return null
        return resolve(policy, selection)
    }
}
