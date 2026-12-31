package net.zxgl.testserver

import android.content.Context
import java.io.File
import java.security.MessageDigest


data class ResourcePublishSummary(
    val fileCount: Int,
    val totalBytes: Long,
    val manifestBytes: Int,
    val sourceName: String,
    val resourceRoot: String
)

data class ResourceManifestSummary(
    val fileCount: Int,
    val totalBytes: Long,
    val manifestBytes: Int,
    val rootName: String
)

/** Resource index backed only by shared file paths; no SAF tree URI remains. */
object ResourceCatalog {
    const val CLIENT_RESOURCE_VERSION = "0.1.261"
    private const val PREFS = "resource_catalog"
    private const val KEY_ROOT_PATH = "root_path"
    private const val KEY_VERSION = "resource_version"
    private const val DEFAULT_VERSION = CLIENT_RESOURCE_VERSION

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
            .getString(KEY_ROOT_PATH, null)
        if (raw == null) {
            val bundledRoot = File(context.filesDir, "published-resources")
            if (!bundledRoot.exists() && !bundledRoot.mkdirs()) return null
            return runCatching { bundledRoot.canonicalFile }.getOrNull()
                ?.takeIf { it.isDirectory && it.canRead() && it.canWrite() }
        }
        val file = runCatching { File(raw).canonicalFile }.getOrNull()
        val internalRoot = runCatching { context.filesDir.canonicalFile.toPath() }.getOrNull()
        val selected = file?.takeIf {
            it.isDirectory && it.canRead() &&
                (AppFileManager.isInsideSharedStorage(it) ||
                    (internalRoot != null && it.toPath().startsWith(internalRoot)))
        }
        if (selected != null) return selected
        val fallback = File(context.filesDir, "published-resources")
        if (!fallback.exists() && !fallback.mkdirs()) return null
        return runCatching { fallback.canonicalFile }.getOrNull()
            ?.takeIf { it.isDirectory && it.canRead() && it.canWrite() }
    }

    /** Installs the password-login script bundle shipped inside the server APK. */
    fun installBundledResources(context: Context): ResourceManifestSummary {
        val base = rootPath(context) ?: throw IllegalStateException("无法创建内置资源目录")
        val name = "@@PATCH_BUNDLE_MD5@@.bundle"
        val expectedMd5 = name.removeSuffix(".bundle")
        val expectedBytes = @@PATCH_BUNDLE_SIZE@@L
        val versionDirectory = File(base, "android/$CLIENT_RESOURCE_VERSION")
        if (!versionDirectory.exists() && !versionDirectory.mkdirs()) {
            throw IllegalStateException("无法创建 Android 版本资源目录")
        }
        fun md5(file: File): String {
            val digest = MessageDigest.getInstance("MD5")
            file.inputStream().buffered().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
        val target = File(versionDirectory, name)
        val targetValid = target.isFile && target.length() == expectedBytes &&
            runCatching { md5(target) == expectedMd5 }.getOrDefault(false)
        if (!targetValid) {
            val temp = File(versionDirectory, ".$name.install.tmp")
            temp.delete()
            context.assets.open("bundled-resources/$name").buffered().use { input ->
                temp.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            if (temp.length() != expectedBytes || md5(temp) != expectedMd5) {
                temp.delete()
                throw IllegalStateException("内置登录资源文件 MD5/大小校验失败")
            }
            if (target.exists() && !target.delete()) {
                temp.delete()
                throw IllegalStateException("无法替换旧登录资源文件")
            }
            if (!temp.renameTo(target)) {
                temp.delete()
                throw IllegalStateException("无法安装内置登录资源文件")
            }
        }
        // Remove only previously managed MD5-named script bundles in this version directory.
        versionDirectory.listFiles()?.filter {
            it.isFile && it.name.matches(Regex("[0-9a-fA-F]{32}\\.bundle")) && it.name != name
        }?.forEach {
            if (!it.delete()) throw IllegalStateException("无法清理旧脚本资源：${it.name}")
        }
        // Keep only the active numeric client-resource version under android/.
        // Other top-level resource folders (data, all_conf, etc.) are never touched.
        val androidRoot = File(base, "android")
        androidRoot.listFiles()?.filter { child ->
            child.isDirectory &&
                child.name.matches(Regex("[0-9]+(\\.[0-9]+){1,3}")) &&
                child.name != CLIENT_RESOURCE_VERSION
        }?.forEach { staleVersionDirectory ->
            fun deleteTree(target: File) {
                if (target.isDirectory) {
                    val children = target.listFiles()
                        ?: throw IllegalStateException("无法读取旧版本资源目录：${target.absolutePath}")
                    children.forEach { deleteTree(it) }
                }
                if (!target.delete()) {
                    throw IllegalStateException("无法删除旧版本客户端资源：${target.absolutePath}")
                }
            }
            deleteTree(staleVersionDirectory)
        }
        setVersion(context, CLIENT_RESOURCE_VERSION)
        return generateManifest(context)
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
                if (child.name == "filelist.txt" || child.name.startsWith("filelist.txt.") || child.name == "update.txt" || child.name == "version.json" || child.name == "recommend.json") return@forEach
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


    fun publishFromDirectory(context: Context, sourceDirectory: File): ResourcePublishSummary {
        val source = AppFileManager.canonicalDirectory(sourceDirectory)
            ?: throw IllegalArgumentException("待更新文件夹不可用或不在手机共享存储范围内")
        val base = rootPath(context)
            ?: throw IllegalStateException("请先设置服务器资源目录")
        require(source != base &&
            !source.toPath().startsWith(base.toPath()) &&
            !base.toPath().startsWith(source.toPath())) {
            "待更新文件夹不能与资源目录相同，也不能互相包含"
        }
        require(source.canRead() && base.canRead() && base.canWrite()) {
            "待更新文件夹或资源目录没有读写权限"
        }

        var copiedCount = 0
        var copiedBytes = 0L
        val visited = HashSet<String>()

        fun copyDirectory(from: File, relative: String) {
            val canonicalFrom = from.canonicalFile
            require(canonicalFrom.toPath().startsWith(source.toPath())) {
                "源文件夹包含指向外部的链接，已停止发布：${from.name}"
            }
            if (!visited.add(canonicalFrom.path)) return
            val children = canonicalFrom.listFiles()
                ?: throw IllegalStateException("无法读取待更新文件夹：${canonicalFrom.absolutePath}")
            children.sortedBy { it.name }.forEach { child ->
                if (child.name == "filelist.txt" || child.name.startsWith("filelist.txt.")) return@forEach
                val canonicalChild = child.canonicalFile
                require(canonicalChild.toPath().startsWith(source.toPath())) {
                    "源文件夹包含指向外部的链接，已停止发布：${child.name}"
                }
                val childRelative = if (relative.isEmpty()) child.name else "$relative/${child.name}"
                require(!childRelative.contains('|') &&
                    !childRelative.contains('\n') && !childRelative.contains('\r') &&
                    !childRelative.startsWith("/") &&
                    childRelative.split("/").none { it.isBlank() || it == "." || it == ".." }) {
                    "文件路径不符合资源清单格式：$childRelative"
                }
                val destination = File(base, childRelative).canonicalFile
                require(destination.toPath().startsWith(base.toPath())) { "目标路径越界：$childRelative" }

                if (child.isDirectory) {
                    if (destination.exists() && !destination.isDirectory) {
                        throw IllegalStateException("目标位置存在同名文件，无法创建文件夹：$childRelative")
                    }
                    if (!destination.exists() && !destination.mkdirs()) {
                        throw IllegalStateException("无法创建资源文件夹：$childRelative")
                    }
                    copyDirectory(canonicalChild, childRelative)
                } else if (child.isFile) {
                    if (!child.canRead()) throw IllegalStateException("无法读取文件：${child.absolutePath}")
                    if (destination.exists() && !destination.isFile) {
                        throw IllegalStateException("目标位置存在同名文件夹：$childRelative")
                    }
                    val parent = destination.parentFile
                        ?: throw IllegalStateException("目标目录无效：$childRelative")
                    if (!parent.exists() && !parent.mkdirs()) {
                        throw IllegalStateException("无法创建目标目录：${parent.absolutePath}")
                    }
                    val temp = File(parent, ".${destination.name}.publish.tmp")
                    val backup = File(parent, ".${destination.name}.publish.bak")
                    temp.delete()
                    backup.delete()
                    child.inputStream().buffered().use { input ->
                        temp.outputStream().buffered().use { output -> input.copyTo(output) }
                    }
                    if (destination.exists() && !destination.renameTo(backup)) {
                        temp.delete()
                        throw IllegalStateException("无法暂存旧资源文件：$childRelative")
                    }
                    if (!temp.renameTo(destination)) {
                        temp.delete()
                        if (backup.exists()) backup.renameTo(destination)
                        throw IllegalStateException("无法发布资源文件：$childRelative")
                    }
                    backup.delete()
                    copiedCount++
                    copiedBytes += destination.length()
                }
            }
        }

        copyDirectory(source, "")
        val manifest = generateManifest(context)
        return ResourcePublishSummary(
            copiedCount,
            copiedBytes,
            manifest.manifestBytes,
            source.name,
            base.absolutePath
        )
    }

    fun manifestText(context: Context): String {
        val base = rootPath(context) ?: throw IllegalStateException("尚未配置资源目录")
        val manifest = File(base, "filelist.txt")
        if (!manifest.isFile) generateManifest(context)
        return manifest.readText(Charsets.UTF_8)
    }

    internal fun clientUpdateRequestRelativePath(requestPath: String, currentVersion: String): String? {
        val normalized = requestPath.removePrefix("/")
        val prefix = "android/$currentVersion/"
        if (!normalized.startsWith(prefix)) return null
        val relative = normalized.removePrefix(prefix)
        if (relative.isBlank() || relative.split("/").any { it.isBlank() || it == "." || it == ".." }) return null
        return normalized
    }

    internal fun clientUpdateRelativePath(relative: String, currentVersion: String): String? {
        val prefix = "android/$currentVersion/"
        if (!relative.startsWith(prefix)) return null
        return relative.removePrefix(prefix).takeIf { it.isNotBlank() }
    }

    internal fun clientRuntimeFileListEntry(md5: String, size: Long): String =
        "script_lib.bundle|$md5|$size|1"

    /** Runtime logical-name index consumed by AssetReferenceManager, distinct from update.txt paths. */
    fun clientRuntimeFileListText(context: Context): String {
        val base = rootPath(context) ?: throw IllegalStateException("尚未配置资源目录")
        val currentVersion = version(context)
        val bundleName = "@@PATCH_BUNDLE_MD5@@.bundle"
        val bundle = File(base, "android/$currentVersion/$bundleName")
        if (!bundle.isFile || !bundle.canRead()) {
            throw IllegalStateException("运行时脚本资源不存在：${bundle.absolutePath}")
        }
        val digest = MessageDigest.getInstance("MD5")
        bundle.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        val md5 = digest.digest().joinToString("") { "%02x".format(it) }
        if (md5 != bundleName.removeSuffix(".bundle")) {
            throw IllegalStateException("运行时脚本资源 MD5 不匹配：$md5")
        }
        return clientRuntimeFileListEntry(md5, bundle.length()) + "\n"
    }

    /**
     * Original updater format: #version header followed by filename|MD5|size|type.
     * filelist.txt is included as a downloadable payload; it does not list itself.
     */
    fun updateManifestText(context: Context): String {
        val base = rootPath(context) ?: throw IllegalStateException("尚未配置资源目录")
        val currentVersion = version(context)
        val versionDirectory = File(base, "android/$currentVersion")
        if (!versionDirectory.isDirectory && !versionDirectory.mkdirs()) {
            throw IllegalStateException("无法创建版本资源目录：$currentVersion")
        }

        // The updater adds /android/<version>/ to each entry; keep entries relative to that directory.
        val entries = manifestText(context).lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val fields = line.split('|')
                if (fields.size != 4) return@mapNotNull null
                val relative = fields[0]
                val clientRelative = clientUpdateRelativePath(relative, currentVersion)
                    ?: return@mapNotNull null
                // The original client update manifest uses the logical script bundle name.
                val publishedName = if (relative == "android/$currentVersion/@@PATCH_BUNDLE_MD5@@.bundle") {
                    "script_lib.bundle"
                } else clientRelative
                "$publishedName|${fields[1]}|${fields[2]}|${fields[3]}"
            }.toMutableList()

        // Publish filelist.txt beneath the version directory; the manifest entry is only its basename.
        val sourceFileList = File(base, "filelist.txt")
        if (sourceFileList.isFile) {
            val versionedFileList = File(versionDirectory, "filelist.txt")
            versionedFileList.writeText(clientRuntimeFileListText(context), Charsets.UTF_8)
            val digest = MessageDigest.getInstance("MD5")
            versionedFileList.inputStream().buffered().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            val md5 = digest.digest().joinToString("") { "%02x".format(it) }
            entries.add("filelist.txt|$md5|${versionedFileList.length()}|1")
        }
        val body = entries.distinct().sorted().joinToString(separator = "\n", postfix = if (entries.isEmpty()) "" else "\n")
        return "#version $currentVersion\n$body"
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
