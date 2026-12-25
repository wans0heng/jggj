package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.BufferedReader
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.zip.GZIPInputStream

/**
 * Android port of ZxGame/ProtocolMap.cs.
 * The bundled table is the original ZxGame/data/protocol_map.tsv.
 */
internal object ProtocolReplyMap {
    internal data class Reply(
        val scId: Int,
        val body: ByteArray,
        val csClass: String,
        val scClass: String,
        val confidence: String
    )

    private val replies = ConcurrentHashMap<Long, Reply>()
    private val replyCounts = ConcurrentHashMap<Long, AtomicInteger>()
    private val loggedIds = ConcurrentHashMap.newKeySet<Long>()
    @Volatile private var loadedCount = 0
    @Volatile private var genericEnabled = true

    @Synchronized
    fun load(context: Context) {
        if (loadedCount > 0) return
        genericEnabled = System.getenv("ZX_GENERIC_OFF") != "1"
        val parsed = context.assets.open("data/protocol_map.tsv.gz.b64").bufferedReader().use { reader ->
            val encoded = reader.readText().trim()
            val compressed = Base64.decode(encoded, Base64.DEFAULT)
            try {
                GZIPInputStream(compressed.inputStream()).bufferedReader(Charsets.UTF_8).use { parseTsv(it) }
            } catch (ex: Exception) {
                throw IllegalStateException("协议映射压缩资源读取失败：data/protocol_map.tsv.gz.b64；${ex.javaClass.simpleName}: ${ex.message}", ex)
            }
        }
        replies.clear()
        replies.putAll(parsed)
        loadedCount = replies.size
        ServerLog.add(
            context,
            "协议通用应答映射已加载：$loadedCount 条，通用应答" +
                (if (genericEnabled) "开启" else "关闭(ZX_GENERIC_OFF=1)")
        )
    }

    internal fun parseTsv(reader: BufferedReader): Map<Long, Reply> {
        val result = linkedMapOf<Long, Reply>()
        reader.lineSequence().forEach { line ->
            if (line.isEmpty() || line.startsWith("#")) return@forEach
            val columns = line.split('\t')
            if (columns.size < 3) return@forEach
            val csId = columns[0].toLongOrNull() ?: return@forEach
            val scId = columns[1].toLongOrNull() ?: return@forEach
            if (csId !in 0L..0xffffffffL || scId !in 0L..0xffffffffL) return@forEach
            val hex = columns[2]
            // Invalid hex rows are ignored. An empty third column is a valid
            // empty default body; non-empty bodies must contain complete hex bytes.
            if (hex.length % 2 != 0 || hex.any { it.digitToIntOrNull(16) == null }) {
                return@forEach
            }
            val body = if (hex.isEmpty()) {
                ByteArray(0)
            } else {
                ByteArray(hex.length / 2) { index ->
                    hex.substring(index * 2, index * 2 + 2).toInt(16).toByte()
                }
            }
            result[csId] = Reply(
                scId.toInt(),
                body,
                columns.getOrElse(3) { "?" },
                columns.getOrElse(4) { "?" },
                columns.getOrElse(5) { "?" }
            )
        }
        return result
    }

    /** Returns the source-defined fallback reply, or null for an unmapped message. */
    fun reply(context: Context, messageId: Int, payload: ByteArray): Reply? {
        val id = messageId.toLong() and 0xffffffffL
        replyCounts.computeIfAbsent(id) { AtomicInteger() }.incrementAndGet()
        val mapped = replies[id]
        if (loggedIds.add(id)) {
            val detail = mapped?.let {
                "-> ${it.scId.toLong() and 0xffffffffL} ${it.scClass} (${it.confidence}, default ${it.body.size}B)"
            } ?: "(no server reply: uplink / high-frequency / unmapped)"
            ServerLog.add(
                context,
                "[Protocol][generic] <- $id ${payload.size}B $detail" +
                    (if (genericEnabled) "" else " [GENERIC OFF]")
            )
        }
        return if (genericEnabled) mapped else null
    }

    fun dumpStats(context: Context) {
        val summary = replyCounts.entries.sortedBy { it.key }.joinToString("\n") { (id, count) ->
            val reply = replies[id]
            "  $id x${count.get()} " + (reply?.let { "-> ${it.scId} ${it.scClass}" } ?: "(no reply)")
        }
        ServerLog.add(context, "[Protocol] triggered kinds=${replyCounts.size}, map=$loadedCount\n$summary")
    }
}
