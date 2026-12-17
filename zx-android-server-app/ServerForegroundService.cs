using Android.App;
using Android.Content;
using Android.OS;

namespace Zx.Android.Server.App;

[Service(Name = "net.zxgl.gameserver.ServerForegroundService", Exported = false, StopWithTask = false)]
public sealed class ServerForegroundService : Service
{
    private const string ChannelId = "zx_server_runtime";
    private const int NotificationId = 4101;
    private CancellationTokenSource? _lifetime;
    private ServerRuntime? _runtime;

    public override void OnCreate()
    {
        base.OnCreate();
        CreateNotificationChannel();
        _runtime = new ServerRuntime(FilesDir?.AbsolutePath ?? throw new InvalidOperationException("App files directory unavailable."));
    }

    public override StartCommandResult OnStartCommand(Intent? intent, StartCommandFlags flags, int startId)
    {
        var notification = BuildNotification("Host service is starting; game core is not connected");
        if (Build.VERSION.SdkInt >= BuildVersionCodes.Q)
            StartForeground(NotificationId, notification, Android.Content.PM.ForegroundService.TypeSpecialUse);
        else
            StartForeground(NotificationId, notification);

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
        catch (OperationCanceledException) { }
        catch (Exception ex)
        {
            Android.Util.Log.Error("ZXServer", ex.ToString());
            StopSelf();
        }
    }

    public override void OnDestroy()
    {
        _lifetime?.Cancel();
        _lifetime?.Dispose();
        _lifetime = null;
        _ = _runtime?.StopAsync();
        base.OnDestroy();
    }

    public override IBinder? OnBind(Intent? intent) => null;

    private void CreateNotificationChannel()
    {
        if (Build.VERSION.SdkInt < BuildVersionCodes.O) return;
        var channel = new NotificationChannel(ChannelId, "ZX Server", NotificationImportance.Low)
        {
            Description = "Persistent status for the user-started ZX server"
        };
        (GetSystemService(NotificationService) as NotificationManager)?.CreateNotificationChannel(channel);
    }

    private Notification BuildNotification(string message)
    {
#pragma warning disable CS0618
        var builder = Build.VERSION.SdkInt >= BuildVersionCodes.O
            ? new Notification.Builder(this, ChannelId)
            : new Notification.Builder(this);
#pragma warning restore CS0618
        return builder
            .SetContentTitle("ZX Game Server")
            .SetContentText(message)
            .SetSmallIcon(Android.Resource.Drawable.IcMediaPlay)
            .SetOngoing(true)
            .Build();
    }
}
