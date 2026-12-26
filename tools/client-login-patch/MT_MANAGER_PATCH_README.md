# MT Manager patch output

The password-login build workflow exports `zx-client-mt-manager-patch.zip` containing only the modified APK assets (`config.txt` and both patched ILProject bundles), plus a SHA-256 file. This patch is intended for replacement inside the original APK using MT Manager. The patched client still requires the matching local server build and real-device verification.
