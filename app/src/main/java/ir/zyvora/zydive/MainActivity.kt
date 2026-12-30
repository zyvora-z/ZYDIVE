package ir.zyvora.zydive
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
 private lateinit var status:TextView
 private lateinit var result:TextView
 private lateinit var tts:TextToSpeech
 private var speech:SpeechRecognizer?=null
 private var torch=false
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);tts=TextToSpeech(this,this);ui();if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),1)}
 private fun ui(){
  val root=LinearLayout(this).apply{orientation=1;setPadding(24,30,24,24);setBackgroundColor(0xFF081326.toInt())}
  val scroll=ScrollView(this);val body=LinearLayout(this).apply{orientation=1}
  body.addView(ImageView(this).apply{setImageResource(R.drawable.zydive_logo);adjustViewBounds=true;scaleType=android.widget.ImageView.ScaleType.FIT_CENTER;layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,220)})
  body.addView(TextView(this).apply{text="ZYDIVE";textSize=25f;gravity=Gravity.CENTER;setTextColor(0xFF56D7FF.toInt())})
  status=TextView(this).apply{text="دستیار آماده است";gravity=Gravity.CENTER;setTextColor(0xFFAAC3DF.toInt());setPadding(0,8,0,18)}
  result=TextView(this).apply{text="سلام! فرمانت را بگو.";textSize=18f;setTextColor(-1);setPadding(16,22,16,22);setBackgroundColor(0xFF172A43.toInt())}
  body.addView(status);body.addView(result);section(body,"فرمان صوتی")
  button(body,"🎙 صحبت کن"){listen()};button(body,"🔊 خواندن پاسخ"){speak(result.text.toString())}
  section(body,"کنترل دستگاه")
  button(body,"بازکردن اینستاگرام"){openApp("com.instagram.android","اینستاگرام")}
  button(body,"بازکردن تنظیمات"){startActivity(Intent(Settings.ACTION_SETTINGS))}
  button(body,"چراغ‌قوه روشن / خاموش"){flash()}
  button(body,"افزایش صدا"){volume(AudioManager.ADJUST_RAISE)}
  button(body,"کاهش صدا"){volume(AudioManager.ADJUST_LOWER)}
  section(body,"کنترل صفحه با اجازه کاربر")
  button(body,"فعال‌سازی دسترسی صفحه و کنترل"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  button(body,"خواندن متن صفحه فعلی"){val s=ZydiveAccessibilityService.readText();result.text=s.ifBlank{"سرویس دسترسی فعال نیست یا متن قابل‌خواندن نیست."}}
  button(body,"بازگشت"){if(!ZydiveAccessibilityService.back())status.text="ابتدا سرویس دسترسی را فعال کن."}
  button(body,"رفتن به صفحه اصلی"){if(!ZydiveAccessibilityService.home())status.text="ابتدا سرویس دسترسی را فعال کن."}
  button(body,"نمایش برنامه‌های اخیر"){if(!ZydiveAccessibilityService.recents())status.text="ابتدا سرویس دسترسی را فعال کن."}
  button(body,"بازکردن اعلان‌ها"){if(!ZydiveAccessibilityService.notifications())status.text="ابتدا سرویس دسترسی را فعال کن."}
  button(body,"بازکردن تنظیمات سریع"){if(!ZydiveAccessibilityService.quickSettings())status.text="ابتدا سرویس دسترسی را فعال کن."}
  button(body,"اسکرول پایین"){if(!ZydiveAccessibilityService.scroll(true))status.text="اسکرول انجام نشد."}
  button(body,"اسکرول بالا"){if(!ZydiveAccessibilityService.scroll(false))status.text="اسکرول انجام نشد."}
  button(body,"برنامه فعال را تشخیص بده"){result.text="بسته فعال: "+ZydiveAccessibilityService.activePackage()}
  body.addView(TextView(this).apply{text="حریم خصوصی: خواندن و کنترل صفحه فقط پس از فعال‌سازی دستی سرویس Accessibility توسط شما انجام می‌شود. این نسخه متن و عناصر قابل‌دسترسی را می‌خواند، نه تصویر خام صفحه.";textSize=12f;setTextColor(0xFF9FB5D2.toInt());setPadding(4,18,4,8)})
  scroll.addView(body);root.addView(scroll);setContentView(root)
 }
 private fun section(p:LinearLayout,s:String){p.addView(TextView(this).apply{text=s;textSize=16f;setTextColor(0xFF56D7FF.toInt());setPadding(0,22,0,8)})}
 private fun button(p:LinearLayout,s:String,a:()->Unit){p.addView(Button(this).apply{text=s;isAllCaps=false;setOnClickListener{a()}})}
 private fun listen(){
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),1);return}
  if(!SpeechRecognizer.isRecognitionAvailable(this)){status.text="سرویس تشخیص گفتار موجود نیست.";return}
  speech?.destroy();speech=SpeechRecognizer.createSpeechRecognizer(this).also{r->
   r.setRecognitionListener(object:RecognitionListener{
    override fun onReadyForSpeech(p:Bundle?){status.text="در حال شنیدن..."};override fun onBeginningOfSpeech(){};override fun onRmsChanged(v:Float){};override fun onBufferReceived(b:ByteArray?){};override fun onEndOfSpeech(){status.text="در حال پردازش..."}
    override fun onError(e:Int){status.text="خطای گفتار: $e"};override fun onPartialResults(b:Bundle?){};override fun onEvent(t:Int,b:Bundle?){}
    override fun onResults(b:Bundle?){val s=b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty();result.text=s;if(s.isNotBlank())command(s)}
   })
   r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fa-IR")})
  }
 }
 private fun command(s:String){val q=s.lowercase(Locale.ROOT);when{
  q.contains("اینستاگرام")||q.contains("instagram")->openApp("com.instagram.android","اینستاگرام")
  q.contains("تنظیمات")->startActivity(Intent(Settings.ACTION_SETTINGS))
  q.contains("چراغ")||q.contains("flashlight")->flash()
  q.contains("صدا زیاد")->volume(AudioManager.ADJUST_RAISE)
  q.contains("صدا کم")->volume(AudioManager.ADJUST_LOWER)
  q.contains("بازگشت")||q=="back"->{if(!ZydiveAccessibilityService.back())status.text="سرویس دسترسی را فعال کن."}
  q.contains("صفحه اصلی")||q.contains("هوم")||q.contains("برو خانه")->{if(!ZydiveAccessibilityService.home())status.text="سرویس دسترسی را فعال کن."}
  q.contains("برنامه های اخیر")||q.contains("برنامه‌های اخیر")||q.contains("recent apps")->ZydiveAccessibilityService.recents()
  q.contains("اعلان")||q.contains("notification")->ZydiveAccessibilityService.notifications()
  q.contains("تنظیمات سریع")||q.contains("quick settings")->ZydiveAccessibilityService.quickSettings()
  q.contains("اسکرول پایین")||q.contains("برو پایین")||q.contains("پایین برو")->ZydiveAccessibilityService.scroll(true)
  q.contains("اسکرول بالا")||q.contains("برو بالا")||q.contains("بالا برو")->ZydiveAccessibilityService.scroll(false)
  q.startsWith("نگه دار روی ")||q.startsWith("لمس طولانی ")->{val target=s.substringAfter("روی ").ifBlank{s.substringAfter("لمس طولانی ")}.trim();status.text=if(ZydiveAccessibilityService.longClick(target))"لمس طولانی انجام شد." else "عنصر پیدا نشد یا قابل لمس طولانی نیست."}
  q.startsWith("بنویس ")||q.startsWith("تایپ کن ")->{val value=s.substringAfter("بنویس ").ifBlank{s.substringAfter("تایپ کن ")};status.text=if(ZydiveAccessibilityService.typeText("",value))"متن وارد شد." else "برای تایپ دقیق، ابتدا فیلد ورودی را مشخص کن یا روی آن فوکوس بده."}
  q.contains("صفحه را بخوان")||q.contains("صفحه رو بخون")->result.text=ZydiveAccessibilityService.readText().ifBlank{"متنی پیدا نشد یا سرویس فعال نیست."}
  q.startsWith("کلیک روی ")->{val target=s.substringAfter("کلیک روی ").trim();status.text=if(ZydiveAccessibilityService.click(target))"کلیک انجام شد." else "عنصر پیدا نشد یا سرویس فعال نیست."}
  else->{result.text="متوجه شدم: $s\\n\\nمی‌توانم درباره فرمان‌های موجود راهنمایی بدهم یا متن را برایت بخوانم.";speak("متوجه شدم. این فرمان هنوز به یک عمل مشخص متصل نشده است.")}
 }}
 private fun openApp(pkg:String,label:String){val i=packageManager.getLaunchIntentForPackage(pkg);if(i!=null)startActivity(i)else status.text="$label نصب نیست."}
 private fun flash(){try{val m=getSystemService(Context.CAMERA_SERVICE) as CameraManager;val id=m.cameraIdList.firstOrNull{m.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE)==true}?:run{status.text="چراغ‌قوه موجود نیست.";return};torch=!torch;m.setTorchMode(id,torch);status.text=if(torch)"چراغ روشن شد." else "چراغ خاموش شد."}catch(e:Exception){status.text="خطای چراغ‌قوه"}}
 private fun volume(d:Int){(getSystemService(Context.AUDIO_SERVICE) as AudioManager).adjustStreamVolume(AudioManager.STREAM_MUSIC,d,AudioManager.FLAG_SHOW_UI)}
 private fun speak(s:String){tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"zydive")}
 override fun onInit(code:Int){if(code==TextToSpeech.SUCCESS)tts.language=Locale("fa","IR")}
 override fun onDestroy(){speech?.destroy();tts.shutdown();super.onDestroy()}
}