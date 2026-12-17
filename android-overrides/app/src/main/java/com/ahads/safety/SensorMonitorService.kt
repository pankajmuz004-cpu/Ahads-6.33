package com.ahads.safety

import android.app.*
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.*
import android.content.*
import android.hardware.*
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.*
import androidx.core.app.NotificationCompat
import kotlin.math.sqrt

class SensorMonitorService : Service(), SensorEventListener {
    companion object {
        const val ACTION_START_ALERT = "com.ahads.safety.START_ALERT"
        const val ACTION_STOP_ALERT = "com.ahads.safety.STOP_ALERT"
    }
    private lateinit var sensorManager: SensorManager
    private var lastAlert = 0L
    private var lastMotion = 0L
    private var checkInMs = 5 * 60 * 1000L
    private val handler = Handler(Looper.getMainLooper())
    private var scanner: BluetoothLeScanner? = null
    private var scanCallback: ScanCallback? = null
    private var vibrator: Vibrator? = null
    private var siren: Ringtone? = null
    private var alertActive = false

    override fun onBind(intent: Intent?) = null
    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(33, notification("सक्रिय • हलचल और SOS संकेत देखे जा रहे हैं"))
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
        else getSharedPreferences("ahads", MODE_PRIVATE).edit().putBoolean("accelerometer_available", false).apply()
        startBleScan()
        handler.postDelayed({ issueAlert("Safety Check-in समय पूरा हुआ। क्या आप सुरक्षित हैं?") }, checkInMs)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALERT -> stopAlert()
            ACTION_START_ALERT -> startAlert(intent.getStringExtra("message") ?: "AHADS सुरक्षा अलर्ट। क्या आप सुरक्षित हैं?")
            else -> {
                val mins = intent?.getIntExtra("minutes", 5)?.coerceAtLeast(5) ?: 5
                checkInMs = mins * 60_000L
                val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
                val now = System.currentTimeMillis()
                val savedDeadline = prefs.getLong("checkin_deadline", 0L)
                val resumeExisting = intent?.getBooleanExtra("resume_existing", false) == true
                val deadline = if (resumeExisting && savedDeadline > now) savedDeadline else now + checkInMs
                prefs.edit().putLong("checkin_deadline", deadline).apply()
                handler.removeCallbacksAndMessages(null)
                val remaining = (deadline - now).coerceAtLeast(0L)
                if (remaining == 0L) handler.post { issueAlert("Safety Check-in समय पूरा हुआ। क्या आप सुरक्षित हैं?") }
                else {
                    if (remaining > 60_000L) handler.postDelayed({ issueOneMinuteWarning() }, remaining - 60_000L)
                    handler.postDelayed({ issueAlert("Safety Check-in समय पूरा हुआ। क्या आप सुरक्षित हैं?") }, remaining)
                }
            }
        }
        return START_STICKY
    }
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val magnitude = sqrt(event.values[0]*event.values[0] + event.values[1]*event.values[1] + event.values[2]*event.values[2])
        val now = System.currentTimeMillis()
        if ((magnitude > 25f || magnitude < 2.0f) && now - lastMotion > 15_000L) {
            lastMotion = now
            getSharedPreferences("ahads", MODE_PRIVATE).edit().putLong("last_motion_signal", now).putString("last_motion_label", if (magnitude > 25f) "अचानक तेज हलचल" else "कम accelerometer magnitude").apply()
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    private fun startBleScan() {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter() ?: return
            if (!adapter.isEnabled) return
            if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission(android.Manifest.permission.BLUETOOTH_SCAN) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
            scanner = adapter.bluetoothLeScanner
            scanCallback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    val name = try { result.device.name ?: result.scanRecord?.deviceName ?: "" } catch (_: SecurityException) { "" }
                    if (name.startsWith("AHADS-SOS", ignoreCase = true)) issueAlert("पास में AHADS-SOS बीकन संकेत मिला। कृपया आसपास की स्थिति जाँचें।")
                }
            }
            scanner?.startScan(scanCallback)
        } catch (_: Exception) { }
    }
    private fun issueOneMinuteWarning() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(35, NotificationCompat.Builder(this, "ahads_alerts")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("AHADS 6.33 • 1 मिनट बाकी")
            .setContentText("कृपया Safety Check-in की पुष्टि करें।")
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build())
        try { if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE)) else { @Suppress("DEPRECATION") vibrator?.vibrate(250) } } catch (_: Exception) { }
    }
    private fun issueAlert(message: String) {
        val now = System.currentTimeMillis()
        if (now - lastAlert < 20_000L) return
        lastAlert = now
        startAlert(message)
        val i = Intent(this, AlertActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("message", message)
        val pi = PendingIntent.getActivity(this, 34, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(34, NotificationCompat.Builder(this, "ahads_alerts").setSmallIcon(android.R.drawable.ic_dialog_alert).setContentTitle("AHADS 6.33 • सुरक्षा अलर्ट").setContentText(message).setContentIntent(pi).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_MAX).build())
        try { startActivity(i) } catch (_: Exception) { }
    }
    private fun startAlert(message: String) {
        if (alertActive) return
        alertActive = true
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
        val old = prefs.getString("alert_history", "") ?: ""
        prefs.edit().putString("alert_history", ("${System.currentTimeMillis()} | $message\n" + old).take(8000)).apply()
        try {
            vibrator?.cancel()
            if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 300), 0))
            else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 700, 300), 0)
            }
        } catch (_: Exception) { }
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            if (uri != null) {
                siren = RingtoneManager.getRingtone(applicationContext, uri)
                if (Build.VERSION.SDK_INT >= 28) siren?.isLooping = true
                siren?.play()
            }
        } catch (_: Exception) { }
    }
    private fun stopAlert() {
        alertActive = false
        try { vibrator?.cancel() } catch (_: Exception) { }
        try { siren?.stop() } catch (_: Exception) { }
        siren = null
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(34)
    }
    private fun notification(text: String): android.app.Notification {
        val historyIntent = Intent(this, HistoryActivity::class.java)
        val historyPendingIntent = PendingIntent.getActivity(this, 35, historyIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, "ahads_service")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("AHADS 6.33 सक्रिय")
            .setContentText("$text • इतिहास देखने के लिए टैप करें")
            .setContentIntent(historyPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(NotificationChannel("ahads_service", "AHADS monitoring", NotificationManager.IMPORTANCE_LOW))
            nm.createNotificationChannel(NotificationChannel("ahads_alerts", "AHADS safety alerts", NotificationManager.IMPORTANCE_HIGH))
        }
    }
    override fun onDestroy() {
        stopAlert()
        handler.removeCallbacksAndMessages(null)
        sensorManager.unregisterListener(this)
        try { scanCallback?.let { scanner?.stopScan(it) } } catch (_: Exception) { }
        super.onDestroy()
    }
}