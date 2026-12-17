using Android.App;
using Android.Content;
using Android.OS;
using Android.Content.PM;

namespace Zx.Android.Server.App;

[Service(Name = "net.zxgl.gameserver.ServerForegroundService", Exported = false, ForegroundServiceType = ForegroundService.TypeSpecialUse)]
[MetaData("android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE", Value = "User-started persistent game server runtime with TCP client connections")]
public sealed class ServerForegroundService : Service
{
    private const string ChannelId = "zx_server_runtime";
    private const int NotificationId = 4101;
    private CancellationTokenSource? _lifetime;
    private ServerRuntime? _runtime;

    public static bool IsActive { get; private set; }
    public static long StartedElapsedRealtime { get; private set; }

    public override void OnCreate()
    {
        base.OnCreate();
        CreateNotificationChannel();
        var files = FilesDir?.AbsolutePath ?? throw new InvalidOperationException("App files directory unavailable.");
        ServerLog.Initialize(Path.Combine(files, "zx-server", "logs"));
        _runtime = new ServerRuntime(files);
    }

    public override StartCommandResult OnStartCommand(Intent? intent, StartCommandFlags flags, int startId)
    {
        IsActive = true;
        StartedElapsedRealtime = SystemClock.ElapsedRealtime();
        ServerLog.Info("前台服务启动请求已接收");
        StartForeground(NotificationId, BuildNotification("Host service is starting; game core is not connected"));
        _lifetime?.Cancel();
        _lifetime?.Dispose();
        _lifetime = new CancellationTokenSource();
        _ = StartRuntimeAsync(_lifetime.Token);
        return StartCommandResult.Sticky;
    }

    private async Task StartRuntimeAsync(CancellationToken cancellationToken)
    {
        try
        {
            if (_runtime is not null)
                await _runtime.StartAsync(cancellationToken);
        }
        catch (System.OperationCanceledException) { }
        catch (Exception ex)
        {
            ServerLog.Error("服务启动失败：" + ex);
            global::Android.Util.Log.Error("ZXServer", ex.ToString());
            StopSelf();
        }
    }

    public override void OnDestroy()
    {
        IsActive = false;
        StartedElapsedRealtime = 0;
        ServerLog.Info("前台服务正在停止");
        _lifetime?.Cancel();
        _lifetime?.Dispose();
        _lifetime = null;
        _runtime?.StopAsync().GetAwaiter().GetResult();
        ServerLog.Info("前台服务已停止");
        base.OnDestroy();
    }

    public override IBinder? OnBind(Intent? intent) => null;

    private void CreateNotificationChannel()
    {
        if (!OperatingSystem.IsAndroidVersionAtLeast(26)) return;
        var channel = new NotificationChannel(ChannelId, "ZX Server", NotificationImportance.Low)
        {
            Description = "Persistent status for the user-started ZX server"
        };
        (GetSystemService(NotificationService) as NotificationManager)?.CreateNotificationChannel(channel);
    }

    private Notification BuildNotification(string message)
    {
#pragma warning disable CS0618
        var builder = OperatingSystem.IsAndroidVersionAtLeast(26)
            ? new Notification.Builder(this, ChannelId)
            : new Notification.Builder(this);
#pragma warning restore CS0618
        return builder
            .SetContentTitle("ZX Game Server")
            .SetContentText(message)
            .SetSmallIcon(global::Android.Resource.Drawable.IcMediaPlay)
            .SetOngoing(true)
            .Build();
    }
}