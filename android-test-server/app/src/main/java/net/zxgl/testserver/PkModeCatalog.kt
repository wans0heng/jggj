package net.zxgl.testserver

import android.content.Context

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
        val hasPkLine: Boolean
    ) {
        val availableModeCount: Int get() = Integer.bitCount(availableMask)
        val canSwitchMode: Boolean get() = availableModeCount >= 2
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
            hasPkLine = ((scene["hasPkLine"] as? Number)?.toInt() ?: 0) != 0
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

    fun resolve(context: Context, sceneSn: Int, selectedSn: Int): ResolvedSelection? {
        val policy = scenePolicy(context, sceneSn) ?: return null
        val selection = selection(context, selectedSn) ?: return null
        return resolve(policy, selection)
    }
}
