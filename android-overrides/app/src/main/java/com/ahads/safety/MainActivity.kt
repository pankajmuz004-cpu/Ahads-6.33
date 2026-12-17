package com.ahads.safety
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
class MainActivity:Activity(){
 private lateinit var status:TextView;private lateinit var contact:EditText;private lateinit var mins:EditText
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val p=getSharedPreferences("ahads",MODE_PRIVATE)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,36,28,24);setBackgroundColor(0xFFF5F8FC.toInt())}
  root.addView(TextView(this).apply{text="AHADS 6.33\nAUTO SENSOR MODE";textSize=25f;gravity=Gravity.CENTER;setTextColor(0xFF12345A.toInt());setPadding(0,0,0,18)})
  root.addView(TextView(this).apply{text="व्यक्तिगत सुरक्षा सहायता • प्रायोगिक संस्करण";textSize=15f;gravity=Gravity.CENTER;setPadding(0,0,0,18)})
  status=TextView(this).apply{text="स्थिति: बंद";textSize=18f;setPadding(12,18,12,18);setTextColor(0xFF1B5E20.toInt())};root.addView(status)
  contact=EditText(this).apply{hint="आपातकालीन संपर्क नंबर (भारत)";inputType=3;setText(p.getString("contact","")?:"")};root.addView(contact)
  mins=EditText(this).apply{hint="Safety Check-in मिनट (न्यूनतम 5)";inputType=2;setText("5")};root.addView(mins)
  root.addView(Button(this).apply{text="सेटिंग सेव करें";setOnClickListener{p.edit().putString("contact",contact.text.toString().trim()).apply();toast("सेटिंग सेव हुई")}})
  root.addView(Button(this).apply{text="AUTO SENSOR ACTIVATE";setOnClickListener{saveAndStart()}})
  root.addView(Button(this).apply{text="सुरक्षा अलर्ट टेस्ट";setOnClickListener{startActivity(Intent(this@MainActivity,AlertActivity::class.java))}})
  root.addView(Button(this).apply{text="112 डायलर खोलें";setOnClickListener{startActivity(Intent(Intent.ACTION_DIAL,Uri.parse("tel:112")))}})
  root.addView(Button(this).apply{text="इमरजेंसी संदेश तैयार करें";setOnClickListener{val n=p.getString("contact","")?:"";if(n.isBlank())toast("पहले संपर्क नंबर सेव करें")else{val i=Intent(Intent.ACTION_SENDTO,Uri.parse("smsto:"+n));i.putExtra("sms_body","मुझे सहायता की आवश्यकता हो सकती है। कृपया मुझसे संपर्क करें।");startActivity(i)}}})
  root.addView(Button(this).apply{text="AUTO SENSOR बंद करें";setOnClickListener{p.edit().putBoolean("auto_monitor_enabled",false).apply();stopService(Intent(this@MainActivity,SensorMonitorService::class.java));status.text="स्थिति: बंद"}})
  root.addView(TextView(this).apply{text="प्रायोगिक गिरावट अलर्ट: कम-गुरुत्वाकर्षण के बाद तेज झटके का क्रम मिलने पर चेतावनी। लोकेशन अनुमति मिलने पर अलर्ट में अंतिम ज्ञात लोकेशन दिखाई जा सकती है। खेल, कूद या फोन गिरने से गलत अलर्ट संभव है। यह हमला/खतरा पहले से नहीं पहचानता और 112 कॉल/SMS अपने आप नहीं करता।";textSize=13f;setPadding(4,20,4,8)})
  setContentView(ScrollView(this).apply{addView(root)});requestRuntimePermissions()
 }
 private fun saveAndStart(){val p=getSharedPreferences("ahads",MODE_PRIVATE);p.edit().putString("contact",contact.text.toString().trim()).apply();val m=mins.text.toString().toIntOrNull()?:5
  if(m<5){toast("न्यूनतम समय 5 मिनट है");return};p.edit().putInt("checkin_minutes",m).putBoolean("auto_monitor_enabled",true).apply()
  val missing=mutableListOf<String>()
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)missing.add(Manifest.permission.POST_NOTIFICATIONS)
  if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED&&checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){missing.add(Manifest.permission.ACCESS_COARSE_LOCATION);missing.add(Manifest.permission.ACCESS_FINE_LOCATION)}
  if(Build.VERSION.SDK_INT>=31){if(checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)!=PackageManager.PERMISSION_GRANTED)missing.add(Manifest.permission.BLUETOOTH_SCAN);if(checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)missing.add(Manifest.permission.BLUETOOTH_CONNECT)}
  if(missing.isNotEmpty()){requestPermissions(missing.distinct().toTypedArray(),22);return};startMonitoring(m)
 }
 private fun startMonitoring(m:Int){try{val i=Intent(this,SensorMonitorService::class.java).putExtra("minutes",m);if(Build.VERSION.SDK_INT>=26)startForegroundService(i)else startService(i);status.text="स्थिति: AUTO SENSOR चालू • "+m+" मिनट check-in";toast("मॉनिटरिंग शुरू हुई; नोटिफिकेशन चालू रखें")}catch(e:Exception){toast("शुरू नहीं हो सका: "+e.message)}}
 private fun requestRuntimePermissions(){val n=mutableListOf<String>();if(Build.VERSION.SDK_INT>=31){if(checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)!=PackageManager.PERMISSION_GRANTED)n.add(Manifest.permission.BLUETOOTH_SCAN);if(checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)n.add(Manifest.permission.BLUETOOTH_CONNECT)};if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)n.add(Manifest.permission.POST_NOTIFICATIONS);if(n.isNotEmpty())requestPermissions(n.toTypedArray(),21)else resumeMonitoringIfPreviouslyEnabled()}
 override fun onRequestPermissionsResult(r:Int,permissions:Array<out String>,grants:IntArray){super.onRequestPermissionsResult(r,permissions,grants);if(r==21||r==22){val p=getSharedPreferences("ahads",MODE_PRIVATE);if(r==22){if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED&&checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)toast("लोकेशन अनुमति नहीं मिली; सेंसर मॉनिटरिंग बिना लोकेशन के चालू रहेगी।");startMonitoring(p.getInt("checkin_minutes",5).coerceAtLeast(5))}else resumeMonitoringIfPreviouslyEnabled()}}
 private fun resumeMonitoringIfPreviouslyEnabled(){val p=getSharedPreferences("ahads",MODE_PRIVATE);if(!p.getBoolean("auto_monitor_enabled",false))return;val m=p.getInt("checkin_minutes",5).coerceAtLeast(5);try{val i=Intent(this,SensorMonitorService::class.java).putExtra("minutes",m);if(Build.VERSION.SDK_INT>=26)startForegroundService(i)else startService(i);status.text="स्थिति: AUTO SENSOR चालू • "+m+" मिनट check-in"}catch(e:Exception){status.text="स्थिति: मॉनिटरिंग शुरू नहीं हुई";toast("मॉनिटरिंग शुरू नहीं हो सकी: "+e.message)}}
 private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
}