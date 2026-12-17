namespace Zx.Android.Server.App;

internal sealed class ServerPaths
{
    public string Root { get; }
    public string Data { get; }
    public string Logs { get; }
    public string Database => Path.Combine(Data, "zx_game_server.db");

    public ServerPaths(string filesDirectory)
    {
        Root = Path.Combine(filesDirectory, "zx-server");
        Data = Path.Combine(Root, "data");
        Logs = Path.Combine(Root, "logs");
        Directory.CreateDirectory(Root);
        Directory.CreateDirectory(Data);
        Directory.CreateDirectory(Logs);
    }
}
