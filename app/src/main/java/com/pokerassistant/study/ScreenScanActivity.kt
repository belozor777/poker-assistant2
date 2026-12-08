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
 private lateinit var allowed:CheckBox
 private lateinit var permission:Button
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
  root.addView(txt("Захват экрана · учебная игра",24f,Palette.green,true))
  root.addView(txt("Выберите окно браузера в системном диалоге. Режим подсказок только для разрешенных учебных игр без денежных ставок. OCR ищет свои карты в нижней центральной зоне, общие — в средней. Требуются читаемые текстовые масти и два совпадающих кадра. Сессия до 10 минут.",14f,Palette.muted))
  allowed=CheckBox(this).apply{text="Подтверждаю: учебная игра без денежных ставок, подсказки разрешены всем участникам"};root.addView(allowed)
  permission=Button(this).apply{text="Разрешить окно PA поверх приложений";setOnClickListener{startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+packageName)))}};root.addView(permission)
  root.addView(Button(this).apply{text="Начать захват";setOnClickListener{
   if(ScreenScanState.running){Toast.makeText(this@ScreenScanActivity,"Сессия уже идет",Toast.LENGTH_SHORT).show()}
   else if(allowed.isChecked&&!android.provider.Settings.canDrawOverlays(this@ScreenScanActivity)){info.text="Сначала разрешите окно PA поверх приложений"}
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
  val i=Intent(this,ScreenScanService::class.java).putExtra("training",allowed.isChecked).putExtra("grant",data).putExtra("w",dm.widthPixels).putExtra("h",dm.heightPixels).putExtra("density",dm.densityDpi)
  try{if(allowed.isChecked&&android.provider.Settings.canDrawOverlays(this))startService(Intent(this,HistoryOverlay::class.java));startForegroundService(i);moveTaskToBack(true)}catch(e:Exception){info.text="Не удалось запустить захват"}
 }
 override fun onResume(){super.onResume();ScreenScanState.pause=true;permission.visibility=if(android.provider.Settings.canDrawOverlays(this))android.view.View.GONE else android.view.View.VISIBLE;handler.post(refresh)}
 override fun onPause(){ScreenScanState.pause=false;handler.removeCallbacks(refresh);super.onPause()}
}
