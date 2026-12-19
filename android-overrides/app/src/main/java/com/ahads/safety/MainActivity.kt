package com.ahads.safety

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var countdown: TextView
    private lateinit var motionStatus: TextView
    private lateinit var contact: EditText
    private lateinit var mins: EditText
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable { override fun run() { updateCountdown(); handler.postDelayed(this, 1000) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 28, 24, 24); setBackgroundColor(0xFFF5F8FC.toInt()) }
        root.addView(TextView(this).apply { text = "AHADS 6.33\nAUTO SENSOR MODE"; textSize = 25f; gravity = Gravity.CENTER; setTextColor(0xFF12345A.toInt()); setPadding(0,0,0,12) })
        root.addView(TextView(this).apply { text = "व्यक्तिगत सुरक्षा सहायता • प्रोटोटाइप"; textSize = 14f; gravity = Gravity.CENTER; setPadding(0,0,0,14) })
        status = TextView(this).apply { text = "स्थिति: बंद"; textSize = 17f; setPadding(8,10,8,8); gravity = Gravity.CENTER }
        root.addView(status)
        root.addView(TextView(this).apply { text = "बाकी Check-in समय"; textSize = 16f; gravity = Gravity.CENTER; setPadding(0,10,0,0) })
        countdown = TextView(this).apply { text = "--:--"; textSize = 42f; gravity = Gravity.CENTER; setTextColor(0xFF0D47A1.toInt()); setPadding(0,4,0,16) }
        root.addView(countdown)
        motionStatus = TextView(this).apply { text = "अंतिम दर्ज हलचल: अभी कोई संकेत दर्ज नहीं"; textSize = 14f; gravity = Gravity.CENTER; setPadding(8, 4, 8, 12) }
        root.addView(motionStatus)
        contact = EditText(this).apply { hint = "Emergency नंबर (कॉमा से अलग करें)"; inputType = 3; setText(prefs.getString("contact", "") ?: "") }
        root.addView(contact)
        mins = EditText(this).apply { hint = "Safety Check-in मिनट (न्यूनतम 5)"; inputType = 2; setText(prefs.getInt("checkin_minutes", 5).toString()) }
        root.addView(mins)
        root.addView(Button(this).apply { text = "सेटिंग सेव करें"; setOnClickListener { prefs.edit().putString("contact", contact.text.toString().trim()).apply(); toast("सेटिंग सेव हुई") } })
        root.addView(Button(this).apply { text = "CONTINUOUS PROTECTION ACTIVATE"; setOnClickListener { startContinuousProtection() } })
        root.addView(Button(this).apply { text = "वैकल्पिक Safety Check-in शुरू करें"; setOnClickListener { saveAndStart() } })
        root.addView(Button(this).apply { text = "मैं सुरक्षित हूँ • Check-in रीसेट"; setOnClickListener { confirmSafeCheckIn() } })
        root.addView(Button(this).apply { text = "आपातकालीन घटना इतिहास देखें"; setOnClickListener { startActivity(Intent(this@MainActivity, HistoryActivity::class.java)) } })
        root.addView(Button(this).apply { text = "सुरक्षा अलर्ट टेस्ट"; setOnClickListener { startActivity(Intent(this@MainActivity, AlertActivity::class.java)) } })
        root.addView(Button(this).apply { text = "112 डायलर खोलें"; setOnClickListener { startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) } })
        root.addView(Button(this).apply { text = "GPS / Location चालू करें"; setOnClickListener { openLocationSettings() } })
        root.addView(Button(this).apply { text = "तत्काल SOS • संपर्कों को अलर्ट संदेश तैयार करें"; setOnClickListener { if (!isLocationEnabled()) { toast("फोन की Location बंद है। इसे चालू करें, फिर SOS दोबारा दबाएँ।"); openLocationSettings() } else { toast("नई GPS लोकेशन प्राप्त करने का प्रयास हो रहा है…"); EmergencyDispatcher.sendWithFreshLocation(this@MainActivity, "यूज़र ने SOS दबाया") { result -> toast(result) } } } })
        root.addView(Button(this).apply { text = "AUTO SENSOR बंद करें"; setOnClickListener { prefs.edit().putBoolean("auto_monitor_enabled", false).putBoolean("continuous_protection", false).putLong("checkin_deadline", 0L).apply(); stopService(Intent(this@MainActivity, SensorMonitorService::class.java)); status.text = "स्थिति: बंद"; countdown.text = "--:--" } })
        root.addView(TextView(this).apply { text = "ध्यान दें: यह प्रायोगिक सहायता ऐप है, प्रमाणित सुरक्षा उपकरण नहीं। हलचल खतरे का प्रमाण नहीं है। 112 कॉल आप स्वयं पुष्टि करके करेंगे। SOS संदेश SMS ऐप में खुलेगा; Send दबाने से पहले जाँचें। लोकेशन अंतिम उपलब्ध हो सकती है, Live GPS की गारंटी नहीं।"; textSize = 12f; setPadding(4,16,4,8) })
        setContentView(ScrollView(this).apply { addView(root) })
        requestRuntimePermissions()
    }
    override fun onResume() { super.onResume(); updateCountdown(); handler.removeCallbacks(tick); handler.post(tick) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }
    private fun updateCountdown() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        val motionTime = p.getLong("last_motion_signal", 0L)
        val motionLabel = p.getString("last_motion_label", "") ?: ""
        motionStatus.text = if (motionTime > 0L) "अंतिम दर्ज हलचल: $motionLabel (${java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date(motionTime))})" else "अंतिम हलचल संकेत: अभी कोई संकेत दर्ज नहीं"
        if (!p.getBoolean("auto_monitor_enabled", false)) { countdown.text = "--:--"; status.text = "स्थिति: बंद"; return }
        if (p.getBoolean("continuous_protection", false)) {
            countdown.text = "∞"
            status.text = "स्थिति: CONTINUOUS PROTECTION सक्रिय • कोई 5-मिनट अलर्ट नहीं"
            countdown.setTextColor(0xFF16803C.toInt())
            return
        }
        val deadline = p.getLong("checkin_deadline", 0L)
        if (deadline <= 0L) { countdown.text = "--:--"; status.text = "स्थिति: मॉनिटरिंग चालू"; return }
        val remaining = ((deadline - System.currentTimeMillis()).coerceAtLeast(0L) / 1000L)
        countdown.text = String.format(Locale.US, "%02d:%02d", remaining / 60, remaining % 60)
        status.text = if (remaining > 0) "स्थिति: AUTO SENSOR सक्रिय" else "स्थिति: Check-in समय पूरा — पुष्टि बाकी (यह हलचल या Emergency नहीं है)"
        countdown.setTextColor(if (remaining <= 60) 0xFFB71C1C.toInt() else 0xFF0D47A1.toInt())
    }
    private fun startContinuousProtection() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        p.edit().putString("contact", contact.text.toString().trim())
            .putBoolean("auto_monitor_enabled", true)
            .putBoolean("continuous_protection", true)
            .putLong("checkin_deadline", 0L).apply()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 22)
            return
        }
        try {
            val i = Intent(this, SensorMonitorService::class.java).putExtra("continuous_protection", true)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            status.text = "स्थिति: CONTINUOUS PROTECTION सक्रिय"
            countdown.text = "∞"
            toast("Continuous Protection चालू। सामान्य हलचल पर Emergency Alert नहीं आएगा।")
        } catch (e: Exception) { toast("Protection शुरू नहीं हो सका: ${e.message}") }
    }

    private fun saveAndStart() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        p.edit().putString("contact", contact.text.toString().trim()).apply()
        val m = mins.text.toString().toIntOrNull() ?: 5
        if (m < 5) { toast("न्यूनतम समय 5 मिनट है"); return }
        p.edit().putInt("checkin_minutes", m).putBoolean("auto_monitor_enabled", true).putBoolean("continuous_protection", false).apply()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 22); return }
        try { val i = Intent(this, SensorMonitorService::class.java).putExtra("minutes", m); if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i); status.text = "स्थिति: AUTO SENSOR सक्रिय"; toast("मॉनिटरिंग शुरू हुई; ऊपर Countdown देखें") }
        catch (e: Exception) { toast("शुरू नहीं हो सका: ${e.message}") }
    }
    private fun confirmSafeCheckIn() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        if (!p.getBoolean("auto_monitor_enabled", false)) {
            toast("पहले AUTO SENSOR ACTIVATE करें")
            return
        }
        val minutes = p.getInt("checkin_minutes", 5).coerceAtLeast(5)
        try {
            val i = Intent(this, SensorMonitorService::class.java)
                .putExtra("minutes", minutes)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            toast("आप सुरक्षित हैं — अगला Check-in समय रीसेट हुआ")
            updateCountdown()
        } catch (e: Exception) {
            toast("Check-in रीसेट नहीं हो सका: ${e.message}")
        }
    }
    private fun requestRuntimePermissions() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.POST_NOTIFICATIONS)
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (needed.isNotEmpty()) requestPermissions(needed.toTypedArray(), 21) else resumeMonitoringIfPreviouslyEnabled()
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) { super.onRequestPermissionsResult(requestCode, permissions, grantResults); if (requestCode == 21 || requestCode == 22) { val ok = Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED; if (ok) resumeMonitoringIfPreviouslyEnabled() else toast("मॉनिटरिंग के लिए Notifications अनुमति जरूरी है") } }
    private fun resumeMonitoringIfPreviouslyEnabled() { val p = getSharedPreferences("ahads", MODE_PRIVATE); if (!p.getBoolean("auto_monitor_enabled", false)) return; val m = p.getInt("checkin_minutes", 5).coerceAtLeast(5); try { val i = Intent(this, SensorMonitorService::class.java).putExtra("minutes", m).putExtra("resume_existing", true).putExtra("continuous_protection", p.getBoolean("continuous_protection", false)); if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i); status.text = "स्थिति: AUTO SENSOR सक्रिय"; updateCountdown() } catch (e: Exception) { status.text = "स्थिति: मॉनिटरिंग शुरू नहीं हुई"; toast("मॉनिटरिंग शुरू नहीं हो सकी: ${e.message}") } }
    private fun isLocationEnabled(): Boolean {
        return try {
            val lm = getSystemService(LOCATION_SERVICE) as android.location.LocationManager
            if (Build.VERSION.SDK_INT >= 28) lm.isLocationEnabled
            else lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        } catch (_: Exception) { false }
    }
    private fun openLocationSettings() {
        try { startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
        catch (_: Exception) { toast("फोन Settings में Location चालू करें") }
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}