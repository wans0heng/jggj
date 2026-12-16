package net.zxgl.testserver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.AlarmManager
import android.app.PendingIntent
import android.os.Build
import java.util.Calendar

object BackupScheduler {
    private const val REQUEST_CODE = 39031

    fun scheduleNext(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, Intent(context, DatabaseBackupReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 3)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
        } else {
            alarm.set(AlarmManager.RTC_WAKEUP, next, pending)
        }
    }
}

class DatabaseBackupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pending = goAsync()
        Thread {
            try {
                val result = DatabaseBackup.backupIfDue(context.applicationContext)
                ServerLog.add(context.applicationContext, "每日数据库备份：$result")
            } finally {
                BackupScheduler.scheduleNext(context.applicationContext)
                pending.finish()
            }
        }.start()
    }
}

class BackupBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext
        BackupScheduler.scheduleNext(app)
        val now = java.util.Calendar.getInstance()
        if (now.get(java.util.Calendar.HOUR_OF_DAY) >= 3) {
            Thread {
                val result = DatabaseBackup.backupIfDue(app)
                ServerLog.add(app, "开机补做数据库备份：$result")
            }.start()
        }
    }
}

    
/** Restores the HTTP foreground service after reboot only when the user had left it enabled. */
class ServerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext
        val enabled = app.getSharedPreferences("server_runtime", Context.MODE_PRIVATE)
            .getBoolean("auto_start", false)
        if (!enabled) return
        try {
            val serviceIntent = Intent(app, TestServerService::class.java)
                .setAction(TestServerService.ACTION_START)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                app.startForegroundService(serviceIntent)
            } else {
                app.startService(serviceIntent)
            }
            ServerLog.add(app, "开机恢复：按上次设置启动 HTTP 服务")
        } catch (e: Exception) {
            ServerLog.add(app, "开机恢复服务失败：${e.javaClass.simpleName}")
        }
    }
}
