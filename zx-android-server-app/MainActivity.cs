using Android;
using Android.App;
using Android.Content;
using Android.Content.PM;
using Android.OS;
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

    protected override void OnCreate(Bundle? savedInstanceState)
    {
        base.OnCreate(savedInstanceState);

        var layout = new LinearLayout(this) { Orientation = Orientation.Vertical };
        layout.SetPadding(32, 48, 32, 32);

        var title = new TextView(this) { Text = "ZX Game Server · 0.1.0", TextSize = 22 };
        _status = new TextView(this) { Text = "状态：已停止", TextSize = 16 };
        var start = new Button(this) { Text = "启动服务" };
        var stop = new Button(this) { Text = "停止服务" };
        var note = new TextView(this)
        {
            Text = "独立新应用。当前为 Android Host 骨架，游戏核心尚未接入。",
            TextSize = 14
        };

        start.Click += (_, _) => StartServer();
        stop.Click += (_, _) => StopServer();

        layout.AddView(title);
        layout.AddView(_status);
        layout.AddView(start);
        layout.AddView(stop);
        layout.AddView(note);
        SetContentView(layout);

        if (Build.VERSION.SdkInt >= BuildVersionCodes.Tiramisu &&
            CheckSelfPermission(Manifest.Permission.PostNotifications) != Permission.Granted)
        {
            RequestPermissions([Manifest.Permission.PostNotifications], 100);
        }
    }

    private void StartServer()
    {
        var intent = new Intent(this, typeof(ServerForegroundService));
        if (Build.VERSION.SdkInt >= BuildVersionCodes.O)
            StartForegroundService(intent);
        else
            StartService(intent);
        if (_status is not null) _status.Text = "状态：正在启动 Host（游戏核心未接入）";
    }

    private void StopServer()
    {
        StopService(new Intent(this, typeof(ServerForegroundService)));
        if (_status is not null) _status.Text = "状态：已停止";
    }
}
