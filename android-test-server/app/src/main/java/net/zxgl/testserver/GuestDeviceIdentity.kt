package net.zxgl.testserver

import android.content.Context
import android.provider.Settings
import java.util.UUID

/**
 * Stable identity for the passwordless, device-local protocol test account.
 * The account database stores only a digest of this value.
 */
internal object GuestDeviceIdentity {
    fun resolve(context: Context): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ANDROID_ID
        )?.takeIf { it.isNotBlank() && it != "9774d56d682e549c" }
        if (androidId != null) return "android-id:$androidId"

        val prefs = context.getSharedPreferences("guest_login_identity", Context.MODE_PRIVATE)
        val saved = prefs.getString("install_id", null)
        if (!saved.isNullOrBlank()) return "install-id:$saved"
        val generated = UUID.randomUUID().toString()
        check(prefs.edit().putString("install_id", generated).commit()) {
            "无法保存本机测试身份"
        }
        return "install-id:$generated"
    }
}
