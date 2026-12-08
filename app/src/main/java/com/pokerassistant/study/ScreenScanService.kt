package com.pokerassistant.study
import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

internal object ScreenScanState {
 var running=false
 var pause=false
 var frames=0
 var status="Захват не запущен"
 var report=""
 var training=false
 var live=""
 var updatedAt=0L
}
class ScreenScanService:Service(){
 private val handler=Handler(Looper.getMainLooper())
 private var projection:MediaProjection?=null
 private var display:VirtualDisplay?=null
 private var reader:ImageReader?=null
 private var recognizer:com.google.mlkit.vision.text.TextRecognizer?=null
 private var busy=false
 private var training=false
 private val stability=LiveTable.Stability()
 private val worker=java.util.concurrent.Executors.newSingleThreadExecutor()
 private var analysis:java.util.concurrent.Future<*>?=null
 private var activeHand:LiveTable.Hand?=null
 private var epoch=0
 private var captureEpoch=0
 private var lastFrameAt=0L
 private fun clearLive(){captureEpoch++;epoch++;lastFrameAt=0L;analysis?.cancel(true);activeHand=null;stability.accept(null);ScreenScanState.live="Ожидание подтвержденных карт";ScreenScanState.updatedAt=0L}
 private var ended=false
 private var visible=true
 private var density=160
 private var startedAt=0L
 private var last:List<String>?=null
 private val events=mutableListOf<String>()
 private val callback=object:MediaProjection.Callback(){
  override fun onStop(){stopSelf()}
  override fun onCapturedContentVisibilityChanged(isVisible:Boolean){visible=isVisible;if(!isVisible)clearLive()}
  override fun onCapturedContentResize(width:Int,height:Int){
   if(!ended&&display!=null)try{clearLive();resize(width,height)}catch(e:Exception){ScreenScanState.status="Ошибка изменения размера";stopSelf()}
  }
 }
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  if(intent?.action=="stop"){stopSelf();return START_NOT_STICKY}
  if(projection!=null)return START_NOT_STICKY
  @Suppress("DEPRECATION")
  val grant=intent?.getParcelableExtra<Intent>("grant")
  if(grant==null){stopSelf();return START_NOT_STICKY}
  try{
   val nm=getSystemService(NotificationManager::class.java)
   nm.createNotificationChannel(NotificationChannel("scan","Захват экрана",NotificationManager.IMPORTANCE_LOW))
   val stop=PendingIntent.getService(this,0,Intent(this,ScreenScanService::class.java).setAction("stop"),PendingIntent.FLAG_IMMUTABLE)
   val open=PendingIntent.getActivity(this,1,Intent(this,ScreenScanActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
   val notification=Notification.Builder(this,"scan").setSmallIcon(android.R.drawable.ic_menu_camera).setContentTitle("Poker Assistant: захват экрана").setContentText("Локальная диагностика OCR").setContentIntent(open).setOngoing(true).addAction(Notification.Action.Builder(null,"Остановить",stop).build()).build()
   if(Build.VERSION.SDK_INT>=29)startForeground(73,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION) else startForeground(73,notification)
   density=intent!!.getIntExtra("density",160).coerceAtLeast(1)
   projection=getSystemService(MediaProjectionManager::class.java).getMediaProjection(Activity.RESULT_OK,grant)?:error("Нет разрешения")
   projection!!.registerCallback(callback,handler)
   val size=size(intent.getIntExtra("w",720),intent.getIntExtra("h",1280))
   reader=ImageReader.newInstance(size.first,size.second,PixelFormat.RGBA_8888,2)
   display=projection!!.createVirtualDisplay("PA OCR",size.first,size.second,density,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader!!.surface,null,handler)
   recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
   startedAt=SystemClock.elapsedRealtime()
   training=intent.getBooleanExtra("training",false);ScreenScanState.training=training;clearLive()
   ScreenScanState.frames=0;ScreenScanState.report="";ScreenScanState.running=true;ScreenScanState.status="Захват работает"
   handler.post(tick)
  }catch(e:Exception){ScreenScanState.status="Не удалось начать захват";stopSelf()}
  return START_NOT_STICKY
 }
 private fun size(w:Int,h:Int):Pair<Int,Int>{
  require(w>0&&h>0)
  val scale=minOf(1.0,1280.0/maxOf(w,h))
  return (w*scale).toInt().coerceAtLeast(1) to (h*scale).toInt().coerceAtLeast(1)
 }
 private fun resize(w:Int,h:Int){
  val (a,b)=size(w,h)
  if(reader?.width==a&&reader?.height==b)return
  val replacement=ImageReader.newInstance(a,b,PixelFormat.RGBA_8888,2)
  try{display?.resize(a,b,density);display?.setSurface(replacement.surface)}catch(e:Exception){replacement.close();throw e}
  reader?.close();reader=replacement
 }
 private val tick=object:Runnable{
  override fun run(){
   if(ended)return
   if(ScreenScanState.pause||!visible)clearLive()
   if(SystemClock.elapsedRealtime()-startedAt>=600000){stopSelf();return}
   try{
    reader?.acquireLatestImage()?.use{image->
     if(!busy&&!ScreenScanState.pause&&visible){
      val plane=image.planes[0]
      require(plane.pixelStride==4)
      val padded=Bitmap.createBitmap(plane.rowStride/4,image.height,Bitmap.Config.ARGB_8888)
      val bitmap=try{padded.copyPixelsFromBuffer(plane.buffer);Bitmap.createBitmap(padded,0,0,image.width,image.height)}catch(e:Exception){padded.recycle();throw e}
      if(bitmap!==padded)padded.recycle()
      busy=true
      val frameEpoch=captureEpoch
      val capturedAt=SystemClock.elapsedRealtime()
      val engine=recognizer
      if(engine==null){bitmap.recycle();busy=false}else{
       try{engine.process(InputImage.fromBitmap(bitmap,0)).addOnCompleteListener{task->
        try{
         if(!ended&&task.isSuccessful){
          ScreenScanState.frames++
          val cards=OcrTokens.cards(task.result.text)
          if(training&&frameEpoch==captureEpoch&&!ScreenScanState.pause&&visible&&SystemClock.elapsedRealtime()-capturedAt<=3500){
           lastFrameAt=capturedAt
           val lines=task.result.textBlocks.flatMap{it.lines}.mapNotNull{line->line.boundingBox?.let{b->LiveTable.Line(line.text,b.exactCenterX().toDouble()/bitmap.width,b.exactCenterY().toDouble()/bitmap.height)}}
           val detection=LiveTable.detect(lines)
           val hand=stability.accept(detection.hand)
           if(hand==null){epoch++;analysis?.cancel(true);activeHand=null;ScreenScanState.updatedAt=0L;ScreenScanState.live=if(detection.hand==null)detection.reason else "Ожидание двух совпадающих кадров"}
           else if(hand!=activeHand){epoch++;analysis?.cancel(true);activeHand=hand;ScreenScanState.updatedAt=0L;ScreenScanState.live="Расчет…";val token=epoch
            analysis=worker.submit{try{val result=LiveStudyEngine.describe(hand);handler.post{if(!ended&&token==epoch&&visible&&!ScreenScanState.pause){if(SystemClock.elapsedRealtime()-lastFrameAt<=3500){ScreenScanState.live=result;ScreenScanState.updatedAt=lastFrameAt}else{clearLive()}}}}catch(_:Exception){handler.post{if(!ended&&token==epoch){clearLive();ScreenScanState.live="Ошибка расчета; повторяем"}}}}
           }else if(ScreenScanState.updatedAt>0L)ScreenScanState.updatedAt=capturedAt
          }
          if(cards!=last){
           val seconds=(SystemClock.elapsedRealtime()-startedAt)/1000
           if(events.size>=150)events.removeAt(0)
           events.add("%02d:%02d — %s".format(seconds/60,seconds%60,cards.joinToString(" ").ifEmpty{"нет кандидатов"}))
           last=cards
          }
         }else if(!ended&&training){clearLive()}
        }finally{bitmap.recycle();busy=false}
       }}catch(e:Exception){bitmap.recycle();busy=false;clearLive()}
      }
     }
    }
   }catch(e:Exception){ScreenScanState.status="Ошибка чтения кадра";stopSelf();return}
   handler.postDelayed(this,1000)
  }
 }
 override fun onDestroy(){
  ended=true;clearLive();worker.shutdownNow();ScreenScanState.training=false;handler.removeCallbacksAndMessages(null)
  display?.release();reader?.close()
  projection?.unregisterCallback(callback);projection?.stop()
  recognizer?.close()
  ScreenScanState.running=false
  if(ScreenScanState.status=="Захват работает")ScreenScanState.status="Захват завершен"
  ScreenScanState.report=events.joinToString("\n").ifEmpty{"Кандидаты карт не получены"}
  stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy()
 }
}
