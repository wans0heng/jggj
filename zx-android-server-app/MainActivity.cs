using Android;
using Android.App;
using Android.Content;
using Android.OS;
using Android.Provider;
using Android.Views;
using Android.Widget;
using Android.Graphics;
using Android.Graphics.Drawables;

namespace Zx.Android.Server.App;

[Activity(Name = "net.zxgl.gameserver.MainActivity", Label = "ZX Game Server v0.2.0", MainLauncher = true, Exported = true)]
public sealed class MainActivity : Activity
{
    private TextView? _status, _systemTime, _runtime, _logText, _tcpValue, _gatewayValue;
    private ScrollView? _logScroll;
    private readonly Queue<string> _visibleLogs = new();
    private bool _logPaused, _serviceTransitionPending, _expectedServiceActive;
    private long _serviceTransitionStartedAt;
    private Button? _start, _stop, _batterySettings;
    private CheckBox? _autoStartAfterBoot;
    private Handler? _clockHandler;
    private Java.Lang.Runnable? _clockTick;
    private float _density = 1f;

    private readonly int Bg = Color.Rgb(12, 17, 29);
    private readonly int Panel = Color.Rgb(22, 30, 46);
    private readonly int Muted = Color.Rgb(151, 164, 184);
    private readonly int White = Color.Rgb(239, 244, 252);
    private readonly int Blue = Color.Rgb(49, 117, 255);
    private readonly int Green = Color.Rgb(44, 199, 132);

    protected override void OnCreate(Bundle? savedInstanceState)
    {
        RequestWindowFeature(WindowFeatures.NoTitle);
        base.OnCreate(savedInstanceState);
        _density = Resources?.DisplayMetrics?.Density ?? 1f;
        _clockHandler = new Handler(Looper.MainLooper!);
        _clockTick = new Java.Lang.Runnable(TickClock);

        Window?.SetStatusBarColor(Bg);
        Window?.SetNavigationBarColor(Bg);
        if (Build.VERSION.SdkInt >= BuildVersionCodes.M)
            Window!.DecorView!.SystemUiVisibility = 0;

        var root = new ScrollView(this) { FillViewport = true };
        root.SetBackgroundColor(Bg);
        var page = new LinearLayout(this) { Orientation = Orientation.Vertical };
        page.SetPadding(Dp(20), Dp(22), Dp(20), Dp(30));
        root.AddView(page);

        var brandRow = new LinearLayout(this) { Orientation = Orientation.Horizontal, Gravity = GravityFlags.CenterVertical };
        var brandMark = new TextView(this) { Text = "ZX", TextSize = 19, Gravity = GravityFlags.Center, Typeface = Typeface.DefaultBold };
        brandMark.SetTextColor(Color.White);
        brandMark.Background = Rounded(Blue, 14);
        brandRow.AddView(brandMark, new LinearLayout.LayoutParams(Dp(48), Dp(48)));
        var brandText = new LinearLayout(this) { Orientation = Orientation.Vertical };
        brandText.SetPadding(Dp(12), 0, 0, 0);
        AddText(brandText, "GAME SERVER", 11, Muted, true);
        AddText(brandText, "服务器控制台", 21, White, true);
        brandRow.AddView(brandText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WrapContent, 1));
        var version = new TextView(this) { Text = "v0.2.0", TextSize = 11, Gravity = GravityFlags.Center };
        version.SetTextColor(Muted);
        version.Background = Rounded(Panel, 20);
        version.SetPadding(Dp(12), Dp(7), Dp(12), Dp(7));
        brandRow.AddView(version);
        page.AddView(brandRow);
        Space(page, 22);

        var hero = Card(page, 18);
        var heroTop = new LinearLayout(this) { Orientation = Orientation.Horizontal, Gravity = GravityFlags.CenterVertical };
        var heroLabel = new TextView(this) { Text = "服务器状态", TextSize = 14 };
        heroLabel.SetTextColor(Muted);
        heroTop.AddView(heroLabel, new LinearLayout.LayoutParams(0, Dp(30), 1));
        var dot = new TextView(this) { Text = "●  LOCAL SERVER", TextSize = 10, Gravity = GravityFlags.Center };
        dot.SetTextColor(Green);
        heroTop.AddView(dot);
        hero.AddView(heroTop);
        _status = new TextView(this) { Text = "已停止", TextSize = 28, Typeface = Typeface.DefaultBold };
        _status.SetTextColor(White);
        hero.AddView(_status);
        AddText(hero, "启动服务后，核心进程将在此设备后台运行。", 12, Muted, false);
        Space(page, 14);

        var actions = new LinearLayout(this) { Orientation = Orientation.Horizontal };
        _start = ActionButton("启动服务", Blue);
        _stop = ActionButton("停止服务", Color.Rgb(53, 65, 84));
        _start.Click += (_, _) => StartServer();
        _stop.Click += (_, _) => StopServer();
        actions.AddView(_start, new LinearLayout.LayoutParams(0, Dp(54), 1));
        var actionGap = new View(this);
        actions.AddView(actionGap, new LinearLayout.LayoutParams(Dp(10), 1));
        actions.AddView(_stop, new LinearLayout.LayoutParams(0, Dp(54), 1));
        page.AddView(actions);
        Space(page, 20);

        SectionTitle(page, "服务信息", "SERVICE INFO");
        var metrics = new LinearLayout(this) { Orientation = Orientation.Horizontal };
        var tcp = Card(metrics, 12);
        AddText(tcp, "TCP 游戏", 11, Muted, false);
        _tcpValue = AddText(tcp, "14001", 20, White, true);
        AddText(tcp, "游戏协议", 10, Muted, false);
        var gateway = Card(metrics, 12);
        AddText(gateway, "核心网关 TCP", 11, Muted, false);
        _gatewayValue = AddText(gateway, "38880", 20, White, true);
        AddText(gateway, "游戏会话", 10, Muted, false);
        var resource = Card(metrics, 12);
        AddText(resource, "资源更新", 11, Muted, false);
        AddText(resource, "8787", 20, Green, true);
        AddText(resource, "HTTP 下载", 10, Muted, false);
        metrics.AddView(tcp, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WrapContent, 1));
        var gapOne = new View(this);
        metrics.AddView(gapOne, new LinearLayout.LayoutParams(Dp(6), 1));
        metrics.AddView(gateway, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WrapContent, 1));
        var gapTwo = new View(this);
        metrics.AddView(gapTwo, new LinearLayout.LayoutParams(Dp(6), 1));
        metrics.AddView(resource, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WrapContent, 1));
        page.AddView(metrics);
        AddText(page, "HTTP 登录 / 选区 / 资源更新：8787    ·    游戏 TCP：14001", 11, Muted, false);
        Space(page, 10);

        var timeCard = Card(page, 14);
        var timeRow = new LinearLayout(this) { Orientation = Orientation.Horizontal };
        var timeCol = new LinearLayout(this) { Orientation = Orientation.Vertical };
        AddText(timeCol, "设备时间", 11, Muted, false);
        _systemTime = AddText(timeCol, "--:--:--", 15, White, true);
        var runtimeCol = new LinearLayout(this) { Orientation = Orientation.Vertical };
        AddText(runtimeCol, "本次运行时长", 11, Muted, false);
        _runtime = AddText(runtimeCol, "00:00:00", 15, White, true);
        timeRow.AddView(timeCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WrapContent, 1));
        timeRow.AddView(runtimeCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WrapContent, 1));
        timeCard.AddView(timeRow);
        Space(page, 22);

        SectionTitle(page, "运行设置", "PREFERENCES");
        var settings = Card(page, 14);
        _autoStartAfterBoot = new CheckBox(this) { Text = "手机重启后自动启动服务", Checked = ServerPreferences.GetAutoStartAfterBoot(this) };
        _autoStartAfterBoot.SetTextColor(White);
        _autoStartAfterBoot.ButtonTintList = Android.Content.Res.ColorStateList.ValueOf(Blue);
        _autoStartAfterBoot.Click += (_, _) =>
        {
            ServerPreferences.SetAutoStartAfterBoot(this, _autoStartAfterBoot.Checked);
            ServerLog.Info(_autoStartAfterBoot.Checked ? "已启用开机自动启动（需系统允许后台启动）" : "已关闭开机自动启动");
        };
        settings.AddView(_autoStartAfterBoot);
        var resourcePath = ServerPreferences.GetResourceDirectory(this);
        AddText(settings, string.IsNullOrWhiteSpace(resourcePath) ? "客户端资源目录：尚未选择（当前会回退到服务端 Content）" : "客户端资源目录：" + resourcePath, 11, Muted, false);
        var chooseResources = ActionButton("选择客户端资源目录", Color.Rgb(37, 49, 69));
        chooseResources.TextSize = 13;
        chooseResources.Click += (_, _) => BeginChooseResourceDirectory();
        settings.AddView(chooseResources, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MatchParent, Dp(46)));
        var resourceVersion = ServerPreferences.GetResourceVersion(this);
        AddText(settings, "客户端更新版本：" + resourceVersion, 11, Muted, false);
        var setResourceVersion = ActionButton("设置客户端更新版本号", Color.Rgb(37, 49, 69));
        setResourceVersion.TextSize = 13;
        setResourceVersion.Click += (_, _) => ShowResourceVersionDialog();
        settings.AddView(setResourceVersion, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MatchParent, Dp(46)));
        _batterySettings = ActionButton(GetBatteryOptimizationLabel(), Color.Rgb(37, 49, 69));
        _batterySettings.TextSize = 13;
        _batterySettings.Click += (_, _) => OpenBatteryOptimizationSettings();
        settings.AddView(_batterySettings, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MatchParent, Dp(46)));
        Space(page, 22);

        var logHeader = new LinearLayout(this) { Orientation = Orientation.Horizontal, Gravity = GravityFlags.CenterVertical };
        var logTitle = new TextView(this) { Text = "运行日志", TextSize = 17, Typeface = Typeface.DefaultBold };
        logTitle.SetTextColor(White);
        logHeader.AddView(logTitle, new LinearLayout.LayoutParams(0, Dp(32), 1));
        var pause = SmallButton("暂停");
        var clear = SmallButton("清空");
        pause.Click += (_, _) => { _logPaused = !_logPaused; pause.Text = _logPaused ? "继续" : "暂停"; };
        clear.Click += (_, _) => { _visibleLogs.Clear(); if (_logText is not null) _logText.Text = "日志显示已清空（文件日志仍保留）"; };
        logHeader.AddView(pause);
        var smallGap = new View(this);
        logHeader.AddView(smallGap, new LinearLayout.LayoutParams(Dp(6), 1));
        logHeader.AddView(clear);
        page.AddView(logHeader);
        Space(page, 8);

        _logScroll = new ScrollView(this);
        _logScroll.SetBackgroundColor(Panel);
        _logScroll.Background = Rounded(Panel, 14);
        _logText = new TextView(this) { Text = "等待服务日志……", TextSize = 11, Typeface = Typeface.Monospace };
        _logText.SetTextColor(Color.Rgb(196, 211, 231));
        _logText.SetPadding(Dp(13), Dp(13), Dp(13), Dp(13));
        _logScroll.AddView(_logText);
        page.AddView(_logScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MatchParent, Dp(260)));

        var footer = new TextView(this) { Text = "ZX GAME SERVER  •  ANDROID HOST", TextSize = 10, Gravity = GravityFlags.Center };
        footer.SetTextColor(Color.Rgb(91, 106, 128));
        var footerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MatchParent, Dp(44));
        footerParams.TopMargin = Dp(12);
        page.AddView(footer, footerParams);

        SetContentView(root);
        if (OperatingSystem.IsAndroidVersionAtLeast(33) && CheckSelfPermission(Manifest.Permission.PostNotifications) != Android.Content.PM.Permission.Granted)
            RequestPermissions([Manifest.Permission.PostNotifications], 100);
    }

    private LinearLayout Card(LinearLayout parent, int radius)
    {
        var card = new LinearLayout(this) { Orientation = Orientation.Vertical };
        card.SetPadding(Dp(16), Dp(14), Dp(16), Dp(14));
        card.Background = Rounded(Panel, radius);
        return card;
    }

    private TextView AddText(LinearLayout parent, string text, float size, int color, bool bold)
    {
        var view = new TextView(this) { Text = text, TextSize = size };
        view.SetTextColor(color);
        if (bold) view.Typeface = Typeface.DefaultBold;
        var p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MatchParent, ViewGroup.LayoutParams.WrapContent);
        p.BottomMargin = Dp(4);
        parent.AddView(view, p);
        return view;
    }

    private void SectionTitle(LinearLayout parent, string title, string subtitle)
    {
        var row = new LinearLayout(this) { Orientation = Orientation.Horizontal, Gravity = GravityFlags.CenterVertical };
        var left = new TextView(this) { Text = title, TextSize = 17, Typeface = Typeface.DefaultBold };
        left.SetTextColor(White);
        row.AddView(left, new LinearLayout.LayoutParams(0, Dp(34), 1));
        var right = new TextView(this) { Text = subtitle, TextSize = 9 };
        right.SetTextColor(Muted);
        row.AddView(right);
        parent.AddView(row);
        Space(parent, 8);
    }

    private Button ActionButton(string text, int color)
    {
        var b = new Button(this) { Text = text, TextSize = 15, AllCaps = false };
        b.SetTextColor(Color.White);
        b.Background = Rounded(color, 14);
        return b;
    }

    private Button SmallButton(string text)
    {
        var b = new Button(this) { Text = text, TextSize = 11, AllCaps = false };
        b.SetTextColor(Color.Rgb(197, 210, 229));
        b.Background = Rounded(Color.Rgb(37, 49, 69), 10);
        return b;
    }

    private GradientDrawable Rounded(int color, int radius)
    {
        var d = new GradientDrawable();
        d.SetColor(color);
        d.SetCornerRadius(Dp(radius));
        return d;
    }

    private void Space(LinearLayout parent, int height)
    {
        parent.AddView(new View(this), new LinearLayout.LayoutParams(1, Dp(height)));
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
        if (_clockTick is not null) _clockHandler?.RemoveCallbacks(_clockTick);
        ServerLog.LineWritten -= HandleLogLine;
        base.OnPause();
    }

    private void TickClock()
    {
        if (_systemTime is not null) _systemTime.Text = DateTime.Now.ToString("yyyy-MM-dd ddd HH:mm:ss");
        RefreshServiceState();
        if (_runtime is not null)
        {
            var elapsed = ServerForegroundService.IsActive ? Math.Max(0L, SystemClock.ElapsedRealtime() - ServerForegroundService.StartedElapsedRealtime) : 0L;
            var seconds = elapsed / 1000L;
            var days = seconds / 86400L;
            var hours = (seconds % 86400L) / 3600L;
            var minutes = (seconds % 3600L) / 60L;
            var remainingSeconds = seconds % 60L;
            _runtime.Text = days > 0
                ? $"{days}天 {hours:D2}:{minutes:D2}:{remainingSeconds:D2}"
                : $"{hours:D2}:{minutes:D2}:{remainingSeconds:D2}";
        }
        if (_clockTick is not null && _clockHandler is not null)
        {
            _clockHandler.RemoveCallbacks(_clockTick);
            _clockHandler.PostDelayed(_clockTick, 1000);
        }
    }

    private void HandleLogLine(string line) => _clockHandler?.Post(() => AppendLogLine(line, true));

    private void AppendLogLine(string line, bool follow)
    {
        if (_logText is null) return;
        _visibleLogs.Enqueue(line);
        while (_visibleLogs.Count > 200) _visibleLogs.Dequeue();
        _logText.Text = string.Join(global::System.Environment.NewLine, _visibleLogs);
        if (follow && !_logPaused) _logScroll?.Post(() => _logScroll.FullScroll(FocusSearchDirection.Down));
    }

    private void RefreshServiceState()
    {
        var active = ServerForegroundService.IsActive;
        var runtimeStatus = ServerForegroundService.RuntimeStatus;
        var runtimeStarting = runtimeStatus.StartsWith("正在启动", StringComparison.Ordinal);
        var runtimeStopping = runtimeStatus.StartsWith("正在停止", StringComparison.Ordinal);
        if (_serviceTransitionPending)
        {
            var settled = _expectedServiceActive
                ? active && !runtimeStarting && !runtimeStopping
                : !active;
            if (settled || global::System.Environment.TickCount64 - _serviceTransitionStartedAt > 30000)
                _serviceTransitionPending = false;
        }
        var busy = _serviceTransitionPending || runtimeStarting || runtimeStopping;
        if (_status is not null)
        {
            _status.Text = _serviceTransitionPending
                ? (_expectedServiceActive ? "正在启动…" : "正在停止…")
                : active ? runtimeStatus : "已停止";
            _status.SetTextColor(active && !busy ? Green : White);
        }
        if (_start is not null)
        {
            _start.Enabled = !busy && !active;
            _start.Text = busy && _expectedServiceActive ? "正在启动…" : "启动服务";
            _start.Alpha = _start.Enabled ? 1f : 0.55f;
        }
        if (_stop is not null)
        {
            _stop.Enabled = !busy && active;
            _stop.Text = busy && !_expectedServiceActive ? "正在停止…" : "停止服务";
            _stop.Alpha = _stop.Enabled ? 1f : 0.55f;
        }
    }



    private void ShowResourceVersionDialog()
    {
        var editor = new EditText(this)
        {
            Text = ServerPreferences.GetResourceVersion(this),
            SingleLine = true,
            Hint = "例如 0.1.251"
        };
        editor.SetPadding(Dp(16), Dp(12), Dp(16), Dp(12));
        new AlertDialog.Builder(this)
            .SetTitle("客户端更新版本号")
            .SetMessage("该版本号会写入 /version.json 和 /update.txt。请按客户端目标版本设置。")
            .SetView(editor)
            .SetNegativeButton("取消", (s, e) => { })
            .SetPositiveButton("保存", (s, e) =>
            {
                var value = editor.Text?.Trim() ?? "";
                if (!System.Text.RegularExpressions.Regex.IsMatch(value, @"^[0-9]+(\\.[0-9]+){1,3}$"))
                {
                    new AlertDialog.Builder(this).SetTitle("版本号无效")
                        .SetMessage("格式示例：0.1.0 或 0.1.251")
                        .SetPositiveButton("确定", (s2, e2) => { }).Show();
                    return;
                }
                ServerPreferences.SetResourceVersion(this, value);
                ServerLog.Info("客户端资源更新版本已设置为：" + value + "；重新启动服务后生效");
                new AlertDialog.Builder(this).SetTitle("版本号已保存")
                    .SetMessage("当前设置：" + value + "\\n请停止并重新启动服务，使 8787 更新接口加载新版本号。")
                    .SetPositiveButton("确定", (s2, e2) => { }).Show();
            }).Show();
    }

    private void BeginChooseResourceDirectory()
    {
        if (OperatingSystem.IsAndroidVersionAtLeast(30) && !global::Android.OS.Environment.IsExternalStorageManager())
        {
            new AlertDialog.Builder(this)
                .SetTitle("需要文件访问权限")
                .SetMessage("与 5.2 Kotlin 版一致，8787 需要读取你选择的共享存储资源目录。请先允许此应用管理所有文件。")
                .SetNegativeButton("取消", (s, e) => { })
                .SetPositiveButton("打开设置", (s, e) =>
                {
                    try { StartActivity(new Intent(Android.Provider.Settings.ActionManageAppAllFilesAccessPermission)); }
                    catch { StartActivity(new Intent(Android.Provider.Settings.ActionManageAllFilesAccessPermission)); }
                }).Show();
            return;
        }

        var externalRoot = global::Android.OS.Environment.ExternalStorageDirectory?.AbsolutePath
            ?? throw new InvalidOperationException("无法读取共享存储根目录");
        var saved = ServerPreferences.GetResourceDirectory(this);
        var start = !string.IsNullOrWhiteSpace(saved) && Directory.Exists(saved)
            ? saved! : externalRoot;
        ShowResourceDirectoryPicker(start, externalRoot);
    }

    private void ShowResourceDirectoryPicker(string path, string externalRoot)
    {
        var rootPath = Path.GetFullPath(externalRoot);
        var current = Path.GetFullPath(path);
        if (!current.StartsWith(rootPath, StringComparison.Ordinal))
            current = rootPath;

        string[] directories;
        try
        {
            directories = Directory.GetDirectories(current)
                .Where(x => (File.GetAttributes(x) & FileAttributes.ReparsePoint) == 0)
                .OrderBy(x => Path.GetFileName(x), StringComparer.OrdinalIgnoreCase)
                .ToArray();
        }
        catch (Exception ex)
        {
            new AlertDialog.Builder(this).SetTitle("无法读取目录")
                .SetMessage(ex.Message).SetPositiveButton("确定", (s, e) => { }).Show();
            return;
        }

        var labels = new List<string>();
        var targets = new List<string>();
        if (!string.Equals(current, rootPath, StringComparison.Ordinal))
        {
            labels.Add("⬆ 返回上级目录");
            targets.Add(Directory.GetParent(current)?.FullName ?? rootPath);
        }
        foreach (var directory in directories)
        {
            labels.Add("📁 " + Path.GetFileName(directory));
            targets.Add(directory);
        }

        var builder = new AlertDialog.Builder(this)
            .SetTitle("浏览资源目录\n" + current)
            .SetItems(labels.ToArray(), (s, e) => ShowResourceDirectoryPicker(targets[e.Which], rootPath))
            .SetNegativeButton("取消", (s, e) => { })
            .SetPositiveButton("选择当前目录", (s, e) =>
            {
                ServerPreferences.SetResourceDirectory(this, current);
                ServerLog.Info("已设置客户端资源目录：" + current);
                new AlertDialog.Builder(this).SetTitle("资源目录已保存")
                    .SetMessage(current + "\n\n下次启动 8787 时将从此目录生成 filelist.txt 和 update.txt，并提供客户端资源下载。")
                    .SetPositiveButton("确定", (s2, e2) => { }).Show();
            });
        builder.Show();
    }

    private string GetBatteryOptimizationLabel()
    {
        var power = GetSystemService(PowerService) as PowerManager;
        if (power is null) return "电池优化设置";
        return power.IsIgnoringBatteryOptimizations(PackageName) ? "电池优化：系统已豁免" : "电池优化：查看系统设置";
    }

    private void OpenBatteryOptimizationSettings()
    {
        try { StartActivity(new Intent(Settings.ActionIgnoreBatteryOptimizationSettings)); ServerLog.Info("已打开系统电池优化设置；是否豁免由用户自行决定"); }
        catch (Exception ex)
        {
            ServerLog.Warn("无法打开电池优化设置：" + ex.Message);
            try { StartActivity(new Intent(Settings.ActionSettings)); }
            catch (Exception fallback) { ServerLog.Error("无法打开系统设置：" + fallback.Message); }
        }
    }

    private int Dp(int value) => (int)(value * _density + 0.5f);

    private void StartServer()
    {
        if (_serviceTransitionPending || ServerForegroundService.IsActive) return;
        _serviceTransitionPending = true; _expectedServiceActive = true; _serviceTransitionStartedAt = global::System.Environment.TickCount64;
        RefreshServiceState();
        try
        {
            var intent = new Intent(this, typeof(ServerForegroundService));
            if (OperatingSystem.IsAndroidVersionAtLeast(26)) StartForegroundService(intent); else StartService(intent);
        }
        catch (Exception ex) { _serviceTransitionPending = false; ServerLog.Error("提交启动请求失败：" + ex); RefreshServiceState(); }
    }

    private void StopServer()
    {
        if (_serviceTransitionPending || !ServerForegroundService.IsActive) return;
        _serviceTransitionPending = true; _expectedServiceActive = false; _serviceTransitionStartedAt = global::System.Environment.TickCount64;
        RefreshServiceState();
        try
        {
            var intent = new Intent(this, typeof(ServerForegroundService));
            intent.SetAction(ServerForegroundService.ActionStop);
            StartService(intent);
        }
        catch (Exception ex) { _serviceTransitionPending = false; ServerLog.Error("提交停止请求失败：" + ex); RefreshServiceState(); }
    }
}