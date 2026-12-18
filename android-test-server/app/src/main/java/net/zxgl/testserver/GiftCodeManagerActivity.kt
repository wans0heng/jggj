package net.zxgl.testserver

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Local-only gift code administration. No network admin endpoint is exposed. */
class GiftCodeManagerActivity : Activity() {
    private lateinit var db: GameDatabase
    private lateinit var records: LinearLayout
    private lateinit var stats: TextView
    private lateinit var count: EditText
    private lateinit var days: EditText
    private lateinit var note: EditText
    private var filter = "全部"
    private val bg = Color.rgb(246, 248, 250)
    private val ink = Color.rgb(34, 43, 56)
    private val muted = Color.rgb(115, 124, 137)
    private val teal = Color.rgb(35, 143, 130)
    private val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = GameDatabase(applicationContext)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(18))
            setBackgroundColor(bg)
        }
        root.addView(text("礼包码中心", 26, ink, true))
        root.addView(text("创建兑换码 · 管理状态 · 一键复制", 13, muted).apply { setPadding(0, dp(5), 0, dp(16)) })

        val create = panel()
        create.addView(text("创建礼包码", 17, ink, true))
        val inputs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        count = numberField("数量", "10")
        days = numberField("有效天数", "30")
        inputs.addView(count, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginEnd = dp(8) })
        inputs.addView(days, LinearLayout.LayoutParams(0, dp(50), 1f))
        create.addView(inputs)
        note = EditText(this).apply {
            hint = "备注（可选）"; textSize = 14f; setSingleLine(true)
            setTextColor(ink); setHintTextColor(muted); setPadding(dp(12), 0, dp(12), 0)
            background = shape(Color.rgb(246, 248, 250), 10)
        }
        create.addView(note, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(9) })
        create.addView(button("✦  生成礼包码", teal, Color.WHITE) { generate() },
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(12) })
        root.addView(create)
        gap(root, 14)

        val overview = panel()
        overview.addView(text("礼包码记录", 17, ink, true))
        stats = text("", 12, muted).apply { setPadding(0, dp(5), 0, dp(12)) }
        overview.addView(stats)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("全部", "可用", "已使用", "已禁用", "已过期").forEach { value ->
            tabs.addView(TextView(this).apply {
                text = value; textSize = 11f; gravity = Gravity.CENTER
                setPadding(dp(7), dp(9), dp(7), dp(9))
                setTextColor(if (filter == value) Color.WHITE else muted)
                background = shape(if (filter == value) teal else Color.rgb(240, 243, 246), 18)
                setOnClickListener { filter = value; refresh() }
            }, LinearLayout.LayoutParams(0, dp(36), 1f).apply { marginEnd = dp(4) })
        }
        overview.addView(tabs)
        root.addView(overview)
        gap(root, 10)

        records = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(records) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("返回服务端主页", Color.rgb(226, 231, 235), ink) { finish() },
            LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
        setContentView(root)
        refresh()
    }

    override fun onDestroy() { db.close(); super.onDestroy() }

    private fun generate() {
        val n = count.text.toString().toIntOrNull()
        val d = days.text.toString().toIntOrNull()
        if (n == null || n !in 1..500) { toast("数量请输入 1–500"); return }
        if (d == null || d !in 1..365) { toast("有效天数请输入 1–365"); return }
        val made = runCatching { db.generateGiftCodes(n, d, note.text.toString().trim().take(100)) }
            .getOrElse { toast("生成失败：${it.message}"); return }
        if (made.isEmpty()) { toast("没有生成礼包码"); return }
        note.setText("")
        filter = "全部"
        refresh()
        val codes = made.joinToString("\n") { it.card }
        AlertDialog.Builder(this).setTitle("成功生成 ${made.size} 个礼包码")
            .setMessage(codes)
            .setPositiveButton("复制全部") { _, _ -> copy(codes) }
            .setNegativeButton("完成", null).show()
    }

    private fun refresh() {
        if (!::records.isInitialized) return
        val all = runCatching { db.listGiftCodes(500) }.getOrElse {
            records.removeAllViews(); records.addView(text("读取失败：${it.message}", 13, muted)); return
        }
        val now = System.currentTimeMillis()
        fun available(c: GameDatabase.GiftCode) = !c.disabled && c.usedBy == 0L && (c.expireAt <= 0L || c.expireAt >= now)
        stats.text = "共 ${all.size} 条    ·    可用 ${all.count(::available)}    ·    已使用 ${all.count { it.usedBy != 0L }}"
        records.removeAllViews()
        val filtered = all.filter { c -> when (filter) {
            "可用" -> available(c)
            "已使用" -> c.usedBy != 0L
            "已禁用" -> c.disabled
            "已过期" -> c.expireAt > 0L && c.expireAt < now
            else -> true
        } }
        if (filtered.isEmpty()) {
            val empty = panel()
            empty.addView(text(if (all.isEmpty()) "还没有礼包码，创建一批开始使用吧。" else "此分类暂无记录", 13, muted))
            records.addView(empty)
            return
        }
        filtered.forEach { c ->
            val expired = c.expireAt > 0L && c.expireAt < now
            val status = when { c.disabled -> "已禁用"; c.usedBy != 0L -> "已使用"; expired -> "已过期"; else -> "可兑换" }
            val card = panel()
            val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            heading.addView(text(c.card, 16, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
            heading.addView(TextView(this).apply {
                text = status; textSize = 11f
                setTextColor(if (status == "可兑换") teal else muted)
                setPadding(dp(9), dp(5), dp(9), dp(5))
                background = shape(if (status == "可兑换") Color.rgb(226, 245, 240) else Color.rgb(240, 242, 245), 16)
            })
            card.addView(heading)
            card.addView(text("有效期至：${date.format(Date(c.expireAt))}", 12, muted).apply { setPadding(0, dp(7), 0, 0) })
            if (c.note.isNotBlank()) card.addView(text("备注：${c.note}", 12, muted))
            if (c.usedBy != 0L) card.addView(text("使用角色 ID：${c.usedBy}", 12, muted))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(smallButton("复制礼包码") { copy(c.card) }, LinearLayout.LayoutParams(0, dp(38), 1f))
            if (!c.disabled && c.usedBy == 0L && !expired) {
                actions.addView(smallButton("禁用", true) {
                    AlertDialog.Builder(this@GiftCodeManagerActivity)
                        .setTitle("确认禁用？").setMessage("${c.card}\n禁用后不能再兑换。")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("确认禁用") { _, _ ->
                            if (db.disableGiftCode(c.card)) { toast("已禁用"); refresh() } else toast("操作未成功")
                        }.show()
                }, LinearLayout.LayoutParams(0, dp(38), 1f).apply { marginStart = dp(8) })
            }
            card.addView(actions)
            records.addView(card)
            gap(records, 8)
        }
    }

    private fun numberField(h: String, v: String) = EditText(this).apply {
        hint = h; setText(v); textSize = 14f
        inputType = android.text.InputType.TYPE_CLASS_NUMBER
        gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), 0, dp(8), 0)
        background = shape(Color.rgb(246, 248, 250), 10)
    }
    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(14), dp(15), dp(14))
        background = shape(Color.WHITE, 15); elevation = dp(1).toFloat()
    }
    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun button(label: String, color: Int, foreground: Int, click: () -> Unit) = Button(this).apply {
        text = label; textSize = 15f; isAllCaps = false; setTextColor(foreground)
        background = shape(color, 11); stateListAnimator = null; setOnClickListener { click() }
    }
    private fun smallButton(label: String, danger: Boolean = false, click: () -> Unit) = TextView(this).apply {
        text = label; gravity = Gravity.CENTER; textSize = 13f
        setTextColor(if (danger) Color.rgb(190, 76, 69) else teal)
        background = shape(if (danger) Color.rgb(253, 239, 237) else Color.rgb(232, 245, 242), 9)
        setOnClickListener { click() }
    }
    private fun copy(value: String) {
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("礼包码", value))
        toast("已复制到剪贴板")
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun gap(parent: LinearLayout, h: Int) { parent.addView(View(this), LinearLayout.LayoutParams(1, dp(h))) }
    private fun shape(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
