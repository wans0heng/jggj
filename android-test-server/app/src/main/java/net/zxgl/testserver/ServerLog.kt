package net.zxgl.testserver

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ServerLog {
    private const val MAX_LINES = 500
    private const val MAX_FILE_BYTES = 256 * 1024L
    private const val MAX_TOTAL_BYTES = 2 * 1024 * 1024L
    private const val RETENTION_DAYS = 7
    private const val FILE_PREFIX = "server-runtime-"
    private const val FILE_SUFFIX = ".log"
    private val lock = Any()
    private val lines = ArrayDeque<String>()
    // Raw packet boundary logs are useful for first-seen diagnosis, but repeated
    // frames with the same connection/message ID drown out business-level events.
    private val packetLogLastAt = mutableMapOf<String, Long>()
    private var initialized = false
    private var currentDay = ""
    private var lastCleanupDay = ""
    private lateinit var logDirectory: File
    private lateinit var logFile: File

    private fun dayStamp(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun fileForDay(day: String): File =
        File(logDirectory, "$FILE_PREFIX$day$FILE_SUFFIX")

    private fun logFiles(): List<File> =
        logDirectory.listFiles()
            ?.filter { it.isFile && it.name.startsWith(FILE_PREFIX) && it.name.endsWith(FILE_SUFFIX) }
            ?.sortedBy { it.name }
            ?: emptyList()

    /**
     * 高频移动同步包每秒会产生多条日志，会淹没任务/交互诊断信息。
     * 只过滤移动输入及其回显，不影响协议处理、广播或其他消息日志。
     */
    private fun shouldRecord(message: String): Boolean {
        return !(
            message.startsWith("TCP 收到 msgId=60102，") ||
                message.startsWith("TCP 发送 msgId=60103，") ||
                message.startsWith("CSCharacterControllerMoveInput：")
            )
    }

    fun init(context: Context) {
        synchronized(lock) {
            if (initialized) return
            logDirectory = context.applicationContext.filesDir
            currentDay = dayStamp()
            logFile = fileForDay(currentDay)
            migrateLegacyLogLocked()
            cleanupOldFilesLocked()
            val files = logFiles()
            files.flatMap { file ->
                try { file.readLines() } catch (_: Exception) { emptyList() }
            }.filter { line ->
                shouldRecord(line.substringAfter("] ", line))
            }.takeLast(MAX_LINES).forEach { lines.addLast(it) }
            initialized = true
        }
    }

    private fun isRepeatedPacketBoundary(message: String, nowMs: Long): Boolean {
        val isOutbound = message.startsWith("线路发包：")
        val isInbound = message.startsWith("线路收包：")
        if (!isOutbound && !isInbound) return false
        val connection = Regex("""conn=([^ ]+)""").find(message)?.groupValues?.get(1) ?: "?"
        val messageId = Regex("""msgId=(\\d+)""").find(message)?.groupValues?.get(1) ?: "?"
        val key = "${if (isOutbound) "out" else "in"}:$connection:$messageId"
        val intervalMs = if (isOutbound) 1_000L else 1_500L
        val previous = packetLogLastAt[key]
        if (previous != null && nowMs - previous < intervalMs) return true
        packetLogLastAt[key] = nowMs
        // Bound memory even on servers that see many short-lived connections.
        if (packetLogLastAt.size > 512) {
            val cutoff = nowMs - 60_000L
            packetLogLastAt.entries.removeAll { it.value < cutoff }
        }
        return false
    }

    fun add(context: Context, message: String) {
        if (!shouldRecord(message)) return
        init(context)
        val now = Date()
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.getDefault()).format(now)
        val line = "[$stamp] $message".replace("\n", " ")
        synchronized(lock) {
            if (isRepeatedPacketBoundary(message, now.time)) return
            if (day != currentDay) {
                currentDay = day
                logFile = fileForDay(day)
            }
            lines.addLast(line)
            while (lines.size > MAX_LINES) lines.removeFirst()
            try {
                logFile.appendText(line + "\n")
                if (logFile.length() > MAX_FILE_BYTES) {
                    logFile.writeText(logFile.readLines().takeLast(MAX_LINES).joinToString("\n", postfix = "\n"))
                }
                if (lastCleanupDay != day) cleanupOldFilesLocked()
            } catch (_: Exception) { }
        }
    }

    private fun migrateLegacyLogLocked() {
        val legacyFile = File(logDirectory, "server-runtime.log")
        if (!legacyFile.exists()) return
        try {
            if (legacyFile.length() > 0L) {
                logFile.appendText(legacyFile.readText().trimEnd() + "\n")
                if (logFile.length() > MAX_FILE_BYTES) {
                    logFile.writeText(logFile.readLines().takeLast(MAX_LINES).joinToString("\n", postfix = "\n"))
                }
            }
            legacyFile.delete()
        } catch (_: Exception) { }
    }

    private fun cleanupOldFilesLocked() {
        val now = System.currentTimeMillis()
        val retentionMs = RETENTION_DAYS * 24L * 60L * 60L * 1000L
        val files = logFiles()
        files.filter { now - it.lastModified() > retentionMs }.forEach {
            try { it.delete() } catch (_: Exception) { }
        }

        val remaining = logFiles()
        var totalBytes = remaining.sumOf { it.length() }
        for (file in remaining) {
            if (totalBytes <= MAX_TOTAL_BYTES) break
            if (file.absolutePath != (if (::logFile.isInitialized) logFile.absolutePath else "")) {
                val size = file.length()
                if (file.delete()) totalBytes -= size
            }
        }
        lastCleanupDay = dayStamp()
    }

    fun getDirectoryPath(context: Context): String {
        init(context)
        synchronized(lock) { return logDirectory.absolutePath }
    }

    fun getCurrentFilePath(context: Context): String {
        init(context)
        synchronized(lock) { return logFile.absolutePath }
    }

    fun getText(context: Context): String {
        init(context)
        synchronized(lock) {
            return if (lines.isEmpty()) "暂无运行日志" else lines.joinToString("\n")
        }
    }

    fun clear(context: Context) {
        init(context)
        synchronized(lock) {
            lines.clear()
            packetLogLastAt.clear()
            logFiles().forEach { try { it.delete() } catch (_: Exception) { } }
            currentDay = dayStamp()
            logFile = fileForDay(currentDay)
            try { logFile.writeText("") } catch (_: Exception) { }
        }
    }
}