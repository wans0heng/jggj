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
        return Task.CompletedTask;
    }

    public Task StopAsync()
    {
        _running = false;
        return Task.CompletedTask;
    }
}
