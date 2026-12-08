package com.pokerassistant.study
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.*
import kotlin.math.abs

class HistoryOverlay:Service(){
 private var view:LinearLayout?=null
 private lateinit var wm:WindowManager
 private lateinit var params:WindowManager.LayoutParams
 private val handler=Handler(Looper.getMainLooper())
 private fun dp(v:Int)=(v*resources.displayMetrics.density+.5f).toInt()
 private val prefs by lazy{getSharedPreferences("overlay-position",MODE_PRIVATE)}
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY}
  if(view!=null)return START_NOT_STICKY
  wm=getSystemService(WINDOW_SERVICE) as WindowManager
  val panel=LinearLayout(this).apply{
   orientation=LinearLayout.VERTICAL;setPadding(dp(6),dp(4),dp(6),dp(4))
   background=GradientDrawable().apply{setColor(0xE61E2B3E.toInt());cornerRadius=dp(12).toFloat()}
  }
  val toggle=Button(this).apply{text="PA";minimumWidth=dp(48);minWidth=dp(48);minimumHeight=dp(42);minHeight=dp(42);contentDescription="PA: открыть или переместить статистику архива"}
  val info=TextView(this).apply{setTextColor(Palette.white);textSize=13f;setPadding(dp(6),dp(4),dp(6),dp(4))}
  val scroll=ScrollView(this).apply{addView(info);visibility=View.GONE}
  val close=Button(this).apply{text="Закрыть";visibility=View.GONE;setOnClickListener{stopSelf()}}
  panel.addView(toggle);panel.addView(scroll,LinearLayout.LayoutParams(-1,dp(200)));panel.addView(close)
  params=WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT).apply{
   gravity=Gravity.TOP or Gravity.LEFT;x=prefs.getInt("x",dp(8));y=prefs.getInt("y",dp(12))
  }
  var expanded=false
  var wasTraining=false
  fun update(){
   val training=ScreenScanState.running&&ScreenScanState.training
   if(training&&!wasTraining){wasTraining=true;if(!expanded)toggle.performClick()}
   if(!training)wasTraining=false
   if(!expanded){toggle.text=if(training)"PA •" else "PA";return}
   if(training){
    val age=android.os.SystemClock.elapsedRealtime()-ScreenScanState.updatedAt
    info.text=when{ScreenScanState.pause->"Учебный режим · пауза";ScreenScanState.updatedAt>0L&&age<=3500->ScreenScanState.live+"\n\n"+CognitivePrompt.forContext(this@HistoryOverlay);ScreenScanState.updatedAt==0L->ScreenScanState.live;else->"Нет свежих кадров"}
    return
   }
   val db=ArchiveDb(this)
   try{info.text="Завершенные раздачи\n"+HistoryMetrics.describe(db.all())+"\n\nЗахват: "+ScreenScanState.status+(if(ScreenScanState.running)" · кадров: "+ScreenScanState.frames else "")}
   catch(e:Exception){info.text="Статистика недоступна"}
   finally{db.close()}
  }
  fun clamp(){
   val dm=resources.displayMetrics
   val (x,y)=OverlayBounds.clamp(params.x,params.y,dm.widthPixels,dm.heightPixels,panel.width,panel.height)
   params.x=x;params.y=y
   try{wm.updateViewLayout(panel,params)}catch(_:Exception){}
  }
  toggle.setOnClickListener{
   expanded=!expanded
   params.width=if(expanded)dp(216) else -2
   scroll.visibility=if(expanded)View.VISIBLE else View.GONE;close.visibility=scroll.visibility
   toggle.text=if(expanded)"PA · свернуть" else "PA"
   update()
   try{wm.updateViewLayout(panel,params)}catch(_:Exception){}
   panel.post{clamp()}
  }
  val slop=ViewConfiguration.get(this).scaledTouchSlop
  var sx=0f;var sy=0f;var ox=0;var oy=0;var dragged=false
  toggle.setOnTouchListener{v,event->
   when(event.actionMasked){
    MotionEvent.ACTION_DOWN->{sx=event.rawX;sy=event.rawY;ox=params.x;oy=params.y;dragged=false;true}
    MotionEvent.ACTION_MOVE->{
     val dx=event.rawX-sx;val dy=event.rawY-sy
     if(abs(dx)>slop||abs(dy)>slop)dragged=true
     if(dragged){params.x=ox+dx.toInt();params.y=oy+dy.toInt();clamp()};true
    }
    MotionEvent.ACTION_UP->{if(dragged)prefs.edit().putInt("x",params.x).putInt("y",params.y).apply() else v.performClick();true}
    MotionEvent.ACTION_CANCEL->true
    else->false
   }
  }
  try{wm.addView(panel,params);view=panel;panel.post{clamp()}}catch(e:Exception){stopSelf();return START_NOT_STICKY}
  handler.post(object:Runnable{override fun run(){if(view!==panel)return;update();handler.postDelayed(this,500)}})
  return START_NOT_STICKY
 }
 override fun onDestroy(){handler.removeCallbacksAndMessages(null);view?.let{try{wm.removeView(it)}catch(_:Exception){}};view=null;super.onDestroy()}
}
