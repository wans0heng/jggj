package net.zxgl.testserver

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class ResourceManagerActivity : Activity() {
    private lateinit var rootLayout: LinearLayout
    private lateinit var fileList: LinearLayout
    private lateinit var pathView: TextView
    private lateinit var statusView: TextView
    private lateinit var versionInput: EditText
    private var currentDirectory = AppFileManager.sharedStorageRoot()
    private var clipboardFile: File? = null
    private var clipboardCut = false
    private var selectedStagingDirectory: File? = null
    private lateinit var publishButton: Button
    private val pickDirectoryMode: Boolean get() = intent.getBooleanExtra(AppFileManager.EXTRA_PICK_DIRECTORY, false)

    private fun hasAccess(): Boolean = AppFileManager.hasStorageAccess()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        refresh()
    }

    override fun onResume() {
        super.onResume()
        if (::rootLayout.isInitialized) refresh()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PICK_STAGING_DIRECTORY && resultCode == Activity.RESULT_OK) {
            val path = data?.getStringExtra(AppFileManager.EXTRA_SELECTED_DIRECTORY)
            val directory = path?.let { runCatching { AppFileManager.canonicalDirectory(File(it)) }.getOrNull() }
            if (directory == null) {
                Toast.makeText(this, "所选待更新文件夹不可用", Toast.LENGTH_LONG).show()
            } else {
                selectedStagingDirectory = directory
                Toast.makeText(this, "已选择待更新文件夹：${directory.absolutePath}", Toast.LENGTH_LONG).show()
            }
            refresh()
        }
    }

    private fun requestAccess() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName")))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            Toast.makeText(this, "请在系统设置中允许文件访问权限", Toast.LENGTH_LONG).show()
        }
    }

    private fun buildUi() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 18, 16, 18)
        }
        rootLayout.addView(TextView(this).apply { text = if (pickDirectoryMode) "选择文件夹" else "公共文件管理器"; textSize = 23f; setPadding(0, 0, 0, 8) })
        statusView = TextView(this).apply { textSize = 13f; setPadding(10, 10, 10, 10) }
        rootLayout.addView(statusView)
        rootLayout.addView(Button(this).apply { text = "授予所有文件访问权限"; setOnClickListener { requestAccess() } })
        pathView = TextView(this).apply { textSize = 12f; setTextIsSelectable(true); setPadding(6, 10, 6, 10) }
        rootLayout.addView(pathView)
        rootLayout.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(this@ResourceManagerActivity).apply { text = "返回上级"; setOnClickListener { navigate(currentDirectory.parentFile) } }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(Button(this@ResourceManagerActivity).apply { text = "新建文件夹"; setOnClickListener { createFolder() } }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(Button(this@ResourceManagerActivity).apply {
                text = if (pickDirectoryMode) "选择当前文件夹" else "设为资源目录"
                setOnClickListener { if (pickDirectoryMode) returnSelectedDirectory() else setResourceDirectory() }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        })
        rootLayout.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(this@ResourceManagerActivity).apply { text = "粘贴"; setOnClickListener { paste() } }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(Button(this@ResourceManagerActivity).apply { text = "刷新"; setOnClickListener { refresh() } }, LinearLayout.LayoutParams(0, -2, 1f))
        })
        if (!pickDirectoryMode) {
            versionInput = EditText(this).apply { setSingleLine(true); hint = "资源版本，例如 0.1.251"; setText(ResourceCatalog.version(this@ResourceManagerActivity)) }
            rootLayout.addView(versionInput)
            rootLayout.addView(Button(this).apply {
                text = "保存资源版本号"
                setOnClickListener {
                    runCatching { ResourceCatalog.setVersion(this@ResourceManagerActivity, versionInput.text.toString().trim()) }
                        .onSuccess { Toast.makeText(this@ResourceManagerActivity, "版本号已保存", Toast.LENGTH_SHORT).show(); refresh() }
                        .onFailure { Toast.makeText(this@ResourceManagerActivity, it.message ?: "保存失败", Toast.LENGTH_LONG).show() }
                }
            })
            rootLayout.addView(Button(this).apply {
                text = "扫描资源并生成 filelist.txt（计算 MD5）"
                setOnClickListener { scanResources() }
            })
            rootLayout.addView(Button(this).apply {
                text = "选择待更新文件夹"
                setOnClickListener { chooseStagingDirectory() }
            })
            publishButton = Button(this).apply {
                text = "发布待更新文件夹并生成 filelist.txt"
                isEnabled = false
                setOnClickListener { confirmPublishStagingDirectory() }
            }
            rootLayout.addView(publishButton)
        }
        rootLayout.addView(TextView(this).apply {
            text = "点击文件夹进入；长按文件或文件夹可重命名、删除、复制、剪切。"
            textSize = 12f
            setPadding(0, 8, 0, 8)
        })
        val scroll = ScrollView(this).apply { isFillViewport = true }
        fileList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(fileList)
        rootLayout.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        rootLayout.addView(Button(this).apply { text = "返回服务端主页"; setOnClickListener { finish() } })
        setContentView(rootLayout)
    }

    private fun refresh() {
        if (!::statusView.isInitialized) return
        val granted = hasAccess()
        statusView.text = if (granted) {
            "所有文件访问：已授权\n资源目录完整路径：${ResourceCatalog.rootPath(this)?.absolutePath ?: "尚未选择"}\n待发布文件夹：${selectedStagingDirectory?.absolutePath ?: "尚未选择"}\n扫描范围：资源目录及其全部子文件夹\n资源版本：${ResourceCatalog.version(this)}"
        } else {
            "所有文件访问：未授权。点击上方按钮，在系统设置中允许“访问所有文件”。"
        }
        pathView.text = "当前位置：${currentDirectory.absolutePath}"
        if (::publishButton.isInitialized) publishButton.isEnabled = selectedStagingDirectory != null && ResourceCatalog.rootPath(this) != null
        fileList.removeAllViews()
        if (!granted) {
            fileList.addView(TextView(this).apply { text = "授权后即可浏览手机内部存储。"; textSize = 15f; setPadding(8, 24, 8, 24) })
            return
        }
        val base = AppFileManager.sharedStorageRoot()
        val safe = AppFileManager.canonicalDirectory(currentDirectory) ?: base
        if (!safe.toPath().startsWith(base.toPath()) || !safe.isDirectory) currentDirectory = base
        else currentDirectory = safe
        val entries = try {
            AppFileManager.listDirectory(currentDirectory)
        } catch (e: Exception) {
            fileList.addView(TextView(this).apply {
                text = "目录读取失败：${e.message ?: "未知错误"}"
                setPadding(8, 20, 8, 20)
            })
            return
        }
        if (entries.isEmpty()) {
            fileList.addView(TextView(this).apply { text = "此文件夹为空"; setPadding(8, 20, 8, 20) })
            return
        }
        entries.forEach { file ->
            val row = TextView(this).apply {
                val symbol = if (file.isDirectory) "📁" else "📄"
                val size = if (file.isFile) " · ${formatSize(file.length())}" else ""
                text = "$symbol  ${file.name}$size"
                textSize = 15f
                setPadding(10, 13, 10, 13)
                setOnClickListener { if (file.isDirectory) navigate(file) else showInfo(file) }
                setOnLongClickListener { showActions(file); true }
            }
            fileList.addView(row)
            fileList.addView(View(this).apply { setBackgroundColor(0x22000000); layoutParams = LinearLayout.LayoutParams(-1, 1) })
        }
    }

    private fun navigate(directory: File?) {
        if (directory == null) return
        val target = AppFileManager.canonicalDirectory(directory)
        if (target == null) {
            Toast.makeText(this, "不能离开手机共享存储目录", Toast.LENGTH_SHORT).show()
            return
        }
        currentDirectory = target
        refresh()
    }

    private fun createFolder() {
        val input = EditText(this).apply { hint = "文件夹名称" }
        AlertDialog.Builder(this).setTitle("新建文件夹").setView(input).setNegativeButton("取消", null)
            .setPositiveButton("创建") { _, _ ->
                val name = input.text.toString().trim()
                if (!validName(name)) return@setPositiveButton
                val destination = runCatching { AppFileManager.resolveChild(currentDirectory, name) }.getOrNull()
                if (destination == null || !destination.mkdir()) Toast.makeText(this, "创建失败：名称已存在或没有权限", Toast.LENGTH_LONG).show()
                refresh()
            }.show()
    }

    private fun showActions(file: File) {
        AlertDialog.Builder(this).setTitle(file.name).setItems(arrayOf("重命名", "删除", "复制", "剪切")) { _, which ->
            when (which) {
                0 -> rename(file)
                1 -> AlertDialog.Builder(this).setTitle("删除确认").setMessage("确定删除“${file.name}”吗？")
                    .setNegativeButton("取消", null).setPositiveButton("删除") { _, _ ->
                        if (!runCatching { AppFileManager.deleteRecursively(file) }.getOrDefault(false))
                            Toast.makeText(this, "删除失败，可能是系统保护目录", Toast.LENGTH_LONG).show()
                        refresh()
                    }.show()
                2 -> { clipboardFile = file; clipboardCut = false; Toast.makeText(this, "已复制，进入目标目录后点击粘贴", Toast.LENGTH_SHORT).show() }
                3 -> { clipboardFile = file; clipboardCut = true; Toast.makeText(this, "已剪切，进入目标目录后点击粘贴", Toast.LENGTH_SHORT).show() }
            }
        }.show()
    }

    private fun rename(file: File) {
        val input = EditText(this).apply { setText(file.name) }
        AlertDialog.Builder(this).setTitle("重命名").setView(input).setNegativeButton("取消", null)
            .setPositiveButton("确定") { _, _ ->
                val name = input.text.toString().trim()
                if (!validName(name)) return@setPositiveButton
                val destination = runCatching { AppFileManager.resolveChild(file.parentFile ?: currentDirectory, name) }.getOrNull()
                if (destination == null || destination.exists() || !file.renameTo(destination))
                    Toast.makeText(this, "重命名失败", Toast.LENGTH_LONG).show()
                refresh()
            }.show()
    }

    private fun paste() {
        val source = clipboardFile ?: run { Toast.makeText(this, "请先长按文件选择复制或剪切", Toast.LENGTH_SHORT).show(); return }
        val target = runCatching { AppFileManager.resolveChild(currentDirectory, source.name) }.getOrNull()
        if (target == null || target.exists() || target.canonicalFile == source.canonicalFile || target.canonicalFile.toPath().startsWith(source.canonicalFile.toPath())) {
            Toast.makeText(this, "目标位置已存在同名文件，或不能复制到自身目录", Toast.LENGTH_LONG).show()
            return
        }
        try {
            if (clipboardCut && source.renameTo(target)) clipboardFile = null
            else {
                AppFileManager.copyRecursively(source, target)
                if (clipboardCut) {
                    if (!AppFileManager.deleteRecursively(source)) throw IllegalStateException("复制完成，但源文件删除失败")
                    clipboardFile = null
                }
            }
            Toast.makeText(this, "文件操作完成", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "操作失败：${e.message}", Toast.LENGTH_LONG).show()
        }
        refresh()
    }

    private fun returnSelectedDirectory() {
        val selected = currentDirectory.canonicalPath
        setResult(Activity.RESULT_OK, Intent().putExtra(AppFileManager.EXTRA_SELECTED_DIRECTORY, selected))
        finish()
    }

    private fun setResourceDirectory() {
        try {
            ResourceCatalog.saveRootPath(this, currentDirectory)
            ServerLog.add(applicationContext, "资源目录已设置：${currentDirectory.absolutePath}")
            Toast.makeText(this, "当前文件夹已设为资源目录", Toast.LENGTH_LONG).show()
            refresh()
        } catch (e: Exception) {
            Toast.makeText(this, e.message ?: "设置资源目录失败", Toast.LENGTH_LONG).show()
        }
    }


    private fun chooseStagingDirectory() {
        if (!hasAccess()) {
            requestAccess()
            return
        }
        startActivityForResult(AppFileManager.directoryPickerIntent(this), REQUEST_PICK_STAGING_DIRECTORY)
    }

    private fun confirmPublishStagingDirectory() {
        val source = selectedStagingDirectory ?: run {
            Toast.makeText(this, "请先选择待更新文件夹", Toast.LENGTH_SHORT).show()
            return
        }
        val resourceRoot = ResourceCatalog.rootPath(this) ?: run {
            Toast.makeText(this, "请先设置服务器资源目录", Toast.LENGTH_LONG).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("发布待更新资源")
            .setMessage(
                "来源文件夹：\n${source.absolutePath}\n\n服务器资源目录：\n${resourceRoot.absolutePath}\n\n程序会保留子文件夹结构；遇到同名文件时会覆盖服务器资源目录中的旧文件，然后重新生成完整 filelist.txt。是否继续？"
            )
            .setNegativeButton("取消", null)
            .setPositiveButton("开始发布") { _, _ -> publishStagingDirectory(source) }
            .show()
    }

    private fun publishStagingDirectory(source: File) {
        publishButton.isEnabled = false
        Thread {
            val result = runCatching { ResourceCatalog.publishFromDirectory(applicationContext, source) }
            runOnUiThread {
                result.onSuccess {
                    ServerLog.add(
                        applicationContext,
                        "待更新资源发布成功：来源=${source.absolutePath}，复制${it.fileCount}个文件，${it.totalBytes}字节；清单=${it.resourceRoot}/filelist.txt"
                    )
                    Toast.makeText(
                        this,
                        "发布完成：复制${it.fileCount}个文件，${formatSize(it.totalBytes)}\n清单：${it.resourceRoot}/filelist.txt",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure {
                    ServerLog.add(applicationContext, "待更新资源发布失败：${it.message}")
                    Toast.makeText(this, "发布失败：${it.message}", Toast.LENGTH_LONG).show()
                }
                refresh()
            }
        }.start()
    }

    private fun scanResources() {
        Thread {
            val result = runCatching { ResourceCatalog.generateManifest(applicationContext) }
            runOnUiThread {
                result.onSuccess {
                    ServerLog.add(applicationContext, "资源清单生成成功：${it.fileCount} 个文件，${it.totalBytes} 字节")
                    Toast.makeText(this, "递归扫描完成：${it.fileCount} 个文件，${formatSize(it.totalBytes)}\n清单：${ResourceCatalog.rootPath(this)?.absolutePath}/filelist.txt", Toast.LENGTH_LONG).show()
                }.onFailure {
                    ServerLog.add(applicationContext, "资源清单生成失败：${it.message}")
                    Toast.makeText(this, "生成失败：${it.message}", Toast.LENGTH_LONG).show()
                }
                refresh()
            }
        }.start()
    }

    private fun showInfo(file: File) {
        val detail = if (file.isFile) "文件大小：${formatSize(file.length())}\n修改时间：${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(file.lastModified()))}" else "文件夹"
        AlertDialog.Builder(this).setTitle(file.name).setMessage(detail).setPositiveButton("确定", null).show()
    }

    private fun validName(name: String): Boolean {
        if (!AppFileManager.validName(name)) {
            Toast.makeText(this, "名称不能为空，也不能包含路径分隔符", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

    companion object {
        private const val REQUEST_PICK_STAGING_DIRECTORY = 7301
    }

    private fun formatSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024L * 1024 -> "${bytes / 1024} KB"
        bytes < 1024L * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
        else -> "${bytes / (1024L * 1024 * 1024)} GB"
    }
}
