package com.pokerassistant.study
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors
import kotlin.math.abs

class ObserveVideoActivity:Activity(){
 private val handler=Handler(Looper.getMainLooper())
 private val worker=Executors.newSingleThreadExecutor()
 private val recognizer by lazy{TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)}
 private val stability=LiveTable.Stability()
 private lateinit var video:VideoView
 private lateinit var info:TextView
 private lateinit var status:TextView
 private lateinit var play:Button
 private lateinit var seek:SeekBar
 private var uri:Uri?=null
 private var prepared=false
 private var foreground=false
 private var busy=false
 private var epoch=0
 private var lastSample=-1
 private var lastGood=-1
 private var lastHand:LiveTable.Hand?=null
 private var lastResult=""
 private fun invalidate(message:String){
  epoch++;stability.accept(null);lastSample=-1;lastGood=-1;lastHand=null;lastResult="";info.text=message
 }
 private val tick=object:Runnable{
  override fun run(){
   if(!foreground)return
   if(prepared&&video.isPlaying){
    val pos=video.currentPosition
    seek.progress=pos
    status.text="%02d:%02d / %02d:%02d".format(pos/60000,pos/1000%60,video.duration/60000,video.duration/1000%60)
    if(lastGood>=0&&abs(pos-lastGood)>3500)info.text="Нет свежих подтвержденных кадров"
    if(!busy&&(lastSample<0||pos-lastSample>=1000)){
     val source=uri
     if(source!=null){lastSample=pos;sample(source,pos,epoch)}
    }
   }
   handler.postDelayed(this,250)
  }
 }
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Видео · наблюдение",24f,Palette.green,true))
  root.addView(txt("Локальная запись учебной игры. Анализируется момент воспроизведения. Два совпадающих кадра; данные не сохраняются в архив.",13f,Palette.muted))
  root.addView(Button(this).apply{text="Выбрать видео";setOnClickListener{startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("video/*").addCategory(Intent.CATEGORY_OPENABLE),61)}})
  val stage=FrameLayout(this).apply{setBackgroundColor(android.graphics.Color.BLACK)}
  video=VideoView(this);stage.addView(video,FrameLayout.LayoutParams(-1,-1,Gravity.CENTER))
  val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(6),dp(4),dp(6),dp(4));background=GradientDrawable().apply{setColor(0xEA1E2B3E.toInt());cornerRadius=dp(10).toFloat()}}
  val toggle=Button(this).apply{text="PA · свернуть";minimumHeight=dp(40);minHeight=dp(40)}
  info=txt("Выберите видео",13f)
  val details=ScrollView(this).apply{addView(info)}
  panel.addView(toggle);panel.addView(details,LinearLayout.LayoutParams(-1,dp(150)))
  val layout=FrameLayout.LayoutParams(dp(216),-2,Gravity.TOP or Gravity.START).apply{topMargin=dp(6);marginStart=dp(6)}
  stage.addView(panel,layout)
  toggle.setOnClickListener{val expanded=details.visibility==View.VISIBLE;details.visibility=if(expanded)View.GONE else View.VISIBLE;toggle.text=if(expanded)"PA" else "PA · свернуть";layout.width=if(expanded)-2 else dp(216);panel.layoutParams=layout}
  root.addView(stage,LinearLayout.LayoutParams(-1,dp(320)))
  status=txt("Видео не выбрано",13f,Palette.muted);root.addView(status)
  seek=SeekBar(this).apply{isEnabled=false;contentDescription="Позиция видео"};root.addView(seek)
  seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
   override fun onProgressChanged(bar:SeekBar?,progress:Int,fromUser:Boolean){}
   override fun onStartTrackingTouch(bar:SeekBar?){if(prepared){video.pause();play.text="Продолжить";invalidate("Перемотка")}}
   override fun onStopTrackingTouch(bar:SeekBar?){if(prepared&&bar!=null){video.seekTo(bar.progress);invalidate("Ожидание кадров после перемотки")}}
  })
  play=Button(this).apply{text="Воспроизвести";isEnabled=false;setOnClickListener{
   if(video.isPlaying){video.pause();text="Продолжить";invalidate("Пауза — анализ остановлен")}else{invalidate("Ожидание двух совпадающих кадров");video.start();text="Пауза"}
  }};root.addView(play)
  video.setOnPreparedListener{prepared=true;seek.max=video.duration.coerceAtLeast(1);seek.isEnabled=true;play.isEnabled=true;play.text="Пауза";if(foreground)video.start() else play.text="Продолжить"}
  video.setOnCompletionListener{play.text="Воспроизвести";invalidate("Видео завершено")}
  video.setOnErrorListener{_,_,_->prepared=false;play.isEnabled=false;seek.isEnabled=false;invalidate("Не удалось воспроизвести видео");true}
  setContentView(ScrollView(this).apply{addView(root)})
 }
 @Deprecated("Activity result API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
  super.onActivityResult(requestCode,resultCode,data)
  val selected=data?.data?:return
  if(requestCode!=61||resultCode!=RESULT_OK||selected.scheme!="content")return
  video.stopPlayback();prepared=false;uri=selected;play.isEnabled=false;seek.isEnabled=false
  invalidate("Открытие видео…");status.text="Загрузка";video.setVideoURI(selected)
 }
 private fun sample(source:Uri,pos:Int,token:Int){
  busy=true
  worker.execute{
   var parsed=LiveTable.Detection(null,"Кадр не распознан")
   try{
    val retriever=MediaMetadataRetriever()
    val raw=try{retriever.setDataSource(this,source);retriever.getFrameAtTime(pos*1000L,MediaMetadataRetriever.OPTION_CLOSEST)}finally{retriever.release()}
    if(raw!=null){
     val scale=minOf(1.0,1280.0/maxOf(raw.width,raw.height))
     val bitmap=if(scale<1)try{Bitmap.createScaledBitmap(raw,(raw.width*scale).toInt().coerceAtLeast(1),(raw.height*scale).toInt().coerceAtLeast(1),true)}catch(e:Exception){raw.recycle();throw e} else raw
     if(bitmap!==raw)raw.recycle()
     try{
      val result=Tasks.await(recognizer.process(InputImage.fromBitmap(bitmap,0)))
      val lines=result.textBlocks.flatMap{it.lines}.mapNotNull{l->l.boundingBox?.let{b->LiveTable.Line(l.text,b.exactCenterX().toDouble()/bitmap.width,b.exactCenterY().toDouble()/bitmap.height)}}
      parsed=LiveTable.detect(lines)
     }finally{bitmap.recycle()}
    }
   }catch(_:Exception){}
   val candidate=parsed
   handler.post{
    if(isDestroyed||token!=epoch||!foreground||!video.isPlaying){busy=false;return@post}
    if(abs(video.currentPosition-pos)>3500){busy=false;invalidate("Кадр устарел");return@post}
    val hand=stability.accept(candidate.hand)
    if(hand==null){lastHand=null;lastGood=-1;lastResult="";info.text=if(candidate.hand==null)candidate.reason else "Ожидание двух совпадающих кадров";busy=false;return@post}
    if(hand==lastHand&&lastResult.isNotEmpty()){lastGood=pos;info.text=lastResult;busy=false;return@post}
    lastGood=-1;lastResult="";info.text="Расчет…"
    worker.execute{
     val result=try{LiveStudyEngine.describe(hand)+"\n\n"+CognitivePrompt.forContext(this@ObserveVideoActivity)}catch(_:Exception){"Не удалось рассчитать"}
     handler.post{
      busy=false
      if(!isDestroyed&&token==epoch&&foreground&&video.isPlaying&&abs(video.currentPosition-pos)<=3500){
       lastHand=hand;lastGood=pos;lastResult=result;info.text=result
      }else if(!isDestroyed&&token==epoch&&foreground){invalidate("Расчет устарел")}
     }
    }
   }
  }
 }
 override fun onResume(){super.onResume();foreground=true;handler.post(tick)}
 override fun onPause(){foreground=false;handler.removeCallbacks(tick);if(prepared&&video.isPlaying){video.pause();play.text="Продолжить"};invalidate("Пауза — анализ остановлен");super.onPause()}
 override fun onDestroy(){foreground=false;epoch++;handler.removeCallbacks(tick);video.stopPlayback();worker.execute{recognizer.close()};worker.shutdown();super.onDestroy()}
}
