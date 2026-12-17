package com.ahads.safety

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.telephony.SmsManager
import android.util.Log

object EmergencyDispatcher {
    fun send(context: Context, reason: String): String {
        val prefs = context.getSharedPreferences("ahads", Context.MODE_PRIVATE)
        val numbers = (prefs.getString("contact", "") ?: "")
            .split(',', ';', '\n', ' ')
            .map { it.trim() }.filter { it.matches(Regex("^\\+?[0-9]{10,15}$")) }.distinct()
        if (numbers.isEmpty()) return "कोई वैध Emergency Contact नंबर सेव नहीं है"
        if (context.checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            prefs.edit().putString("dispatch_status", "SMS अनुमति नहीं मिली").apply()
            return "SMS अनुमति नहीं मिली"
        }
        val location = lastKnownLocation(context)
        val map = if (location != null) "अंतिम उपलब्ध लोकेशन (समय सहित): https://maps.google.com/?q=${location.latitude},${location.longitude} | ${java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(location.time))}" else "लोकेशन उपलब्ध नहीं (फोन की Location अनुमति/GPS जाँचें)"
        val message = "AHADS 6.33 EMERGENCY ALERT\nकारण: $reason\nसमय: ${java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}\n$map\nकृपया तुरंत संपर्क करें।"
        var sent = 0
        var failed = 0
        try {
            @Suppress("DEPRECATION")
            val manager: SmsManager = if (Build.VERSION.SDK_INT >= 31) context.getSystemService(SmsManager::class.java) else SmsManager.getDefault()
            for (number in numbers) {
                try {
                    val parts = manager.divideMessage(message)
                    manager.sendMultipartTextMessage(number, null, parts, null, null)
                    sent++
                } catch (e: Exception) { failed++; Log.e("AHADS", "SMS failed for contact", e) }
            }
        } catch (e: Exception) { Log.e("AHADS", "SMS dispatch failed", e); failed = numbers.size }
        val status = "SMS अनुरोध: $sent सफल, $failed असफल; ${numbers.size} संपर्क"
        prefs.edit().putString("dispatch_status", status).putLong("last_dispatch_time", System.currentTimeMillis()).apply()
        return status
    }

    private fun lastKnownLocation(context: Context): Location? {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .mapNotNull { provider -> try { lm.getLastKnownLocation(provider) } catch (_: Exception) { null } }
                .maxByOrNull { it.time }
        } catch (_: Exception) { null }
    }
}
