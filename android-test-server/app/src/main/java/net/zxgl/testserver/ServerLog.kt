package net.zxgl.testserver

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ServerLog {
    private const val MAX_LINES = 1500
    // Rotate instead of truncating: diagnostic history must remain exportable.
    private const val MAX_FILE_BYTES = 1024 * 1024L
    private const val MAX_TOTAL_BYTES = 64 * 1024 * 1024L
    private const val RETENTION_DAYS = 14
    private const val FILE_PREFIX = "server-runtime-"
    private const val FILE_SUFFIX = ".log"
    private val lock = Any()
    private val lines = ArrayDeque<String>()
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
            ?.sortedWith(compareBy<File> { if (::logFile.isInitialized && it.absolutePath == logFile.absolutePath) 1 else 0 }.thenBy { it.name })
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

    fun add(context: Context, message: String) {
        if (!shouldRecord(message)) return
        init(context)
        val now = Date()
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.getDefault()).format(now)
        val line = "[$stamp] $message"
        synchronized(lock) {
            if (day != currentDay) {
                currentDay = day
                logFile = fileForDay(day)
            }
            lines.addLast(line)
            while (lines.size > MAX_LINES) lines.removeFirst()
            try {
                if (logFile.exists() && logFile.length() >= MAX_FILE_BYTES) {
                    val archiveStamp = SimpleDateFormat("yyyy-MM-dd-HHmmss-SSS", Locale.US).format(now)
                    var archive = File(logDirectory, "$FILE_PREFIX$archiveStamp$FILE_SUFFIX")
                    var suffix = 1
                    while (archive.exists()) {
                        archive = File(logDirectory, "$FILE_PREFIX$archiveStamp-$suffix$FILE_SUFFIX")
                        suffix++
                    }
                    if (logFile.renameTo(archive)) logFile = fileForDay(day)
                }
                logFile.appendText(line + "\n")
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

    /** Compact on-screen tail; the complete history is available through getExportText(). */
    fun getText(context: Context): String {
        init(context)
        synchronized(lock) {
            return if (lines.isEmpty()) "暂无运行日志" else lines.joinToString("\n")
        }
    }

    /** Reads every retained segment in chronological order, not the 1,500-line UI buffer. */
    fun getExportText(context: Context): String {
        init(context)
        synchronized(lock) {
            val content = logFiles().mapNotNull { file ->
                try { file.takeIf { it.isFile && it.length() > 0L }?.readText() } catch (_: Exception) { null }
            }
            return content.joinToString("\n").ifBlank { "暂无运行日志" }
        }
    }

    fun clear(context: Context) {
        init(context)
        synchronized(lock) {
            lines.clear()
            logFiles().forEach { try { it.delete() } catch (_: Exception) { } }
            currentDay = dayStamp()
            logFile = fileForDay(currentDay)
            try { logFile.writeText("") } catch (_: Exception) { }
        }
    }
}