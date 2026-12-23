package com.ahads.safety
import android.app.*
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.*
import android.content.*
import android.hardware.*
import android.location.Location
import android.location.LocationManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.*
import androidx.core.app.NotificationCompat
import kotlin.math.sqrt

/** Fall-like pattern heuristic only; cannot predict attacks or prove injury. */
class SensorMonitorService : Service(), SensorEventListener {
 companion object { const val ACTION_START_ALERT="com.ahads.safety.START_ALERT"; const val ACTION_STOP_ALERT="com.ahads.safety.STOP_ALERT" }
 private lateinit var sensorManager:SensorManager
 private var lastAlert=0L; private var lastMotion=0L; private var freeFallAt=0L
 private var checkInMs=5*60*1000L
 private val handler=Handler(Looper.getMainLooper())
 private var scanner:BluetoothLeScanner?=null; private var scanCallback:ScanCallback?=null
 private var vibrator:Vibrator?=null; private var siren:Ringtone?=null; private var alertActive=false
 override fun onBind(intent:Intent?)=null
 override fun onCreate(){super.onCreate();createChannel();startForeground(33,notification("सक्रिय • हलचल, check-in और SOS संकेत देखे जा रहे हैं"))
  sensorManager=getSystemService(SENSOR_SERVICE) as SensorManager;vibrator=getSystemService(VIBRATOR_SERVICE) as Vibrator
  val a=sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
  if(a!=null){sensorManager.registerListener(this,a,SensorManager.SENSOR_DELAY_GAME);getSharedPreferences("ahads",MODE_PRIVATE).edit().putBoolean("accelerometer_available",true).apply()}
  else getSharedPreferences("ahads",MODE_PRIVATE).edit().putBoolean("accelerometer_available",false).apply()
  startBleScan();scheduleCheckIn()
 }
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{when(intent?.action){
  ACTION_STOP_ALERT->stopAlert()
  ACTION_START_ALERT->startAlert(intent.getStringExtra("message")?:"AHADS सुरक्षा अलर्ट। क्या आप सुरक्षित हैं?")
  else->{val m=intent?.getIntExtra("minutes",5)?:getSharedPreferences("ahads",MODE_PRIVATE).getInt("checkin_minutes",5);checkInMs=m.coerceAtLeast(5)*60000L;scheduleCheckIn()}
 };return START_STICKY}
 private fun scheduleCheckIn(){handler.removeCallbacks(checkInRunnable);handler.postDelayed(checkInRunnable,checkInMs)}
 private val checkInRunnable=Runnable{showCheckInReminder();scheduleCheckIn()}
 override fun onSensorChanged(e:SensorEvent){if(e.sensor.type!=Sensor.TYPE_ACCELEROMETER)return
  val m=sqrt(e.values[0]*e.values[0]+e.values[1]*e.values[1]+e.values[2]*e.values[2]);val now=System.currentTimeMillis()
  // Low-g then strong impact: possible fall-like sequence; ordinary activities can false-trigger.
  if(m<2.5f)freeFallAt=now
  val fallLike=freeFallAt>0L&&now-freeFallAt in 80L..2500L&&m>25f
  if(fallLike&&now-lastMotion>60000L){lastMotion=now;freeFallAt=0L
   getSharedPreferences("ahads",MODE_PRIVATE).edit().putLong("last_motion_signal",now).putString("last_motion_label","संभावित गिरावट-जैसा क्रम; पुष्टि आवश्यक").apply()
   issueAlert("AHADS ने गिरावट-जैसा झटका पहचाना है। क्या आप सुरक्षित हैं? यह गलत अलर्ट भी हो सकता है।");return}
  if(freeFallAt>0L&&now-freeFallAt>3000L)freeFallAt=0L
  if((m>25f||m<2f)&&now-lastMotion>15000L){lastMotion=now;getSharedPreferences("ahads",MODE_PRIVATE).edit().putLong("last_motion_signal",now).putString("last_motion_label",if(m>25f)"अचानक तेज हलचल" else "कम accelerometer magnitude").apply()}
 }
 override fun onAccuracyChanged(s:Sensor?,a:Int){}
 private fun startBleScan(){try{val a=BluetoothAdapter.getDefaultAdapter()?:return;if(!a.isEnabled)return
  if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(android.Manifest.permission.BLUETOOTH_SCAN)!=0)return
  scanner=a.bluetoothLeScanner;scanCallback=object:ScanCallback(){override fun onScanResult(t:Int,r:ScanResult){val n=try{r.device.name?:r.scanRecord?.deviceName?:""}catch(_:SecurityException){""};if(n.startsWith("AHADS-SOS",true))issueAlert("पास में AHADS-SOS बीकन संकेत मिला। कृपया आसपास की स्थिति जाँचें।")}}
  scanner?.startScan(scanCallback)
 }catch(_:Exception){}}
 private fun locationText():String{if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=0&&checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=0)return "लोकेशन अनुमति नहीं दी गई।"
  return try{val lm=getSystemService(LOCATION_SERVICE) as LocationManager
   val l:Location?=listOf(LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER).mapNotNull{p->try{if(lm.isProviderEnabled(p))lm.getLastKnownLocation(p)else null}catch(_:Exception){null}}.maxByOrNull{it.time}
   if(l==null)"अभी उपलब्ध GPS लोकेशन नहीं मिली।" else "अंतिम उपलब्ध लोकेशन: https://maps.google.com/?q="+l.latitude+","+l.longitude
  }catch(_:Exception){"लोकेशन प्राप्त नहीं हो सकी।"}}
 private fun showCheckInReminder(){\n  val i=Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)\n  val pi=PendingIntent.getActivity(this,35,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)\n  val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager\n  nm.notify(35,NotificationCompat.Builder(this,"ahads_checkin").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AHADS • Safety Check-in").setContentText("चेक-इन समय पूरा हुआ। कृपया ऐप खोलकर अपनी स्थिति चुनें।") .setContentIntent(pi).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_DEFAULT).build())\n }\n private fun issueAlert(msg:String){val now=System.currentTimeMillis();if(now-lastAlert<20000L)return;lastAlert=now
  val full=msg+"\n\n"+locationText();startAlert(full)
  val i=Intent(this,AlertActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("message",full)
  val pi=PendingIntent.getActivity(this,34,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager
  nm.notify(34,NotificationCompat.Builder(this,"ahads_alerts").setSmallIcon(android.R.drawable.ic_dialog_alert).setContentTitle("AHADS 6.33 • सुरक्षा अलर्ट").setContentText(msg).setContentIntent(pi).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_MAX).build())
  try{startActivity(i)}catch(_:Exception){}
 }
 private fun startAlert(msg:String){if(alertActive)return;alertActive=true;val p=getSharedPreferences("ahads",MODE_PRIVATE);val old=p.getString("alert_history","")?:""
  p.edit().putString("alert_history",System.currentTimeMillis().toString()+" | "+msg+"\n"+old).apply()
  try{vibrator?.cancel();if(Build.VERSION.SDK_INT>=26)vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0,700,300),0))else{@Suppress("DEPRECATION") vibrator?.vibrate(longArrayOf(0,700,300),0)}}catch(_:Exception){}
  try{val u=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)?:RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);if(u!=null){siren=RingtoneManager.getRingtone(applicationContext,u);if(Build.VERSION.SDK_INT>=28)siren?.isLooping=true;siren?.play()}}catch(_:Exception){}
 }
 private fun stopAlert(){alertActive=false;try{vibrator?.cancel()}catch(_:Exception){};try{siren?.stop()}catch(_:Exception){};siren=null;(getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(34)}
 private fun notification(t:String)=NotificationCompat.Builder(this,"ahads_service").setSmallIcon(android.R.drawable.ic_lock_idle_lock).setContentTitle("AHADS 6.33 सक्रिय").setContentText(t).setOngoing(true).setPriority(NotificationCompat.PRIORITY_LOW).build()
 private fun createChannel(){if(Build.VERSION.SDK_INT>=26){val n=getSystemService(NOTIFICATION_SERVICE) as NotificationManager;n.createNotificationChannel(NotificationChannel("ahads_service","AHADS monitoring",NotificationManager.IMPORTANCE_LOW));n.createNotificationChannel(NotificationChannel("ahads_alerts","AHADS safety alerts",NotificationManager.IMPORTANCE_HIGH));n.createNotificationChannel(NotificationChannel("ahads_checkin","AHADS check-in reminders",NotificationManager.IMPORTANCE_DEFAULT))}}
 override fun onDestroy(){stopAlert();handler.removeCallbacksAndMessages(null);sensorManager.unregisterListener(this);try{scanCallback?.let{scanner?.stopScan(it)}}catch(_:Exception){};super.onDestroy()}
}