package com.ahads.safety

import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.util.Log

object EmergencyDispatcher {
    fun send(context: Context, reason: String): String {
        val prefs = context.getSharedPreferences("ahads", Context.MODE_PRIVATE)
        val numbers = (prefs.getString("contact", "") ?: "")
            .split(',', ';', '\n', ' ')
            .map { it.trim() }.filter { it.matches(Regex("^\\+?[0-9]{10,15}$")) }.distinct()
        if (numbers.isEmpty()) return "कोई वैध Emergency Contact नंबर सेव नहीं है"
        val location = lastKnownLocation(context)
        val map = if (location != null) {
            val captured = java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(location.time))
            "अंतिम उपलब्ध लोकेशन (LIVE नहीं): https://maps.google.com/?q=${location.latitude},${location.longitude} | समय: $captured | सटीकता लगभग: ${location.accuracy.toInt()} मीटर"
        } else "लोकेशन उपलब्ध नहीं; GPS/Location अनुमति और सिग्नल जाँचें।"
        val now = java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val message = "AHADS 6.33 EMERGENCY ALERT\nकारण: $reason\nसमय: $now\n$map\nकृपया तुरंत संपर्क करें।"
        return try {
            val uri = Uri.parse("smsto:${numbers.joinToString(";")}")
            context.startActivity(Intent(Intent.ACTION_SENDTO, uri).putExtra("sms_body", message))
            prefs.edit().putString("dispatch_status", "SMS composer opened; user confirmation required")
                .putLong("last_dispatch_time", System.currentTimeMillis()).apply()
            "SMS ऐप खुल गया है। संदेश जाँचकर Send दबाएँ; AHADS ने अपने-आप SMS नहीं भेजा।"
        } catch (e: Exception) {
            Log.e("AHADS", "Could not open SMS composer", e)
            "SMS ऐप नहीं खुल सका। कृपया फोन में SMS ऐप जाँचें।"
        }
    }

    private fun lastKnownLocation(context: Context): Location? {
        val fine = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .mapNotNull { provider -> try { lm.getLastKnownLocation(provider) } catch (_: Exception) { null } }
                .maxByOrNull { it.time }
        } catch (e: Exception) { Log.w("AHADS", "Last known location unavailable", e); null }
    }
}