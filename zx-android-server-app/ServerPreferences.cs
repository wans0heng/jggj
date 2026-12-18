using Android.Content;

namespace Zx.Android.Server.App;

internal static class ServerPreferences
{
    private const string PreferencesName = "zx_server_settings";
    private const string DesiredRunningKey = "desired_running";
    private const string AutoStartAfterBootKey = "auto_start_after_boot";
    private const string ResourceDirectoryKey = "resource_directory";

    private static ISharedPreferences Get(Context context) =>
        context.GetSharedPreferences(PreferencesName, FileCreationMode.Private)!;

    public static bool GetDesiredRunning(Context context) =>
        Get(context).GetBoolean(DesiredRunningKey, false);

    public static void SetDesiredRunning(Context context, bool value) =>
        Get(context).Edit()!.PutBoolean(DesiredRunningKey, value).Apply();

    public static bool GetAutoStartAfterBoot(Context context) =>
        Get(context).GetBoolean(AutoStartAfterBootKey, false);

    public static void SetAutoStartAfterBoot(Context context, bool value) =>
        Get(context).Edit()!.PutBoolean(AutoStartAfterBootKey, value).Apply();

    public static string? GetResourceDirectory(Context context) =>
        Get(context).GetString(ResourceDirectoryKey, null);

    public static void SetResourceDirectory(Context context, string path) =>
        Get(context).Edit()!.PutString(ResourceDirectoryKey, path).Apply();
}