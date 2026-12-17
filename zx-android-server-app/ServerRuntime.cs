namespace Zx.Android.Server.App;

internal sealed class ServerRuntime : IHostRuntime
{
    private readonly ServerPaths _paths;
    private int _state; // 0 stopped, 1 starting, 2 running, 3 stopping

    public ServerRuntime(string filesDirectory) => _paths = new ServerPaths(filesDirectory);

    public string Status => Volatile.Read(ref _state) == 2
        ? "Host service active — game core not integrated"
        : "Stopped";

    public async Task StartAsync(CancellationToken cancellationToken)
    {
        if (Interlocked.CompareExchange(ref _state, 1, 0) != 0)
            return;

        try
        {
            cancellationToken.ThrowIfCancellationRequested();
            _ = _paths.Database; // Establishes the isolated data location; DB is not opened yet.
            await Task.Yield();
            cancellationToken.ThrowIfCancellationRequested();
            Volatile.Write(ref _state, 2);
            ServerLog.Info("Host 运行时已启动；游戏核心尚未接入");
        }
        catch
        {
            Volatile.Write(ref _state, 0);
            throw;
        }
    }

    public async Task StopAsync(CancellationToken cancellationToken)
    {
        var previous = Interlocked.Exchange(ref _state, 3);
        if (previous == 0)
        {
            Volatile.Write(ref _state, 0);
            return;
        }

        try
        {
            cancellationToken.ThrowIfCancellationRequested();
            await Task.Yield();
            ServerLog.Info("Host 运行时已停止");
        }
        finally
        {
            Volatile.Write(ref _state, 0);
        }
    }
}