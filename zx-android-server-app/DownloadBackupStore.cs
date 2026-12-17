using Android.Content;
using Android.OS;
using Android.Provider;

namespace Zx.Android.Server.App;

/// <summary>Writes user-visible backup files into public Download/备份 on Android 10+.</summary>
internal sealed class DownloadBackupStore
{
    private const string BackupRelativePath = "Download/备份/";
    private readonly ContentResolver _resolver;

    public DownloadBackupStore(Context context)
    {
        _resolver = context.ContentResolver
            ?? throw new InvalidOperationException("ContentResolver is unavailable.");
    }

    public async Task<global::Android.Net.Uri> SaveAsync(
        Stream source,
        string fileName,
        string mimeType = "application/octet-stream",
        CancellationToken cancellationToken = default)
    {
        if (Build.VERSION.SdkInt < BuildVersionCodes.Q)
            throw new PlatformNotSupportedException("Download backup export currently requires Android 10 or later.");

        if (string.IsNullOrWhiteSpace(fileName) || fileName.Contains('/') || fileName.Contains('\\'))
            throw new ArgumentException("Invalid backup filename.", nameof(fileName));

        var values = new ContentValues();
        values.Put(MediaStore.MediaColumns.DisplayName, fileName);
        values.Put(MediaStore.MediaColumns.MimeType, mimeType);
        values.Put(MediaStore.MediaColumns.RelativePath, BackupRelativePath);
        values.Put(MediaStore.MediaColumns.IsPending, 1);

        var uri = _resolver.Insert(MediaStore.Downloads.ExternalContentUri, values)
            ?? throw new IOException("Unable to create backup in Download/备份.");

        try
        {
            await using (var destination = _resolver.OpenOutputStream(uri)
                ?? throw new IOException("Unable to open backup output stream."))
            {
                await source.CopyToAsync(destination, 81920, cancellationToken);
                await destination.FlushAsync(cancellationToken);
            }

            var completed = new ContentValues();
            completed.Put(MediaStore.MediaColumns.IsPending, 0);
            _resolver.Update(uri, completed, null, null);
            return uri;
        }
        catch
        {
            _resolver.Delete(uri, null, null);
            throw;
        }
    }
}