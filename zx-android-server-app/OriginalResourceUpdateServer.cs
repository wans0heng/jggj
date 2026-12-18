using System.Net;
using System.Net.Sockets;
using System.Security.Cryptography;
using System.Text;
using System.Text.Json;

namespace Zx.Android.Server.App;

/// <summary>
/// Small HTTP/1.1 host for the original game's resource updater.
/// It intentionally stays separate from the TCP game listener and login gateway.
/// </summary>
internal sealed class OriginalResourceUpdateServer : IAsyncDisposable
{
    public const int Port = 8787;
    private readonly string _root;
    private readonly string _version;
    private readonly TcpListener _listener = new(IPAddress.Any, Port);
    private CancellationTokenSource? _lifetime;
    private Task? _acceptLoop;

    public OriginalResourceUpdateServer(string resourceRoot, string? version = null)
    {
        _root = Path.GetFullPath(resourceRoot);
        _version = string.IsNullOrWhiteSpace(version) ? "0.1.251" : version.Trim();
        if (!System.Text.RegularExpressions.Regex.IsMatch(_version, @"^[0-9]+(\.[0-9]+){1,3}$"))
            throw new ArgumentException("资源版本号格式无效。", nameof(version));
        Directory.CreateDirectory(_root);
    }

    public void Start()
    {
        if (_lifetime is not null) return;
        _lifetime = new CancellationTokenSource();
        _listener.Start(64);
        _acceptLoop = AcceptLoopAsync(_listener, _lifetime.Token);
        ServerLog.Info($"原版 HTTP 网关与资源更新统一监听 0.0.0.0:{Port}，目录：{_root}，版本：{_version}");
    }

    public async Task StopAsync()
    {
        var lifetime = _lifetime;
        if (lifetime is null) return;
        _lifetime = null;
        lifetime.Cancel();
        _listener.Stop();
        try { if (_acceptLoop is not null) await _acceptLoop.ConfigureAwait(false); }
        catch (OperationCanceledException) { }
        catch (SocketException) { }
        lifetime.Dispose();
        _acceptLoop = null;
        ServerLog.Info($"HTTP 网关与资源更新服务 {Port} 已停止");
    }

    public async ValueTask DisposeAsync() => await StopAsync().ConfigureAwait(false);

    private async Task AcceptLoopAsync(TcpListener listener, CancellationToken cancellationToken)
    {
        while (!cancellationToken.IsCancellationRequested)
        {
            TcpClient client;
            try { client = await listener.AcceptTcpClientAsync(cancellationToken).ConfigureAwait(false); }
            catch (OperationCanceledException) { break; }
            catch (ObjectDisposedException) { break; }
            _ = HandleClientAsync(client, cancellationToken);
        }
    }

    private async Task HandleClientAsync(TcpClient client, CancellationToken cancellationToken)
    {
        using (client)
        {
            try
            {
                client.NoDelay = true;
                await using var stream = client.GetStream();
                using var reader = new StreamReader(stream, Encoding.ASCII, false, 4096, leaveOpen: true);
                var requestLine = await reader.ReadLineAsync(cancellationToken).ConfigureAwait(false);
                if (string.IsNullOrWhiteSpace(requestLine)) return;
                var parts = requestLine.Split(' ', 3, StringSplitOptions.RemoveEmptyEntries);
                if (parts.Length != 3) { await WriteTextAsync(stream, 400, "Bad Request", "bad request", cancellationToken); return; }
                var method = parts[0].ToUpperInvariant();
                var target = parts[1];
                var headers = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
                while (true)
                {
                    var line = await reader.ReadLineAsync(cancellationToken).ConfigureAwait(false);
                    if (string.IsNullOrEmpty(line)) break;
                    var colon = line.IndexOf(':');
                    if (colon > 0) headers[line[..colon].Trim()] = line[(colon + 1)..].Trim();
                }

                if (method is not ("GET" or "HEAD"))
                {
                    await WriteTextAsync(stream, 405, "Method Not Allowed", "method not allowed", cancellationToken);
                    return;
                }

                var path = Uri.UnescapeDataString(target.Split('?', 2)[0]);
                var normalized = NormalizePath(path);
                var queryKeys = ParseQuery(target).Keys.OrderBy(x => x, StringComparer.OrdinalIgnoreCase);
                ServerLog.Info($"HTTP request {method} {path} queryKeys=[{string.Join(",", queryKeys)}] host={headers.GetValueOrDefault("Host", "-")} range={headers.GetValueOrDefault("Range", "-")}");
                if (TryHandleGateway(method, normalized, target, headers, stream, cancellationToken))
                    return;
                if (normalized == "/health")
                {
                    await WriteBytesAsync(stream, 200, "OK", "application/json; charset=utf-8",
                        Encoding.UTF8.GetBytes(JsonSerializer.Serialize(new { ok = true, service = "resource-update", port = Port })),
                        method == "HEAD", null, cancellationToken);
                    ServerLog.Info($"资源更新 {method} {path} -> 200 health");
                    return;
                }

                if (normalized is "/version.json" or "/getVersion" or "/game/getVersion")
                {
                    var host = Environment.GetEnvironmentVariable("ZX_RESOURCE_BASE_URL")?.TrimEnd('/');
                    if (string.IsNullOrWhiteSpace(host))
                    {
                        var requestHost = headers.GetValueOrDefault("Host", $"127.0.0.1:{Port}");
                        var scheme = headers.GetValueOrDefault("X-Forwarded-Proto", "http").Split(',')[0].Trim();
                        if (scheme is not ("http" or "https")) scheme = "http";
                        host = $"{scheme}://{requestHost}";
                    }
                    var json = JsonSerializer.Serialize(new { ret = 0, ts = false, updateUrl = host, version = _version });
                    await WriteBytesAsync(stream, 200, "OK", "application/json; charset=utf-8",
                        Encoding.UTF8.GetBytes(json), method == "HEAD", null, cancellationToken);
                    ServerLog.Info($"资源更新 {method} {path} -> 200 version={_version}");
                    return;
                }

                if (normalized is "/filelist.txt" or "/insidelist.txt" or "/bundlemap.map.txt" or "/recommend.json")
                {
                    var suppliedPath = ResolveFile(normalized.TrimStart('/'));
                    if (suppliedPath is not null)
                    {
                        await ServeFileAsync(stream, suppliedPath, method == "HEAD", headers.GetValueOrDefault("Range"), cancellationToken).ConfigureAwait(false);
                        ServerLog.Info($"资源更新 {method} {path} -> 200 supplied-list bytes={new FileInfo(suppliedPath).Length}");
                        return;
                    }
                    if (normalized is "/insidelist.txt" or "/bundlemap.map.txt" or "/recommend.json")
                    {
                        await WriteTextAsync(stream, 404, "Not Found", "resource list not deployed", cancellationToken);
                        ServerLog.Warn($"资源更新缺少客户端清单：{normalized} root={_root}");
                        return;
                    }
                    var fileListText = await BuildFileListAsync(cancellationToken).ConfigureAwait(false);
                    await WriteBytesAsync(stream, 200, "OK", "text/plain; charset=utf-8",
                        Encoding.UTF8.GetBytes(fileListText), method == "HEAD", null, cancellationToken);
                    ServerLog.Info($"资源更新 {method} {path} -> 200 filelist");
                    return;
                }

                if (normalized == "/update.txt")
                {
                    var manifest = await BuildUpdateManifestAsync(cancellationToken).ConfigureAwait(false);
                    await WriteBytesAsync(stream, 200, "OK", "text/plain; charset=utf-8",
                        Encoding.UTF8.GetBytes(manifest), method == "HEAD", null, cancellationToken);
                    ServerLog.Info($"资源更新 {method} {path} -> 200 manifest");
                    return;
                }

                var relative = normalized.TrimStart('/');
                if (relative.Length == 0) relative = "index.html";
                var file = ResolveFile(relative);
                if (file is null)
                {
                    await WriteTextAsync(stream, 404, "Not Found", "not found", cancellationToken);
                    ServerLog.Info($"资源更新 {method} {path} -> 404");
                    return;
                }

                await ServeFileAsync(stream, file, method == "HEAD", headers.GetValueOrDefault("Range"), cancellationToken).ConfigureAwait(false);
                ServerLog.Info($"资源更新 {method} {path} -> {(headers.ContainsKey("Range") ? "206/416" : "200")} bytes={new FileInfo(file).Length}");
            }
            catch (OperationCanceledException) { }
            catch (IOException ex) { ServerLog.Warn("资源 HTTP 连接中断：" + ex.Message); }
            catch (Exception ex) { ServerLog.Error("资源 HTTP 请求失败：" + ex); }
        }
    }

    private bool TryHandleGateway(string method, string path, string target,
        Dictionary<string, string> headers, NetworkStream stream, CancellationToken cancellationToken)
    {
        var endpoint = path.StartsWith("/game/", StringComparison.Ordinal) ? path[5..] : path;
        var supported = endpoint is "/getVersion" or "/login" or "/roleList" or "/getARecommendServer" or
            "/recommendServerList" or "/selectServerList" or "/serverMaintenanceInfo";
        if (!supported) return false;
        if (method is not ("GET" or "HEAD"))
        {
            WriteTextAsync(stream, 405, "Method Not Allowed", "method not allowed", cancellationToken).GetAwaiter().GetResult();
            return true;
        }

        var query = ParseQuery(target);
        var uid = query.GetValueOrDefault("uid", "a12580");
        if (string.IsNullOrWhiteSpace(uid) || uid.Length > 256 || uid.Any(char.IsControl))
        {
            WriteGatewayJson(stream, method, 400, new { ret = 1, errMsg = "invalid uid" }, cancellationToken);
            return true;
        }

        var host = headers.GetValueOrDefault("Host", $"127.0.0.1:{Port}");
        var publicIp = Environment.GetEnvironmentVariable("ZX_PUBLIC_IP");
        if (string.IsNullOrWhiteSpace(publicIp)) publicIp = host.Split(':')[0];
        var serverPort = 14001;
        var server = new Dictionary<string, object>
        {
            ["id"] = 1, ["serverId"] = 1, ["sid"] = 1,
            ["name"] = "本机测试服", ["ip"] = publicIp, ["port"] = serverPort,
            ["recommend"] = 1, ["status"] = 1, ["serverStatus"] = 1,
            ["serverLoadStatus"] = 1, ["platform"] = "android", ["areaCode"] = "intl",
            ["whiteliststatus"] = 0, ["whitelistStatus"] = 0,
            ["maintenanceNotice"] = "", ["type"] = 0, ["debug"] = false, ["isDebug"] = false
        };

        object response = endpoint switch
        {
            "/getVersion" => new { ret = 0, ts = false, updateUrl = BuildResourceBaseUrl(host), version = _version },
            "/login" => BuildLoginResponse(uid, server),
            "/roleList" => new
            {
                ret = 0, errMsg = "", serverNum = 1,
                roleList = Array.Empty<object>()
            },
            "/getARecommendServer" or "/recommendServerList" => new
            {
                ret = 0, serverLists = new[] { server }, server
            },
            "/selectServerList" => new
            {
                ret = 0,
                offset = int.TryParse(query.GetValueOrDefault("offset"), out var offset) ? offset : 0,
                serverLists = new[] { server }
            },
            "/serverMaintenanceInfo" => new
            {
                ret = 0, inWhiteList = true,
                serverInfo = new { serverStatus = 1, maintenanceNotice = "" }
            },
            _ => new { ret = 404, errMsg = "not found" }
        };

        WriteGatewayJson(stream, method, 200, response, cancellationToken);
        ServerLog.Info($"HTTP gateway {method} {endpoint} -> 200 uidLength={uid.Length}");
        return true;
    }

    private static string BuildResourceBaseUrl(string requestHost)
    {
        var configured = Environment.GetEnvironmentVariable("ZX_RESOURCE_BASE_URL")?.TrimEnd('/');
        if (!string.IsNullOrWhiteSpace(configured)) return configured;
        var hostName = requestHost;
        if (hostName.StartsWith("[", StringComparison.Ordinal))
        {
            var close = hostName.IndexOf(']');
            if (close > 0) hostName = hostName[..(close + 1)];
        }
        else if (hostName.Contains(':'))
        {
            hostName = hostName[..hostName.LastIndexOf(':')];
        }

        // The legacy client is configured with 127.0.0.1:8787. Preserve loopback
        // for its CDN base URL instead of replacing it with the server's LAN IP.
        if (IPAddress.TryParse(hostName, out var address) && IPAddress.IsLoopback(address))
            return $"http://{requestHost}";

        var publicIp = Environment.GetEnvironmentVariable("ZX_PUBLIC_IP");
        if (string.IsNullOrWhiteSpace(publicIp)) publicIp = hostName;
        return $"http://{publicIp}:{Port}";
    }

    private static object BuildLoginResponse(string uid, Dictionary<string, object> server)
    {
        var issued = DateTimeOffset.UtcNow.ToUnixTimeSeconds();
        var token = Convert.ToBase64String(RandomNumberGenerator.GetBytes(32))
            .TrimEnd('=').Replace('+', '-').Replace('/', '_');
        var response = new Dictionary<string, object>
        {
            ["ret"] = 0, ["cdk"] = "", ["token"] = token, ["uid"] = uid,
            ["ts"] = false, ["lastLoginServerSId"] = "1",
            ["serverStatus"] = 1, ["serverName"] = "本机测试服",
            ["debug"] = false, ["serverNum"] = 1,
            ["result"] = new { status = 1 },
            ["issuedAt"] = issued
        };
        foreach (var pair in server) response[pair.Key] = pair.Value;
        return response;
    }

    private static Dictionary<string, string> ParseQuery(string target)
    {
        var result = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
        var question = target.IndexOf('?');
        if (question < 0 || question == target.Length - 1) return result;
        foreach (var item in target[(question + 1)..].Split('&', StringSplitOptions.RemoveEmptyEntries))
        {
            var pair = item.Split('=', 2);
            var key = Uri.UnescapeDataString(pair[0].Replace('+', ' '));
            var value = pair.Length > 1 ? Uri.UnescapeDataString(pair[1].Replace('+', ' ')) : "";
            if (!result.ContainsKey(key)) result[key] = value;
        }
        return result;
    }

    private static void WriteGatewayJson(NetworkStream stream, string method, int status, object body,
        CancellationToken cancellationToken)
    {
        var bytes = JsonSerializer.SerializeToUtf8Bytes(body);
        WriteBytesAsync(stream, status, status == 200 ? "OK" : "Bad Request",
            "application/json; charset=utf-8", bytes, method == "HEAD", null, cancellationToken)
            .GetAwaiter().GetResult();
    }

    private static string NormalizePath(string path)
    {
        if (path.StartsWith("/test/", StringComparison.Ordinal)) return path[5..];
        if (path.StartsWith("/game/", StringComparison.Ordinal) && path != "/game/getVersion") return path[5..];
        return path;
    }

    private string? ResolveFile(string relative)
    {
        if (relative.Contains('\\') || relative.Contains(':') || relative.Split('/').Any(x => x is "" or "." or ".."))
            return null;
        var candidate = Path.GetFullPath(Path.Combine(_root, relative.Replace('/', Path.DirectorySeparatorChar)));
        if (!candidate.StartsWith(_root + Path.DirectorySeparatorChar, StringComparison.Ordinal) &&
            !string.Equals(candidate, _root, StringComparison.Ordinal)) return null;
        var current = _root;
        foreach (var segment in relative.Split('/'))
        {
            current = Path.Combine(current, segment);
            if (!File.Exists(current) && !Directory.Exists(current)) return null;
            if ((File.GetAttributes(current) & FileAttributes.ReparsePoint) != 0) return null;
        }
        return File.Exists(candidate) ? candidate : null;
    }

    private async Task<string> BuildFileListAsync(CancellationToken cancellationToken)
    {
        var supplied = Path.Combine(_root, "filelist.txt");
        if (File.Exists(supplied))
            return await File.ReadAllTextAsync(supplied, cancellationToken).ConfigureAwait(false);

        var entries = new List<string>();
        var root = Path.GetFullPath(_root);
        async Task VisitDirectoryAsync(string directory)
        {
            cancellationToken.ThrowIfCancellationRequested();
            var attributes = File.GetAttributes(directory);
            if ((attributes & FileAttributes.ReparsePoint) != 0) return;

            foreach (var child in Directory.EnumerateFileSystemEntries(directory)
                         .OrderBy(x => Path.GetFileName(x), StringComparer.Ordinal))
            {
                cancellationToken.ThrowIfCancellationRequested();
                var childAttributes = File.GetAttributes(child);
                if ((childAttributes & FileAttributes.ReparsePoint) != 0) continue;

                var leafName = Path.GetFileName(child);
                if (Directory.Exists(child))
                {
                    await VisitDirectoryAsync(child).ConfigureAwait(false);
                    continue;
                }
                if (!File.Exists(child)) continue;

                // Match the working 5.2 Kotlin ResourceCatalog exclusions exactly.
                if (leafName == "filelist.txt" || leafName.StartsWith("filelist.txt.", StringComparison.Ordinal) ||
                    leafName is "update.txt" or "version.json" or "recommend.json") continue;

                var fullPath = Path.GetFullPath(child);
                var relative = Path.GetRelativePath(root, fullPath).Replace(Path.DirectorySeparatorChar, '/');
                if (relative == ".." || relative.StartsWith("../", StringComparison.Ordinal) ||
                    relative.Contains('|') || relative.Contains('\\') ||
                    relative.Contains('\n') || relative.Contains('\r')) continue;

                await using var input = File.OpenRead(fullPath);
                var hash = Convert.ToHexString(await MD5.HashDataAsync(input, cancellationToken).ConfigureAwait(false)).ToLowerInvariant();
                entries.Add($"{relative}|{hash}|{new FileInfo(fullPath).Length}|1");
            }
        }

        await VisitDirectoryAsync(root).ConfigureAwait(false);
        entries.Sort(StringComparer.Ordinal);
        return entries.Count == 0 ? string.Empty : string.Join("\n", entries) + "\n";
    }

    private async Task<string> BuildUpdateManifestAsync(CancellationToken cancellationToken)
    {
        var fileListText = await BuildFileListAsync(cancellationToken).ConfigureAwait(false);
        var entries = fileListText.Split('\n', StringSplitOptions.RemoveEmptyEntries)
            .Select(x => x.Trim()).Where(x => x.Length > 0).ToList();
        // The working 5.2 updater always includes filelist.txt, even when it is empty.
        var bytes = Encoding.UTF8.GetBytes(fileListText);
        var hash = Convert.ToHexString(MD5.HashData(bytes)).ToLowerInvariant();
        entries.Add($"filelist.txt|{hash}|{bytes.Length}|1");
        var body = entries.Distinct(StringComparer.Ordinal).OrderBy(x => x, StringComparer.Ordinal);
        var lines = body.ToArray();
        return $"#version {_version}\n" + string.Join("\n", lines) + (lines.Length > 0 ? "\n" : string.Empty);
    }

    private static async Task ServeFileAsync(NetworkStream stream, string path, bool head, string? range, CancellationToken cancellationToken)
    {
        var info = new FileInfo(path);
        var length = info.Length;
        long start = 0, count = length;
        var status = 200;
        var reason = "OK";
        if (!string.IsNullOrWhiteSpace(range))
        {
            var match = System.Text.RegularExpressions.Regex.Match(range.Trim(), @"^bytes=(\d*)-(\d*)$");
            if (!match.Success) { await RangeErrorAsync(stream, length, cancellationToken); return; }
            var first = match.Groups[1].Value;
            var last = match.Groups[2].Value;
            if (first.Length == 0)
            {
                if (!long.TryParse(last, out var suffix) || suffix <= 0 || length == 0) { await RangeErrorAsync(stream, length, cancellationToken); return; }
                start = Math.Max(0, length - suffix);
            }
            else if (!long.TryParse(first, out start)) { await RangeErrorAsync(stream, length, cancellationToken); return; }
            var end = last.Length == 0 ? length - 1 : long.TryParse(last, out var parsedEnd) ? parsedEnd : -1;
            if (length == 0 || start < 0 || start >= length || end < start) { await RangeErrorAsync(stream, length, cancellationToken); return; }
            end = Math.Min(end, length - 1);
            count = end - start + 1;
            status = 206;
            reason = "Partial Content";
        }

        var header = new StringBuilder()
            .Append($"HTTP/1.1 {status} {reason}\r\n")
            .Append("Content-Type: application/octet-stream\r\n")
            .Append($"Content-Length: {count}\r\n")
            .Append("Accept-Ranges: bytes\r\n")
            .Append("Cache-Control: public, max-age=60\r\n")
            .Append("Connection: close\r\n");
        if (status == 206) header.Append($"Content-Range: bytes {start}-{start + count - 1}/{length}\r\n");
        header.Append("\r\n");
        await stream.WriteAsync(Encoding.ASCII.GetBytes(header.ToString()), cancellationToken).ConfigureAwait(false);
        if (head) return;
        await using var input = new FileStream(path, FileMode.Open, FileAccess.Read, FileShare.Read, 64 * 1024, useAsync: true);
        input.Seek(start, SeekOrigin.Begin);
        var buffer = new byte[64 * 1024];
        while (count > 0)
        {
            var read = await input.ReadAsync(buffer.AsMemory(0, (int)Math.Min(buffer.Length, count)), cancellationToken).ConfigureAwait(false);
            if (read <= 0) break;
            await stream.WriteAsync(buffer.AsMemory(0, read), cancellationToken).ConfigureAwait(false);
            count -= read;
        }
    }

    private static Task RangeErrorAsync(NetworkStream stream, long length, CancellationToken cancellationToken) =>
        WriteTextAsync(stream, 416, "Range Not Satisfiable", string.Empty, cancellationToken,
            new Dictionary<string, string> { ["Content-Range"] = $"bytes */{length}", ["Accept-Ranges"] = "bytes" });

    private static Task WriteTextAsync(NetworkStream stream, int status, string reason, string body,
        CancellationToken cancellationToken, Dictionary<string, string>? extra = null) =>
        WriteBytesAsync(stream, status, reason, "text/plain; charset=utf-8", Encoding.UTF8.GetBytes(body), false, extra, cancellationToken);

    private static async Task WriteBytesAsync(NetworkStream stream, int status, string reason, string contentType,
        byte[] body, bool head, Dictionary<string, string>? extra, CancellationToken cancellationToken)
    {
        var header = new StringBuilder()
            .Append($"HTTP/1.1 {status} {reason}\r\n")
            .Append($"Content-Type: {contentType}\r\n")
            .Append($"Content-Length: {body.Length}\r\n")
            .Append("Connection: close\r\n");
        if (extra is not null)
            foreach (var pair in extra) header.Append($"{pair.Key}: {pair.Value}\r\n");
        header.Append("\r\n");
        await stream.WriteAsync(Encoding.ASCII.GetBytes(header.ToString()), cancellationToken).ConfigureAwait(false);
        if (!head && body.Length > 0) await stream.WriteAsync(body, cancellationToken).ConfigureAwait(false);
    }
}
