using Android;
using Android.App;
using Android.Content;
using Android.Content.PM;
using Android.OS;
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
    private Button? _start;
    private Button? _stop;
    private float _density = 1f;

    protected override void OnCreate(Bundle? savedInstanceState)
    {
        RequestWindowFeature(WindowFeatures.NoTitle);
        base.OnCreate(savedInstanceState);

        _density = Resources?.DisplayMetrics?.Density ?? 1f;
        Window?.SetStatusBarColor(Android.Graphics.Color.Rgb(24, 27, 33));
        Window?.SetNavigationBarColor(Android.Graphics.Color.Rgb(24, 27, 33));

        var scroll = new ScrollView(this);
        scroll.FillViewport = true;
        scroll.SetBackgroundColor(Android.Graphics.Color.Rgb(245, 246, 250));

        var layout = new LinearLayout(this) { Orientation = Orientation.Vertical };
        layout.SetPadding(Dp(20), Dp(24), Dp(20), Dp(28));

        var title = new TextView(this)
        {
            Text = "ZX Game Server",
            TextSize = 26,
            Typeface = Android.Graphics.Typeface.DefaultBold
        };
        title.SetTextColor(Android.Graphics.Color.Rgb(30, 36, 48));
        layout.AddView(title, MatchWrap());

        var version = new TextView(this) { Text = "独立服务端 · 版本 0.1.0", TextSize = 14 };
        version.SetTextColor(Android.Graphics.Color.Rgb(105, 112, 124));
        AddSpaced(layout, version, 4, 20);

        var statusPanel = new LinearLayout(this) { Orientation = Orientation.Vertical };
        statusPanel.SetPadding(Dp(16), Dp(14), Dp(16), Dp(14));
        statusPanel.SetBackgroundColor(Android.Graphics.Color.White);
        var statusTitle = new TextView(this) { Text = "服务运行状态", TextSize = 14 };
        statusTitle.SetTextColor(Android.Graphics.Color.Rgb(105, 112, 124));
        _status = new TextView(this) { Text = "已停止", TextSize = 20 };
        _status.SetTextColor(Android.Graphics.Color.Rgb(35, 42, 55));
        statusPanel.AddView(statusTitle, MatchWrap());
        statusPanel.AddView(_status, MatchWrap());
        AddSpaced(layout, statusPanel, 0, 20);

        _start = new Button(this) { Text = "启动服务" };
        _stop = new Button(this) { Text = "停止服务", Enabled = false };
        _start.Click += (_, _) => StartServer();
        _stop.Click += (_, _) => StopServer();
        AddSpaced(layout, _start, 0, 8);
        AddSpaced(layout, _stop, 0, 18);

        var infoTitle = new TextView(this)
        {
            Text = "当前版本说明",
            TextSize = 17,
            Typeface = Android.Graphics.Typeface.DefaultBold
        };
        infoTitle.SetTextColor(Android.Graphics.Color.Rgb(30, 36, 48));
        AddSpaced(layout, infoTitle, 0, 6);

        var note = new TextView(this)
        {
            Text = "这是独立的 Android Host 测试版本。当前仅包含服务托管框架，游戏核心、登录和角色功能尚未接入。",
            TextSize = 14
        };
        note.SetTextColor(Android.Graphics.Color.Rgb(95, 102, 114));
        AddSpaced(layout, note, 0, 20);

        var storageTitle = new TextView(this)
        {
            Text = "数据与备份",
            TextSize = 17,
            Typeface = Android.Graphics.Typeface.DefaultBold
        };
        storageTitle.SetTextColor(Android.Graphics.Color.Rgb(30, 36, 48));
        AddSpaced(layout, storageTitle, 0, 6);

        var storageNote = new TextView(this)
        {
            Text = "运行数据保存在应用私有目录。备份目标目录：Download/备份/",
            TextSize = 14
        };
        storageNote.SetTextColor(Android.Graphics.Color.Rgb(95, 102, 114));
        AddSpaced(layout, storageNote, 0, 0);

        scroll.AddView(layout);
        SetContentView(scroll);

        if (OperatingSystem.IsAndroidVersionAtLeast(33) &&
            CheckSelfPermission(Manifest.Permission.PostNotifications) != Permission.Granted)
            RequestPermissions([Manifest.Permission.PostNotifications], 100);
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
        var intent = new Intent(this, typeof(ServerForegroundService));
        if (OperatingSystem.IsAndroidVersionAtLeast(26))
            StartForegroundService(intent);
        else
            StartService(intent);

        if (_status is not null) _status.Text = "Host 已启动（游戏核心未接入）";
        if (_start is not null) _start.Enabled = false;
        if (_stop is not null) _stop.Enabled = true;
    }

    private void StopServer()
    {
        StopService(new Intent(this, typeof(ServerForegroundService)));
        if (_status is not null) _status.Text = "已停止";
        if (_start is not null) _start.Enabled = true;
        if (_stop is not null) _stop.Enabled = false;
    }
}