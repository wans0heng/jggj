namespace Zx.Android.Server.App;

internal sealed class ServerRuntime
{
    private readonly ServerPaths _paths;
    private bool _running;

    public ServerRuntime(string filesDirectory) => _paths = new ServerPaths(filesDirectory);

    public string Status => _running
        ? "Host service active — game core not integrated"
        : "Stopped";

    public Task StartAsync(CancellationToken cancellationToken)
    {
        cancellationToken.ThrowIfCancellationRequested();
        _ = _paths.Database; // Establishes the isolated data location; DB is not opened yet.
        _running = true;
        ServerLog.Info("Host 运行时已启动；游戏核心尚未接入");
        return Task.CompletedTask;
    }

    public Task StopAsync()
    {
        _running = false;
        ServerLog.Info("Host 运行时已停止");
        return Task.CompletedTask;
    }
}
