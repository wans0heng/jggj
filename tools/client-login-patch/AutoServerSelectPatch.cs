using System;
using System.Collections;
using System.Reflection;
using System.Net;

namespace GOEGame.Login
{
    public static class AutoServerSelectPatch
    {
        // Offline password-login sessions must not query SDK-only ServiceData IDs.
        // A zero-flag row safely disables channel-gated features while preserving login/server selection.
        public static object CreateOfflineServiceConf()
        {
            try
            {
                Type confType = FindType("GOEGame.ConfServiceData");
                if (confType == null) throw new TypeLoadException("GOEGame.ConfServiceData");
                // Some Unity/Mono runtimes expose IL2CPP-backed constructors as MonoMethod
                // objects; enumerating ConstructorInfo[] then throws InvalidCastException.
                // Allocate without invoking a constructor and explicitly zero every instance field.
                object value = System.Runtime.Serialization.FormatterServices.GetUninitializedObject(confType);
                int fieldCount = 0;
                for (Type current = confType; current != null; current = current.BaseType)
                {
                    FieldInfo[] fields = current.GetFields(BindingFlags.Instance | BindingFlags.Public |
                        BindingFlags.NonPublic | BindingFlags.DeclaredOnly);
                    for (int i = 0; i < fields.Length; i++)
                    {
                        FieldInfo field = fields[i];
                        Type fieldType = field.FieldType;
                        object fieldValue;
                        if (fieldType == typeof(string)) fieldValue = "";
                        else if (fieldType == typeof(bool)) fieldValue = false;
                        else if (fieldType == typeof(byte)) fieldValue = (byte)0;
                        else if (fieldType == typeof(sbyte)) fieldValue = (sbyte)0;
                        else if (fieldType == typeof(short)) fieldValue = (short)0;
                        else if (fieldType == typeof(ushort)) fieldValue = (ushort)0;
                        else if (fieldType == typeof(int)) fieldValue = 0;
                        else if (fieldType == typeof(uint)) fieldValue = 0u;
                        else if (fieldType == typeof(long)) fieldValue = 0L;
                        else if (fieldType == typeof(ulong)) fieldValue = 0UL;
                        else if (fieldType == typeof(float)) fieldValue = 0f;
                        else if (fieldType == typeof(double)) fieldValue = 0d;
                        else if (fieldType.IsEnum) fieldValue = Enum.ToObject(fieldType, 0);
                        else if (fieldType.IsValueType) fieldValue = System.Runtime.Serialization.FormatterServices.GetUninitializedObject(fieldType);
                        else fieldValue = null;
                        field.SetValue(value, fieldValue);
                        fieldCount++;
                    }
                }
                if (value == null) throw new InvalidOperationException("ConfServiceData allocation returned null");
                Log("非SDK密码登录：已绕过Mono构造器反射，初始化ServiceConf字段数=" + fieldCount);
                return value;
            }
            catch (Exception ex)
            {
                Log("创建本地ServiceConf失败：" + ex.GetBaseException().Message);
                throw;
            }
        }

        public static void EnsureDefaultServer()
        {
            string stage = "start";
            try
            {
                stage = "find-manager-type";
                Type mgrType = FindType("GOEGame.ServerDataMgr");
                if (mgrType == null) { Log("找不到 ServerDataMgr"); return; }

                stage = "get-manager-instance";
                object mgr = GetSingletonInstance(mgrType);
                if (mgr == null) { Log("ServerDataMgr 实例为空；检查 Singleton 静态实例入口"); return; }

                // Seed the only permitted local server before asynchronous list caches populate.
                stage = "seed-local-server";
                string seedStage = "create-serverdata";
                try
                {
                    Type serverType = FindType("GOEGame.ServerData");
                    if (serverType == null) throw new TypeLoadException("GOEGame.ServerData");
                    object localData = System.Runtime.Serialization.FormatterServices.GetUninitializedObject(serverType);
                    SetServerField(localData, "id", 1);
                    SetServerField(localData, "name", "本地测试服");
                    SetServerField(localData, "ip", "127.0.0.1");
                    SetServerField(localData, "port", 19012);
                    SetServerField(localData, "recommend", 1);
                    SetServerField(localData, "status", 1);
                    SetServerField(localData, "platform", "android");
                    SetServerField(localData, "whiteliststatus", 0);
                    SetServerField(localData, "maintenanceNotice", "");
                    SetServerField(localData, "type", 0);
                    SetServerField(localData, "isDebug", true);
                    seedStage = "find-serverdata-overload";
                    MethodInfo setter = FindServerDataSetter(mgrType, serverType);
                    if (setter == null) throw new MissingMethodException(mgrType.FullName, "SetSelectServerData(ServerData)");
                    seedStage = "invoke-serverdata-overload";
                    setter.Invoke(mgr, new object[] { localData });
                    seedStage = "verify-get-select-server-data";
                    object seeded = Invoke(mgr, "GetSelectServerData");
                    if (!IsUsable(seeded)) throw new InvalidOperationException("原生 ServerData 重载设置后未得到本地 127.0.0.1:19012 区服");
                    Log("已通过 SetSelectServerData(ServerData) 原生重载注入并验证本地区服：127.0.0.1:19012");
                    return;
                }
                catch (Exception ex)
                {
                    Exception root = ex.GetBaseException();
                    Log("直接注入本地区服失败 seedStage=" + seedStage + "：" + root.GetType().Name + ": " + root.Message +
                        "；Stack=" + (root.StackTrace ?? ""));
                }

                stage = "get-current-selection";
                object current = null;
                try
                {
                    current = Invoke(mgr, "GetSelectServerData");
                    if (IsUsable(current)) { Log("保留当前有效区服"); return; }
                }
                catch (Exception ex)
                {
                    // The original getter dereferences channel/service selection state before
                    // a usable server has been initialized. Do not abort fallback discovery.
                    Log("当前区服尚未初始化，跳过读取并继续扫描候选区服：" +
                        ex.GetBaseException().GetType().Name + ": " + ex.GetBaseException().Message);
                }
                if (current != null)
                {
                    try { Invoke(mgr, "SetSelectServerData", new object[] { null }); }
                    catch (Exception ex) { Log("清除无效当前区服失败，继续扫描：" + ex.GetBaseException().Message); }
                }

                stage = "find-recent-server";
                object best = FindRecentServer(mgr);
                if (best == null)
                {
                    stage = "find-recommended-server";
                    best = FindRecommendedServer(mgrType, mgr);
                }
                if (best != null)
                {
                    stage = "set-selected-server";
                    Invoke(mgr, "SetSelectServerData", new object[] { best });
                    Log("已自动选择可用区服");
                }
                else Log("没有找到可用区服");
            }
            catch (Exception ex)
            {
                Log("自动选区异常 stage=" + stage + "：" + ex.GetBaseException().GetType().Name + ": " + ex.GetBaseException().Message);
            }
        }

        // Called only after the corresponding asynchronous server-list callback has parsed its response.
        public static void AfterMyServerLoaded()
        {
            try
            {
                Type mgrType = FindType("GOEGame.ServerDataMgr");
                object mgr = mgrType == null ? null : GetSingletonInstance(mgrType);
                if (mgr == null) return;
                try { if (IsUsable(Invoke(mgr, "GetSelectServerData"))) return; }
                catch (Exception ex) { Log("最近区服回调：当前选择尚未初始化：" + ex.GetBaseException().Message); }
                object recent = FindRecentServer(mgr);
                if (recent != null)
                {
                    Invoke(mgr, "SetSelectServerData", new object[] { recent });
                    Log("最近区服列表加载后已设置默认区服");
                }
                else Log("最近区服列表加载完成，但没有可用最近区服；等待推荐列表回调");
            }
            catch (Exception ex) { Log("最近区服回调自动选择失败：" + ex.GetBaseException().Message); }
        }

        public static void AfterRecommendLoaded()
        {
            Log("推荐区服列表加载回调完成，执行最近区服优先的默认选择");
            EnsureDefaultServer();
        }
        private static object GetSingletonInstance(Type type)
        {
            const BindingFlags flags = BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Static | BindingFlags.FlattenHierarchy;
            for (Type t = type; t != null; t = t.BaseType)
            {
                try
                {
                    PropertyInfo p = t.GetProperty("Instance", flags) ?? t.GetProperty("Inst", flags);
                    if (p != null && p.GetIndexParameters().Length == 0)
                    {
                        object value = p.GetValue(null, null);
                        if (value != null) return value;
                    }
                }
                catch (Exception ex) { Log("Singleton property 读取失败：" + ex.GetBaseException().Message); }
                try
                {
                    MethodInfo getter = t.GetMethod("get_Instance", flags, null, Type.EmptyTypes, null)
                        ?? t.GetMethod("get_Inst", flags, null, Type.EmptyTypes, null);
                    if (getter != null)
                    {
                        object value = getter.Invoke(null, null);
                        if (value != null) return value;
                    }
                }
                catch (Exception ex) { Log("Singleton getter 读取失败：" + ex.GetBaseException().Message); }
                try
                {
                    FieldInfo f = t.GetField("Instance", flags) ?? t.GetField("Inst", flags);
                    if (f != null)
                    {
                        object value = f.GetValue(null);
                        if (value != null) return value;
                    }
                }
                catch (Exception ex) { Log("Singleton field 读取失败：" + ex.GetBaseException().Message); }
            }
            return null;
        }

        private static object FindRecentServer(object mgr)
        {
            object listObj = GetMember(mgr, "MyServerDatas");
            IEnumerable list = listObj as IEnumerable;
            if (list == null) { Log("MyServerDatas 为空或不是集合"); return null; }
            object best = null; long latest = Int64.MinValue; int count = 0; int usable = 0;
            foreach (object mine in list)
            {
                count++;
                if (mine == null) continue;
                object server = GetMember(mine, "ServerData");
                if (!IsUsable(server)) continue;
                usable++;
                long stamp = ToLong(GetMember(mine, "LastLoginTime"));
                if (stamp > latest) { latest = stamp; best = server; }
            }
            Log("最近区服扫描完成 entries=" + count + " usable=" + usable);
            return best;
        }

        private static object FindRecommendedServer(Type mgrType, object mgr)
        {
            IEnumerable recommends = GetMember(mgr, "Recommends") as IEnumerable;
            if (recommends == null) { Log("Recommends 为空或不是集合"); return null; }
            MethodInfo get = FindMethod(mgrType, "GetServerData", 1);
            if (get == null) { Log("找不到 GetServerData(id)"); return null; }
            int count = 0;
            foreach (object id in recommends)
            {
                count++;
                try
                {
                    object server = get.Invoke(mgr, new object[] { id });
                    if (IsUsable(server)) { Log("推荐区服解析成功，扫描序号=" + count); return server; }
                }
                catch (Exception ex) { Log("推荐区服解析失败：" + ex.GetBaseException().Message); }
            }
            Log("推荐区服扫描完成 entries=" + count);
            return null;
        }

        private static bool IsUsable(object server)
        {
            if (server == null) return false;
            int status = ToInt(GetMember(server, "status", "Status"));
            string ip = Convert.ToString(GetMember(server, "ip", "IP"));
            int port = ToInt(GetMember(server, "port", "Port"));
            IPAddress address;
            // Only the bundled local test server is eligible. A stale account
            // history entry must never redirect the client to an original/external server.
            return status != 0 &&
                IPAddress.TryParse(ip, out address) &&
                IPAddress.IsLoopback(address) &&
                port == 19012;
        }

        private static MethodInfo FindServerDataSetter(Type managerType, Type serverDataType)
        {
            const BindingFlags flags = BindingFlags.Instance | BindingFlags.Public | BindingFlags.NonPublic;
            for (Type t = managerType; t != null; t = t.BaseType)
            {
                MethodInfo[] methods = t.GetMethods(flags | BindingFlags.DeclaredOnly);
                for (int i = 0; i < methods.Length; i++)
                {
                    MethodInfo method = methods[i];
                    ParameterInfo[] parameters = method.GetParameters();
                    if (method.Name == "SetSelectServerData" && parameters.Length == 1 &&
                        parameters[0].ParameterType == serverDataType)
                        return method;
                }
            }
            return null;
        }

        private static void SetServerField(object target, string name, object value)
        {
            if (target == null) throw new NullReferenceException("ServerData target is null");
            const BindingFlags flags = BindingFlags.Instance | BindingFlags.Public | BindingFlags.NonPublic;
            for (Type t = target.GetType(); t != null; t = t.BaseType)
            {
                FieldInfo field = t.GetField(name, flags | BindingFlags.DeclaredOnly);
                if (field == null) continue;
                object converted = value;
                Type fieldType = field.FieldType;
                if (value == null)
                {
                    if (fieldType.IsValueType) throw new InvalidCastException("Cannot assign null to " + name);
                }
                else if (fieldType.IsEnum)
                    converted = Enum.ToObject(fieldType, value);
                else if (fieldType != value.GetType())
                    converted = Convert.ChangeType(value, fieldType);
                field.SetValue(target, converted);
                return;
            }
            throw new MissingFieldException(target.GetType().FullName, name);
        }

        private static object GetMember(object obj, params string[] names)
        {
            if (obj == null) return null;
            const BindingFlags flags = BindingFlags.Instance | BindingFlags.Public | BindingFlags.NonPublic;
            for (Type t = obj.GetType(); t != null; t = t.BaseType)
                foreach (string name in names)
                {
                    try
                    {
                        FieldInfo f = t.GetField(name, flags | BindingFlags.DeclaredOnly);
                        if (f != null) return f.GetValue(obj);
                    }
                    catch (Exception ex) { Log("字段读取失败 " + t.FullName + "." + name + "：" + ex.GetBaseException().Message); }
                    try
                    {
                        PropertyInfo p = t.GetProperty(name, flags | BindingFlags.DeclaredOnly);
                        if (p != null && p.GetIndexParameters().Length == 0) return p.GetValue(obj, null);
                    }
                    catch (Exception ex) { Log("属性读取失败 " + t.FullName + "." + name + "：" + ex.GetBaseException().Message); }
                }
            return null;
        }

        private static object Invoke(object obj, string name, object[] args = null)
        {
            if (obj == null) throw new NullReferenceException("目标对象为空：" + name);
            MethodInfo m = FindMethod(obj.GetType(), name, args == null ? 0 : args.Length);
            if (m == null) throw new MissingMethodException(obj.GetType().FullName, name);
            return m.Invoke(obj, args);
        }

        private static MethodInfo FindMethod(Type type, string name, int count)
        {
            const BindingFlags flags = BindingFlags.Instance | BindingFlags.Public | BindingFlags.NonPublic;
            for (Type t = type; t != null; t = t.BaseType)
                foreach (MethodInfo m in t.GetMethods(flags | BindingFlags.DeclaredOnly))
                    if (m.Name == name && m.GetParameters().Length == count) return m;
            return null;
        }

        private static Type FindType(string name)
        {
            foreach (Assembly a in AppDomain.CurrentDomain.GetAssemblies())
            {
                Type t = a.GetType(name, false);
                if (t != null) return t;
            }
            return null;
        }

        private static int ToInt(object value) { try { return Convert.ToInt32(value); } catch { return 0; } }
        private static long ToLong(object value) { try { return Convert.ToInt64(value); } catch { return 0; } }

        private static void Log(string message)
        {
            try
            {
                Type debug = FindType("UnityEngine.Debug");
                MethodInfo log = debug == null ? null : debug.GetMethod("Log", BindingFlags.Public | BindingFlags.Static, null, new Type[] { typeof(object) }, null);
                if (log != null) log.Invoke(null, new object[] { "[AutoServerSelect] " + message });
            }
            catch { }
        }
    }
}
// Rebuild trigger: keep the combined client patch artifact available to the matching server build.
