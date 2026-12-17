namespace Zx.Android.Server.App;

/// <summary>
/// Lifecycle boundary between the Android host and the actual game runtime.
/// Implementations must observe cancellation and release listeners, sockets,
/// background loops and persistence resources before StopAsync completes.
/// </summary>
internal interface IHostRuntime
{
    string Status { get; }
    Task StartAsync(CancellationToken cancellationToken);
    Task StopAsync(CancellationToken cancellationToken);
}