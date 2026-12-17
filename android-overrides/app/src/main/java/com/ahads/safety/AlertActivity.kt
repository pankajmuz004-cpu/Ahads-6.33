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
        box.addView(Button(this).apply { text = "आपातकालीन संपर्क को संदेश"; setOnClickListener { val n = getSharedPreferences("ahads", MODE_PRIVATE).getString("contact", "") ?: ""; if (n.isBlank()) Toast.makeText(this@AlertActivity,"पहले संपर्क नंबर सेव करें",Toast.LENGTH_LONG).show() else { val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$n")); i.putExtra("sms_body", "AHADS सुरक्षा अलर्ट: मुझे सहायता की आवश्यकता है। कृपया मुझसे संपर्क करें।"); startActivity(i) } } })
        box.addView(Button(this).apply { text = "आपातकालीन इतिहास देखें"; setOnClickListener { startActivity(Intent(this@AlertActivity, HistoryActivity::class.java)) } })
        setContentView(box)
    }
}