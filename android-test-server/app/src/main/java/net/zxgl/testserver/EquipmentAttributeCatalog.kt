package net.zxgl.testserver

import android.content.Context

/** Equipment bonuses follow the source Equip.cs mapping and source config values. */
internal object EquipmentAttributeCatalog {
    private const val SOURCE_PATH = "data/all_conf/conf_Equipment.tsv"
    internal const val EXPECTED_BUNDLED_EQUIPMENT_COUNT = 16_693
    internal const val EXPECTED_BUNDLED_ATTRIBUTE_ROWS = 17_756
    private val sourceToPanelKey = mapOf(
        11 to 10, 21 to 20, 71 to 70, 91 to 90, 111 to 110, 121 to 120,
        131 to 130, 141 to 140, 151 to 150, 761 to 760, 771 to 770,
        1161 to 1160, 1171 to 1170, 1261 to 1260, 1271 to 1270,
        1281 to 1280, 1291 to 1290, 1301 to 1300, 1321 to 1320
    )
    private val bundledPanelKeys = intArrayOf(
        10, 20, 710, 70, 90, 110, 120, 130, 140, 150, 760, 770,
        1160, 1170, 1260, 1270, 1280, 1290, 1300, 1320
    )
    @Volatile private var loadedKey: String? = null
    @Volatile private var byItemSn: Map<Int, Map<Int, Float>>? = null

    @Synchronized private fun load(context: Context): Map<Int, Map<Int, Float>> {
        val source = ResourceCatalog.findFile(context, SOURCE_PATH)
        val key = source?.canonicalPath ?: "apk:data/equipment_attributes.tsv:v1"
        byItemSn?.takeIf { loadedKey == key }?.let { return it }
        val parsed = if (source != null) {
            source.bufferedReader(Charsets.UTF_8).use { parseEquipmentConfig(it.readText()) }
        } else {
            // Never read the damaged compressed fallback; full data must come from the restored CDN TSV.
            val flatAsset = try {
                context.applicationContext.assets.open("data/equipment_attributes.tsv")
            } catch (e: java.io.FileNotFoundException) {
                throw IllegalStateException("Missing uncompressed equipment config: " + SOURCE_PATH, e)
            }
            flatAsset.bufferedReader(Charsets.UTF_8).use { parseFlatEquipmentAttributes(it.readText()) }
                .also { parsed -> validateBundledCatalog(parsed) }
        }
        loadedKey = key
        byItemSn = parsed
        return parsed
    }

    fun bonus(context: Context, equipped: List<GameDatabase.EquippedItem>): Map<Int, Float> =
        bonusFor(equipped.map { it.itemSn }, load(context))

    internal fun bonusFor(itemSns: List<Int>, catalog: Map<Int, Map<Int, Float>>): Map<Int, Float> {
        val result = mutableMapOf<Int, Float>()
        itemSns.forEach { sn -> catalog[sn].orEmpty().forEach { (key, value) -> result[key] = (result[key] ?: 0f) + value } }
        return result
    }

    /** Plain UTF-8 TSV fallback: item_sn, panel_key, bonus. */
    internal fun validateBundledCatalog(catalog: Map<Int, Map<Int, Float>>) {
        require(catalog.size == EXPECTED_BUNDLED_EQUIPMENT_COUNT) {
            "Bundled equipment attribute coverage mismatch: expected " +
                EXPECTED_BUNDLED_EQUIPMENT_COUNT + " equipment SNs, found " + catalog.size
        }
        val attributeRows = catalog.values.sumOf { it.size }
        require(attributeRows == EXPECTED_BUNDLED_ATTRIBUTE_ROWS) { "Bundled equipment attribute row mismatch: expected " + EXPECTED_BUNDLED_ATTRIBUTE_ROWS + " rows, found " + attributeRows }
        require(catalog.keys.all { it > 0 }) { "Bundled equipment catalog contains invalid SN" }
        require(catalog.values.all { attrs -> attrs.keys.all { it in bundledPanelKeys } }) {
            "Bundled equipment catalog contains an unsupported panel key"
        }
    }

    internal fun parseFlatEquipmentAttributes(text: String): Map<Int, Map<Int, Float>> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "Equipment attribute TSV is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        val snIndex = header.indexOf("item_sn")
        val keyIndex = header.indexOf("panel_key")
        val valueIndex = header.indexOf("bonus")
        require(snIndex >= 0 && keyIndex >= 0 && valueIndex >= 0) { "Invalid uncompressed equipment attribute TSV header" }
        val result = linkedMapOf<Int, MutableMap<Int, Float>>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            val sn = fields.getOrNull(snIndex)?.trim()?.toIntOrNull() ?: error("Invalid item SN at TSV row " + (index + 2))
            val key = fields.getOrNull(keyIndex)?.trim()?.toIntOrNull() ?: error("Invalid panel key at TSV row " + (index + 2))
            val value = fields.getOrNull(valueIndex)?.trim()?.toFloatOrNull() ?: error("Invalid bonus at TSV row " + (index + 2))
            require(sn > 0 && key in bundledPanelKeys && value >= 0f) { "Invalid equipment attribute at TSV row " + (index + 2) }
            val item = result.getOrPut(sn) { linkedMapOf() }
            require(!item.containsKey(key)) {
                "Duplicate equipment attribute pair at TSV row " + (index + 2) + ": " + sn + "/" + key
            }
            item[key] = value
        }
        return result
    }
    /** Mirrors original EquipAttrIndex + EQUIP_PANEL_KEY: min section value, confirmed keys only. */
    internal fun parseEquipmentConfig(text: String): Map<Int, Map<Int, Float>> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "Equipment config is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        val snIndex = header.indexOf("sn").also { require(it >= 0) }
        val keyIndex = header.indexOf("baseAttr").also { require(it >= 0) }
        val valueIndex = header.indexOf("baseAttrSectionMin").also { require(it >= 0) }
        val result = linkedMapOf<Int, Map<Int, Float>>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            val sn = fields.getOrNull(snIndex)?.trim()?.toIntOrNull() ?: error("Invalid equipment SN at row ${index + 2}")
            val keys = parseIntArray(fields.getOrNull(keyIndex)?.trim() ?: error("Missing baseAttr at row ${index + 2}"))
            val values = parseIntArray(fields.getOrNull(valueIndex)?.trim() ?: error("Missing baseAttrSectionMin at row ${index + 2}"))
            // Equip.cs skips empty arrays and processes only min(keys.Length, values.Length).
            if (sn <= 0 || keys.isEmpty() || values.isEmpty()) return@forEachIndexed
            val mapped = linkedMapOf<Int, Float>()
            repeat(minOf(keys.size, values.size)) { i ->
                sourceToPanelKey[keys[i]]?.let { panelKey ->
                    mapped[panelKey] = (mapped[panelKey] ?: 0f) + values[i].toFloat()
                }
            }
            result[sn] = mapped
        }
        return result
    }

    private fun parseIntArray(raw: String): List<Int> {
        require(raw.startsWith("[") && raw.endsWith("]")) { "Expected integer array: $raw" }
        val body = raw.substring(1, raw.length - 1).trim()
        if (body.isEmpty()) return emptyList()
        return body.split(',').map { it.trim().toInt() }
    }
}