using System;
using System.Collections;
using System.Reflection;

namespace GOEGame.Login
{
    public static class AutoServerSelectPatch
    {
        public static void EnsureDefaultServer()
        {
            try
            {
                Type mgrType = FindType("GOEGame.ServerDataMgr");
                if (mgrType == null) { Log("找不到 ServerDataMgr"); return; }
                object mgr = GetSingletonInstance(mgrType);
                if (mgr == null) { Log("ServerDataMgr 实例为空"); return; }

                object current = Invoke(mgr, "GetSelectServerData");
                if (IsUsable(current)) { Log("保留当前有效区服"); return; }
                if (current != null) Invoke(mgr, "SetSelectServerData", new object[] { null });

                object best = FindRecentServer(mgr);
                if (best == null) best = FindRecommendedServer(mgrType, mgr);
                if (best != null)
                {
                    Invoke(mgr, "SetSelectServerData", new object[] { best });
                    Log("已自动选择可用区服");
                }
                else Log("没有找到可用区服");
            }
            catch (Exception ex) { Log("自动选区异常：" + ex.GetBaseException().Message); }
        }

        private static object GetSingletonInstance(Type type)
        {
            const BindingFlags flags = BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Static | BindingFlags.FlattenHierarchy;
            for (Type t = type; t != null; t = t.BaseType)
            {
                PropertyInfo p = t.GetProperty("Instance", flags) ?? t.GetProperty("Inst", flags);
                if (p != null && p.GetIndexParameters().Length == 0) return p.GetValue(null, null);
                FieldInfo f = t.GetField("Instance", flags) ?? t.GetField("Inst", flags);
                if (f != null) return f.GetValue(null);
            }
            return null;
        }

        private static object FindRecentServer(object mgr)
        {
            object listObj = GetMember(mgr, "MyServerDatas");
            IEnumerable list = listObj as IEnumerable;
            if (list == null) return null;
            object best = null; long latest = Int64.MinValue;
            foreach (object mine in list)
            {
                if (mine == null) continue;
                object server = GetMember(mine, "ServerData");
                if (!IsUsable(server)) continue;
                long stamp = ToLong(GetMember(mine, "LastLoginTime"));
                if (stamp > latest) { latest = stamp; best = server; }
            }
            return best;
        }

        private static object FindRecommendedServer(Type mgrType, object mgr)
        {
            IEnumerable recommends = GetMember(mgr, "Recommends") as IEnumerable;
            if (recommends == null) return null;
            MethodInfo get = FindMethod(mgrType, "GetServerData", 1);
            if (get == null) return null;
            foreach (object id in recommends)
            {
                object server = get.Invoke(mgr, new object[] { id });
                if (IsUsable(server)) return server;
            }
            return null;
        }

        private static bool IsUsable(object server)
        {
            if (server == null) return false;
            int status = ToInt(GetMember(server, "status", "Status"));
            string ip = Convert.ToString(GetMember(server, "ip", "IP"));
            int port = ToInt(GetMember(server, "port", "Port"));
            return status != 0 && !String.IsNullOrEmpty(ip) && port > 0;
        }

        private static object GetMember(object obj, params string[] names)
        {
            if (obj == null) return null;
            const BindingFlags flags = BindingFlags.Instance | BindingFlags.Public | BindingFlags.NonPublic;
            for (Type t = obj.GetType(); t != null; t = t.BaseType)
                foreach (string name in names)
                {
                    FieldInfo f = t.GetField(name, flags | BindingFlags.DeclaredOnly);
                    if (f != null) return f.GetValue(obj);
                    PropertyInfo p = t.GetProperty(name, flags | BindingFlags.DeclaredOnly);
                    if (p != null) return p.GetValue(obj, null);
                }
            return null;
        }

        private static object Invoke(object obj, string name, object[] args = null)
        {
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