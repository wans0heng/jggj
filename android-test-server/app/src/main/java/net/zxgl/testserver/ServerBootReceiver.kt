package net.zxgl.testserver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ServerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("server_runtime", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("auto_start", false)) return
        val serviceIntent = Intent(context, TestServerService::class.java)
            .setAction(TestServerService.ACTION_START)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            ServerLog.add(context, "设备开机完成，按上次设置自动启动资源服务")
        } catch (e: Exception) {
            ServerLog.add(context, "开机自动启动资源服务失败：${e.javaClass.simpleName}: ${e.message}")
        }
    }
}