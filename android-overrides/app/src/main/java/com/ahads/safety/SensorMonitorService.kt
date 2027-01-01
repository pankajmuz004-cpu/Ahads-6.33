package com.ahads.safety

import android.app.*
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
        const val ACTION_ACK_MOTION = "com.ahads.safety.ACK_MOTION"
        private const val MOTION_THRESHOLD = 1.0f // m/s² after gravity removal; balanced sensitivity for ordinary phone movement
    }
    private lateinit var sensorManager: SensorManager
    private var lastAlert = 0L
    private var lastMotion = 0L
    private var lastMotionAlert = 0L
    // Conservative fall-like sequence indicator; this cannot predict an attack.
    private var freeFallAt = 0L
    private var lastFallAlert = 0L
    private var lastGyroscopeMagnitude = 0f
    private var lastGyroscopeAt = 0L
    private var proximityNear = false
    private var motionCandidateCount = 0
    private var motionCandidateStart = 0L
    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f
    private var gravityInitialized = false
    private var checkInMs = 5 * 60 * 1000L
    private val handler = Handler(Looper.getMainLooper())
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
        val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
        if (gyroscope != null) {
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME)
        }
        if (proximity != null) {
            sensorManager.registerListener(this, proximity, SensorManager.SENSOR_DELAY_NORMAL)
        }
        getSharedPreferences("ahads", MODE_PRIVATE).edit()
            .putBoolean("accelerometer_available", accelerometer != null)
            .putBoolean("gyroscope_available", gyroscope != null)
            .putBoolean("proximity_available", proximity != null)
            .apply()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALERT -> stopAlert()
            ACTION_ACK_MOTION -> stopMotionAlert()
            ACTION_START_ALERT -> startAlert(intent.getStringExtra("message") ?: "AHADS सुरक्षा अलर्ट। क्या आप सुरक्षित हैं?")
            else -> {
                val saved = getSharedPreferences("ahads", MODE_PRIVATE)
                val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
                // Clear stale timer callbacks before restoring an emergency. Clearing
                // callbacks after startAlert() would cancel its vibration watchdog.
                handler.removeCallbacksAndMessages(null)
                val emergencyWasActive = saved.getBoolean("alert_active", false)
                // A persisted emergency must resume even if monitoring was switched off.
                // Otherwise a null-intent service restart could immediately stop the alert.
                if (intent == null &&
                    !prefs.getBoolean("auto_monitor_enabled", false) &&
                    !emergencyWasActive) {
                    stopSelfResult(startId)
                    return START_NOT_STICKY
                }
                val continuous = intent?.getBooleanExtra("continuous_protection", false)
                    ?: prefs.getBoolean("continuous_protection", false)
                if (emergencyWasActive) {
                    startAlert(saved.getString("alert_message", "AHADS आपातकालीन अलर्ट।") ?: "AHADS आपातकालीन अलर्ट।")
                }
                if (continuous) {
                    // Continuous protection has no countdown and no timer-expiry alert.
                    prefs.edit().putBoolean("continuous_protection", true)
                        .putLong("checkin_deadline", 0L).apply()
                } else {
                    val mins = intent?.getIntExtra("minutes", 5)?.coerceAtLeast(5)
                        ?: prefs.getInt("checkin_minutes", 5).coerceAtLeast(5)
                    checkInMs = mins * 60_000L
                    val now = System.currentTimeMillis()
                    val savedDeadline = prefs.getLong("checkin_deadline", 0L)
                    val resumeExisting = intent == null ||
                        intent.getBooleanExtra("resume_existing", false)
                    val deadline = if (resumeExisting && savedDeadline > 0L) savedDeadline else now + checkInMs
                    prefs.edit().putLong("checkin_deadline", deadline).apply()
                    val remaining = (deadline - now).coerceAtLeast(0L)
                    // Timer is a visual check-in countdown only.
                    // Expiry records completion silently: no vibration, siren,
                    // emergency screen, or contact notification.
                    handler.postDelayed({
                        prefs.edit()
                            .putLong("last_checkin_expired", System.currentTimeMillis())
                            .putLong("last_checkin_reminder_deadline", deadline)
                            .putString("last_checkin_status", "Check-in timer completed; no emergency declared")
                            .apply()
                    }, remaining)
                }
            }
        }
        return START_STICKY
    }
    override fun onSensorChanged(event: SensorEvent) {
        val now = System.currentTimeMillis()
        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                lastGyroscopeMagnitude = sqrt(
                    event.values[0] * event.values[0] +
                    event.values[1] * event.values[1] +
                    event.values[2] * event.values[2]
                )
                lastGyroscopeAt = now
                return
            }
            Sensor.TYPE_PROXIMITY -> {
                proximityNear = event.values[0] < event.sensor.maximumRange
                getSharedPreferences("ahads", MODE_PRIVATE).edit()
                    .putBoolean("proximity_near", proximityNear)
                    .putLong("last_proximity_signal", now)
                    .apply()
                return
            }
            Sensor.TYPE_ACCELEROMETER -> Unit
            else -> return
        }

        // Remove gravity first. The old code tested total acceleration (>25 or <2),
        // but a stationary phone normally reads about 9.8 m/s², so ordinary motion
        // was almost never recorded.
        val alpha = 0.8f
        if (!gravityInitialized) {
            gravityX = event.values[0]
            gravityY = event.values[1]
            gravityZ = event.values[2]
            gravityInitialized = true
            return
        }
        gravityX = alpha * gravityX + (1f - alpha) * event.values[0]
        gravityY = alpha * gravityY + (1f - alpha) * event.values[1]
        gravityZ = alpha * gravityZ + (1f - alpha) * event.values[2]

        val linearX = event.values[0] - gravityX
        val linearY = event.values[1] - gravityY
        val linearZ = event.values[2] - gravityZ
        val movement = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ)

        // Possible fall-like pattern: brief low-g interval followed by a strong impact.
        // This is only an after-event heuristic and may false-trigger during sports or drops.
        val rawMagnitude = sqrt(
            event.values[0] * event.values[0] +
            event.values[1] * event.values[1] +
            event.values[2] * event.values[2]
        )
        if (rawMagnitude < 2.5f) freeFallAt = now
        val fallLike = freeFallAt > 0L &&
            now - freeFallAt in 80L..2_500L &&
            rawMagnitude > 25f
        // Multi-sensor corroboration: accelerometer fall/impact sequence plus
        // a recent gyroscope rotation signal. Proximity is recorded as context only;
        // it is not treated as evidence of danger and never suppresses SOS.
        val recentRotation = lastGyroscopeAt > 0L &&
            now - lastGyroscopeAt <= 1_200L &&
            lastGyroscopeMagnitude >= 2.5f
        val gyroscopeUnavailable = !getSharedPreferences("ahads", MODE_PRIVATE)
            .getBoolean("gyroscope_available", false)
        // If this phone has no gyroscope, allow the accelerometer fall sequence alone.
        if (fallLike && (recentRotation || gyroscopeUnavailable) && now - lastFallAlert >= 60_000L) {
            lastFallAlert = now
            freeFallAt = 0L
            val pocketContext = if (proximityNear) "निकटता सेंसर ने फोन के पास वस्तु दर्ज की" else "निकटता सेंसर ने पास वस्तु दर्ज नहीं की"
            val message = "संभावित गिरावट/झटके का संकेत: accelerometer और gyroscope दोनों से संकेत मिले। $pocketContext। क्या आप सुरक्षित हैं?"
            getSharedPreferences("ahads", MODE_PRIVATE).edit()
                .putLong("last_motion_signal", now)
                .putString("last_motion_label", "दो सेंसर से संभावित गिरावट-जैसा संकेत; उपयोगकर्ता पुष्टि आवश्यक")
                .putFloat("last_motion_magnitude", rawMagnitude)
                .putLong("last_risk_assessment_time", now)
                .putString("last_risk_assessment", "POSSIBLE FALL • पुष्टि आवश्यक")
                .putString("last_risk_reasons", "Accelerometer low-g/impact sequence; recent gyroscope rotation; $pocketContext")
                .putString("last_sensor_assessment", "POSSIBLE_FALL")
                .apply()
            showMotionAlert(message, true)
            return
        }
        if (freeFallAt > 0L && now - freeFallAt > 3_000L) freeFallAt = 0L

        // Require repeated readings to reject sensor noise. Timer expiry is separate.
        if (movement >= MOTION_THRESHOLD) {
            if (motionCandidateStart == 0L || now - motionCandidateStart > 900L) {
                motionCandidateStart = now
                motionCandidateCount = 1
            } else {
                motionCandidateCount++
            }
        } else if (now - motionCandidateStart > 900L) {
            motionCandidateStart = 0L
            motionCandidateCount = 0
        }
        // Normal movement is not an emergency and never sends an automatic SMS.
        if (motionCandidateCount >= 3 && now - lastMotion >= 5_000L) {
            lastMotion = now
            motionCandidateStart = 0L
            motionCandidateCount = 0
            val label = if (movement >= 6f) "तेज/झटकेदार हलचल पहचानी गई"
                        else "मोबाइल की हलचल पहचानी गई"
            getSharedPreferences("ahads", MODE_PRIVATE).edit()
                .putLong("last_motion_signal", now)
                .putString("last_motion_label", label)
                .putFloat("last_motion_magnitude", movement)
                .apply()

            // Give a short haptic + visible movement notice after confirmed movement.
            // This is a movement notification only: no siren, no emergency screen,
            // and no automatic SMS/contact dispatch. Cooldown avoids buzzing continuously
            // while the user is walking or carrying the phone.
            if (now - lastMotionAlert >= 15_000L) {
                lastMotionAlert = now
                showMotionAlert(label, false)
            }
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun showMotionAlert(label: String, repeatUntilSeen: Boolean) {
        val openIntent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val openPending = PendingIntent.getActivity(this, 36, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val ackIntent = Intent(this, SensorMonitorService::class.java).setAction(ACTION_ACK_MOTION)
        val ackPending = PendingIntent.getService(this, 38, ackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = NotificationCompat.Builder(this, "ahads_motion")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(if (repeatUntilSeen) "AHADS 6.33 • संभावित गिरावट अलर्ट" else "AHADS 6.33 • हलचल की सूचना")
            .setContentText("$label। अलर्ट स्वीकार करने के लिए ‘देख लिया’ दबाएँ।")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$label। यह सेंसर संकेत है, खतरे का निश्चित प्रमाण नहीं।"))
            .setContentIntent(openPending).setAutoCancel(!repeatUntilSeen)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
        if (repeatUntilSeen) {
            builder.setOngoing(true).addAction(android.R.drawable.ic_menu_view, "देख लिया / कंपन बंद करें", ackPending)
            try {
                vibrator?.cancel()
                if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 300), 0))
                else { @Suppress("DEPRECATION") vibrator?.vibrate(longArrayOf(0, 700, 300), 0) }
            } catch (_: Exception) { }
        } else {
            try {
                if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE))
                else { @Suppress("DEPRECATION") vibrator?.vibrate(450) }
            } catch (_: Exception) { }
        }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(36, builder.build())
    }

    private fun stopMotionAlert() {
        try { vibrator?.cancel() } catch (_: Exception) { }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(36)
        getSharedPreferences("ahads", MODE_PRIVATE).edit()
            .putLong("motion_alert_acknowledged_at", System.currentTimeMillis())
            .putString("last_motion_alert_status", "User acknowledged motion alert").apply()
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
    // A missed check-in is a reminder, not proof of an emergency.
    // Do not open the emergency screen, start a siren, or contact anyone here.
    // A missed check-in is a reminder only, never an automatic emergency.
    private fun issueCheckInReminder() {
        val now = System.currentTimeMillis()
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
        val deadline = prefs.getLong("checkin_deadline", 0L)
        if (deadline > 0L && prefs.getLong("last_checkin_reminder_deadline", 0L) == deadline) return
        prefs.edit().putLong("last_checkin_expired", now)
            .putLong("last_checkin_reminder_deadline", deadline)
            .putString("last_checkin_status", "Check-in reminder shown; no emergency declared").apply()
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pending = PendingIntent.getActivity(this, 37, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(37, NotificationCompat.Builder(this, "ahads_alerts")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("AHADS 6.33 • Check-in Reminder")
            .setContentText("Check-in का समय पूरा हुआ। कृपया अपनी स्थिति अपडेट करें।")
            .setContentIntent(pending).setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT).build())
    }
    private fun issueAlert(message: String) {
        val now = System.currentTimeMillis()
        if (now - lastAlert < 20_000L) return
        lastAlert = now
        // A timer expiry or sensor/beacon signal must not unexpectedly open the SMS app.
        // Contact messaging remains an explicit user action from AlertActivity.
        getSharedPreferences("ahads", MODE_PRIVATE).edit()
            .putLong("last_alert_time", now)
            .putString("last_alert_reason", message)
            .putString("dispatch_status", "Alert shown; contact message requires user action")
            .apply()
        startAlert(message)
        val i = Intent(this, AlertActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("message", message)
        val pi = PendingIntent.getActivity(this, 34, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(34, NotificationCompat.Builder(this, "ahads_alerts").setSmallIcon(android.R.drawable.ic_dialog_alert).setContentTitle("AHADS 6.33 • सुरक्षा अलर्ट").setContentText(message).setContentIntent(pi).setOngoing(true).setPriority(NotificationCompat.PRIORITY_MAX).build())
        try { startActivity(i) } catch (_: Exception) { }
    }
    private val vibrationWatchdog = object : Runnable {
        override fun run() {
            if (!alertActive) return
            startEmergencyVibration()
            handler.postDelayed(this, 6_000L)
        }
    }

    private fun startEmergencyVibration() {
        try {
            val pattern = longArrayOf(0, 700, 300)
            vibrator?.cancel()
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) { }
    }

    private fun startAlert(message: String) {
        if (alertActive) {
            startEmergencyVibration()
            handler.removeCallbacks(vibrationWatchdog)
            handler.postDelayed(vibrationWatchdog, 6_000L)
            return
        }
        alertActive = true
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
        val old = prefs.getString("alert_history", "") ?: ""
        prefs.edit().putBoolean("alert_active", true).putString("alert_message", message)
            .putString("alert_history", ("${System.currentTimeMillis()} | $message\\n" + old).take(8000)).apply()
        startEmergencyVibration()
        handler.removeCallbacks(vibrationWatchdog)
        handler.postDelayed(vibrationWatchdog, 6_000L)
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
        handler.removeCallbacks(vibrationWatchdog)
        getSharedPreferences("ahads", MODE_PRIVATE).edit()
            .putBoolean("alert_active", false).remove("alert_message")
            .putString("last_checkin_status", "User acknowledged alert").apply()
        try { vibrator?.cancel() } catch (_: Exception) { }
        try { siren?.stop() } catch (_: Exception) { }
        siren = null
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).apply {
            cancel(34)
            cancel(37)
        }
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
            val motionChannel = NotificationChannel("ahads_motion", "AHADS movement alerts", NotificationManager.IMPORTANCE_HIGH)
            motionChannel.enableVibration(true)
            motionChannel.vibrationPattern = longArrayOf(0, 450, 150, 250)
            nm.createNotificationChannel(motionChannel)
        }
    }
    override fun onDestroy() {
        // Do not clear the persisted emergency state here. Android may recreate a
        // killed foreground service; onStartCommand() must be able to resume the
        // vibration and siren while the alert is still awaiting user acknowledgement.
        handler.removeCallbacksAndMessages(null)
        try { siren?.stop() } catch (_: Exception) { }
        siren = null
        sensorManager.unregisterListener(this)
        super.onDestroy()
    }
}