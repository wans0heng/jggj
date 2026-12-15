package net.zxgl.testserver

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ServerLog {
    private const val MAX_LINES = 500
    private const val FILE_NAME = "server-runtime.log"
    private val lock = Any()
    private val lines = ArrayDeque<String>()
    private var initialized = false
    private lateinit var logFile: File

    fun init(context: Context) {
        synchronized(lock) {
            if (initialized) return
            logFile = File(context.applicationContext.filesDir, FILE_NAME)
            if (logFile.exists()) {
                logFile.readLines().takeLast(MAX_LINES).forEach { lines.addLast(it) }
            }
            initialized = true
        }
    }

    fun add(context: Context, message: String) {
        init(context)
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.getDefault()).format(Date())
        val line = "[$stamp] $message".replace("\n", " ")
        synchronized(lock) {
            lines.addLast(line)
            while (lines.size > MAX_LINES) lines.removeFirst()
            try {
                logFile.appendText(line + "\n")
                if (logFile.length() > 256 * 1024) {
                    logFile.writeText(lines.joinToString("\n", postfix = "\n"))
                }
            } catch (_: Exception) { }
        }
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
            try { logFile.writeText("") } catch (_: Exception) { }
        }
    }
}
