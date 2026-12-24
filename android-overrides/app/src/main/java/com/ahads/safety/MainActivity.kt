package com.ahads.safety

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.provider.ContactsContract
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    companion object { private const val REQUEST_PICK_CONTACT = 7306 }
    private lateinit var status: TextView
    private lateinit var countdown: TextView
    private lateinit var motionStatus: TextView
    private lateinit var contact: EditText
    private lateinit var savedContactsView: TextView
    private lateinit var contactNameInput: EditText
    private lateinit var contactNumberInput: EditText
    private lateinit var ownerMobileInput: EditText
    private lateinit var contactListContainer: LinearLayout
    private lateinit var mins: EditText
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable { override fun run() { updateCountdown(); handler.postDelayed(this, 1000) } }

    private val navy = Color.rgb(5, 25, 75)
    private val blue = Color.rgb(10, 75, 160)
    private val gold = Color.rgb(255, 205, 35)
    private val ink = Color.rgb(12, 30, 62)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(4, 20, 60)
        window.navigationBarColor = Color.rgb(4, 20, 60)
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(24))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(3, 17, 57), Color.rgb(7, 63, 139), Color.rgb(2, 27, 83)))
        }

        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, dp(10)) }
        val shield = TextView(this).apply {
            text = "⬡\n✓"; textSize = 27f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(intArrayOf(Color.rgb(20, 100, 205), Color.rgb(3, 37, 105)), dp(22), gold, dp(2))
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72)).apply { rightMargin = dp(12) }
        }
        header.addView(shield)
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("AHADS 6.33", 29f, Color.WHITE, true, Gravity.START))
        brand.addView(label("HUMAN LIFE ANTI DEFENCE SYSTEM", 10f, Color.rgb(220, 233, 255), true, Gravity.START))
        brand.addView(label("Life Decision Intelligence", 14f, gold, true, Gravity.START))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = "⚙"; textSize = 28f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = rounded(intArrayOf(Color.rgb(16, 79, 160), Color.rgb(4, 40, 103)), dp(40), Color.rgb(95, 170, 255), dp(1))
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        })
        root.addView(header)
        root.addView(label("सुरक्षित जीवन  •  सतर्क निर्णय  •  बेहतर भविष्य", 16f, Color.WHITE, true, Gravity.CENTER))
        root.addView(label("आपकी सुरक्षा, हमारी प्राथमिकता", 13f, gold, true, Gravity.CENTER))
        space(root, 14)

        val statusCard = panel()
        status = label("स्थिति: बंद", 14f, Color.WHITE, true, Gravity.CENTER)
        statusCard.addView(status)
        root.addView(statusCard)
        space(root, 12)

        val timerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(14), dp(16), dp(14), dp(16))
            background = rounded(intArrayOf(Color.rgb(235, 255, 240), Color.rgb(205, 248, 220)), dp(26), Color.rgb(55, 225, 100), dp(3))
        }
        timerCard.addView(label("🛡  SAFETY CHECK-IN TIMER", 17f, Color.rgb(8, 65, 35), true, Gravity.CENTER))
        countdown = label("--:--", 48f, Color.rgb(0, 105, 45), true, Gravity.CENTER)
        countdown.setPadding(0, dp(4), 0, dp(4))
        timerCard.addView(countdown)
        timerCard.addView(label("कम से कम 5 मिनट • समय पूरा होने पर केवल Reminder; SOS से Emergency Alert", 12f, Color.rgb(20, 75, 45), true, Gravity.CENTER))
        root.addView(timerCard)
        space(root, 10)
        root.addView(actionButton("▶  AUTO SENSOR START करें", intArrayOf(Color.rgb(20, 160, 95), Color.rgb(5, 105, 65)), Color.WHITE) {
            saveAndStart()
        }, LinearLayout.LayoutParams(-1, dp(54)))
        space(root, 12)

        motionStatus = label("अंतिम हलचल संकेत: अभी कोई संकेत दर्ज नहीं", 12f, Color.WHITE, false, Gravity.CENTER)
        motionStatus.setPadding(dp(8), dp(8), dp(8), dp(8))
        root.addView(motionStatus)

        val riskCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(intArrayOf(Color.rgb(255, 255, 255), Color.rgb(225, 237, 255)), dp(18), gold, dp(2))
        }
        riskCard.addView(label("🧠  INTELLIGENT RISK ASSESSMENT", 15f, ink, true, Gravity.CENTER))
        riskCard.addView(label("अपने हालात बताएँ। AHADS उपलब्ध संकेतों के साथ जोखिम का कारण समझाएगा।", 12f, ink, false, Gravity.CENTER))
        riskCard.addView(actionButton("अभी अपनी सुरक्षा जाँचें", intArrayOf(Color.rgb(20, 115, 220), Color.rgb(5, 55, 140)), Color.WHITE) {
            assessMySafety()
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        root.addView(riskCard)
        space(root, 10)

        val primaryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val safe = actionButton("✓  SAFE\nमैं सुरक्षित हूँ", intArrayOf(Color.rgb(105, 235, 20), Color.rgb(0, 155, 40)), Color.WHITE) { confirmSafeCheckIn() }
        val help = actionButton("⚠  NEED HELP\nमुझे मदद चाहिए", intArrayOf(Color.rgb(255, 190, 0), Color.rgb(235, 95, 0)), Color.WHITE) { requestHelp() }
        primaryRow.addView(safe, LinearLayout.LayoutParams(0, dp(88), 1f).apply { rightMargin = dp(6) })
        primaryRow.addView(help, LinearLayout.LayoutParams(0, dp(88), 1f).apply { leftMargin = dp(6) })
        root.addView(primaryRow)
        space(root, 10)

        root.addView(actionButton("☎  EMERGENCY SOS  •  INDIA 112", intArrayOf(Color.rgb(255, 70, 55), Color.rgb(185, 0, 15)), Color.WHITE) {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
        }, LinearLayout.LayoutParams(-1, dp(76)))
        space(root, 14)

        root.addView(label("SAFETY TOOLS", 14f, gold, true, Gravity.CENTER))
        space(root, 8)
        val grid1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        grid1.addView(featureTile("📍", "GPS Location", "मेरी लोकेशन") { openLocationSettings() }, LinearLayout.LayoutParams(0, dp(100), 1f).apply { rightMargin = dp(5) })
        grid1.addView(featureTile("👥", "Emergency Contacts", "संपर्क सूची") { showContactPicker() }, LinearLayout.LayoutParams(0, dp(100), 1f).apply { leftMargin = dp(5) })
        root.addView(grid1)
        space(root, 8)
        val grid2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        grid2.addView(featureTile("〰", "Motion Sensor", "गतिविधि संकेत") { toast("Motion status ऊपर दिख रहा है। सामान्य हलचल Emergency का प्रमाण नहीं है।") }, LinearLayout.LayoutParams(0, dp(100), 1f).apply { rightMargin = dp(5) })
        grid2.addView(featureTile("▤", "Event History", "घटना इतिहास") { startActivity(Intent(this@MainActivity, HistoryActivity::class.java)) }, LinearLayout.LayoutParams(0, dp(100), 1f).apply { leftMargin = dp(5) })
        root.addView(grid2)
        space(root, 8)
        val grid3 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        grid3.addView(featureTile("⚙", "Settings", "सेटिंग") { mins.requestFocus(); toast("नीचे Check-in समय और Contacts सेट करें") }, LinearLayout.LayoutParams(0, dp(92), 1f).apply { rightMargin = dp(5) })
        grid3.addView(featureTile("ⓘ", "About AHADS", "ऐप के बारे में") { showAbout() }, LinearLayout.LayoutParams(0, dp(92), 1f).apply { leftMargin = dp(5) })
        root.addView(grid3)
        space(root, 14)

        val settings = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(intArrayOf(Color.WHITE, Color.rgb(225, 237, 255)), dp(20), Color.rgb(125, 180, 255), dp(1))
        }
        settings.addView(label("आपकी सेटिंग", 17f, ink, true, Gravity.START))
        settings.addView(label("आपका मोबाइल नंबर (SOS संदेश में)", 13f, ink, true, Gravity.START))
        ownerMobileInput = EditText(this).apply {
            hint = "अपना मोबाइल नंबर (+91 सहित)"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            textSize = 14f; setTextColor(ink); setHintTextColor(Color.GRAY)
            setSingleLine(true)
            setText(prefs.getString("owner_mobile", "") ?: "")
            background = rounded(intArrayOf(Color.WHITE, Color.WHITE), dp(12), Color.rgb(190, 205, 225), dp(1))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        settings.addView(ownerMobileInput, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })
        settings.addView(actionButton("अपना मोबाइल नंबर सेव करें", intArrayOf(Color.rgb(30, 120, 190), Color.rgb(5, 65, 130)), Color.WHITE) {
            saveOwnerMobile()
        }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(6) })
        // Backward-compatible storage field: existing comma-separated contacts remain intact.
        contact = EditText(this).apply {
            visibility = View.GONE
            setText(prefs.getString("contact", "") ?: "")
        }
        settings.addView(contact)

        contactNameInput = EditText(this).apply {
            hint = "संपर्क का नाम"
            textSize = 14f; setTextColor(ink); setHintTextColor(Color.GRAY)
            setSingleLine(true)
            background = rounded(intArrayOf(Color.WHITE, Color.WHITE), dp(12), Color.rgb(190, 205, 225), dp(1))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        settings.addView(contactNameInput, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
        contactNumberInput = EditText(this).apply {
            hint = "मोबाइल नंबर (+91 सहित)"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            textSize = 14f; setTextColor(ink); setHintTextColor(Color.GRAY)
            setSingleLine(true)
            background = rounded(intArrayOf(Color.WHITE, Color.WHITE), dp(12), Color.rgb(190, 205, 225), dp(1))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        settings.addView(contactNumberInput, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })
        settings.addView(actionButton("＋ संपर्क नाम और नंबर सेव करें", intArrayOf(Color.rgb(20, 145, 105), Color.rgb(5, 95, 75)), Color.WHITE) {
            addManualEmergencyContact()
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })

        savedContactsView = label("सेव Emergency संपर्क", 13f, ink, true, Gravity.START)
        settings.addView(savedContactsView, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        contactListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }
        settings.addView(contactListContainer, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        refreshSavedContacts()
        settings.addView(actionButton("Emergency संपर्क चुनें / सभी देखें", intArrayOf(Color.rgb(30, 120, 190), Color.rgb(5, 65, 130)), Color.WHITE) {
            showContactPicker()
        }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(8) })
        settings.addView(actionButton("फोन की संपर्क सूची से Emergency Contact जोड़ें", intArrayOf(Color.rgb(20, 145, 105), Color.rgb(5, 95, 75)), Color.WHITE) {
            pickPhoneContact()
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        mins = EditText(this).apply {
            hint = "Check-in मिनट (न्यूनतम 5)"
            inputType = 2
            setText(prefs.getInt("checkin_minutes", 5).toString())
            textSize = 14f; setTextColor(ink); setHintTextColor(Color.GRAY)
            background = rounded(intArrayOf(Color.WHITE, Color.WHITE), dp(12), Color.rgb(190, 205, 225), dp(1))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        settings.addView(mins, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(8) })
        settings.addView(actionButton("सेटिंग सेव करें और सुरक्षा चालू करें", intArrayOf(Color.rgb(20, 115, 220), Color.rgb(5, 55, 140)), Color.WHITE) {
            saveAndStart()
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
        settings.addView(actionButton("∞  लगातार सुरक्षा चालू करें (बिना Check-in टाइमर)", intArrayOf(Color.rgb(20, 145, 105), Color.rgb(5, 95, 75)), Color.WHITE) {
            startContinuousProtection()
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        settings.addView(actionButton("■  Auto Sensor / सुरक्षा बंद करें", intArrayOf(Color.rgb(170, 45, 55), Color.rgb(110, 15, 25)), Color.WHITE) {
            stopMonitoring()
        }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(8) })
        root.addView(settings)
        space(root, 14)

        val disclaimer = label("⚠ यह नियम-आधारित सहायक है। यह खतरे की गारंटी से पहचान नहीं करता। हलचल खतरे का प्रमाण नहीं है। 112 कॉल आप स्वयं करेंगे और SOS संदेश भेजने से पहले जाँचेंगे।", 11f, Color.rgb(35, 48, 75), false, Gravity.CENTER)
        disclaimer.setPadding(dp(12), dp(12), dp(12), dp(12))
        disclaimer.background = rounded(intArrayOf(Color.rgb(255, 239, 177), Color.rgb(255, 220, 115)), dp(16), gold, dp(1))
        root.addView(disclaimer)
        space(root, 10)
        root.addView(label("🛡  AHADS 6.33  —  आपकी सुरक्षा, हमारी प्राथमिकता", 13f, gold, true, Gravity.CENTER))

        setContentView(ScrollView(this).apply { isFillViewport = true; addView(root) })
        requestRuntimePermissions()
    }

    private fun saveOwnerMobile() {
        val number = ownerMobileInput.text.toString().trim().replace(Regex("[^+0-9]"), "")
        val digits = number.filter { it.isDigit() }
        if (digits.length !in 10..15) {
            toast("कृपया अपना सही मोबाइल नंबर लिखें (10 से 15 अंक)।")
            ownerMobileInput.requestFocus()
            return
        }
        getSharedPreferences("ahads", MODE_PRIVATE).edit().putString("owner_mobile", number).apply()
        toast("आपका मोबाइल नंबर सेव हो गया।")
    }

    private fun pickPhoneContact() {
        try {
            val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            startActivityForResult(intent, REQUEST_PICK_CONTACT)
        } catch (_: Exception) {
            toast("फोन की Contacts ऐप उपलब्ध नहीं है। नंबर हाथ से लिखकर सेव करें।")
        }
    }

    @Deprecated("Deprecated by Android; retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK_CONTACT || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        var displayName = ""
        var rawNumber = ""
        try {
            contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    displayName = cursor.getString(0) ?: ""
                    rawNumber = cursor.getString(1) ?: ""
                }
            }
        } catch (e: Exception) {
            toast("चुने गए संपर्क का नंबर पढ़ा नहीं जा सका: " + e.message)
            return
        }
        val number = rawNumber.trim().replace(Regex("[^+0-9]"), "")
        if (!number.matches(Regex("^\\+?[0-9]{10,15}$"))) {
            toast("इस संपर्क में मान्य 10 से 15 अंकों का मोबाइल नंबर नहीं मिला।")
            return
        }
        val existing = parseEmergencyNumbers(contact.text.toString())
        val merged = (existing + number).distinct()
        contact.setText(merged.joinToString(", "))
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
        prefs.edit().putString("contact_name_" + number, displayName.ifBlank { "Emergency Contact" }).apply()
        if (!saveEmergencyContacts(showMessage = false)) return
        val selected = (prefs.getStringSet("selected_contacts", emptySet()) ?: emptySet()).toMutableSet()
        selected.add(number)
        prefs.edit().putStringSet("selected_contacts", selected).apply()
        refreshSavedContacts()
        toast(displayName.ifBlank { "Emergency Contact" } + " का नंबर संपर्क सूची से जोड़ दिया गया।")
    }

    private fun parseEmergencyNumbers(raw: String): List<String> {
        return raw.split(Regex("""[,;\n]+"""))
            .map { it.trim().replace(Regex("""[\s()-]"""), "") }
            .filter { it.matches(Regex("""^\+?[0-9]{10,15}$""")) }
            .distinct()
    }

    private fun saveEmergencyContacts(showMessage: Boolean = true): Boolean {
        val raw = contact.text.toString()
        val entries = raw.split(Regex("""[,;\n]+""")).map { it.trim() }.filter { it.isNotEmpty() }
        val numbers = parseEmergencyNumbers(raw)
        if (entries.isNotEmpty() && numbers.isEmpty()) {
            toast("मोबाइल नंबर सही नहीं है। 10 से 15 अंक लिखें।")
            contact.requestFocus()
            return false
        }
        val canonical = numbers.joinToString(", ")
        contact.setText(canonical)
        val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
        val oldSelected = prefs.getStringSet("selected_contacts", emptySet()) ?: emptySet()
        val retained = oldSelected.intersect(numbers.toSet())
        val newlyAdded = numbers.toSet() - parseEmergencyNumbers(prefs.getString("contact", "") ?: "").toSet()
        val selected = if (oldSelected.isEmpty()) numbers.toSet() else retained + newlyAdded
        prefs.edit().putString("contact", canonical)
            .putStringSet("selected_contacts", selected)
            .apply()
        refreshSavedContacts()
        if (showMessage) {
            if (numbers.isEmpty()) toast("Emergency नंबर अभी नहीं जोड़ा गया।")
            else toast("\${numbers.size} Emergency नंबर सेव हुए।")
        }
        return true
    }

    private fun showContactPicker() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        // Merge numbers currently typed by the user with the previously saved list.
        // This prevents newly entered numbers being hidden by an older saved list.
        val savedNumbers = parseEmergencyNumbers(p.getString("contact", "") ?: "")
        val typedNumbers = parseEmergencyNumbers(contact.text.toString())
        val numbers = (savedNumbers + typedNumbers).distinct()
        if (numbers.isNotEmpty()) {
            val canonical = numbers.joinToString(", ")
            val previousSelection = p.getStringSet("selected_contacts", emptySet()) ?: emptySet()
            val newlyAdded = numbers.toSet() - savedNumbers.toSet()
            val selected = if (previousSelection.isEmpty()) numbers.toSet()
                else previousSelection.intersect(numbers.toSet()) + newlyAdded
            p.edit().putString("contact", canonical)
                .putStringSet("selected_contacts", selected).apply()
            contact.setText(canonical)
            refreshSavedContacts()
        }
        if (numbers.isEmpty()) {
            toast("अभी कोई Emergency नंबर सेव नहीं है। पहले Settings में नंबर लिखकर सेव करें।")
            contact.requestFocus()
            return
        }
        val canonical = numbers.joinToString(", ")
        val oldSelected = p.getStringSet("selected_contacts", emptySet()) ?: emptySet()
        val hasPreviousSelection = oldSelected.any { it in numbers }
        val checked = BooleanArray(numbers.size) { i -> !hasPreviousSelection || numbers[i] in oldSelected }
        val displayItems = numbers.map { number ->
            val person = p.getString("contact_name_" + number, "")?.takeIf { it.isNotBlank() }
            if (person == null) number else "$person — $number"
        }.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle("Emergency Contacts — नंबर चुनें")
            .setMultiChoiceItems(displayItems, checked) { _, which, isChecked -> checked[which] = isChecked }
            .setPositiveButton("चयन सेव करें") { _, _ ->
                val selected = numbers.filterIndexed { i, _ -> checked[i] }.toSet()
                if (selected.isEmpty()) {
                    toast("कम-से-कम एक Emergency नंबर चुनें")
                } else {
                    p.edit().putString("contact", canonical).putStringSet("selected_contacts", selected).apply()
                    contact.setText(canonical)
                    refreshSavedContacts()
                    toast("${selected.size} Emergency संपर्क चुने और सेव हुए")
                }
            }
            .setNeutralButton("सभी चुनें") { _, _ ->
                p.edit().putString("contact", canonical).putStringSet("selected_contacts", numbers.toSet()).apply()
                contact.setText(canonical)
                refreshSavedContacts()
                toast("सभी ${numbers.size} Emergency नंबर चुने और सेव हुए")
            }
            .setNegativeButton("बंद करें", null)
            .show()
    }
    private fun addManualEmergencyContact() {
        val name = contactNameInput.text.toString().trim()
        val raw = contactNumberInput.text.toString().trim()
        val number = raw.replace(Regex("[^+0-9]"), "")
        if (name.isBlank()) { toast("कृपया संपर्क का नाम लिखें।"); contactNameInput.requestFocus(); return }
        if (!number.matches(Regex("^\\+?[0-9]{10,15}$"))) {
            toast("मान्य मोबाइल नंबर लिखें (10 से 15 अंक)।"); contactNumberInput.requestFocus(); return
        }
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        val all = (parseEmergencyNumbers(contact.text.toString()) + number).distinct()
        contact.setText(all.joinToString(", "))
        p.edit().putString("contact_name_" + number, name).apply()
        if (!saveEmergencyContacts(showMessage = false)) return
        val selected = (p.getStringSet("selected_contacts", emptySet()) ?: emptySet()).toMutableSet()
        selected.add(number)
        p.edit().putStringSet("selected_contacts", selected).apply()
        contactNameInput.text.clear()
        contactNumberInput.text.clear()
        refreshSavedContacts()
        toast("$name का Emergency संपर्क सेव हो गया।")
    }

    private fun editEmergencyContact(number: String) {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        val nameInput = EditText(this).apply {
            setText(p.getString("contact_name_" + number, "") ?: "")
            hint = "संपर्क का नाम"
            setSingleLine(true)
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("संपर्क का नाम बदलें")
            .setMessage(number)
            .setView(nameInput)
            .setPositiveButton("सेव करें") { _, _ ->
                val name = nameInput.text.toString().trim()
                if (name.isBlank()) toast("नाम खाली नहीं हो सकता।")
                else { p.edit().putString("contact_name_" + number, name).apply(); refreshSavedContacts() }
            }
            .setNegativeButton("रद्द करें", null)
            .show()
    }

    private fun deleteEmergencyContact(number: String) {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        val name = p.getString("contact_name_" + number, number) ?: number
        android.app.AlertDialog.Builder(this)
            .setTitle("संपर्क हटाएँ?")
            .setMessage("$name — $number")
            .setPositiveButton("हटाएँ") { _, _ ->
                val remaining = parseEmergencyNumbers(contact.text.toString()).filter { it != number }
                val selected = (p.getStringSet("selected_contacts", emptySet()) ?: emptySet()).filter { it != number }.toSet()
                p.edit().putString("contact", remaining.joinToString(", "))
                    .putStringSet("selected_contacts", selected)
                    .remove("contact_name_" + number).apply()
                contact.setText(remaining.joinToString(", "))
                refreshSavedContacts()
                toast("Emergency संपर्क हटा दिया गया।")
            }
            .setNegativeButton("रद्द करें", null)
            .show()
    }

    private fun refreshSavedContacts() {
        if (!::contactListContainer.isInitialized) return
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        val all = parseEmergencyNumbers(p.getString("contact", "") ?: "")
        val selected = p.getStringSet("selected_contacts", emptySet()) ?: emptySet()
        contactListContainer.removeAllViews()
        if (all.isEmpty()) {
            contactListContainer.addView(label("अभी कोई Emergency संपर्क सेव नहीं है। ऊपर नाम और नंबर लिखकर सेव करें।", 12f, ink, false, Gravity.START))
            return
        }
        all.forEach { number ->
            val person = p.getString("contact_name_" + number, "")?.takeIf { it.isNotBlank() } ?: "नाम नहीं दिया"
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(8))
                background = rounded(intArrayOf(Color.rgb(242, 248, 255), Color.WHITE), dp(12), Color.rgb(190, 205, 225), dp(1))
            }
            card.addView(label((if (number in selected) "✓ " else "○ ") + person, 14f, ink, true, Gravity.START))
            card.addView(label(number, 13f, ink, false, Gravity.START))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(actionButton("नाम बदलें", intArrayOf(Color.rgb(30, 120, 190), Color.rgb(5, 65, 130)), Color.WHITE) {
                editEmergencyContact(number)
            }, LinearLayout.LayoutParams(0, dp(38), 1f).apply { rightMargin = dp(5) })
            actions.addView(actionButton("हटाएँ", intArrayOf(Color.rgb(190, 35, 35), Color.rgb(125, 0, 0)), Color.WHITE) {
                deleteEmergencyContact(number)
            }, LinearLayout.LayoutParams(0, dp(38), 1f).apply { leftMargin = dp(5) })
            card.addView(actions)
            contactListContainer.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
        }
    }

    private fun requestHelp() {
        if (!isLocationEnabled()) {
            toast("Location बंद है। मदद संदेश में लोकेशन जोड़ने के लिए Location चालू करें।")
            openLocationSettings()
            return
        }
        toast("SOS संदेश तैयार किया जा रहा है। भेजने से पहले Messages ऐप में जाँचें।")
        EmergencyDispatcher.sendWithFreshLocation(this, "यूज़र ने Need Help दबाया") { result -> toast(result) }
    }

    private fun assessMySafety() {
        val choices = arrayOf(
            "मैं सुरक्षित हूँ",
            "मुझे स्थिति को लेकर चिंता / असहजता है",
            "मुझे अभी तत्काल खतरा महसूस हो रहा है"
        )
        android.app.AlertDialog.Builder(this)
            .setTitle("अभी आपकी स्थिति क्या है?")
            .setItems(choices) { _, which ->
                val prefs = getSharedPreferences("ahads", MODE_PRIVATE)
                val now = System.currentTimeMillis()
                val lastMotion = prefs.getLong("last_motion_signal", 0L)
                val magnitude = prefs.getFloat("last_motion_magnitude", 0f)
                val recentStrongMotion = lastMotion > 0L && now - lastMotion <= 120_000L && magnitude >= 6f
                val deadline = prefs.getLong("checkin_deadline", 0L)
                val missedCheckIn = deadline > 0L && now >= deadline
                val assessment = when (which) {
                    0 -> "LOW • कम जोखिम"
                    1 -> if (recentStrongMotion || missedCheckIn) "MEDIUM • सावधानी रखें" else "MEDIUM • सावधानी रखें"
                    else -> "CRITICAL • आपने तत्काल खतरा बताया है"
                }
                val reasons = mutableListOf<String>()
                if (which == 0) reasons.add("आपने बताया कि आप सुरक्षित हैं।")
                if (which == 1) reasons.add("आपने चिंता या असहजता बताई है।")
                if (which == 2) reasons.add("आपने स्वयं तत्काल खतरे की सूचना दी है।")
                if (recentStrongMotion) reasons.add("हाल में तेज/झटकेदार मोबाइल हलचल दर्ज हुई; यह अपने-आप खतरे का प्रमाण नहीं है।")
                if (missedCheckIn) reasons.add("Check-in समय पूरा हुआ है; यह अकेले Emergency का प्रमाण नहीं है।")
                if (reasons.size == 1 && which == 1) reasons.add("कोई अतिरिक्त पुष्ट खतरे का संकेत उपलब्ध नहीं है।")
                val result = "$assessment\n\nकारण:\n• " + reasons.joinToString("\n• ") +
                    "\n\nसुझाव: आसपास सुरक्षित सार्वजनिक जगह पर जाएँ और भरोसेमंद व्यक्ति से संपर्क करें। तत्काल खतरा हो तो भारत में 112 पर कॉल करें।"
                prefs.edit().putLong("last_risk_assessment_time", now)
                    .putString("last_risk_assessment", assessment)
                    .putString("last_risk_reasons", reasons.joinToString("; ")).apply()
                android.app.AlertDialog.Builder(this)
                    .setTitle("AHADS सुरक्षा आकलन")
                    .setMessage(result + "\n\nयह सीमित संकेतों पर आधारित सहायता है, प्रमाणित खतरे की पहचान नहीं।")
                    .setPositiveButton(if (which == 2) "112 डायलर खोलें" else "ठीक है") { _, _ ->
                        if (which == 2) startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                    }
                    .setNegativeButton("बंद करें", null)
                    .show()
            }
            .setNegativeButton("रद्द करें", null)
            .show()
    }

    private fun showAbout() {
        android.app.AlertDialog.Builder(this)
            .setTitle("AHADS 6.33")
            .setMessage("Human Life Anti Defence System — Life Decision Intelligence. यह प्रायोगिक, नियम-आधारित सुरक्षा सहायता ऐप है; प्रमाणित सुरक्षा उपकरण नहीं। यह किसी व्यक्ति की नीयत या खतरे की गारंटी से पहचान नहीं करता।")
            .setPositiveButton("ठीक है", null).show()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
    private fun rounded(colors: IntArray, radius: Int, stroke: Int, strokeWidth: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply {
            cornerRadius = radius.toFloat()
            setStroke(strokeWidth, stroke)
        }
    private fun label(textValue: String, size: Float, color: Int, bold: Boolean, gravityValue: Int): TextView =
        TextView(this).apply {
            text = textValue; textSize = size; setTextColor(color); gravity = gravityValue
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    private fun panel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = rounded(intArrayOf(Color.rgb(20, 76, 150), Color.rgb(5, 42, 110)), dp(16), Color.rgb(75, 150, 245), dp(1))
    }
    private fun space(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }
    private fun actionButton(textValue: String, colors: IntArray, textColor: Int, action: () -> Unit): Button =
        Button(this).apply {
            text = textValue; textSize = 15f; setTextColor(textColor); isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(colors, dp(18), Color.argb(150, 255, 255, 255), dp(1))
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnClickListener { action() }
        }
    private fun featureTile(symbol: String, title: String, subtitle: String, action: () -> Unit): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(8))
            background = rounded(intArrayOf(Color.WHITE, Color.rgb(218, 234, 255)), dp(17), Color.rgb(145, 190, 250), dp(1))
            addView(label(symbol, 25f, Color.rgb(0, 100, 210), true, Gravity.CENTER))
            addView(label(title, 12f, ink, true, Gravity.CENTER))
            addView(label(subtitle, 11f, Color.rgb(45, 65, 95), false, Gravity.CENTER))
            setOnClickListener { action() }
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
            val startedAt = p.getLong("monitoring_started_at", 0L)
            val elapsed = if (startedAt > 0L) ((System.currentTimeMillis() - startedAt).coerceAtLeast(0L) / 1000L) else 0L
            val hours = elapsed / 3600L
            val minutes = (elapsed % 3600L) / 60L
            val seconds = elapsed % 60L
            countdown.text = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
            status.text = "स्थिति: CONTINUOUS AUTO SENSOR सक्रिय"
            countdown.setTextColor(0xFF16803C.toInt())
            return
        }
        val deadline = p.getLong("checkin_deadline", 0L)
        if (deadline <= 0L) { countdown.text = "--:--"; status.text = "स्थिति: मॉनिटरिंग चालू"; return }
        val remaining = ((deadline - System.currentTimeMillis()).coerceAtLeast(0L) / 1000L)
        countdown.text = String.format(Locale.US, "%02d:%02d", remaining / 60, remaining % 60)
        status.text = if (remaining > 0) "स्थिति: AUTO SENSOR सक्रिय" else "स्थिति: Check-in Reminder — Emergency घोषित नहीं हुई"
        countdown.setTextColor(if (remaining <= 60) 0xFFB71C1C.toInt() else 0xFF0D47A1.toInt())
    }
    private fun startContinuousProtection() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        if (!saveEmergencyContacts(showMessage = false)) return
        val wasEnabled = p.getBoolean("auto_monitor_enabled", false)
        val startedAt = p.getLong("monitoring_started_at", 0L)
        p.edit().putBoolean("auto_monitor_enabled", true)
            .putBoolean("continuous_protection", true)
            .putLong("monitoring_started_at", if (wasEnabled && startedAt > 0L) startedAt else System.currentTimeMillis())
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

    private fun stopMonitoring() {
        getSharedPreferences("ahads", MODE_PRIVATE).edit()
            .putBoolean("auto_monitor_enabled", false)
            .putBoolean("continuous_protection", false)
            .putLong("checkin_deadline", 0L)
            .remove("monitoring_started_at")
            .apply()
        try {
            stopService(Intent(this, SensorMonitorService::class.java))
            status.text = "स्थिति: बंद"
            countdown.text = "--:--"
            motionStatus.text = "Auto Sensor बंद है"
            toast("AHADS monitoring बंद कर दी गई।")
        } catch (e: Exception) {
            toast("Monitoring बंद नहीं हो सकी: ${e.message}")
        }
    }

    private fun saveAndStart() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        if (!saveEmergencyContacts(showMessage = false)) return
        val m = mins.text.toString().toIntOrNull() ?: 5
        if (m < 5) { toast("न्यूनतम समय 5 मिनट है"); return }
        val wasEnabled = p.getBoolean("auto_monitor_enabled", false)
        val startedAt = p.getLong("monitoring_started_at", 0L)
        p.edit().putInt("checkin_minutes", m).putBoolean("auto_monitor_enabled", true)
            .putBoolean("continuous_protection", false)
            .putLong("monitoring_started_at", if (wasEnabled && startedAt > 0L) startedAt else System.currentTimeMillis())
            .apply()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 22); return }
        try { val i = Intent(this, SensorMonitorService::class.java).putExtra("minutes", m); if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i); status.text = "स्थिति: AUTO SENSOR सक्रिय"; toast("मॉनिटरिंग शुरू हुई; समय पूरा होने पर केवल Reminder आएगा। Emergency के लिए SOS दबाएँ।") }
        catch (e: Exception) { toast("शुरू नहीं हो सका: ${e.message}") }
    }
    private fun confirmSafeCheckIn() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        if (!p.getBoolean("auto_monitor_enabled", false)) { toast("पहले AUTO SENSOR ACTIVATE करें"); return }
        val minutes = p.getInt("checkin_minutes", 5).coerceAtLeast(5)
        try {
            val i = Intent(this, SensorMonitorService::class.java).putExtra("minutes", minutes)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            toast("आप सुरक्षित हैं — अगला Check-in समय रीसेट हुआ")
            updateCountdown()
        } catch (e: Exception) { toast("Check-in रीसेट नहीं हो सका: ${e.message}") }
    }
    private fun requestRuntimePermissions() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.POST_NOTIFICATIONS)
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (needed.isNotEmpty()) requestPermissions(needed.toTypedArray(), 21) else resumeMonitoringIfPreviouslyEnabled()
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 21 || requestCode == 22) {
            val ok = Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (ok) resumeMonitoringIfPreviouslyEnabled() else toast("मॉनिटरिंग के लिए Notifications अनुमति जरूरी है")
        }
    }
    private fun resumeMonitoringIfPreviouslyEnabled() {
        val p = getSharedPreferences("ahads", MODE_PRIVATE)
        if (!p.getBoolean("auto_monitor_enabled", false)) return
        val m = p.getInt("checkin_minutes", 5).coerceAtLeast(5)
        try {
            val i = Intent(this, SensorMonitorService::class.java).putExtra("minutes", m).putExtra("resume_existing", true).putExtra("continuous_protection", p.getBoolean("continuous_protection", false))
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            status.text = "स्थिति: AUTO SENSOR सक्रिय"; updateCountdown()
        } catch (e: Exception) { status.text = "स्थिति: मॉनिटरिंग शुरू नहीं हुई"; toast("मॉनिटरिंग शुरू नहीं हो सकी: ${e.message}") }
    }
    private fun isLocationEnabled(): Boolean {
        return try {
            val lm = getSystemService(LOCATION_SERVICE) as android.location.LocationManager
            if (Build.VERSION.SDK_INT >= 28) lm.isLocationEnabled
            else lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        } catch (_: Exception) { false }
    }
    private fun openLocationSettings() {
        try { startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
        catch (_: Exception) { toast("फोन Settings में Location चालू करें") }
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}