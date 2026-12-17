using System.Text;
using System.Text.RegularExpressions;

namespace Zx.Android.Server.App;

/// <summary>
/// Thread-safe app logger. Writes daily UTF-8 files and publishes lines to the UI.
/// Sensitive key/value pairs are masked before they reach disk, the UI or Android logcat.
/// </summary>
internal static class ServerLog
{
    private static readonly object Gate = new();
    private static readonly Queue<string> Recent = new();
    private static string? _directory;
    private const int RetentionDays = 14;

    public static event Action<string>? LineWritten;

    public static void Initialize(string directory)
    {
        lock (Gate)
        {
            _directory = directory;
            Directory.CreateDirectory(directory);
            PruneOldFiles(directory);
        }
        Write("INFO", "日志系统初始化完成（保留最近14天日志）");
    }

    public static void Info(string message) => Write("INFO", message);
    public static void Warn(string message) => Write("WARN", message);
    public static void Error(string message) => Write("ERROR", message);
    public static void Network(string message) => Write("NETWORK", message);
    public static void Login(string message) => Write("LOGIN", message);
    public static void Database(string message) => Write("DATABASE", message);
    public static void Game(string message) => Write("GAME", message);

    public static string[] GetRecent(int maximum = 200)
    {
        lock (Gate)
            return Recent.TakeLast(Math.Max(1, maximum)).ToArray();
    }

    private static string Redact(string message)
    {
        // Mask common credential fields in key=value and JSON-like log text.
        const string keys = "(?:password|passwd|pwd|token|access_token|refresh_token|authorization|secret|api[_-]?key)";
        return Regex.Replace(
            message,
            $@"(?i)({keys}\s*[=:]\s*[""']?)[^\s,""'}}]+",
            "$1[REDACTED]");
    }

    private static void PruneOldFiles(string directory)
    {
        try
        {
            var cutoff = DateTime.Now.Date.AddDays(-RetentionDays);
            foreach (var file in Directory.EnumerateFiles(directory, "*.log"))
            {
                if (File.GetLastWriteTime(file) < cutoff)
                    File.Delete(file);
            }
        }
        catch (Exception ex)
        {
            global::Android.Util.Log.Warn("ZXServer", "Unable to prune old log files: " + ex.Message);
        }
    }

    private static void Write(string level, string message)
    {
        var safeMessage = Redact(message);
        var line = $"[{DateTime.Now:yyyy-MM-dd HH:mm:ss}] [{level}] {safeMessage}";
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
