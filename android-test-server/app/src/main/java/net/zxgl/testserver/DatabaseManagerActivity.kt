package net.zxgl.testserver

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.FileInputStream
import java.text.DecimalFormat

/** Read-only database inspector plus a WAL-safe database export. */
class DatabaseManagerActivity : Activity() {
    private lateinit var db: GameDatabase
    private lateinit var content: LinearLayout
    private lateinit var summary: TextView
    private lateinit var tableSummary: LinearLayout
    private lateinit var rows: LinearLayout
    private var selectedTable = "accounts"

    private val tables = listOf(
        "accounts", "roles", "role_state", "role_inventory", "role_equipment",
        "role_position", "role_currency", "role_magic", "role_data", "giftcodes", "role_quest"
    )
    private val ink = Color.rgb(34, 43, 56)
    private val muted = Color.rgb(112, 122, 135)
    private val accent = Color.rgb(35, 143, 130)
    private val page = Color.rgb(246, 248, 250)
    private val number = DecimalFormat("#,##0")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = GameDatabase(applicationContext)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(18))
            setBackgroundColor(page)
        }
        content.addView(label("数据库管理", 26, ink, true))
        content.addView(label("查看本地 SQLite 数据 · 安全导出备份", 13, muted).apply {
            setPadding(0, dp(5), 0, dp(16))
        })

        val status = card()
        status.addView(label("数据库状态", 17, ink, true))
        summary = label("", 13, muted).apply { setPadding(0, dp(8), 0, 0) }
        status.addView(summary)
        content.addView(status)
        gap(content, 12)

        content.addView(action("刷新数据库信息", Color.rgb(228, 241, 238), accent) { refreshAll() })
        gap(content, 8)
        content.addView(action("导出数据库备份", accent, Color.WHITE) { createBackup() })
        gap(content, 16)

        val tableCard = card()
        tableCard.addView(label("数据表", 17, ink, true))
        tableCard.addView(label("选择数据表后查看最多 100 条记录。此页面暂不开放直接修改或删除，避免误改游戏数据。", 12, muted)
            .apply { setPadding(0, dp(5), 0, dp(10)) })
        tableSummary = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        tableCard.addView(tableSummary)
        content.addView(tableCard)
        gap(content, 12)

        val dataCard = card()
        dataCard.addView(label("记录预览", 17, ink, true))
        rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        dataCard.addView(rows)
        content.addView(dataCard)
        content.addView(action("返回服务端主页", Color.rgb(226, 231, 235), ink) { finish() }.apply {
            val lp = LinearLayout.LayoutParams(-1, dp(48))
            lp.topMargin = dp(14)
            layoutParams = lp
        })

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(page)
            addView(content)
        })
        refreshAll()
    }

    override fun onDestroy() {
        if (::db.isInitialized) db.close()
        super.onDestroy()
    }

    private fun refreshAll() {
        runCatching {
            val file = getDatabasePath("zx_test_server.db")
            val size = if (file.exists()) file.length() else 0L
            val tableCount = tables.size
            summary.text = "文件：zx_test_server.db\n版本：11\n数据表：$tableCount 张\n文件大小：${formatBytes(size)}\n存储位置：应用私有数据库目录\n查看模式：只读"
            tableSummary.removeAllViews()
            tables.forEach { table ->
                val count = db.readableDatabase.rawQuery("SELECT COUNT(*) FROM `$table`", null).use {
                    if (it.moveToFirst()) it.getLong(0) else 0L
                }
                val item = TextView(this).apply {
                    text = (if (table == selectedTable) "●  " else "○  ") + table + "     " + number.format(count) + " 条"
                    textSize = 14f
                    setTextColor(if (table == selectedTable) accent else ink)
                    setPadding(dp(12), dp(11), dp(12), dp(11))
                    background = rounded(if (table == selectedTable) Color.rgb(230, 244, 240) else Color.rgb(247, 248, 250), 9)
                    setOnClickListener { selectedTable = table; refreshAll() }
                }
                tableSummary.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
            }
            showRows()
        }.onFailure {
            summary.text = "读取数据库失败：${it.message}"
            Toast.makeText(this, "数据库读取失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRows() {
        rows.removeAllViews()
        val cursor = db.readableDatabase.rawQuery("SELECT * FROM `$selectedTable` LIMIT 100", null)
        cursor.use { c ->
            if (c.count == 0) {
                rows.addView(label("此表暂无记录", 13, muted))
                return
            }
            val names = c.columnNames
            var index = 0
            while (c.moveToNext()) {
                val record = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(11), dp(10), dp(11), dp(10))
                    background = rounded(Color.rgb(248, 249, 251), 9)
                }
                record.addView(label("记录 ${++index}", 12, accent, true))
                names.forEachIndexed { column, name ->
                    val value = when (c.getType(column)) {
                        android.database.Cursor.FIELD_TYPE_NULL -> "NULL"
                        android.database.Cursor.FIELD_TYPE_BLOB -> "[二进制数据，${c.getBlob(column)?.size ?: 0} bytes]"
                        else -> c.getString(column)?.take(240) ?: "NULL"
                    }
                    record.addView(label("$name：$value", 12, ink).apply { setPadding(0, dp(4), 0, 0) })
                }
                rows.addView(record)
                gap(rows, 7)
            }
            if (c.count >= 100) rows.addView(label("仅显示前 100 条记录。", 11, muted))
        }
    }

    private fun createBackup() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_TITLE, "zx_test_server_backup.db")
        }
        startActivityForResult(intent, REQUEST_BACKUP)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_BACKUP || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        runCatching {
            // Checkpoint WAL before closing so the exported main DB contains committed data.
            db.writableDatabase.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
            db.close()
            val source = getDatabasePath("zx_test_server.db")
            contentResolver.openOutputStream(uri, "w")!!.use { output ->
                FileInputStream(source).use { input -> input.copyTo(output) }
            }
            db = GameDatabase(applicationContext)
            refreshAll()
            Toast.makeText(this, "数据库备份已导出", Toast.LENGTH_LONG).show()
        }.onFailure {
            runCatching { db = GameDatabase(applicationContext) }
            Toast.makeText(this, "备份失败：${it.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes >= 1024L * 1024L -> "${DecimalFormat("0.00").format(bytes / 1048576.0)} MB"
        bytes >= 1024L -> "${DecimalFormat("0.0").format(bytes / 1024.0)} KB"
        else -> "$bytes B"
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        background = rounded(Color.WHITE, 14)
        elevation = dp(1).toFloat()
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun action(value: String, color: Int, foreground: Int, click: () -> Unit) = TextView(this).apply {
        text = value
        gravity = Gravity.CENTER
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(foreground)
        setPadding(dp(12), dp(13), dp(12), dp(13))
        background = rounded(color, 10)
        setOnClickListener { click() }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object { private const val REQUEST_BACKUP = 7102 }
}
