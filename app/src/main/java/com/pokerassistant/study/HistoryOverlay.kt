package com.pokerassistant.study
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
class HistoryOverlay:Service(){
 private var view:LinearLayout?=null
 private lateinit var wm:WindowManager
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY}
  if(view!=null)return START_NOT_STICKY
  wm=getSystemService(WINDOW_SERVICE) as WindowManager
  val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(12,8,12,8);background=GradientDrawable().apply{setColor(0xE61E2B3E.toInt());cornerRadius=18f}}
  val toggle=Button(this).apply{text="PA"}
  val info=TextView(this).apply{setTextColor(Palette.white);textSize=14f;visibility=android.view.View.GONE}
  val close=Button(this).apply{text="Закрыть";visibility=android.view.View.GONE;setOnClickListener{stopSelf()}}
  panel.addView(toggle);panel.addView(info);panel.addView(close)
  toggle.setOnClickListener{
   val show=info.visibility!=android.view.View.VISIBLE
   if(show){val db=ArchiveDb(this);try{info.text="Архив завершенных раздач\n"+HistoryMetrics.describe(db.all())}finally{db.close()}}
   info.visibility=if(show)android.view.View.VISIBLE else android.view.View.GONE
   close.visibility=info.visibility;toggle.text=if(show)"Свернуть" else "PA"
  }
  val params=WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.END;y=180}
  try{wm.addView(panel,params);view=panel}catch(e:Exception){stopSelf()}
  return START_NOT_STICKY
 }
 override fun onDestroy(){view?.let{try{wm.removeView(it)}catch(_:Exception){}};view=null;super.onDestroy()}
}
