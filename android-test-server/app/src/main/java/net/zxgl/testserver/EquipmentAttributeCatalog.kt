package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.GZIPInputStream

/** Equipment bonuses follow the source Equip.cs mapping and source config values. */
internal object EquipmentAttributeCatalog {
    private const val SOURCE_PATH = "data/all_conf/conf_Equipment.tsv"
    private const val BUNDLED_PATH = "data/equipment_attributes.bin.gz.b64"
    private val sourceToPanelKey = mapOf(11 to 10, 711 to 710, 71 to 70, 91 to 90, 111 to 110, 121 to 120)
    private val bundledPanelKeys = intArrayOf(10, 710, 70, 90, 110, 120)
    @Volatile private var loadedKey: String? = null
    @Volatile private var byItemSn: Map<Int, Map<Int, Float>>? = null

    @Synchronized private fun load(context: Context): Map<Int, Map<Int, Float>> {
        val source = ResourceCatalog.findFile(context, SOURCE_PATH)
        val key = source?.canonicalPath ?: "apk:$BUNDLED_PATH:v1"
        byItemSn?.takeIf { loadedKey == key }?.let { return it }
        val parsed = if (source != null) {
            source.bufferedReader(Charsets.UTF_8).use { parseEquipmentConfig(it.readText()) }
        } else {
            val bundled = try {
                context.applicationContext.assets.open(BUNDLED_PATH).bufferedReader(Charsets.US_ASCII).use { it.readText() }
            } catch (_: FileNotFoundException) {
                null
            }
            if (bundled != null) {
                val compressed = Base64.decode(bundled, Base64.DEFAULT)
                val payload = GZIPInputStream(ByteArrayInputStream(compressed)).use { it.readBytes() }
                parseBundledEquipmentAttributes(payload)
            } else {
                val result = linkedMapOf<Int, Map<Int, Float>>()
                context.applicationContext.assets.open("data/equipment_attributes.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val f = line.split('\t')
                        if (f.size >= 3) {
                            val sn = f[0].toIntOrNull() ?: return@forEach
                            val panelKey = f[1].toIntOrNull() ?: return@forEach
                            val value = f[2].toFloatOrNull() ?: return@forEach
                            result[sn] = result[sn].orEmpty() + (panelKey to ((result[sn]?.get(panelKey) ?: 0f) + value))
                        }
                    }
                }
                result
            }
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

    /** Binary APK fallback: ZXEA header, row count, then SN-delta varint + six uint16 min values. */
    internal fun parseBundledEquipmentAttributes(payload: ByteArray): Map<Int, Map<Int, Float>> {
        val input = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
        require(input.remaining() >= 8) { "Equipment attribute payload is truncated" }
        require(input.get().toInt().toChar() == 'Z' &&
            input.get().toInt().toChar() == 'X' &&
            input.get().toInt().toChar() == 'E' &&
            input.get().toInt().toChar() == 'A') { "Invalid equipment attribute payload magic" }
        val count = input.int
        require(count in 1..100_000) { "Invalid equipment attribute row count: $count" }
        val result = linkedMapOf<Int, Map<Int, Float>>()
        var previousSn = 0
        repeat(count) {
            val delta = readVarInt(input)
            require(delta >= 0 && previousSn <= Int.MAX_VALUE - delta) { "Invalid equipment SN delta" }
            val sn = previousSn + delta
            require(sn > 0 && input.remaining() >= bundledPanelKeys.size * 2) { "Truncated equipment attribute row" }
            val mapped = linkedMapOf<Int, Float>()
            bundledPanelKeys.forEach { panelKey ->
                val value = input.short.toInt() and 0xffff
                if (value != 0) mapped[panelKey] = value.toFloat()
            }
            result[sn] = mapped
            previousSn = sn
        }
        require(!input.hasRemaining()) { "Unexpected trailing equipment attribute bytes" }
        return result
    }

    private fun readVarInt(input: ByteBuffer): Int {
        var result = 0
        var shift = 0
        while (shift <= 28) {
            require(input.hasRemaining()) { "Truncated equipment SN varint" }
            val next = input.get().toInt() and 0xff
            result = result or ((next and 0x7f) shl shift)
            if ((next and 0x80) == 0) return result
            shift += 7
        }
        error("Equipment SN varint is too long")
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