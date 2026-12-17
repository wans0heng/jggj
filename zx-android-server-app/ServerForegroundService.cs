using global::Android.App;
using global::Android.Content;
using global::Android.OS;
using global::Android.Content.PM;
using global::Android.Net;

namespace Zx.Android.Server.App;

[Service(Name = "net.zxgl.gameserver.ServerForegroundService", Exported = false, ForegroundServiceType = ForegroundService.TypeSpecialUse)]
[MetaData("android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE", Value = "User-started persistent game server runtime with TCP client connections")]
public sealed class ServerForegroundService : Service
{
    public const string ActionStop = "net.zxgl.gameserver.action.STOP";
    private const string ChannelId = "zx_server_runtime";
    private const int NotificationId = 4101;
    private CancellationTokenSource? _lifetime;
    private IHostRuntime? _runtime;
    private ConnectivityManager? _connectivityManager;
    private RuntimeNetworkCallback? _networkCallback;

    public static bool IsActive { get; private set; }
    public static long StartedElapsedRealtime { get; private set; }
    public static string RuntimeStatus { get; private set; } = "已停止";

    public override void OnCreate()
    {
        base.OnCreate();
        CreateNotificationChannel();
        var files = FilesDir?.AbsolutePath ?? throw new InvalidOperationException("App files directory unavailable.");
        ServerLog.Initialize(Path.Combine(files, "zx-server", "logs"));
        _runtime = new ServerRuntime(files);
        RegisterNetworkMonitor();
    }

    public override StartCommandResult OnStartCommand(Intent? intent, StartCommandFlags flags, int startId)
    {
        if (intent?.Action == ActionStop)
        {
            ServerPreferences.SetDesiredRunning(this, false);
            ServerLog.Info("用户请求停止服务；本次持续运行意图已清除（开机启动选项独立保留）");
            StopSelf(startId);
            return StartCommandResult.NotSticky;
        }

        var isSystemRestart = intent is null;
        if (isSystemRestart && !ServerPreferences.GetDesiredRunning(this))
        {
            ServerLog.Info("系统尝试重建服务，但用户未启用持续运行；忽略重建");
            StopSelf(startId);
            return StartCommandResult.NotSticky;
        }

        if (!isSystemRestart)
            ServerPreferences.SetDesiredRunning(this, true);

        IsActive = true;
        StartedElapsedRealtime = SystemClock.ElapsedRealtime();
        ServerLog.Info(isSystemRestart
            ? "系统回收后正在按用户设置恢复前台服务"
            : "前台服务启动请求已接收");
        RuntimeStatus = "正在启动游戏核心";
        StartForeground(NotificationId, BuildNotification("Starting game core and listeners"));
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
            RuntimeStatus = _runtime?.Status ?? "运行时未创建";
            var manager = GetSystemService(NotificationService) as NotificationManager;
            manager?.Notify(NotificationId, BuildNotification(RuntimeStatus));
        }
        catch (global::System.OperationCanceledException) { RuntimeStatus = "启动已取消"; }
        catch (Exception ex)
        {
            RuntimeStatus = "启动失败";
            ServerPreferences.SetDesiredRunning(this, false);
            ServerLog.Error("服务启动失败；已关闭自动恢复意图，避免失败后循环重启：" + ex);
            global::global::Android.Util.Log.Error("ZXServer", ex.ToString());
            StopSelf();
        }
    }

    public override void OnDestroy()
    {
        IsActive = false;
        StartedElapsedRealtime = 0;
        RuntimeStatus = "正在停止游戏核心";
        ServerLog.Info("前台服务正在停止");
        _lifetime?.Cancel();
        _lifetime?.Dispose();
        _lifetime = null;
        if (_connectivityManager is not null && _networkCallback is not null)
        {
            try { _connectivityManager.UnregisterNetworkCallback(_networkCallback); }
            catch (Exception ex) { ServerLog.Warn("注销网络状态监听失败：" + ex.Message); }
            _networkCallback = null;
        }
        try
        {
            _runtime?.StopAsync(CancellationToken.None).GetAwaiter().GetResult();
        }
        catch (Exception ex)
        {
            ServerLog.Error("停止运行时发生异常：" + ex);
        }
        finally
        {
            RuntimeStatus = "已停止";
            ServerLog.Info("前台服务已停止");
            base.OnDestroy();
        }
    }

    public override IBinder? OnBind(Intent? intent) => null;

    private void RegisterNetworkMonitor()
    {
        try
        {
            _connectivityManager = GetSystemService(ConnectivityService) as ConnectivityManager;
            if (_connectivityManager is null) return;

            _networkCallback = new RuntimeNetworkCallback();
            if (OperatingSystem.IsAndroidVersionAtLeast(24))
            {
                _connectivityManager.RegisterDefaultNetworkCallback(_networkCallback);
            }
            else
            {
                var request = new NetworkRequest.Builder()
                    .AddCapability(NetCapability.Internet)
                    .Build();
                _connectivityManager.RegisterNetworkCallback(request, _networkCallback);
            }
            ServerLog.Info("网络状态监听已注册");
        }
        catch (Exception ex)
        {
            ServerLog.Warn("注册网络状态监听失败：" + ex.Message);
            _networkCallback = null;
        }
    }

    private sealed class RuntimeNetworkCallback : ConnectivityManager.NetworkCallback
    {
        public override void OnAvailable(Network network) =>
            ServerLog.Network("系统报告网络可用；游戏服务端网络监听器已由运行时管理");

        public override void OnLost(Network network) =>
            ServerLog.Network("系统报告网络连接丢失；现有 TCP 连接可能中断");
    }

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