package net.zxgl.testserver

import android.content.ContentResolver
import android.database.sqlite.SQLiteDatabase
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object DatabaseBackup {
    private const val PREFS = "database_backup"
    private const val KEY_LAST_DATE = "last_backup_date"
    private const val AUTO_PREFIX = "zx-auto-backup-"
    private const val MIME_ZIP = "application/zip"
    private val lock = Any()

    fun saveTreeUri(context: Context, uri: Uri) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("tree_uri", uri.toString()).apply()
    }

    fun getTreeUri(context: Context): Uri? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("tree_uri", null)?.let { Uri.parse(it) }

    fun getLastBackupText(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LAST_DATE, null) ?: "尚无成功备份"

    fun backupIfDue(context: Context, force: Boolean = false): String = synchronized(lock) {
        val app = context.applicationContext
        val treeUri = getTreeUri(app) ?: return "未设置备份文件夹，已跳过自动备份"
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
            val document = DocumentsContract.createDocument(resolver, DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri)), MIME_ZIP, filename)
                ?: error("无法在所选文件夹创建备份文件")
            resolver.openOutputStream(document, "w")?.use { output ->
                tempZip.inputStream().buffered().use { input -> input.copyTo(output) }
            } ?: error("无法写入备份文件")
            prefs.edit().putString(KEY_LAST_DATE, today).apply()
            pruneOldBackups(resolver, treeUri)
            "备份成功：$filename"
        } catch (e: Exception) {
            "备份失败：${e.message ?: e.javaClass.simpleName}"
        } finally {
            tempDb.delete()
            tempZip.delete()
        }
    }

    private fun pruneOldBackups(resolver: ContentResolver, treeUri: Uri) {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri, DocumentsContract.getTreeDocumentId(treeUri)
        )
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        val backups = mutableListOf<Pair<Uri, Long>>()
        resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val timeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIndex) ?: continue
                if (name.startsWith(AUTO_PREFIX) && name.endsWith(".zip")) {
                    val id = cursor.getString(idIndex)
                    backups.add(Pair(
                        DocumentsContract.buildDocumentUriUsingTree(treeUri, id),
                        if (cursor.isNull(timeIndex)) 0L else cursor.getLong(timeIndex)
                    ))
                }
            }
        }
        backups.sortedByDescending { it.second }.drop(7).forEach {
            try { DocumentsContract.deleteDocument(resolver, it.first) } catch (_: Exception) { }
        }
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
