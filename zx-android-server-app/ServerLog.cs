using System.Text;

namespace Zx.Android.Server.App;

/// <summary>
/// Small thread-safe app logger. Writes daily UTF-8 files and publishes lines to the UI.
/// Never pass passwords, access tokens, or other credentials to this logger.
/// </summary>
internal static class ServerLog
{
    private static readonly object Gate = new();
    private static readonly Queue<string> Recent = new();
    private static string? _directory;

    public static event Action<string>? LineWritten;

    public static void Initialize(string directory)
    {
        lock (Gate)
        {
            _directory = directory;
            Directory.CreateDirectory(directory);
        }
        Write("INFO", "日志系统初始化完成");
    }

    public static void Info(string message) => Write("INFO", message);
    public static void Warn(string message) => Write("WARN", message);
    public static void Error(string message) => Write("ERROR", message);

    public static string[] GetRecent(int maximum = 200)
    {
        lock (Gate)
            return Recent.TakeLast(Math.Max(1, maximum)).ToArray();
    }

    private static void Write(string level, string message)
    {
        var line = $"[{DateTime.Now:yyyy-MM-dd HH:mm:ss}] [{level}] {message}";
        lock (Gate)
        {
            Recent.Enqueue(line);
            while (Recent.Count > 500) Recent.Dequeue();

            if (!string.IsNullOrWhiteSpace(_directory))
            {
                try
                {
                    var path = Path.Combine(_directory!, $"{DateTime.Now:yyyyMMdd}.log");
                    File.AppendAllText(path, line + Environment.NewLine, new UTF8Encoding(false));
                }
                catch (Exception ex)
                {
                    global::Android.Util.Log.Error("ZXServer", "Unable to persist server log: " + ex.Message);
                }
            }
        }

        LineWritten?.Invoke(line);
        global::Android.Util.Log.Info("ZXServer", line);
    }
}
