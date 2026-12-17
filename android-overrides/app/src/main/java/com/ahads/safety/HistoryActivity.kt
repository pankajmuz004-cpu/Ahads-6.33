package com.ahads.safety

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : Activity() {
    private lateinit var list: LinearLayout
    private var clearArmed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        root.addView(TextView(this).apply {
            text = "AHADS 6.33\nआपातकालीन घटना इतिहास"
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        })
        root.addView(TextView(this).apply {
            text = "यह रिकॉर्ड इसी फोन में सेव होता है। इसमें अलर्ट का समय और कारण दिखेगा।"
            textSize = 14f
            setPadding(0, 0, 0, 16)
        })
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(Button(this).apply {
            text = "इतिहास साफ करें (पुष्टि के लिए दोबारा दबाएँ)"
            setOnClickListener {
                if (!clearArmed) {
                    clearArmed = true
                    Toast.makeText(this@HistoryActivity, "इतिहास हटाने के लिए 5 सेकंड के भीतर फिर दबाएँ।", Toast.LENGTH_LONG).show()
                    postDelayed({ clearArmed = false }, 5000)
                } else {
                    getSharedPreferences("ahads", MODE_PRIVATE).edit().remove("alert_history").apply()
                    clearArmed = false
                    renderHistory()
                    Toast.makeText(this@HistoryActivity, "इतिहास साफ किया गया।", Toast.LENGTH_SHORT).show()
                }
            }
        })
        root.addView(Button(this).apply {
            text = "बंद करें"
            setOnClickListener { finish() }
        })
        setContentView(root)
        renderHistory()
    }

    override fun onResume() {
        super.onResume()
        if (::list.isInitialized) renderHistory()
    }

    private fun renderHistory() {
        list.removeAllViews()
        val raw = getSharedPreferences("ahads", MODE_PRIVATE).getString("alert_history", "") ?: ""
        val entries = raw.lineSequence().filter { it.isNotBlank() }.toList()
        if (entries.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "अभी तक कोई आपातकालीन अलर्ट रिकॉर्ड नहीं है।"
                textSize = 18f
                gravity = Gravity.CENTER
                setPadding(12, 40, 12, 40)
            })
            return
        }
        val formatter = SimpleDateFormat("dd-MM-yyyy, hh:mm:ss a", Locale("hi", "IN"))
        entries.forEach { entry ->
            val split = entry.split(" | ", limit = 2)
            val timestamp = split.firstOrNull()?.toLongOrNull()
            val message = split.getOrNull(1) ?: entry
            val date = timestamp?.let { formatter.format(Date(it)) } ?: "समय उपलब्ध नहीं"
            list.addView(TextView(this).apply {
                text = "• $date\n$message"
                textSize = 17f
                setPadding(14, 14, 14, 14)
                setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            })
            list.addView(Space(this).apply { minimumHeight = 10 })
        }
    }
}