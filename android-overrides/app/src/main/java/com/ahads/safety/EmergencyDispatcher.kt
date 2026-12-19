package com.ahads.safety

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.util.concurrent.Executor

object EmergencyDispatcher {
    fun send(context: Context, reason: String): String {
        val location = lastKnownLocation(context)
        return dispatch(context, reason, location)
    }

    // Requests a fresh fix when Android supports it; falls back to a clearly
    // labelled last-known fix. The user still reviews and sends the SMS.
    fun sendWithFreshLocation(context: Context, reason: String, onResult: (String) -> Unit) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!hasLocationPermission(context)) {
            onResult("Location अनुमति नहीं मिली। Settings में अनुमति दें; अभी SMS तैयार नहीं किया गया।")
            return
        }
        if (!isLocationEnabled(lm)) {
            onResult("फोन की Location बंद है। Location चालू करके SOS दोबारा दबाएँ।")
            return
        }
        if (Build.VERSION.SDK_INT < 30) {
            onResult(dispatch(context, reason, lastKnownLocation(context)))
            return
        }
        val provider = when {
            isProviderEnabled(lm, LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            isProviderEnabled(lm, LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (provider == null) {
            onResult(dispatch(context, reason, lastKnownLocation(context)))
            return
        }
        val executor = Executor { command -> Handler(Looper.getMainLooper()).post(command) }
        try {
            lm.getCurrentLocation(provider, CancellationSignal(), executor) { fresh ->
                val selected = fresh ?: lastKnownLocation(context)
                onResult(dispatch(context, reason, selected, fresh != null))
            }
        } catch (e: Exception) {
            Log.w("AHADS", "Fresh location request failed", e)
            onResult(dispatch(context, reason, lastKnownLocation(context)))
        }
    }

    private fun dispatch(context: Context, reason: String, location: Location?, isFresh: Boolean = false): String {
        val prefs = context.getSharedPreferences("ahads", Context.MODE_PRIVATE)
        val savedNumbers = (prefs.getString("contact", "") ?: "")
            .split(Regex("""[,;\s]+"""))
            .map { it.trim() }.filter { it.matches(Regex("""^\+?[0-9]{10,15}$""")) }.distinct()
        if (savedNumbers.isEmpty()) return "कोई वैध Emergency Contact नंबर सेव नहीं है"
        val selectedNumbers = prefs.getStringSet("selected_contacts", emptySet()) ?: emptySet()
        val numbers = if (selectedNumbers.isEmpty()) savedNumbers else savedNumbers.filter { it in selectedNumbers }
        if (numbers.isEmpty()) return "कोई Emergency नंबर चुना नहीं गया है। सेटिंग में नंबर चुनें।"
        val map = if (location != null) {
            val captured = java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(location.time))
            val label = if (isFresh) "नई GPS लोकेशन" else "अंतिम उपलब्ध लोकेशन (LIVE नहीं)"
            "$label: https://maps.google.com/?q=${location.latitude},${location.longitude} | समय: $captured | सटीकता लगभग: ${location.accuracy.toInt()} मीटर"
        } else "लोकेशन उपलब्ध नहीं; संदेश में लोकेशन शामिल नहीं है।"
        val now = java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val ownerMobile = (prefs.getString("owner_mobile", "") ?: "").trim().ifBlank { "सेट नहीं किया गया" }
        val message = "AHADS 6.33 EMERGENCY ALERT\nमदद माँगने वाले का मोबाइल: $ownerMobile\nकारण: $reason\nसमय: $now\n$map\nकृपया तुरंत संपर्क करें।"
        return try {
            val uri = Uri.parse("smsto:${numbers.joinToString(";")}")
            context.startActivity(Intent(Intent.ACTION_SENDTO, uri).putExtra("sms_body", message).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            prefs.edit().putString("dispatch_status", "SMS composer opened; user confirmation required")
                .putLong("last_dispatch_time", System.currentTimeMillis()).apply()
            "SMS ऐप खुल गया है। संदेश जाँचकर Send दबाएँ; AHADS ने अपने-आप SMS नहीं भेजा।"
        } catch (e: Exception) {
            Log.e("AHADS", "Could not open SMS composer", e)
            "SMS ऐप नहीं खुल सका। कृपया फोन में SMS ऐप जाँचें।"
        }
    }

    private fun hasLocationPermission(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun isLocationEnabled(lm: LocationManager): Boolean =
        if (Build.VERSION.SDK_INT >= 28) lm.isLocationEnabled
        else isProviderEnabled(lm, LocationManager.GPS_PROVIDER) || isProviderEnabled(lm, LocationManager.NETWORK_PROVIDER)

    private fun isProviderEnabled(lm: LocationManager, provider: String): Boolean =
        try { lm.isProviderEnabled(provider) } catch (_: Exception) { false }

    private fun lastKnownLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) return null
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .mapNotNull { provider -> try { lm.getLastKnownLocation(provider) } catch (_: Exception) { null } }
                .maxByOrNull { it.time }
        } catch (e: Exception) { Log.w("AHADS", "Last known location unavailable", e); null }
    }
}
