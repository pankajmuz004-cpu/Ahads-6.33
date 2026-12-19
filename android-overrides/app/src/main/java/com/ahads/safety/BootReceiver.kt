package com.ahads.safety

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Restores user-enabled AHADS monitoring after the device finishes booting
 * or after the app is updated. It does not activate monitoring unless the
 * user previously pressed AUTO SENSOR ACTIVATE.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val prefs = context.getSharedPreferences("ahads", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("auto_monitor_enabled", false)) return

        val minutes = prefs.getInt("checkin_minutes", 5).coerceAtLeast(5)
        val serviceIntent = Intent(context, SensorMonitorService::class.java)
            .putExtra("minutes", minutes)
            .putExtra("resume_existing", true)
            .putExtra("continuous_protection", prefs.getBoolean("continuous_protection", false))

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (e: Exception) {
            Log.e("AHADS_BOOT", "Could not restore monitoring after boot", e)
        }
    }
}
