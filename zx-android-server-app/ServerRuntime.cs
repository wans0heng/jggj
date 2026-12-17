namespace Zx.Android.Server.App;

internal sealed class ServerRuntime : IHostRuntime
{
    private readonly ServerPaths _paths;
    private int _state; // 0 stopped, 1 starting, 2 running, 3 stopping

    public ServerRuntime(string filesDirectory) => _paths = new ServerPaths(filesDirectory);

    public string Status => Volatile.Read(ref _state) == 2
        ? "Host service active — game core not integrated"
        : "Stopped";

    public Task StartAsync(CancellationToken cancellationToken)
    {
        if (Interlocked.CompareExchange(ref _state, 1, 0) != 0)
            return Task.CompletedTask;

        try
        {
            cancellationToken.ThrowIfCancellationRequested();
            _ = _paths.Database; // Establishes the isolated data location; DB is not opened yet.
            cancellationToken.ThrowIfCancellationRequested();
            Volatile.Write(ref _state, 2);
            ServerLog.Info("Host 运行时已启动；游戏核心尚未接入");
            return Task.CompletedTask;
        }
        catch
        {
            Volatile.Write(ref _state, 0);
            throw;
        }
    }

    public Task StopAsync(CancellationToken cancellationToken)
    {
        var previous = Interlocked.Exchange(ref _state, 3);
        if (previous == 0)
        {
            Volatile.Write(ref _state, 0);
            return Task.CompletedTask;
        }

        try
        {
            cancellationToken.ThrowIfCancellationRequested();
            ServerLog.Info("Host 运行时已停止");
            return Task.CompletedTask;
        }
        finally
        {
            Volatile.Write(ref _state, 0);
        }
    }
}