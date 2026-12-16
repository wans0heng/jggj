package net.zxgl.testserver

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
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
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var version: EditText
    private lateinit var generate: Button
    private var current = AppFileManager.sharedStorageRoot()
    private val picking get() = intent.getBooleanExtra(AppFileManager.EXTRA_PICK_DIRECTORY, false)
    private val pickKind get() = intent.getStringExtra(AppFileManager.EXTRA_PICK_KIND) ?: AppFileManager.PICK_RESOURCE
    private val bg = Color.rgb(246,247,250)
    private val ink = Color.rgb(35,42,54)
    private val muted = Color.rgb(112,120,132)
    private val accent = Color.rgb(42,145,132)

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); buildUi(); refreshStatus() }
    override fun onResume() { super.onResume(); if (::status.isInitialized) refreshStatus() }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK_RESOURCE && requestCode != PICK_CONTROL) return
        if (resultCode == RESULT_OK) {
            val path = data?.getStringExtra(AppFileManager.EXTRA_SELECTED_DIRECTORY)
            val directory = path?.let { File(it) }
            try {
                if (directory == null) throw IllegalArgumentException("未收到所选文件夹")
                if (requestCode == PICK_RESOURCE) ResourceCatalog.saveRootPath(this, directory)
                else ResourceCatalog.saveControlRootPath(this, directory)
                toast(if (requestCode == PICK_RESOURCE) "游戏资源目录已保存" else "更新控制目录已保存")
            } catch (e: Exception) { toast(e.message ?: "保存目录失败") }
        }
        buildUi()
        refreshStatus()
    }

    private fun buildUi() {
        root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(24),dp(18),dp(22)); setBackgroundColor(bg) }
        root.addView(TextView(this).apply {
            text = if (picking) if (pickKind == AppFileManager.PICK_CONTROL) "选择更新控制文件夹" else "选择游戏资源文件夹" else "更新文件设置"
            textSize=23f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink)
        })
        root.addView(TextView(this).apply {
            text=if (picking) "进入目标文件夹后，确认选择当前文件夹。" else "分别设置游戏资源和原版更新控制文件。"
            textSize=13f; setTextColor(muted); setPadding(0,dp(6),0,dp(16))
        })
        status=TextView(this).apply { textSize=13f; setTextColor(ink); setPadding(dp(12),dp(12),dp(12),dp(12)); background=rounded(Color.WHITE,12) }
        if (picking) {
            root.addView(status,match())
            gap(root,10)
            root.addView(btn("返回上级文件夹",Color.rgb(225,229,231),ink) { current.parentFile?.let { navigate(it) } },match())
            gap(root,8)
            root.addView(btn("选择当前文件夹",accent,Color.WHITE) {
                val safe=AppFileManager.canonicalDirectory(current)
                if (safe==null) toast("当前文件夹不可用") else {
                    setResult(RESULT_OK,Intent().putExtra(AppFileManager.EXTRA_SELECTED_DIRECTORY,safe.canonicalPath)); finish()
                }
            },match())
            gap(root,10)
            val scroll=ScrollView(this).apply { isFillViewport=true }
            val list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
            scroll.addView(list); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); renderFolders(list)
        } else {
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
            row.addView(directoryCard("游戏资源目录",AppFileManager.PICK_RESOURCE),LinearLayout.LayoutParams(0,-2,1f))
            val spacer=View(this); row.addView(spacer,LinearLayout.LayoutParams(dp(10),1))
            row.addView(directoryCard("更新控制目录",AppFileManager.PICK_CONTROL),LinearLayout.LayoutParams(0,-2,1f))
            root.addView(row,match())
            gap(root,16)
            root.addView(TextView(this).apply { text="更新版本号"; textSize=15f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
            version=EditText(this).apply { setSingleLine(true); hint="例如 0.1.251"; setText(ResourceCatalog.version(this@ResourceManagerActivity)); textSize=16f; setPadding(dp(14),dp(10),dp(14),dp(10)); background=rounded(Color.WHITE,10) }
            root.addView(version,match()); gap(root,12)
            generate=btn("生成版本更新文件",accent,Color.WHITE) { generateFiles() }; root.addView(generate,match())
            gap(root,10)
            root.addView(btn("返回服务端主页",Color.rgb(225,229,231),ink) { finish() },match())
            gap(root,12)
            root.addView(TextView(this).apply {
                text="游戏资源目录用于扫描并生成 filelist.txt；更新控制目录用于提供 recommend.json、insidelist.txt、bundlemap.map.txt 等原版控制文件。"
                textSize=12f; setTextColor(muted)
            })
        }
        setContentView(ScrollView(this).apply { isFillViewport=true; setBackgroundColor(bg); addView(root) })
    }

    private fun directoryCard(label:String, kind:String): LinearLayout {
        val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(9),dp(10),dp(9),dp(10)); background=rounded(Color.WHITE,12) }
        card.addView(TextView(this).apply { text=label; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); minHeight=dp(38) })
        card.addView(btn("选择文件夹",accent,Color.WHITE) {
            if (!AppFileManager.hasStorageAccess()) requestAccess()
            else startActivityForResult(AppFileManager.directoryPickerIntent(this@ResourceManagerActivity,kind),if(kind==AppFileManager.PICK_RESOURCE) PICK_RESOURCE else PICK_CONTROL)
        }.apply { textSize=13f; minHeight=dp(46); setPadding(dp(2),0,dp(2),0) },match())
        val path=if(kind==AppFileManager.PICK_RESOURCE) ResourceCatalog.rootPath(this)?.absolutePath else ResourceCatalog.controlRootPath(this)?.absolutePath
        card.addView(TextView(this).apply { text=path ?: "尚未选择"; textSize=10f; setTextColor(muted); maxLines=3; setPadding(0,dp(7),0,0) })
        return card
    }

    private fun renderFolders(list:LinearLayout) {
        if(!AppFileManager.hasStorageAccess()){ list.addView(TextView(this).apply { text="请先授予所有文件访问权限"; setTextColor(muted) }); return }
        current=AppFileManager.canonicalDirectory(current) ?: AppFileManager.sharedStorageRoot()
        val folders=runCatching { AppFileManager.listDirectory(current).filter { it.isDirectory } }.getOrElse {
            list.addView(TextView(this).apply { text="读取失败：${it.message}"; setTextColor(muted) }); return
        }
        if(folders.isEmpty()) list.addView(TextView(this).apply { text="此文件夹没有子文件夹"; setTextColor(muted); setPadding(dp(12),dp(20),dp(12),dp(20)) })
        folders.forEach { folder -> list.addView(TextView(this).apply {
            text="📁  ${folder.name}"; textSize=15f; setTextColor(ink); setPadding(dp(14),dp(16),dp(14),dp(16)); background=rounded(Color.WHITE,10); setOnClickListener { navigate(folder) }
        },match()); gap(list,6) }
    }
    private fun navigate(folder:File) { current=AppFileManager.canonicalDirectory(folder) ?: return; buildUi(); refreshStatus() }
    private fun refreshStatus() {
        if(!::status.isInitialized) return
        status.text=if(picking) "当前位置：\n${current.absolutePath}\n\n这里只显示文件夹，不提供其他文件操作。" else
            "游戏资源目录：${ResourceCatalog.rootPath(this)?.absolutePath ?: "尚未选择"}\n更新控制目录：${ResourceCatalog.controlRootPath(this)?.absolutePath ?: "尚未选择"}"
        if(!picking && ::generate.isInitialized) generate.isEnabled=ResourceCatalog.rootPath(this)!=null
    }
    private fun generateFiles() {
        val folder=ResourceCatalog.rootPath(this) ?: run { toast("请先选择游戏资源目录"); return }
        val ver=version.text.toString().trim()
        try { ResourceCatalog.setVersion(this,ver) } catch(e:Exception) { toast(e.message ?: "版本号格式不正确"); return }
        generate.isEnabled=false
        Thread {
            val result=runCatching { ResourceCatalog.generateManifest(applicationContext) }
            runOnUiThread {
                result.onSuccess {
                    ServerLog.add(applicationContext,"更新文件生成成功：版本=$ver，文件数=${it.fileCount}，大小=${it.totalBytes}，目录=${folder.absolutePath}")
                    AlertDialog.Builder(this).setTitle("更新文件生成成功").setMessage("版本号：$ver\n资源文件：${it.fileCount} 个\n总大小：${sizeText(it.totalBytes)}\n\n已生成：\n${folder.absolutePath}/filelist.txt\n\n更新清单版本头：#version $ver").setPositiveButton("确定",null).show()
                }.onFailure { ServerLog.add(applicationContext,"更新文件生成失败：${it.message}"); toast("生成失败：${it.message}") }
                refreshStatus()
            }
        }.start()
    }
    private fun requestAccess() {
        if(Build.VERSION.SDK_INT>=30 && !android.os.Environment.isExternalStorageManager()) {
            try { startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:$packageName"))) }
            catch(_:Exception) { startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
        } else toast("文件访问权限已具备")
    }
    private fun btn(label:String,color:Int,fg:Int,action:()->Unit)=Button(this).apply { text=label; textSize=16f; isAllCaps=false; setTextColor(fg); background=rounded(color,10); minHeight=dp(54); stateListAnimator=null; setOnClickListener { action() } }
    private fun rounded(color:Int,radius:Int)=GradientDrawable().apply { setColor(color); cornerRadius=dp(radius).toFloat() }
    private fun gap(parent:LinearLayout,h:Int) { parent.addView(View(this),LinearLayout.LayoutParams(1,dp(h))) }
    private fun match()=LinearLayout.LayoutParams(-1,-2)
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
    private fun sizeText(b:Long)=when { b<1024 -> "$"+"b B"; b<1024L*1024 -> "${b/1024} KB"; b<1024L*1024*1024 -> "${b/(1024*1024)} MB"; else -> "${b/(1024L*1024*1024)} GB" }
    companion object { private const val PICK_RESOURCE=7401; private const val PICK_CONTROL=7402 }
}
