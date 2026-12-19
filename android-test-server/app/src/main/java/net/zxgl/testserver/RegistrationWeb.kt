package net.zxgl.testserver

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/** Standalone local registration page and registration endpoint. */
object RegistrationWeb {
    fun handles(path: String): Boolean = path == "/register" || path == "/api/register"

    fun serve(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        if (session.uri == "/register") {
            if (session.method != NanoHTTPD.Method.GET) return response(
                NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED, "text/plain; charset=utf-8", "Method not allowed"
            )
            return response(NanoHTTPD.Response.Status.OK, "text/html; charset=utf-8", PAGE)
        }
        if (session.method != NanoHTTPD.Method.POST) return json(
            NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED, false, "请使用 POST 提交注册信息"
        )
        return try {
            val contentType = session.headers["content-type"]?.substringBefore(';')?.trim()?.lowercase()
            if (contentType != "application/x-www-form-urlencoded") {
                return json(NanoHTTPD.Response.Status.UNSUPPORTED_MEDIA_TYPE, false, "注册请求格式错误，请刷新页面后重试")
            }
            require(session.queryParameterString.isNullOrBlank()) { "注册请求不能包含 URL 参数" }
            val files = HashMap<String, String>()
            session.parseBody(files)
            val form = parseFormParameters(session.parameters)
            val username = form["username"]?.trim().orEmpty()
            val password = form["password"].orEmpty()
            val confirm = form["confirm"].orEmpty()
            if (password != confirm) return json(NanoHTTPD.Response.Status.BAD_REQUEST, false, "两次输入的密码不一致")
            val db = GameDatabase(context)
            val assignedUid = try {
                db.registerWebAccountWithUid(username, password.toCharArray())
            } finally {
                db.close()
            }
            if (assignedUid == null) json(NanoHTTPD.Response.Status.CONFLICT, false, "账号已存在或 UID 分配失败，请重试")
            else {
                ServerLog.add(context, "网页注册成功 username=$username uid=$assignedUid")
                json(
                    NanoHTTPD.Response.Status.CREATED, true,
                    "注册成功！请保存下方六位数字游戏 UID，登录时需要同时填写账号、密码和 UID。",
                    assignedUid
                )
            }
        } catch (e: IllegalArgumentException) {
            json(NanoHTTPD.Response.Status.BAD_REQUEST, false, e.message ?: "注册信息不符合要求")
        } catch (e: Exception) {
            ServerLog.add(context, "网页注册失败：${e.javaClass.simpleName}")
            json(NanoHTTPD.Response.Status.INTERNAL_ERROR, false, "注册失败，请稍后重试")
        }
    }

    internal fun parseFormParameters(parameters: Map<String, List<String>>): Map<String, String> {
        val allowed = setOf("username", "password", "confirm")
        require(parameters.keys == allowed) { "注册信息不完整或包含未知字段，请检查后重试" }
        val values = LinkedHashMap<String, String>()
        for (key in allowed) {
            val entries = parameters[key].orEmpty()
            require(entries.size == 1) { "注册请求字段重复，请刷新页面后重试" }
            values[key] = entries.single()
        }
        val encodedSize = values.entries.sumOf {
            it.key.toByteArray(StandardCharsets.UTF_8).size + it.value.toByteArray(StandardCharsets.UTF_8).size
        }
        require(encodedSize <= 4096) { "注册请求过大，请刷新页面后重试" }
        return values
    }

    internal fun parseFormBody(rawBody: String): Map<String, String> {
        require(rawBody.toByteArray(StandardCharsets.UTF_8).size <= 4096) { "注册请求过大，请刷新页面后重试" }
        require(rawBody.isNotBlank()) { "注册请求内容为空，请刷新页面后重试" }
        val values = LinkedHashMap<String, String>()
        rawBody.split('&').forEach { part ->
            if (part.isEmpty()) return@forEach
            val separator = part.indexOf('=')
            val rawKey = if (separator >= 0) part.substring(0, separator) else part
            val rawValue = if (separator >= 0) part.substring(separator + 1) else ""
            val key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8.name())
            val value = URLDecoder.decode(rawValue, StandardCharsets.UTF_8.name())
            require(key in setOf("username", "password", "confirm")) { "注册请求包含未知字段" }
            require(!values.containsKey(key)) { "注册请求字段重复，请刷新页面后重试" }
            values[key] = value
        }
        require(values.keys.containsAll(setOf("username", "password", "confirm"))) { "注册信息不完整，请检查后重试" }
        return values
    }

    private fun json(
        status: NanoHTTPD.Response.IStatus, ok: Boolean, message: String, uid: String? = null
    ): NanoHTTPD.Response {
        val body = JSONObject().put("ok", ok).put("message", message)
        if (uid != null) body.put("uid", uid)
        return response(status, "application/json; charset=utf-8", body.toString())
    }

    private fun response(status: NanoHTTPD.Response.IStatus, mime: String, body: String) =
        NanoHTTPD.newFixedLengthResponse(status, mime, body).apply {
            addHeader("Cache-Control", "no-store")
            addHeader("X-Content-Type-Options", "nosniff")
        }

    private val PAGE = """
<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="color-scheme" content="light">
<title>诛仙归来 · 玩家账号注册</title>
<style>
*{box-sizing:border-box}body{margin:0;min-height:100vh;background:linear-gradient(145deg,#edf4f2,#f5f6fa 55%,#e9eef7);font-family:system-ui,-apple-system,"Segoe UI",sans-serif;color:#252d3a;display:grid;place-items:center;padding:24px}
.panel{width:min(100%,440px);background:#fff;border:1px solid #e8ebef;border-radius:22px;padding:30px;box-shadow:0 18px 55px #26364b18}
.mark{width:48px;height:48px;border-radius:15px;background:#e3f2ee;color:#278c7e;display:grid;place-items:center;font-size:24px;font-weight:800}
h1{font-size:25px;margin:18px 0 7px}.sub{color:#77808d;font-size:14px;line-height:1.6;margin:0 0 24px}
label{display:block;font-size:13px;font-weight:650;margin:16px 0 7px}
input{width:100%;height:48px;border:1px solid #dce1e7;border-radius:11px;padding:0 13px;font-size:15px;outline:none}
input:focus{border-color:#319889;box-shadow:0 0 0 3px #31988920}
button{width:100%;height:50px;margin-top:23px;border:0;border-radius:11px;background:#278f81;color:#fff;font-size:16px;font-weight:700;cursor:pointer}
button:disabled{opacity:.6}.hint{font-size:12px;color:#858e99;line-height:1.6;margin-top:16px}
#msg{display:none;margin-top:16px;padding:12px;border-radius:10px;font-size:13px;line-height:1.5}
.warn{background:#fff5e8;color:#80551b;border:1px solid #f1dfc3;margin-top:18px;padding:11px;border-radius:10px;font-size:12px;line-height:1.55}
</style></head>
<body><main class="panel">
<div class="mark">诛</div><h1>创建游戏账号</h1>
<p class="sub">注册本地测试服账号。账号为3-16位字母、数字或下划线，密码为6-32位。注册成功后系统自动分配六位数字游戏 UID，请妥善保存。</p>
<form id="form">
<label for="username">账号名称</label><input id="username" name="username" autocomplete="username" minlength="3" maxlength="16" pattern="[A-Za-z0-9_]{3,16}" placeholder="3-16位字母、数字或下划线" required>
<label for="password">登录密码</label><input id="password" name="password" type="password" autocomplete="new-password" minlength="6" maxlength="32" placeholder="6-32位" required>
<label for="confirm">确认密码</label><input id="confirm" name="confirm" type="password" autocomplete="new-password" minlength="6" maxlength="32" placeholder="再次输入密码" required>
<button id="submit" type="submit">注册账号</button>
</form><div id="msg" role="status"></div>
<div class="warn">当前注册页面使用 HTTP，仅建议在可信的私人局域网测试环境使用。不要填写其他网站正在使用的密码。账号与数字 UID 已写入本地服务端。该 UID 是本测试服分配的账号标识，不代表第三方 SDK 平台 UID。</div>
<p class="hint">注册信息保存在运行本页面的服务端设备中。请勿关闭服务端或清除应用数据。</p>
</main>
<script>
const form=document.getElementById('form'),msg=document.getElementById('msg'),btn=document.getElementById('submit');
form.addEventListener('submit',async e=>{
 e.preventDefault();msg.style.display='none';
 const data=new URLSearchParams(new FormData(form));
 btn.disabled=true;btn.textContent='正在提交…';
 try{
  const r=await fetch('/api/register',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded;charset=UTF-8'},body:data.toString()});
  const j=await r.json();msg.textContent=j.uid?(j.message+'\\n游戏 UID：'+j.uid):(j.message||'请求完成');msg.style.whiteSpace='pre-line';msg.style.display='block';
  msg.style.background=j.ok?'#e8f5ef':'#fff0ed';msg.style.color=j.ok?'#216b50':'#9a3c32';
  if(j.ok){form.reset();btn.textContent='注册成功';}
 }catch(_){msg.textContent='连接服务端失败，请确认服务已启动。';msg.style.display='block';msg.style.background='#fff0ed';msg.style.color='#9a3c32'}
 finally{btn.disabled=false;btn.textContent='注册账号'}
});
</script></body></html>
""".trimIndent()
}
