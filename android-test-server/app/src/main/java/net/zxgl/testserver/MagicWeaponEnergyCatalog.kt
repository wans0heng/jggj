package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Source-verified recovery item values, magic-weapon IDs, and level energy capacities. */
internal object MagicWeaponEnergyCatalog {
    /**
     * The client addresses an intrinsic treasure skill by its wrapper SN:
     * base skill ID * 100 + skill level (e.g. 100001 at level 1 -> 10000101).
     */
    internal fun skillWrapperSn(skillId: Int, level: Int): Int {
        require(skillId > 0 && level > 0) { "Invalid magic treasure skill identity" }
        return Math.addExact(Math.multiplyExact(skillId, 100), level)
    }

    data class Rule(val itemSn: Int, val energy: Long)
    data class WeaponDefaults(
        val baseAttributes: List<Float>,
        val levelAttributes: List<Float>,
        val bloodRefine: List<Float>,
        val firstExSkill: Int,
        val firstExSkillLevel: Int,
        val createSn: Int,
        val exSkillList: List<Pair<Int, Int>> = listOf(firstExSkill to firstExSkillLevel)
    )

    private val sourceValues = mapOf(
        203661 to 100_000L,
        203662 to 240_000L,
        203663 to 5_000L,
        203664 to 500L,
        203665 to 1_000L,
        203666 to 10_000L
    )

    private val weaponSns = setOf(
        70013111, 70093111, 70153111, 70153112, 70153113, 70153114,
        70273111, 70273112, 70273113, 70273114, 71033111, 71153111,
        72033111, 72153111, 73033111, 73153111, 74033111, 74153111
    )

    @Volatile private var cached: Map<Int, Rule>? = null
    @Volatile private var cachedLevels: Map<Int, Long>? = null
    @Volatile private var cachedWeaponDefaults: Map<Int, WeaponDefaults>? = null

    fun get(context: Context, itemSn: Int): Rule? = load(context)[itemSn]

    fun isMagicWeapon(itemSn: Int): Boolean = itemSn in weaponSns

    fun maxEnergy(context: Context, level: Int): Long =
        maxEnergyByLevel(context)[level.coerceIn(1, 31)]
            ?: error("Missing source-verified magic weapon energy capacity for level $level")

    fun maxEnergyByLevel(context: Context): Map<Int, Long> = loadLevels(context)

    fun hasVerifiedWeaponDefaults(context: Context, itemSn: Int): Boolean =
        loadWeaponDefaults(context).containsKey(itemSn)

    fun weaponDefaults(context: Context, itemSn: Int): WeaponDefaults =
        loadWeaponDefaults(context)[itemSn]
            ?: error("Missing source-verified magic weapon defaults for item SN $itemSn")

    internal fun parseWeaponDefaults(text: String): Map<Int, WeaponDefaults> {
        val lines = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.toList()
        require(lines.firstOrNull() == "itemSn\tbaseAttr\tlevelAttr\tbloodRefine\tfirstExSkill\tfirstExSkillLevel\tcreateSn") {
            "Unexpected magic weapon defaults catalog header"
        }
        fun floats(value: String, row: Int): List<Float> = value.split(',').map {
            it.toFloatOrNull() ?: error("Invalid magic weapon attribute at row $row")
        }.also { require(it.size == 9 && it.all { number -> number.isFinite() }) {
            "Magic weapon attribute arrays at row $row must contain 9 finite values"
        } }
        return buildMap {
            lines.drop(1).forEachIndexed { index, line ->
                val row = index + 2
                val columns = line.split('\t')
                require(columns.size == 7) { "Magic weapon defaults row $row must have 6 columns" }
                val itemSn = columns[0].toIntOrNull() ?: error("Invalid magic weapon SN at row $row")
                val defaults = WeaponDefaults(
                    floats(columns[1], row),
                    floats(columns[2], row),
                    floats(columns[3], row),
                    columns[4].toIntOrNull()?.takeIf { it > 0 } ?: error("Invalid first skill at row $row"),
                    columns[5].toIntOrNull()?.takeIf { it > 0 } ?: error("Invalid first skill level at row $row"),
                    columns[6].toIntOrNull()?.takeIf { it > 0 } ?: error("Invalid create SN at row $row")
                )
                require(itemSn in weaponSns) { "Unknown magic weapon SN $itemSn at row $row" }
                require(!containsKey(itemSn)) { "Duplicate magic weapon defaults for SN $itemSn" }
                put(itemSn, defaults)
            }
        }.also { require(it.keys == weaponSns) {
            "Magic weapon defaults must cover all 18 original magic weapon SNs"
        } }
    }

    internal fun decodeConfigIntArray(value: Any?, field: String, itemSn: Int): List<Int> {
        val raw = value as? ByteArray ?: error("Original conf_Equipment.$field is not a BLOB for SN $itemSn")
        require(raw.size >= 4) { "Original conf_Equipment.$field is truncated for SN $itemSn" }
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count in 1..256 && raw.size >= 4 + count * 4) {
            "Original conf_Equipment.$field has invalid count=$count for SN $itemSn"
        }
        return List(count) { buffer.int }
    }

    private fun loadWeaponDefaults(context: Context): Map<Int, WeaponDefaults> {
        cachedWeaponDefaults?.let { return it }
        return synchronized(this) {
            cachedWeaponDefaults ?: run {
                // Attribute growth remains in its verified catalog, but intrinsic skills
                // always come from the original client's conf_Equipment BLOBs.
                val attributeRows = context.applicationContext.assets.open("data/magic_weapon_defaults.tsv")
                    .bufferedReader(Charsets.UTF_8).use { parseWeaponDefaults(it.readText()) }
                val authoritativeRows = attributeRows.mapValues { (itemSn, defaults) ->
                    val source = OriginalClientConfigCatalog.equipment(context, itemSn)
                        ?: error("Missing original conf_Equipment row for magic treasure SN $itemSn")
                    val skills = decodeConfigIntArray(source["exSkill"], "exSkill", itemSn)
                    val levels = decodeConfigIntArray(source["exSkillLevel"], "exSkillLevel", itemSn)
                    require(levels.size == skills.size) {
                        "Original conf_Equipment exSkill/exSkillLevel length mismatch for SN $itemSn"
                    }
                    val skillList = skills.mapIndexed { index, skillId ->
                        require(skillId > 0) { "Invalid original exSkill[$index] for SN $itemSn" }
                        val level = levels.getOrNull(index) ?: 1
                        require(level > 0) { "Invalid original exSkillLevel[$index] for SN $itemSn" }
                        skillId to level
                    }
                    defaults.copy(
                        firstExSkill = skillList.first().first,
                        firstExSkillLevel = skillList.first().second,
                        exSkillList = skillList
                    )
                }
                require(authoritativeRows.keys == weaponSns) {
                    "Original conf_Equipment intrinsic skills must cover all 18 magic treasure SNs"
                }
                authoritativeRows.also { cachedWeaponDefaults = it }
            }
        }
    }

    internal fun parseLevels(text: String): Map<Int, Long> {
        val lines = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.toList()
        require(lines.firstOrNull() == "level\tmaxEnergy") { "Unexpected magic weapon level catalog header" }
        return buildMap {
            lines.drop(1).forEachIndexed { index, line ->
                val columns = line.split('\t')
                require(columns.size == 2) { "Magic weapon level row ${index + 2} must have 2 columns" }
                val level = columns[0].toIntOrNull() ?: error("Invalid level at row ${index + 2}")
                val energy = columns[1].toLongOrNull() ?: error("Invalid max energy at row ${index + 2}")
                require(level in 1..31 && energy > 0L) { "Invalid magic weapon level row ${index + 2}" }
                require(!containsKey(level)) { "Duplicate magic weapon level $level" }
                put(level, energy)
            }
        }.also { parsed ->
            require(parsed.size == 31 && parsed[1] == 240L && parsed[30] == 970L && parsed[31] == 970L) {
                "Magic weapon level catalog must match the original 31-level capacity table"
            }
        }
    }

    private fun loadLevels(context: Context): Map<Int, Long> {
        cachedLevels?.let { return it }
        return synchronized(this) {
            cachedLevels ?: context.applicationContext.assets.open("data/magic_weapon_energy_levels.tsv")
                .bufferedReader(Charsets.UTF_8).use { parseLevels(it.readText()) }
                .also { cachedLevels = it }
        }
    }

    internal fun parse(text: String): Map<Int, Rule> {
        val lines = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.toList()
        require(lines.firstOrNull() == "itemSn\tenergy") { "Unexpected magic weapon energy catalog header" }
        return buildMap {
            lines.drop(1).forEachIndexed { index, line ->
                val columns = line.split('\t')
                require(columns.size == 2) { "Magic weapon energy row ${index + 2} must have 2 columns" }
                val itemSn = columns[0].toIntOrNull() ?: error("Invalid item SN at row ${index + 2}")
                val energy = columns[1].toLongOrNull() ?: error("Invalid energy at row ${index + 2}")
                require(itemSn > 0 && energy > 0) { "Invalid magic weapon energy row ${index + 2}" }
                require(!containsKey(itemSn)) { "Duplicate magic weapon energy item SN $itemSn" }
                put(itemSn, Rule(itemSn, energy))
            }
        }.also { require(it == sourceValues.mapValues { (sn, value) -> Rule(sn, value) }) {
            "Magic weapon energy catalog must match the six source-verified items"
        } }
    }

    private fun load(context: Context): Map<Int, Rule> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: context.applicationContext.assets.open("data/item_magic_weapon_energy.tsv")
                .bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                .also { cached = it }
        }
    }
}
