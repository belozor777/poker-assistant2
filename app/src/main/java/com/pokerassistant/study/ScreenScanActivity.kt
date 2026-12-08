package com.pokerassistant.study
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
class ScreenScanActivity:Activity(){
 private val handler=Handler(Looper.getMainLooper())
 private lateinit var info:TextView
 private val refresh=object:Runnable{
  override fun run(){
   val s=ScreenScanState.status
   info.text=s+if(ScreenScanState.running) "\nКадров OCR: "+ScreenScanState.frames else "\n"+ScreenScanState.report
   handler.postDelayed(this,500)
  }
 }
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Диагностика захвата экрана",24f,Palette.green,true))
  root.addView(txt("Для разрешенных учебных сессий. Выберите окно браузера в системном диалоге. OCR работает во время захвата; кандидаты карт доступны после остановки. Нет записи видео, отправки данных или подсказок в активной игре. Сессия до 10 минут.",14f,Palette.muted))
  root.addView(Button(this).apply{text="Начать захват";setOnClickListener{
   if(ScreenScanState.running){Toast.makeText(this@ScreenScanActivity,"Сессия уже идет",Toast.LENGTH_SHORT).show()}
   else startActivityForResult(getSystemService(MediaProjectionManager::class.java).createScreenCaptureIntent(),51)
  }})
  root.addView(Button(this).apply{text="Остановить и посмотреть отчет";setOnClickListener{stopService(Intent(this@ScreenScanActivity,ScreenScanService::class.java))}})
  info=txt("");root.addView(info)
  setContentView(ScrollView(this).apply{addView(root)})
 }
 @Deprecated("Activity result API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
  super.onActivityResult(requestCode,resultCode,data)
  if(requestCode!=51||resultCode!=RESULT_OK||data==null)return
  val dm=resources.displayMetrics
  val i=Intent(this,ScreenScanService::class.java).putExtra("grant",data).putExtra("w",dm.widthPixels).putExtra("h",dm.heightPixels).putExtra("density",dm.densityDpi)
  try{startForegroundService(i);moveTaskToBack(true)}catch(e:Exception){info.text="Не удалось запустить захват"}
 }
 override fun onResume(){super.onResume();ScreenScanState.pause=true;handler.post(refresh)}
 override fun onPause(){ScreenScanState.pause=false;handler.removeCallbacks(refresh);super.onPause()}
}
