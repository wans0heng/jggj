package net.zxgl.testserver

/**
 * Pure character EXP progression. Thresholds are cumulative EXP costs for advancing
 * from the supplied level to the next level. Double arithmetic avoids Float rounding
 * while comparing/subtracting the authoritative Long thresholds.
 */
internal data class CharacterLevelProgression(
    val level: Int,
    val remainingXp: Float,
    val levelsGained: List<Int>
)

internal fun calculateCharacterLevelProgression(
    startingLevel: Int,
    startingXp: Float,
    expDelta: Int,
    maxLevel: Int,
    thresholdForLevel: (Int) -> Long?
): CharacterLevelProgression {
    require(startingLevel >= 1) { "startingLevel must be positive" }
    require(startingXp.isFinite() && startingXp >= 0f) { "startingXp must be finite and non-negative" }
    require(expDelta >= 0) { "expDelta must be non-negative" }
    require(maxLevel >= 1) { "maxLevel must be positive" }

    var level = startingLevel
    var xp = startingXp.toDouble() + expDelta.toDouble()
    val gained = mutableListOf<Int>()
    while (level < maxLevel) {
        val threshold = thresholdForLevel(level)?.takeIf { it > 0L } ?: break
        if (xp < threshold.toDouble()) break
        xp -= threshold.toDouble()
        level++
        gained += level
    }
    return CharacterLevelProgression(level, xp.toFloat(), gained)
}
