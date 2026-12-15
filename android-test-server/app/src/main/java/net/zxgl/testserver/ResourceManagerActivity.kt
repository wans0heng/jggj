package net.zxgl.testserver

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class ResourceManagerActivity : Activity() {
    private val requestChooseFolder = 39101
    private lateinit var versionInput: EditText
    private lateinit var statusView: TextView
    private lateinit var scanButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        content.addView(TextView(this).apply { text = "资源更新管理"; textSize = 23f })
        content.addView(TextView(this).apply {
            text = "选择一个存放测试资源的文件夹。服务端会扫描文件、计算 MD5，并生成四列资源清单。"
            textSize = 14f
            setPadding(0, 12, 0, 16)
        })
        statusView = TextView(this).apply {
            textSize = 14f
            setPadding(14, 14, 14, 14)
            setTextIsSelectable(true)
        }
        content.addView(statusView)
        content.addView(Button(this).apply {
            text = "选择资源文件夹"
            setOnClickListener { chooseFolder() }
        })
        content.addView(TextView(this).apply {
            text = "资源版本号"; textSize = 16f; setPadding(0, 20, 0, 4)
        })
        versionInput = EditText(this).apply {
            setSingleLine(true)
            hint = "例如 0.1.0"
            setText(ResourceCatalog.version(this@ResourceManagerActivity))
        }
        content.addView(versionInput)
        content.addView(Button(this).apply {
            text = "保存版本号"
            setOnClickListener {
                try {
                    ResourceCatalog.setVersion(this@ResourceManagerActivity, versionInput.text.toString().trim())
                    ServerLog.add(applicationContext, "资源版本号已设置为 ${ResourceCatalog.version(applicationContext)}")
                    refreshStatus()
                    Toast.makeText(this@ResourceManagerActivity, "资源版本号已保存", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this@ResourceManagerActivity, e.message ?: "版本号保存失败", Toast.LENGTH_LONG).show()
                }
            }
        })
        scanButton = Button(this).apply {
            text = "扫描资源并生成 filelist.txt"
            setOnClickListener { scanResources() }
        }
        content.addView(scanButton)
        content.addView(TextView(this).apply {
            text = "服务端接口（启动服务后可访问）\nGET /resource/version\nGET /resource/filelist.txt\nGET /resource/files/文件相对路径"
            textSize = 13f
            setPadding(0, 20, 0, 8)
            setTextIsSelectable(true)
        })
        content.addView(Button(this).apply { text = "返回"; setOnClickListener { finish() } })
        setContentView(ScrollView(this).apply { addView(content) })
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::statusView.isInitialized) refreshStatus()
    }

    private fun chooseFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
        }
        try {
            startActivityForResult(intent, requestChooseFolder)
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "无法打开系统文件夹选择器：${e.javaClass.simpleName}: ${e.message}")
            Toast.makeText(this, "无法打开系统文件夹选择器：${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated for compatibility with this app's Activity flow")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestChooseFolder || resultCode != RESULT_OK) return
        val uri = data?.data
        if (uri == null) {
            Toast.makeText(this, "没有收到文件夹地址，请重新选择。", Toast.LENGTH_LONG).show()
            return
        }

        val flags = data.flags and (
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        val hasRead = flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0
        val hasWrite = flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0

        try {
            // 不再预先要求 canWrite() 或强制读写标记都齐全：
            // 部分手机的 SAF Provider 会错误报告能力，最终以真实创建/写入测试为准。
            require(hasRead) { "系统没有授予读取权限，请重新选择文件夹并确认授权。" }
            require(hasWrite) { "系统没有授予写入权限。请在系统文件选择器中重新选择普通文件夹并点击“使用此文件夹”。" }

            contentResolver.takePersistableUriPermission(uri, flags)
            val root = androidx.documentfile.provider.DocumentFile.fromTreeUri(this, uri)
                ?: throw IllegalStateException("系统返回的文件夹地址无法打开，请换一个普通文件夹。")
            require(root.exists() && root.isDirectory && root.canRead()) {
                "所选位置不是可读取的文件夹，请选择手机内部存储中的普通子文件夹。"
            }

            val probe = root.createFile("text/plain", ".zx_resource_permission_test")
                ?: throw IllegalStateException("系统拒绝在该文件夹创建文件。请不要选择磁盘根目录、最近项目或云盘位置，改选 Documents 下的普通文件夹。")
            try {
                contentResolver.openOutputStream(probe.uri, "wt")?.use {
                    it.write("zx-resource-permission-ok".toByteArray(Charsets.UTF_8))
                    it.flush()
                } ?: throw IllegalStateException("文件夹已选中，但系统不允许写入。请换一个普通文件夹。")
            } finally {
                // 删除测试文件失败不代表没有写权限；保留真实授权结果并记录清理情况。
                if (probe.exists() && !probe.delete()) {
                    ServerLog.add(applicationContext, "提醒：权限测试文件未能自动删除：${probe.uri}")
                }
            }

            ResourceCatalog.saveTreeUri(this, uri)
            ServerLog.add(applicationContext, "资源目录授权成功：${root.name ?: uri}；read=true；write=true")
            Toast.makeText(this, "资源目录授权成功：${root.name ?: "已选择文件夹"}", Toast.LENGTH_LONG).show()
            refreshStatus()
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "资源目录授权失败：${e.javaClass.simpleName}: ${e.message}")
            Toast.makeText(this, "目录授权失败：${e.message ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
        }
    }

    private fun scanResources() {
        scanButton.isEnabled = false
        scanButton.text = "正在扫描并计算 MD5…"
        statusView.text = "正在扫描资源，请稍候。"
        Thread {
            val result = runCatching { ResourceCatalog.generateManifest(applicationContext) }
            runOnUiThread {
                scanButton.isEnabled = true
                scanButton.text = "扫描资源并生成 filelist.txt"
                result.onSuccess {
                    ServerLog.add(applicationContext, "资源清单生成成功：${it.fileCount} 个文件，${it.totalBytes} 字节")
                    statusView.text = "生成成功\n资源目录：${it.rootName}\n资源版本：${ResourceCatalog.version(applicationContext)}\n文件数量：${it.fileCount}\n资源总大小：${it.totalBytes} 字节\n清单大小：${it.manifestBytes} 字节\n清单位置：资源目录/filelist.txt"
                    Toast.makeText(this, "资源清单生成成功：${it.fileCount} 个文件", Toast.LENGTH_LONG).show()
                }.onFailure {
                    ServerLog.add(applicationContext, "资源清单生成失败：${it.javaClass.simpleName}: ${it.message}")
                    statusView.text = "生成失败：${it.message}"
                    Toast.makeText(this, "生成失败：${it.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun refreshStatus() {
        statusView.text = "当前资源目录：${ResourceCatalog.rootName(this)}\n当前资源版本：${ResourceCatalog.version(this)}\n清单文件：${if (ResourceCatalog.root(this)?.findFile("filelist.txt") != null) "已生成" else "尚未生成"}"
    }
}
