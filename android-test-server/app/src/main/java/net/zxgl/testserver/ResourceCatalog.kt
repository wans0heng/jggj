package net.zxgl.testserver

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.security.MessageDigest

data class ResourceManifestSummary(
    val fileCount: Int,
    val totalBytes: Long,
    val manifestBytes: Int,
    val rootName: String
)

object ResourceCatalog {
    private const val PREFS = "resource_catalog"
    private const val KEY_TREE_URI = "tree_uri"
    private const val KEY_ROOT_PATH = "root_path"
    private const val KEY_VERSION = "resource_version"
    private const val DEFAULT_VERSION = "0.1.0"

    fun version(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_VERSION, DEFAULT_VERSION) ?: DEFAULT_VERSION

    fun setVersion(context: Context, value: String) {
        require(value.matches(Regex("[0-9]+(\\.[0-9]+){1,3}"))) { "版本号格式不正确，例如 0.1.0 或 0.1.251" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_VERSION, value).apply()
    }

    fun treeUri(context: Context): Uri? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TREE_URI, null) ?: return null
        return runCatching { Uri.parse(raw) }.getOrNull()
    }

    fun saveTreeUri(context: Context, uri: Uri) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY_ROOT_PATH).putString(KEY_TREE_URI, uri.toString()).apply()
    }

    fun saveRootPath(context: Context, directory: java.io.File) {
        require(directory.exists() && directory.isDirectory && directory.canRead() && directory.canWrite()) { "所选目录不可读写" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ROOT_PATH, directory.canonicalPath).remove(KEY_TREE_URI).apply()
    }

    fun rootPath(context: Context): java.io.File? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ROOT_PATH, null) ?: return null
        return runCatching { java.io.File(raw).canonicalFile }.getOrNull()?.takeIf { it.exists() && it.isDirectory && it.canRead() }
    }

    fun root(context: Context): DocumentFile? {
        rootPath(context)?.let { return DocumentFile.fromFile(it) }
        return treeUri(context)?.let { DocumentFile.fromTreeUri(context, it) }?.takeIf { it.exists() && it.isDirectory }
    }

    fun rootName(context: Context): String = root(context)?.name ?: "尚未选择资源目录"

    fun generateManifest(context: Context): ResourceManifestSummary {
        val pathRoot = rootPath(context)
        if (pathRoot != null) {
            val base = pathRoot.canonicalFile
            val entries = mutableListOf<String>()
            var totalBytes = 0L
            fun visit(directory: java.io.File) {
                directory.listFiles()?.sortedBy { it.name }?.forEach { child ->
                    if (child.name == "filelist.txt" || child.name.startsWith(".")) return@forEach
                    val canonical = child.canonicalFile
                    if (!canonical.toPath().startsWith(base.toPath())) return@forEach
                    if (child.isDirectory) visit(child)
                    else if (child.isFile && child.canRead()) {
                        val digest = MessageDigest.getInstance("MD5")
                        var size = 0L
                        child.inputStream().buffered().use { input ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                digest.update(buffer, 0, count)
                                size += count
                            }
                        }
                        val relative = base.toPath().relativize(canonical.toPath()).toString().replace(java.io.File.separatorChar, '/')
                        if (!relative.contains('|') && !relative.contains('\n') && !relative.contains('\r')) {
                            val md5 = digest.digest().joinToString("") { "%02x".format(it) }
                            entries.add("$relative|$md5|$size|1")
                            totalBytes += size
                        }
                    }
                }
            }
            visit(base)
            entries.sort()
            val manifest = if (entries.isEmpty()) "" else entries.joinToString(separator = "\n", postfix = "\n")
            java.io.File(base, "filelist.txt").writeText(manifest, Charsets.UTF_8)
            return ResourceManifestSummary(entries.size, totalBytes, manifest.toByteArray(Charsets.UTF_8).size, base.name)
        }

        val root = root(context) ?: throw IllegalStateException("请先选择并授权资源目录")
        val entries = mutableListOf<String>()
        var totalBytes = 0L

        fun visit(directory: DocumentFile, prefix: String) {
            directory.listFiles().forEach { child ->
                val name = child.name ?: return@forEach
                if (name == "filelist.txt" || name.startsWith(".")) return@forEach
                val relative = if (prefix.isEmpty()) name else "$prefix/$name"
                if (child.isDirectory) {
                    visit(child, relative)
                } else if (child.isFile && child.canRead() &&
                    !relative.contains('|') && !relative.contains('\n') && !relative.contains('\r')) {
                    val size = child.length()
                    val md5 = context.contentResolver.openInputStream(child.uri)?.use { input ->
                        val digest = MessageDigest.getInstance("MD5")
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count <= 0) break
                            digest.update(buffer, 0, count)
                        }
                        digest.digest().joinToString("") { "%02x".format(it) }
                    } ?: throw IllegalStateException("无法读取文件：$relative")
                    entries.add("$relative|$md5|$size|1")
                    totalBytes += size
                }
            }
        }

        visit(root, "")
        entries.sort()
        val manifest = if (entries.isEmpty()) "" else entries.joinToString(separator = "\n", postfix = "\n")
        root.findFile("filelist.txt")?.delete()
        val manifestFile = root.createFile("text/plain", "filelist.txt")
            ?: throw IllegalStateException("无法在资源目录创建 filelist.txt，请检查目录写入权限")
        context.contentResolver.openOutputStream(manifestFile.uri, "wt")?.use {
            it.write(manifest.toByteArray(Charsets.UTF_8))
        } ?: throw IllegalStateException("无法写入 filelist.txt")

        return ResourceManifestSummary(entries.size, totalBytes, manifest.toByteArray(Charsets.UTF_8).size, root.name ?: "资源目录")
    }

    fun manifestText(context: Context): String {
        rootPath(context)?.let { base ->
            val file = java.io.File(base, "filelist.txt")
            if (!file.isFile) generateManifest(context)
            return file.readText(Charsets.UTF_8)
        }
        val root = root(context) ?: throw IllegalStateException("尚未配置资源目录")
        val manifest = root.findFile("filelist.txt")
        if (manifest != null && manifest.isFile) {
            return context.contentResolver.openInputStream(manifest.uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: throw IllegalStateException("无法读取 filelist.txt")
        }
        generateManifest(context)
        return manifestText(context)
    }

    fun findFile(context: Context, relativePath: String): DocumentFile? {
        if (relativePath.isBlank() || relativePath.startsWith("/") || relativePath.contains('\\')) return null
        val segments = relativePath.split("/")
        if (segments.any { it.isBlank() || it == "." || it == ".." }) return null
        rootPath(context)?.let { base ->
            val target = runCatching { java.io.File(base, relativePath).canonicalFile }.getOrNull() ?: return null
            if (!target.toPath().startsWith(base.canonicalFile.toPath())) return null
            return target.takeIf { it.isFile && it.canRead() }?.let { DocumentFile.fromFile(it) }
        }
        var current = root(context) ?: return null
        for (segment in segments) {
            current = current.findFile(segment) ?: return null
        }
        return current.takeIf { it.isFile && it.canRead() }
    }
}
