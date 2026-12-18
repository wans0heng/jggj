package net.zxgl.testserver

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Read-only account/role lookup. Mutations remain disabled until original rules are ported. */
class AccountRoleManagerActivity : Activity() {
    private val ink = Color.rgb(35, 42, 54)
    private val muted = Color.rgb(112, 120, 132)
    private val page = Color.rgb(246, 247, 250)
    private val accent = Color.rgb(42, 145, 132)
    private lateinit var uidInput: EditText
    private lateinit var result: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(page)
        }
        root.addView(TextView(this).apply {
            text = "‹  返回服务端主页"
            textSize = 15f
            setTextColor(accent)
            setPadding(0, 0, 0, dp(18))
            setOnClickListener { finish() }
        })
        root.addView(TextView(this).apply {
            text = "账号与角色管理"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
        })
        root.addView(TextView(this).apply {
            text = "通过客户端 UID 查询账号及其关联角色。当前提供只读查询，避免未经原版规则验证的修改影响存档。"
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(7), 0, dp(18))
        })
        val searchCard = card()
        searchCard.addView(label("账号查询"))
        uidInput = EditText(this).apply {
            hint = "输入客户端 UID"
            setSingleLine(true)
            textSize = 15f
            setTextColor(ink)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(Color.rgb(246, 247, 250), 10)
        }
        searchCard.addView(uidInput, LinearLayout.LayoutParams(-1, dp(52)))
        searchCard.addView(actionButton("查询账号与角色") { lookup() }, LinearLayout.LayoutParams(-1, dp(50)))
        root.addView(searchCard, matchWrap())
        val resultCard = card()
        resultCard.addView(label("查询结果"))
        result = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        result.addView(TextView(this).apply {
            text = "输入 UID 后查询。"
            textSize = 14f
            setTextColor(muted)
        })
        resultCard.addView(result)
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(resultCard)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun lookup() {
        val uid = uidInput.text?.toString()?.trim().orEmpty()
        if (uid.isBlank()) {
            Toast.makeText(this, "请先输入客户端 UID", Toast.LENGTH_SHORT).show()
            return
        }
        result.removeAllViews()
        result.addView(TextView(this).apply { text = "正在查询…"; setTextColor(muted); textSize = 14f })
        Thread {
            val outcome = runCatching {
                GameDatabase(applicationContext).use { db ->
                    val account = db.findAccount(uid)
                    account to (account?.let { db.listRoles(it.id) } ?: emptyList())
                }
            }
            runOnUiThread {
                result.removeAllViews()
                outcome.onSuccess { (account, roles) ->
                    if (account == null) {
                        result.addView(info("未找到该账号。请确认 UID 与客户端登录时提交的 UID 一致。"))
                        return@onSuccess
                    }
                    result.addView(info("账号 ID：${account.id}\n客户端 UID：${account.uid}"))
                    result.addView(info("关联角色：${roles.size} 个"))
                    if (roles.isEmpty()) result.addView(info("该账号目前没有角色记录。"))
                    roles.forEach { role ->
                        val item = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(13), dp(12), dp(13), dp(12))
                            background = rounded(Color.rgb(246, 247, 250), 10)
                        }
                        item.addView(TextView(this).apply {
                            text = role.name
                            textSize = 17f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(ink)
                        })
                        item.addView(TextView(this).apply {
                            text = "角色 ID：${role.id}    等级：${role.level}\n职业：${role.profession}    职业配置：${role.characterSn}\n区服 ID：${role.serverId}    删除保护截止：${role.deleteOverTime}"
                            textSize = 12f
                            setTextColor(muted)
                            setPadding(0, dp(6), 0, 0)
                        })
                        result.addView(item, matchWrap())
                        result.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))
                    }
                    result.addView(info("管理操作暂未开放：改名、删除和账号状态变更需先完成原版 C# 规则与协议核对。"))
                }.onFailure { error ->
                    result.addView(info("查询失败：${error.message ?: "数据库错误"}"))
                }
            }
        }.start()
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(15), dp(16), dp(15))
        background = rounded(Color.WHITE, 15)
    }
    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(ink)
        setPadding(0, 0, 0, dp(10))
    }
    private fun info(value: String) = TextView(this).apply {
        text = value
        textSize = 13f
        setTextColor(ink)
        setPadding(dp(12), dp(11), dp(12), dp(11))
        background = rounded(Color.rgb(246, 247, 250), 10)
    }
    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 15f
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = rounded(accent, 10)
        stateListAnimator = null
        setOnClickListener { action() }
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
