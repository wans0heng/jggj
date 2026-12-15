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
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, requestChooseFolder)
    }

    @Deprecated("Deprecated for compatibility with this app's Activity flow")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestChooseFolder || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try {
            require(flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0 && flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0) {
                "系统没有同时授予读取和写入权限，请重新选择并确认允许。"
            }
            contentResolver.takePersistableUriPermission(uri, flags)
            val root = androidx.documentfile.provider.DocumentFile.fromTreeUri(this, uri)
                ?: throw IllegalStateException("无法打开所选文件夹")
            require(root.exists() && root.isDirectory && root.canRead() && root.canWrite()) {
                "所选文件夹不可读写，请选择普通文件夹，例如 Documents/ZXResources。"
            }
            val probe = root.createFile("text/plain", ".zx_resource_permission_test")
                ?: throw IllegalStateException("无法在所选文件夹创建测试文件")
            contentResolver.openOutputStream(probe.uri, "wt")?.use { it.write("ok".toByteArray()) }
                ?: throw IllegalStateException("无法写入所选文件夹")
            require(probe.delete()) { "无法删除目录权限测试文件" }
            ResourceCatalog.saveTreeUri(this, uri)
            ServerLog.add(applicationContext, "资源目录授权成功：${root.name ?: uri}")
            Toast.makeText(this, "资源目录授权成功", Toast.LENGTH_LONG).show()
            refreshStatus()
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "资源目录授权失败：${e.javaClass.simpleName}: ${e.message}")
            Toast.makeText(this, "目录授权失败：${e.message}", Toast.LENGTH_LONG).show()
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
