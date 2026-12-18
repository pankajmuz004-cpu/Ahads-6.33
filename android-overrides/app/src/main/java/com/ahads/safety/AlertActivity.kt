package com.ahads.safety

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class AlertActivity : Activity() {
    private fun stopAlert() {
        startService(Intent(this, SensorMonitorService::class.java).setAction(SensorMonitorService.ACTION_STOP_ALERT))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val msg = intent.getStringExtra("message") ?: "AHADS सुरक्षा अलर्ट। क्या आप सुरक्षित हैं?"
        startService(Intent(this, SensorMonitorService::class.java).setAction(SensorMonitorService.ACTION_START_ALERT).putExtra("message", msg))
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(28,28,28,28) }
        box.addView(TextView(this).apply { text = "AHADS 6.33\nआपातकालीन सुरक्षा अलर्ट"; textSize = 25f; gravity = Gravity.CENTER; setPadding(0,0,0,20) })
        box.addView(TextView(this).apply { text = msg + "\n\nसायरन और कंपन बंद करने के लिए STOP दबाएँ।"; textSize = 19f; gravity = Gravity.CENTER; setPadding(0,0,0,24) })
        box.addView(Button(this).apply { text = "STOP • अलर्ट बंद करें"; setOnClickListener { stopAlert(); val m = getSharedPreferences("ahads", MODE_PRIVATE).getInt("checkin_minutes", 5); startService(Intent(this@AlertActivity, SensorMonitorService::class.java).putExtra("minutes", m)); finish() } })
        box.addView(Button(this).apply { text = "हाँ, मैं सुरक्षित हूँ"; setOnClickListener { stopAlert(); val m = getSharedPreferences("ahads", MODE_PRIVATE).getInt("checkin_minutes", 5); startService(Intent(this@AlertActivity, SensorMonitorService::class.java).putExtra("minutes", m)); finish() } })
        box.addView(Button(this).apply { text = "मुझे सहायता चाहिए • 112 डायलर"; setOnClickListener { stopAlert(); startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) } })
        box.addView(Button(this).apply { text = "सभी Emergency Contacts को SOS + Location भेजें"; setOnClickListener { Toast.makeText(this@AlertActivity, "नई GPS लोकेशन प्राप्त करने का प्रयास हो रहा है…", Toast.LENGTH_LONG).show(); EmergencyDispatcher.sendWithFreshLocation(this@AlertActivity, msg) { result -> Toast.makeText(this@AlertActivity, result, Toast.LENGTH_LONG).show() } } })
        box.addView(Button(this).apply { text = "आपातकालीन इतिहास देखें"; setOnClickListener { startActivity(Intent(this@AlertActivity, HistoryActivity::class.java)) } })
        setContentView(box)
    }
}