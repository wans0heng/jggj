using global::Android.Content.Res;
using System.Net;
using System.Net.NetworkInformation;

namespace Zx.Android.Server.App;

/// <summary>
/// Owns the real V8 game-core lifecycle for the Android foreground service.
/// Bundled game data is staged into app-private storage before the core is started.
/// </summary>
internal sealed class ServerRuntime : IHostRuntime
{
    private readonly ServerPaths _paths;
    private readonly SemaphoreSlim _lifecycle = new(1, 1);
    private int _state; // 0 stopped, 1 starting, 2 running, 3 stopping
    private OriginalResourceUpdateServer? _resourceUpdate;

    public ServerRuntime(string filesDirectory) => _paths = new ServerPaths(filesDirectory);

    public string Status => Volatile.Read(ref _state) switch
    {
        1 => "正在启动游戏核心",
        2 => "游戏核心运行中",
        3 => "正在停止游戏核心",
        _ => "已停止"
    };

    public async Task StartAsync(CancellationToken cancellationToken)
    {
        await _lifecycle.WaitAsync(cancellationToken).ConfigureAwait(false);
        try
        {
            if (Volatile.Read(ref _state) == 2)
                return;

            Volatile.Write(ref _state, 1);
            cancellationToken.ThrowIfCancellationRequested();
            StageGameContent();
            cancellationToken.ThrowIfCancellationRequested();

            var advertisedIp = FindLanAddress();
            Environment.SetEnvironmentVariable("ZX_PUBLIC_IP", advertisedIp);
            ServerLog.Info(string.IsNullOrWhiteSpace(advertisedIp)
                ? "未检测到可用的局域网 IPv4；Gateway 地址需在网络可用后重新确认"
                : $"客户端连接地址候选：{advertisedIp}");

            var options = new ZxGame.ServerHostOptions
            {
                ContentRoot = _paths.Content,
                DataRoot = _paths.Data,
                LogRoot = _paths.Logs,
                TcpPort = 14001,
                GatewayPort = 38880,
                AdminPort = 14002,
                EnableGateway = true,
                EnableAdmin = false
            };

            var resourceRoot = Environment.GetEnvironmentVariable("ZX_RESOURCE_DIR");
            if (string.IsNullOrWhiteSpace(resourceRoot))
                resourceRoot = ServerPreferences.GetResourceDirectory(global::Android.App.Application.Context);
            if (string.IsNullOrWhiteSpace(resourceRoot))
            {
                resourceRoot = _paths.Content;
                ServerLog.Warn("尚未选择独立的游戏更新资源目录；8787 暂时使用服务端私有 Content。请在主页选择包含客户端资源的共享存储目录。");
            }
            else
            {
                resourceRoot = Path.GetFullPath(resourceRoot);
                if (!Directory.Exists(resourceRoot) ||
                    (OperatingSystem.IsAndroidVersionAtLeast(30) && !global::Android.OS.Environment.IsExternalStorageManager()))
                    throw new DirectoryNotFoundException("已选择的客户端资源目录不可访问，请重新选择并授予文件访问权限：" + resourceRoot);
            }
            var resourceVersion = Environment.GetEnvironmentVariable("ZX_RESOURCE_VERSION");
            if (string.IsNullOrWhiteSpace(resourceVersion))
                resourceVersion = ServerPreferences.GetResourceVersion(global::Android.App.Application.Context);
            _resourceUpdate = new OriginalResourceUpdateServer(resourceRoot, resourceVersion);
            _resourceUpdate.Start();

            try
            {
                ServerLog.Info("正在启动 ZxGame 核心：HTTP Login/Resource 8787 / TCP 14001 / Core Gateway TCP 38880");
                await ZxGame.Program.StartServerAsync(options, cancellationToken).ConfigureAwait(false);
            }
            catch
            {
                await _resourceUpdate.StopAsync().ConfigureAwait(false);
                _resourceUpdate = null;
                throw;
            }

            Volatile.Write(ref _state, 2);
            ServerLog.Info($"服务端已就绪：HTTP 登录/选区/资源更新 8787（{resourceRoot}）、TCP 14001、核心 Gateway TCP 38880");
        }
        catch
        {
            try { if (_resourceUpdate is not null) await _resourceUpdate.StopAsync().ConfigureAwait(false); } catch (Exception stopError) { ServerLog.Warn("回滚资源更新 HTTP 失败：" + stopError.Message); }
            _resourceUpdate = null;
            Volatile.Write(ref _state, 0);
            throw;
        }
        finally
        {
            _lifecycle.Release();
        }
    }

    public async Task StopAsync(CancellationToken cancellationToken)
    {
        // Once stop is requested, cleanup must finish even if the caller's token is cancelled.
        await _lifecycle.WaitAsync(CancellationToken.None).ConfigureAwait(false);
        try
        {
            if (Volatile.Read(ref _state) == 0)
                return;

            Volatile.Write(ref _state, 3);
            ServerLog.Info("正在停止资源更新 HTTP、ZxGame TCP/Gateway 和会话资源");
            if (_resourceUpdate is not null)
            {
                await _resourceUpdate.StopAsync().ConfigureAwait(false);
                _resourceUpdate = null;
            }
            await ZxGame.Program.StopServerAsync().ConfigureAwait(false);
            Volatile.Write(ref _state, 0);
            ServerLog.Info("ZxGame 核心和资源更新服务已停止");
        }
        catch
        {
            Volatile.Write(ref _state, 0);
            throw;
        }
        finally
        {
            _lifecycle.Release();
        }
    }

    private void StageGameContent()
    {
        var template = Path.Combine(_paths.Content, "s2c_template.txt");
        var protocolMap = Path.Combine(_paths.Content, "data", "protocol_map.tsv");
        var sceneConfig = Path.Combine(_paths.Content, "data", "all_conf", "conf_Scene.tsv");
        if (File.Exists(template) && File.Exists(protocolMap) && File.Exists(sceneConfig))
            return;

        var staging = _paths.Content + ".staging";
        if (Directory.Exists(staging))
            Directory.Delete(staging, recursive: true);
        Directory.CreateDirectory(staging);

        try
        {
            var assets = global::Android.App.Application.Context.Assets
                ?? throw new InvalidOperationException("Android AssetManager unavailable.");
            CopyAssetDirectory(assets, string.Empty, staging);

            var required = new[]
            {
                Path.Combine(staging, "s2c_template.txt"),
                Path.Combine(staging, "data", "protocol_map.tsv"),
                Path.Combine(staging, "data", "server.json"),
                Path.Combine(staging, "data", "all_conf", "conf_Scene.tsv")
            };
            var missing = required.Where(x => !File.Exists(x)).Select(x => Path.GetRelativePath(staging, x)).ToArray();
            if (missing.Length > 0)
                throw new FileNotFoundException("APK 缺少游戏运行数据：" + string.Join(", ", missing));

            if (Directory.Exists(_paths.Content))
                Directory.Delete(_paths.Content, recursive: true);
            Directory.Move(staging, _paths.Content);
            ServerLog.Info($"游戏数据已解压到私有目录：{_paths.Content}");
        }
        catch
        {
            try { if (Directory.Exists(staging)) Directory.Delete(staging, recursive: true); } catch { }
            throw;
        }
    }

    private static void CopyAssetDirectory(AssetManager assets, string assetPath, string destination)
    {
        var entries = assets.List(assetPath) ?? Array.Empty<string>();
        foreach (var entry in entries)
        {
            var childAsset = string.IsNullOrEmpty(assetPath) ? entry : assetPath + "/" + entry;
            var childDestination = Path.Combine(destination, entry);
            var children = assets.List(childAsset) ?? Array.Empty<string>();
            if (children.Length > 0)
            {
                Directory.CreateDirectory(childDestination);
                CopyAssetDirectory(assets, childAsset, childDestination);
                continue;
            }

            Directory.CreateDirectory(Path.GetDirectoryName(childDestination)!);
            using var input = assets.Open(childAsset);
            using var output = new FileStream(childDestination, FileMode.Create, FileAccess.Write, FileShare.None);
            input.CopyTo(output);
        }
    }

    private static string FindLanAddress()
    {
        try
        {
            var candidates = NetworkInterface.GetAllNetworkInterfaces()
                .Where(n => n.OperationalStatus == OperationalStatus.Up &&
                            n.NetworkInterfaceType != NetworkInterfaceType.Loopback)
                .SelectMany(n => n.GetIPProperties().UnicastAddresses
                    .Where(a => a.Address.AddressFamily == System.Net.Sockets.AddressFamily.InterNetwork)
                    .Select(a => new
                    {
                        Name = n.Name,
                        Address = a.Address,
                        IsWlan = n.Name.StartsWith("wlan", StringComparison.OrdinalIgnoreCase) ||
                                 n.Description.Contains("wi-fi", StringComparison.OrdinalIgnoreCase)
                    }))
                .Where(x => !IPAddress.IsLoopback(x.Address) &&
                            !x.Address.ToString().StartsWith("169.254.", StringComparison.Ordinal) &&
                            !x.Address.Equals(IPAddress.Any))
                .OrderByDescending(x => x.IsWlan)
                .ToArray();
            return candidates.FirstOrDefault()?.Address.ToString() ?? string.Empty;
        }
        catch (Exception ex)
        {
            ServerLog.Warn("读取局域网地址失败：" + ex.Message);
            return string.Empty;
        }
    }
}
