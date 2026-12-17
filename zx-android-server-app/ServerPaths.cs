namespace Zx.Android.Server.App;

internal sealed class ServerPaths
{
    public string Root { get; }
    public string Data { get; }
    public string Content { get; }
    public string Logs { get; }
    public string InternalBackups { get; }
    public string Updates { get; }
    public string MigrationRecords { get; }
    public string Temp { get; }
    public string Database => Path.Combine(Data, "zx.db");

    public ServerPaths(string filesDirectory)
    {
        Root = Path.Combine(filesDirectory, "zx-server");
        Data = Path.Combine(Root, "data");
        Content = Path.Combine(Root, "content");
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