namespace Zx.Android.Server.App;

internal sealed class ServerPaths
{
    public string Root { get; }
    public string Data { get; }
    public string Logs { get; }
    public string InternalBackups { get; }
    public string Updates { get; }
    public string MigrationRecords { get; }
    public string Temp { get; }
    public string Database => Path.Combine(Data, "zx_game_server.db");

    public ServerPaths(string filesDirectory)
    {
        Root = Path.Combine(filesDirectory, "zx-server");
        Data = Path.Combine(Root, "data");
        Logs = Path.Combine(Root, "logs");
        InternalBackups = Path.Combine(Root, "backups");
        Updates = Path.Combine(Root, "updates");
        MigrationRecords = Path.Combine(Updates, "migration-records");
        Temp = Path.Combine(Root, "temp");

        Directory.CreateDirectory(Root);
        Directory.CreateDirectory(Data);
        Directory.CreateDirectory(Logs);
        Directory.CreateDirectory(InternalBackups);
        Directory.CreateDirectory(Updates);
        Directory.CreateDirectory(MigrationRecords);
        Directory.CreateDirectory(Temp);
    }
}