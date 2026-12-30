using System;
using System.Reflection;

namespace GOEGame.Login
{
    public static class Rod269PasswordLoginPatch
    {
        private static bool busy;
        private static string lastAccount = "";

        public static void Probe(string point)
        {
            Log("PATCH_PROBE build=20261226-02 point=" + point);
        }

        public static void OnLoginSubmit(object button)
        {
            Log("登录按钮回调已进入");
            if (busy) { Log("忽略重复点击：请求处理中"); return; }
            try
            {
                Assembly assembly = typeof(Rod269PasswordLoginPatch).Assembly;
                Type stateType = assembly.GetType("GOEGame.Login.Rod269S", true);
                object ui = stateType.GetField("Ui", BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Static).GetValue(null);
                if (ui == null) throw new InvalidOperationException("登录界面尚未初始化");
                Log("已找到登录界面实例：" + ui.GetType().FullName);

                object accountInput = GetField(ui, "m_inputAccount");
                object passwordInput = GetField(ui, "m_inputPassword");
                string account = GetText(accountInput);
                string password = GetText(passwordInput);
                Log("输入框读取完成 accountEmpty=" + String.IsNullOrWhiteSpace(account) + " passwordEmpty=" + String.IsNullOrEmpty(password));
                if (String.IsNullOrWhiteSpace(account) || String.IsNullOrEmpty(password))
                    throw new InvalidOperationException("请输入账号和密码");

                lastAccount = account;
                busy = true;
                SetText(passwordInput, "");
                string body = "username=" + Uri.EscapeDataString(account) +
                              "&password=" + Uri.EscapeDataString(password);

                Type apiType = assembly.GetType("GOEGame.Login.Rod269Api", true);
                MethodInfo post = apiType.GetMethod("Post", BindingFlags.Public | BindingFlags.Static);
                if (post == null) throw new MissingMethodException("Rod269Api.Post");
                Log("准备发送账号密码 POST /game/login；账号长度=" + account.Length + "，密码长度=" + password.Length);
                post.Invoke(null, new object[] {
                    "login", body,
                    new Action<string>(OnLoginSuccess),
                    new Action<string>(OnLoginError)
                });
            }
            catch (Exception ex)
            {
                busy = false;
                Fail("提交账号密码", Unwrap(ex));
            }
        }

        private static void OnLoginSuccess(string json)
        {
            Log("账号密码 POST 成功返回，响应长度=" + (json == null ? 0 : json.Length));
            try
            {
                Assembly assembly = typeof(Rod269PasswordLoginPatch).Assembly;
                Type apiType = assembly.GetType("GOEGame.Login.Rod269Api", true);
                object parsed = apiType.GetMethod("Parse", BindingFlags.Public | BindingFlags.Static)
                    .Invoke(null, new object[] { json });
                if (parsed == null) throw new InvalidOperationException("登录响应不是有效 JSON");

                int ret = Convert.ToInt32(apiType.GetMethod("Ret", BindingFlags.Public | BindingFlags.Static)
                    .Invoke(null, new object[] { parsed }));
                string uid = Convert.ToString(apiType.GetMethod("Str", BindingFlags.Public | BindingFlags.Static)
                    .Invoke(null, new object[] { parsed, "uid" }));
                if (ret != 0 || String.IsNullOrEmpty(uid))
                    throw new InvalidOperationException("账号或密码错误");

                Type prefsType = FindLoadedType(assembly, "UnityEngine.PlayerPrefs");
                if (prefsType != null)
                {
                    MethodInfo setString = prefsType.GetMethod("SetString", BindingFlags.Public | BindingFlags.Static,
                        null, new Type[] { typeof(string), typeof(string) }, null);
                    if (setString != null) setString.Invoke(null, new object[] { "login.user", lastAccount });
                }

                Type loginType = assembly.GetType("GOEGame.LoginMod", true);
                object login = loginType.GetProperty("Inst", BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Static)
                    .GetValue(null, null);
                // SERVICE_ID is not consumed by this callback. Resolving GameConfig
                // through the CLR assembly is invalid for this ILRuntime-loaded
                // type and aborted response handling before gateway handoff.
                // Do not call OnCSLoginGateway here: that method constructs the legacy
                // GET /login URL. The password POST already returned the complete gateway
                // response, so feed that response into the original success callback.
                FieldInfo accountField = loginType.GetField("Account",
                    BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance);
                if (accountField == null) throw new MissingFieldException("LoginMod.Account");
                accountField.SetValue(login, uid);

                // Password authentication does not establish a platform-SDK session.
                // Switch only this LoginMod instance to the native account mode so
                // server-list and maintenance requests use LoginMod.Account and
                // GameConfig.SERVICE_ID instead of the empty PlatformSDK.ServiceId.
                // SDK login remains unchanged because this runs only after password POST.
                PropertyInfo useSdk = loginType.GetProperty("UseSDK",
                    BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance);
                if (useSdk == null || !useSdk.CanWrite)
                    throw new MissingMemberException("LoginMod.UseSDK setter");
                useSdk.SetValue(login, false, null);
                Log("账号密码会话已切换到非SDK区服参数分支；UseSDK=false，SERVICE_ID由客户端配置读取");

                Type patchHostType = assembly.GetType("GOEGame.Patching.PatchHost", false);
                MethodInfo resetGateway = patchHostType == null ? null :
                    patchHostType.GetMethod("ResetGatewayLogin", BindingFlags.Public |
                        BindingFlags.NonPublic | BindingFlags.Static);
                if (resetGateway != null) resetGateway.Invoke(null, null);

                MethodInfo success = loginType.GetMethod("OnSCLoginGateway",
                    BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance);
                if (success == null) throw new MissingMethodException("LoginMod.OnSCLoginGateway");
                success.Invoke(login, new object[] { json });
            }
            catch (Exception ex)
            {
                Fail("处理登录响应", Unwrap(ex));
            }
            finally
            {
                busy = false;
            }
        }

        private static void OnLoginError(string error)
        {
            Log("账号密码 POST 失败：" + (error ?? "未知错误"));
            busy = false;
            Fail("账号密码验证", new Exception(error ?? "网络请求失败"));
        }

        private static object GetField(object instance, string name)
        {
            for (Type type = instance.GetType(); type != null; type = type.BaseType)
            {
                FieldInfo field = type.GetField(name, BindingFlags.Instance | BindingFlags.Public |
                    BindingFlags.NonPublic | BindingFlags.DeclaredOnly);
                if (field != null) return field.GetValue(instance);
            }
            throw new MissingFieldException(instance.GetType().FullName, name);
        }

        private static string GetText(object input)
        {
            if (input == null) return "";
            PropertyInfo property = input.GetType().GetProperty("Text", BindingFlags.Instance |
                BindingFlags.Public | BindingFlags.NonPublic);
            return property == null ? "" : Convert.ToString(property.GetValue(input, null)) ?? "";
        }

        private static void SetText(object input, string value)
        {
            if (input == null) return;
            PropertyInfo property = input.GetType().GetProperty("Text", BindingFlags.Instance |
                BindingFlags.Public | BindingFlags.NonPublic);
            if (property != null && property.CanWrite) property.SetValue(input, value, null);
        }

        private static Type FindLoadedType(Assembly assembly, string fullName)
        {
            Type found = assembly.GetType(fullName, false);
            if (found != null) return found;
            foreach (Assembly loaded in AppDomain.CurrentDomain.GetAssemblies())
            {
                found = loaded.GetType(fullName, false);
                if (found != null) return found;
            }
            return null;
        }

        private static Exception Unwrap(Exception ex)
        {
            TargetInvocationException tie = ex as TargetInvocationException;
            return tie != null && tie.InnerException != null ? tie.InnerException : ex;
        }

        private static void Log(string message)
        {
            try
            {
                Type debugType = FindLoadedType(typeof(Rod269PasswordLoginPatch).Assembly, "UnityEngine.Debug");
                MethodInfo log = debugType == null ? null : debugType.GetMethod("Log", BindingFlags.Public | BindingFlags.Static, null, new Type[] { typeof(object) }, null);
                if (log != null) log.Invoke(null, new object[] { "[PasswordLogin] " + message });
            }
            catch { }
        }

        private static void Fail(string stage, Exception ex)
        {
            Log(stage + "异常：" + ex.Message);
            try
            {
                Assembly assembly = typeof(Rod269PasswordLoginPatch).Assembly;
                Type safeType = assembly.GetType("GOEGame.Login.Rod269Safe", false);
                MethodInfo fail = safeType == null ? null :
                    safeType.GetMethod("Fail", BindingFlags.Public | BindingFlags.Static);
                if (fail != null)
                {
                    fail.Invoke(null, new object[] { stage, ex });
                    return;
                }
                Type debugType = FindLoadedType(assembly, "UnityEngine.Debug");
                MethodInfo log = debugType == null ? null :
                    debugType.GetMethod("LogError", BindingFlags.Public | BindingFlags.Static, null,
                        new Type[] { typeof(object) }, null);
                if (log != null) log.Invoke(null, new object[] { "[PasswordLogin] " + stage + ": " + ex.Message });
            }
            catch { }
        }
    }
}
