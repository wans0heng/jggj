using Android;
using Android.App;
using Android.Content;
using Android.Content.PM;
using Android.OS;
using Android.Provider;
using Android.Views;
using Android.Widget;

namespace Zx.Android.Server.App;

[Activity(
    Name = "net.zxgl.gameserver.MainActivity",
    Label = "ZX Game Server",
    MainLauncher = true,
    Exported = true)]
public sealed class MainActivity : Activity
{
    private TextView? _status;
    private TextView? _systemTime;
    private TextView? _runtime;
    private TextView? _logText;
    private ScrollView? _logScroll;
    private readonly Queue<string> _visibleLogs = new();
    private bool _logPaused;
    private Button? _start;
    private Button? _stop;
    private CheckBox? _autoStartAfterBoot;
    private Button? _batterySettings;
    private Handler? _clockHandler;
    private Java.Lang.Runnable? _clockTick;
    private float _density = 1f;
    private bool _serviceTransitionPending;
    private bool _expectedServiceActive;
    private long _serviceTransitionStartedAt;

    protected override void OnCreate(Bundle? savedInstanceState)
    {
        RequestWindowFeature(WindowFeatures.NoTitle);
        base.OnCreate(savedInstanceState);

        _density = Resources?.DisplayMetrics?.Density ?? 1f;
        _clockHandler = new Handler(Looper.MainLooper!);
        _clockTick = new Java.Lang.Runnable(TickClock);
        Window?.SetStatusBarColor(global::Android.Graphics.Color.Rgb(24, 27, 33));
        Window?.SetNavigationBarColor(global::Android.Graphics.Color.Rgb(24, 27, 33));

        var scroll = new ScrollView(this);
        scroll.FillViewport = true;
        scroll.SetBackgroundColor(global::Android.Graphics.Color.Rgb(245, 246, 250));

        var layout = new LinearLayout(this) { Orientation = Orientation.Vertical };
        layout.SetPadding(Dp(20), Dp(24), Dp(20), Dp(28));

        var title = new TextView(this)
        {
            Text = "ZX Game Server",
            TextSize = 26,
            Typeface = global::Android.Graphics.Typeface.DefaultBold
        };
        title.SetTextColor(global::Android.Graphics.Color.Rgb(30, 36, 48));
        layout.AddView(title, MatchWrap());

        var version = new TextView(this) { Text = "独立服务端 · 版本 0.1.0", TextSize = 14 };
        version.SetTextColor(global::Android.Graphics.Color.Rgb(105, 112, 124));
        AddSpaced(layout, version, 4, 20);

        var statusPanel = new LinearLayout(this) { Orientation = Orientation.Vertical };
        statusPanel.SetPadding(Dp(16), Dp(14), Dp(16), Dp(14));
        statusPanel.SetBackgroundColor(global::Android.Graphics.Color.White);
        var statusTitle = new TextView(this) { Text = "服务运行状态", TextSize = 14 };
        statusTitle.SetTextColor(global::Android.Graphics.Color.Rgb(105, 112, 124));
        _status = new TextView(this) { Text = "已停止", TextSize = 20 };
        _status.SetTextColor(global::Android.Graphics.Color.Rgb(35, 42, 55));
        statusPanel.AddView(statusTitle, MatchWrap());
        statusPanel.AddView(_status, MatchWrap());
        AddSpaced(layout, statusPanel, 0, 14);

        var clockPanel = new LinearLayout(this) { Orientation = Orientation.Vertical };
        clockPanel.SetPadding(Dp(16), Dp(14), Dp(16), Dp(14));
        clockPanel.SetBackgroundColor(global::Android.Graphics.Color.White);

        var clockTitle = new TextView(this)
        {
            Text = "时间信息（每秒刷新）",
            TextSize = 14
        };
        clockTitle.SetTextColor(global::Android.Graphics.Color.Rgb(105, 112, 124));
        _systemTime = new TextView(this)
        {
            Text = "系统时间：----/--/-- --:--:--",
            TextSize = 18,
            Typeface = global::Android.Graphics.Typeface.Monospace
        };
        _systemTime.SetTextColor(global::Android.Graphics.Color.Rgb(35, 42, 55));
        _runtime = new TextView(this)
        {
            Text = "运行时间：00:00:00",
            TextSize = 18,
            Typeface = global::Android.Graphics.Typeface.Monospace
        };
        _runtime.SetTextColor(global::Android.Graphics.Color.Rgb(35, 42, 55));
        clockPanel.AddView(clockTitle, MatchWrap());
        clockPanel.AddView(_systemTime, MatchWrap());
        clockPanel.AddView(_runtime, MatchWrap());
        AddSpaced(layout, clockPanel, 0, 20);

        _start = new Button(this) { Text = "启动服务" };
        _stop = new Button(this) { Text = "停止服务", Enabled = false };
        _start.Click += (_, _) => StartServer();
        _stop.Click += (_, _) => StopServer();
        AddSpaced(layout, _start, 0, 8);
        AddSpaced(layout, _stop, 0, 8);

        _autoStartAfterBoot = new CheckBox(this)
        {
            Text = "手机重启后自动启动服务",
            Checked = ServerPreferences.GetAutoStartAfterBoot(this)
        };
        _autoStartAfterBoot.Click += (_, _) =>
        {
            ServerPreferences.SetAutoStartAfterBoot(this, _autoStartAfterBoot.Checked);
            ServerLog.Info(_autoStartAfterBoot.Checked
                ? "已启用开机自动启动（需系统允许后台启动）"
                : "已关闭开机自动启动");
        };
        AddSpaced(layout, _autoStartAfterBoot, 0, 6);

        _batterySettings = new Button(this) { Text = GetBatteryOptimizationLabel() };
        _batterySettings.Click += (_, _) => OpenBatteryOptimizationSettings();
        AddSpaced(layout, _batterySettings, 0, 18);

        var infoTitle = new TextView(this)
        {
            Text = "当前版本说明",
            TextSize = 17,
            Typeface = global::Android.Graphics.Typeface.DefaultBold
        };
        infoTitle.SetTextColor(global::Android.Graphics.Color.Rgb(30, 36, 48));
        AddSpaced(layout, infoTitle, 0, 6);

        var note = new TextView(this)
        {
            Text = "这是独立的 Android 服务端。当前已接入游戏核心启动流程；账号生产认证及真机登录兼容性仍需验证。",
            TextSize = 14
        };
        note.SetTextColor(global::Android.Graphics.Color.Rgb(95, 102, 114));
        AddSpaced(layout, note, 0, 20);

        var storageTitle = new TextView(this)
        {
            Text = "数据与备份",
            TextSize = 17,
            Typeface = global::Android.Graphics.Typeface.DefaultBold
        };
        storageTitle.SetTextColor(global::Android.Graphics.Color.Rgb(30, 36, 48));
        AddSpaced(layout, storageTitle, 0, 6);

        var storageNote = new TextView(this)
        {
            Text = "运行数据保存在应用私有目录。备份目标目录：Download/备份/",
            TextSize = 14
        };
        storageNote.SetTextColor(global::Android.Graphics.Color.Rgb(95, 102, 114));
        AddSpaced(layout, storageNote, 0, 0);

        var logTitle = new TextView(this)
        {
            Text = "运行日志",
            TextSize = 17,
            Typeface = global::Android.Graphics.Typeface.DefaultBold
        };
        logTitle.SetTextColor(global::Android.Graphics.Color.Rgb(30, 36, 48));
        AddSpaced(layout, logTitle, 22, 8);

        var logActions = new LinearLayout(this) { Orientation = Orientation.Horizontal };
        var pauseLog = new Button(this) { Text = "暂停滚动" };
        var clearLog = new Button(this) { Text = "清空显示" };
        pauseLog.Click += (_, _) =>
        {
            _logPaused = !_logPaused;
            pauseLog.Text = _logPaused ? "继续滚动" : "暂停滚动";
        };
        clearLog.Click += (_, _) =>
        {
            _visibleLogs.Clear();
            if (_logText is not null) _logText.Text = "日志显示已清空（文件日志仍保留）";
        };
        logActions.AddView(pauseLog, new LinearLayout.LayoutParams(0, Dp(48), 1));
        logActions.AddView(clearLog, new LinearLayout.LayoutParams(0, Dp(48), 1));
        AddSpaced(layout, logActions, 0, 6);

        _logScroll = new ScrollView(this);
        _logScroll.SetBackgroundColor(global::Android.Graphics.Color.Rgb(25, 29, 36));
        _logText = new TextView(this)
        {
            Text = "等待服务日志……",
            TextSize = 12,
            Typeface = global::Android.Graphics.Typeface.Monospace
        };
        _logText.SetTextColor(global::Android.Graphics.Color.Rgb(220, 226, 235));
        _logText.SetPadding(Dp(12), Dp(12), Dp(12), Dp(12));
        _logScroll.AddView(_logText);
        var logParams = MatchWrap();
        logParams.Height = Dp(260);
        layout.AddView(_logScroll, logParams);

        scroll.AddView(layout);
        SetContentView(scroll);

        if (OperatingSystem.IsAndroidVersionAtLeast(33) &&
            CheckSelfPermission(Manifest.Permission.PostNotifications) != Permission.Granted)
            RequestPermissions([Manifest.Permission.PostNotifications], 100);
    }

    protected override void OnResume()
    {
        base.OnResume();
        RefreshServiceState();
        if (_batterySettings is not null) _batterySettings.Text = GetBatteryOptimizationLabel();
        _visibleLogs.Clear();
        if (_logText is not null)
        {
            _logText.Text = "";
            foreach (var line in ServerLog.GetRecent(200)) AppendLogLine(line, false);
        }
        ServerLog.LineWritten += HandleLogLine;
        TickClock();
    }

    protected override void OnPause()
    {
        if (_clockTick is not null)
            _clockHandler?.RemoveCallbacks(_clockTick);
        ServerLog.LineWritten -= HandleLogLine;
        base.OnPause();
    }

    private void TickClock()
    {
        if (_systemTime is not null)
            _systemTime.Text = "系统时间：" + DateTime.Now.ToString("yyyy-MM-dd HH:mm:ss");

        // Service start/stop is asynchronous relative to the button tap.
        // Polling here keeps the visible controls in sync with OnStartCommand/OnDestroy.
        RefreshServiceState();

        if (_runtime is not null)
        {
            var elapsed = ServerForegroundService.IsActive
                ? Math.Max(0L, SystemClock.ElapsedRealtime() - ServerForegroundService.StartedElapsedRealtime)
                : 0L;
            var totalSeconds = elapsed / 1000L;
            var hours = totalSeconds / 3600L;
            var minutes = (totalSeconds % 3600L) / 60L;
            var seconds = totalSeconds % 60L;
            _runtime.Text = $"运行时间：{hours:D2}:{minutes:D2}:{seconds:D2}";
        }

        if (_clockTick is not null && _clockHandler is not null)
        {
            _clockHandler.RemoveCallbacks(_clockTick);
            _clockHandler.PostDelayed(_clockTick, 1000);
        }
    }

    private void HandleLogLine(string line)
    {
        _clockHandler?.Post(() => AppendLogLine(line, true));
    }

    private void AppendLogLine(string line, bool follow)
    {
        if (_logText is null) return;
        _visibleLogs.Enqueue(line);
        while (_visibleLogs.Count > 200) _visibleLogs.Dequeue();
        _logText.Text = string.Join(global::System.Environment.NewLine, _visibleLogs);
        if (follow && !_logPaused)
            _logScroll?.Post(() => _logScroll.FullScroll(FocusSearchDirection.Down));
    }

    private void RefreshServiceState()
    {
        var active = ServerForegroundService.IsActive;

        // Android starts/stops services asynchronously. Keep both buttons locked
        // while the requested transition is pending, rather than allowing a
        // second tap before OnStartCommand/OnDestroy updates IsActive.
        if (_serviceTransitionPending)
        {
            if (active == _expectedServiceActive)
            {
                _serviceTransitionPending = false;
            }
            else if (global::System.Environment.TickCount64 - _serviceTransitionStartedAt > 15000)
            {
                // Recover the UI if Android rejects the request or the service
                // never reaches the requested state.
                _serviceTransitionPending = false;
            }
        }

        if (_status is not null)
        {
            _status.Text = _serviceTransitionPending
                ? (_expectedServiceActive ? "正在启动服务…" : "正在停止服务…")
                : active ? ServerForegroundService.RuntimeStatus : "已停止";
        }

        if (_start is not null) _start.Enabled = !_serviceTransitionPending && !active;
        if (_stop is not null) _stop.Enabled = !_serviceTransitionPending && active;
    }

    private string GetBatteryOptimizationLabel()
    {
        var power = GetSystemService(PowerService) as PowerManager;
        if (power is null) return "电池优化设置";
        var exempt = power.IsIgnoringBatteryOptimizations(PackageName);
        return exempt ? "电池优化：系统已豁免" : "电池优化：查看系统设置";
    }

    private void OpenBatteryOptimizationSettings()
    {
        try
        {
            var intent = new Intent(Settings.ActionIgnoreBatteryOptimizationSettings);
            StartActivity(intent);
            ServerLog.Info("已打开系统电池优化设置；是否豁免由用户自行决定");
        }
        catch (Exception ex)
        {
            ServerLog.Warn("无法打开电池优化设置：" + ex.Message);
            try { StartActivity(new Intent(Settings.ActionSettings)); }
            catch (Exception fallback) { ServerLog.Error("无法打开系统设置：" + fallback.Message); }
        }
    }

    private int Dp(int value) => (int)(value * _density + 0.5f);

    private LinearLayout.LayoutParams MatchWrap() =>
        new(ViewGroup.LayoutParams.MatchParent, ViewGroup.LayoutParams.WrapContent);

    private void AddSpaced(LinearLayout parent, View view, int top, int bottom)
    {
        var parameters = MatchWrap();
        parameters.TopMargin = Dp(top);
        parameters.BottomMargin = Dp(bottom);
        parent.AddView(view, parameters);
    }

    private void StartServer()
    {
        if (_serviceTransitionPending || ServerForegroundService.IsActive) return;

        _serviceTransitionPending = true;
        _expectedServiceActive = true;
        _serviceTransitionStartedAt = global::System.Environment.TickCount64;
        RefreshServiceState();

        try
        {
            var intent = new Intent(this, typeof(ServerForegroundService));
            if (OperatingSystem.IsAndroidVersionAtLeast(26))
                StartForegroundService(intent);
            else
                StartService(intent);
        }
        catch (Exception ex)
        {
            _serviceTransitionPending = false;
            ServerLog.Error("提交启动请求失败：" + ex);
            RefreshServiceState();
        }
    }

    private void StopServer()
    {
        if (_serviceTransitionPending || !ServerForegroundService.IsActive) return;

        _serviceTransitionPending = true;
        _expectedServiceActive = false;
        _serviceTransitionStartedAt = global::System.Environment.TickCount64;
        RefreshServiceState();

        try
        {
            var stopIntent = new Intent(this, typeof(ServerForegroundService));
            stopIntent.SetAction(ServerForegroundService.ActionStop);
            StartService(stopIntent);
        }
        catch (Exception ex)
        {
            _serviceTransitionPending = false;
            ServerLog.Error("提交停止请求失败：" + ex);
            RefreshServiceState();
        }
    }
}