using Android.App;
using Android.Content;
using Android.OS;

namespace Zx.Android.Server.App;

[BroadcastReceiver(Enabled = true, Exported = false)]
[IntentFilter(new[] { Intent.ActionBootCompleted })]
public sealed class ServerBootReceiver : BroadcastReceiver
{
    public override void OnReceive(Context? context, Intent? intent)
    {
        if (context is null || intent?.Action != Intent.ActionBootCompleted)
            return;

        if (!ServerPreferences.GetAutoStartAfterBoot(context))
        {
            ServerLog.Info("开机广播已收到；用户未启用开机启动，跳过");
            return;
        }

        try
        {
            ServerPreferences.SetDesiredRunning(context, true);
            var serviceIntent = new Intent(context, typeof(ServerForegroundService));
            if (OperatingSystem.IsAndroidVersionAtLeast(26))
                context.StartForegroundService(serviceIntent);
            else
                context.StartService(serviceIntent);
        }
        catch (Exception ex)
        {
            global::Android.Util.Log.Error("ZXServer", "开机启动服务失败：" + ex);
        }
    }
}