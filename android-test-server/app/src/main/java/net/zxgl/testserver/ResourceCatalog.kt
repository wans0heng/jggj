package net.zxgl.testserver

import android.content.Context
import java.io.File
import java.security.MessageDigest

data class ResourceManifestSummary(
    val fileCount: Int,
    val totalBytes: Long,
    val manifestBytes: Int,
    val rootName: String
)

/** Resource index backed only by shared file paths; no SAF tree URI remains. */
object ResourceCatalog {
    private const val PREFS = "resource_catalog"
    private const val KEY_ROOT_PATH = "root_path"
    private const val KEY_VERSION = "resource_version"
    private const val DEFAULT_VERSION = "0.1.0"

    fun version(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_VERSION, DEFAULT_VERSION) ?: DEFAULT_VERSION

    fun setVersion(context: Context, value: String) {
        require(value.matches(Regex("[0-9]+(\\.[0-9]+){1,3}"))) {
            "版本号格式不正确，例如 0.1.0 或 0.1.251"
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_VERSION, value).apply()
    }

    fun saveRootPath(context: Context, directory: File) {
        val safe = AppFileManager.canonicalDirectory(directory)
            ?: throw IllegalArgumentException("所选目录不可用或不在手机共享存储范围内")
        require(safe.canRead() && safe.canWrite()) { "所选目录不可读写" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ROOT_PATH, safe.canonicalPath).apply()
    }

    fun rootPath(context: Context): File? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ROOT_PATH, null) ?: return null
        val file = runCatching { File(raw).canonicalFile }.getOrNull() ?: return null
        return file.takeIf { it.isDirectory && it.canRead() && AppFileManager.isInsideSharedStorage(it) }
    }

    fun root(context: Context): File? = rootPath(context)

    fun rootName(context: Context): String = root(context)?.name ?: "尚未选择资源目录"

    fun generateManifest(context: Context): ResourceManifestSummary {
        val base = rootPath(context) ?: throw IllegalStateException("请先使用公共文件管理器设置资源目录")
        require(base.canRead() && base.canWrite()) { "资源目录不可读写" }
        val entries = mutableListOf<String>()
        val visited = HashSet<String>()
        var totalBytes = 0L

        fun visit(directory: File) {
            val canonicalDirectory = directory.canonicalFile
            if (!canonicalDirectory.toPath().startsWith(base.toPath())) return
            if (!visited.add(canonicalDirectory.path)) return
            val children = canonicalDirectory.listFiles()
                ?: throw IllegalStateException("无法读取资源目录：${canonicalDirectory.name}")
            children.sortedBy { it.name }.forEach { child ->
                if (child.name == "filelist.txt" || child.name.startsWith("filelist.txt.") || child.name.startsWith(".")) return@forEach
                val canonical = runCatching { child.canonicalFile }.getOrNull() ?: return@forEach
                if (!canonical.toPath().startsWith(base.toPath())) return@forEach
                if (child.isDirectory) {
                    visit(canonical)
                } else if (child.isFile && child.canRead()) {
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
                    val relative = base.toPath().relativize(canonical.toPath()).toString()
                        .replace(File.separatorChar, '/')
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
        val target = File(base, "filelist.txt")
        val temp = File(base, "filelist.txt.tmp")
        temp.writeText(manifest, Charsets.UTF_8)
        val previous = File(base, "filelist.txt.previous")
        previous.delete()
        if (target.exists() && !target.renameTo(previous)) {
            temp.delete()
            throw IllegalStateException("无法暂存旧 filelist.txt")
        }
        if (!temp.renameTo(target)) {
            temp.delete()
            if (previous.exists()) previous.renameTo(target)
            throw IllegalStateException("无法保存 filelist.txt")
        }
        previous.delete()
        return ResourceManifestSummary(entries.size, totalBytes, manifest.toByteArray(Charsets.UTF_8).size, base.name)
    }

    fun manifestText(context: Context): String {
        val base = rootPath(context) ?: throw IllegalStateException("尚未配置资源目录")
        val manifest = File(base, "filelist.txt")
        if (!manifest.isFile) generateManifest(context)
        return manifest.readText(Charsets.UTF_8)
    }

    fun findFile(context: Context, relativePath: String): File? {
        if (relativePath.isBlank() || relativePath.startsWith("/") ||
            relativePath.contains('\\') || relativePath.contains('\n') || relativePath.contains('\r')) return null
        val segments = relativePath.split("/")
        if (segments.any { it.isBlank() || it == "." || it == ".." }) return null
        val base = rootPath(context) ?: return null
        val target = runCatching { File(base, relativePath).canonicalFile }.getOrNull() ?: return null
        if (!target.toPath().startsWith(base.toPath())) return null
        return target.takeIf { it.isFile && it.canRead() }
    }
}
