package net.zxgl.testserver

import android.database.sqlite.SQLiteDatabase
import android.content.Context
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import java.util.zip.ZipInputStream

object DatabaseBackup {
    private const val PREFS = "database_backup"
    private const val KEY_LAST_DATE = "last_backup_date"
    private const val KEY_EXPORT_DIRECTORY = "export_directory"
    private const val AUTO_PREFIX = "zx-auto-backup-"
    private const val MIME_ZIP = "application/zip"
    private val lock = Any()

    fun getLastBackupText(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LAST_DATE, null) ?: "尚无成功备份"

    fun getInternalBackupDirectory(context: Context): File {
        val app = context.applicationContext
        val base = app.getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS) ?: app.filesDir
        return File(base, "ZXBackups").apply { if (!exists()) mkdirs() }
    }

    fun listInternalBackups(context: Context): List<File> =
        getInternalBackupDirectory(context).listFiles()
            ?.filter { it.isFile && it.name.startsWith(AUTO_PREFIX) && it.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()

    fun getInternalBackupPathText(context: Context): String =
        getInternalBackupDirectory(context).absolutePath

    fun getExportDirectoryPath(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_EXPORT_DIRECTORY, null)

    fun setExportDirectory(context: Context, directory: File) {
        val safe = AppFileManager.canonicalDirectory(directory)
            ?: throw IllegalArgumentException("所选数据库导出目录不可用")
        require(safe.canWrite()) { "所选数据库导出目录不可写" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_EXPORT_DIRECTORY, safe.canonicalPath).apply()
    }

    fun backupIfDue(context: Context, force: Boolean = false): String = synchronized(lock) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (!force && prefs.getString(KEY_LAST_DATE, null) == today) return "今天已经备份过，无需重复备份"

        val resolver = app.contentResolver
        val tempDb = File(app.cacheDir, "zx-backup-snapshot.db")
        val tempZip = File(app.cacheDir, "zx-backup-${System.currentTimeMillis()}.zip")
        try {
            tempDb.delete()
            tempZip.delete()
            val helper = TestDatabase(app)
            try {
                val db = helper.writableDatabase
                db.rawQuery("PRAGMA wal_checkpoint(FULL)", null).use { }
                val source = app.getDatabasePath("zx-test-server.db")
                check(source.exists()) { "数据库文件不存在" }
                // Hold an exclusive SQLite transaction while copying for a consistent API 26+ snapshot.
                db.beginTransaction()
                try {
                    source.inputStream().buffered().use { input ->
                        tempDb.outputStream().buffered().use { output -> input.copyTo(output) }
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            } finally {
                helper.close()
            }
            check(tempDb.exists() && tempDb.length() > 0L) { "数据库快照为空" }
            val manifest = JSONObject()
                .put("format", "zx-test-server-database-backup")
                .put("formatVersion", 1)
                .put("databaseSchemaVersion", TestDatabase.schemaVersion())
                .put("createdAt", System.currentTimeMillis())
                .put("createdAtText", SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.getDefault()).format(Date()))
                .put("appVersion", BuildConfig.VERSION_NAME)
                .put("databaseFile", "database.sqlite")
                .put("sha256", sha256(tempDb))
            ZipOutputStream(tempZip.outputStream().buffered()).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("database.sqlite"))
                tempDb.inputStream().buffered().use { input -> input.copyTo(zip) }
                zip.closeEntry()
            }
            val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val filename = "$AUTO_PREFIX$stamp.zip"
            val directory = getInternalBackupDirectory(app)
            check(directory.exists() || directory.mkdirs()) { "无法创建 APP 内置备份目录" }
            val destination = File(directory, filename)
            tempZip.inputStream().buffered().use { input ->
                destination.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            check(destination.exists() && destination.length() > 0L) { "备份文件写入后为空" }
            prefs.edit().putString(KEY_LAST_DATE, today).apply()
            pruneInternalBackups(directory)
            "备份成功：$filename（APP 内置目录）"
        } catch (e: Exception) {
            "备份失败：${e.message ?: e.javaClass.simpleName}"
        } finally {
            tempDb.delete()
            tempZip.delete()
        }
    }



    fun exportLatestBackup(context: Context): String {
        val directory = getExportDirectoryPath(context)
            ?: return "尚未设置数据库导出目录，请先点击‘选择导出目录’"
        return exportLatestBackup(context, directory)
    }

    fun exportLatestBackup(context: Context, directoryPath: String): String {
        return try {
            val directory = AppFileManager.canonicalDirectory(File(directoryPath))
                ?: throw IllegalArgumentException("所选导出目录不可用")
            require(directory.canWrite()) { "所选导出目录不可写" }
            val latest = listInternalBackups(context).firstOrNull()
                ?: throw IllegalStateException("没有可导出的数据库备份，请先执行备份")
            val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val destination = File(directory, "zx-database-export-$stamp.zip")
            latest.copyTo(destination, overwrite = false)
            "数据库备份导出成功：${destination.absolutePath}"
        } catch (e: Exception) {
            "数据库备份导出失败：${e.message ?: e.javaClass.simpleName}"
        }
    }

    fun restoreFromFile(context: Context, backupFile: File): String =
        restoreFromStream(context) { backupFile.inputStream() }

    private fun restoreFromStream(context: Context, openBackup: () -> java.io.InputStream?): String = synchronized(lock) {
        val app = context.applicationContext
        if (TestServerService.isRunning || TestServerService.serverState != "STOPPED") {
            return "请先停止测试服务端，再恢复数据库"
        }
        val tempDb = File(app.cacheDir, "zx-restore-import.db")
        val currentDb = app.getDatabasePath("zx-test-server.db")
        val stagedDb = File(currentDb.parentFile, "zx-test-server.restore.tmp")
        val previousDb = File(currentDb.parentFile, "zx-test-server.pre-restore")
        try {
            tempDb.delete()
            stagedDb.delete()
            var manifest: JSONObject? = null
            var databaseFound = false
            openBackup()?.use { raw ->
                ZipInputStream(raw.buffered()).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        when (entry.name) {
                            "manifest.json" -> manifest = JSONObject(String(readLimited(zip, 64 * 1024), Charsets.UTF_8))
                            "database.sqlite" -> {
                                var total = 0L
                                tempDb.outputStream().buffered().use { output ->
                                    val buffer = ByteArray(8192)
                                    while (true) {
                                        val count = zip.read(buffer)
                                        if (count < 0) break
                                        total += count
                                        require(total <= 256L * 1024L * 1024L) { "备份数据库超过 256MB 限制" }
                                        output.write(buffer, 0, count)
                                    }
                                }
                                databaseFound = true
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            } ?: error("无法读取备份文件")
            val info = manifest ?: error("备份缺少 manifest.json")
            require(info.optString("format") == "zx-test-server-database-backup") { "不是本 APP 的数据库备份" }
            require(info.optInt("formatVersion", -1) == 1) { "不支持的备份格式版本" }
            require(databaseFound && tempDb.exists() && tempDb.length() > 0L) { "备份中缺少数据库文件" }
            val backupSchema = info.optInt("databaseSchemaVersion", -1)
            require(backupSchema in 1..TestDatabase.schemaVersion()) { "备份数据库版本高于当前 APP，不能安全降级恢复" }
            require(info.optString("sha256") == sha256(tempDb)) { "备份校验失败，文件可能损坏" }
            val checkDb = SQLiteDatabase.openDatabase(tempDb.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            try {
                checkDb.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                    require(cursor.moveToFirst() && cursor.getString(0) == "ok") { "数据库完整性检查失败" }
                }
                checkDb.rawQuery("PRAGMA user_version", null).use { cursor ->
                    require(cursor.moveToFirst() && cursor.getInt(0) == backupSchema) { "数据库结构版本与备份清单不一致" }
                }
            } finally {
                checkDb.close()
            }
            if (currentDb.exists()) {
                val safety = backupIfDue(app, force = true)
                require(safety.startsWith("备份成功")) { "恢复前保护备份失败：$safety" }
            }
            TestDatabase(app).close()
            stagedDb.parentFile?.mkdirs()
            tempDb.inputStream().buffered().use { input ->
                stagedDb.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            previousDb.delete()
            if (currentDb.exists()) require(currentDb.renameTo(previousDb)) { "无法暂存当前数据库" }
            try {
                require(stagedDb.renameTo(currentDb)) { "无法安装恢复后的数据库" }
                previousDb.delete()
            } catch (e: Exception) {
                if (previousDb.exists()) previousDb.renameTo(currentDb)
                throw e
            }
            "数据库恢复成功。启动服务端后即可查看恢复的数据。"
        } catch (e: Exception) {
            "恢复失败：${e.message ?: e.javaClass.simpleName}"
        } finally {
            tempDb.delete()
            stagedDb.delete()
        }
    }

    private fun readLimited(input: java.io.InputStream, maxBytes: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(4096)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= maxBytes) { "备份清单过大" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun pruneInternalBackups(directory: File) {
        directory.listFiles()
            ?.filter { it.isFile && it.name.startsWith(AUTO_PREFIX) && it.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(7)
            ?.forEach { try { it.delete() } catch (_: Exception) { } }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
