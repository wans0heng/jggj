package net.zxgl.testserver

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import java.io.File
import java.io.IOException

/** Shared storage primitives for every server feature. */
object AppFileManager {
    const val EXTRA_PICK_DIRECTORY = "net.zxgl.testserver.extra.PICK_DIRECTORY"
    const val EXTRA_SELECTED_DIRECTORY = "net.zxgl.testserver.extra.SELECTED_DIRECTORY"
    const val EXTRA_PICK_KIND = "net.zxgl.testserver.extra.PICK_KIND"
    const val EXTRA_PICK_KIND = "net.zxgl.testserver.extra.PICK_KIND"
    const val PICK_RESOURCE = "resource"
    const val PICK_CONTROL = "control"

    /** Launch the shared file browser in directory-selection mode. */
    fun directoryPickerIntent(context: Context, kind: String): Intent =
        Intent(context, ResourceManagerActivity::class.java)
            .putExtra(EXTRA_PICK_DIRECTORY, true)
            .putExtra(EXTRA_PICK_KIND, kind)

    fun hasStorageAccess(): Boolean =
        Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager()

    fun sharedStorageRoot(): File = Environment.getExternalStorageDirectory().canonicalFile

    fun canonicalDirectory(directory: File): File? {
        if (!hasStorageAccess()) return null
        val root = runCatching { sharedStorageRoot() }.getOrNull() ?: return null
        val target = runCatching { directory.canonicalFile }.getOrNull() ?: return null
        return target.takeIf { it.isDirectory && it.toPath().startsWith(root.toPath()) }
    }

    fun isInsideSharedStorage(file: File): Boolean {
        if (!hasStorageAccess()) return false
        val root = runCatching { sharedStorageRoot() }.getOrNull() ?: return false
        val target = runCatching { file.canonicalFile }.getOrNull() ?: return false
        return target.toPath().startsWith(root.toPath())
    }

    fun listDirectory(directory: File): List<File> {
        val safe = canonicalDirectory(directory) ?: throw IOException("目录不存在或不在共享存储范围内")
        if (!safe.canRead()) throw IOException("没有权限读取目录：${safe.absolutePath}")
        return safe.listFiles()?.sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() }))
            ?: throw IOException("系统无法读取目录：${safe.absolutePath}")
    }

    fun resolveChild(directory: File, name: String): File {
        require(validName(name)) { "名称不能为空，也不能包含路径分隔符" }
        val parent = canonicalDirectory(directory) ?: throw IOException("目标目录不可用")
        val target = File(parent, name).canonicalFile
        require(target.parentFile == parent) { "目标路径无效" }
        return target
    }

    fun validName(name: String): Boolean =
        name.isNotBlank() && name != "." && name != ".." &&
            !name.contains('/') && !name.contains('\\') &&
            !name.contains('\n') && !name.contains('\r')

    fun copyRecursively(source: File, target: File) {
        require(hasStorageAccess()) { "尚未获得所有文件访问权限" }
        val src = source.canonicalFile
        val dst = target.canonicalFile
        require(src.exists() && isInsideSharedStorage(src)) { "源文件不存在或不在共享存储范围内" }
        require(dst.parentFile?.isDirectory == true && isInsideSharedStorage(dst.parentFile!!)) { "目标目录不可用" }
        require(dst != src && !dst.toPath().startsWith(src.toPath())) { "不能复制到自身或子目录" }
        try {
            if (src.isDirectory) {
                if (!dst.mkdir()) throw IOException("无法创建目标文件夹")
                val children = src.listFiles() ?: throw IOException("无法读取源文件夹")
                children.forEach { child -> copyRecursively(child, File(dst, child.name)) }
            } else {
                src.copyTo(dst, overwrite = false)
            }
        } catch (e: Exception) {
            if (dst.exists()) dst.deleteRecursively()
            throw e
        }
    }

    fun deleteRecursively(file: File): Boolean {
        require(hasStorageAccess()) { "尚未获得所有文件访问权限" }
        val target = file.canonicalFile
        require(isInsideSharedStorage(target) && target != sharedStorageRoot()) {
            "不能删除共享存储根目录或范围外文件"
        }
        return target.deleteRecursively()
    }
}
