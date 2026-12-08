package com.pokerassistant.study
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.media.MediaMetadataRetriever
import android.widget.*
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
class ReplayScanActivity:Activity(){
 private val worker=Executors.newSingleThreadExecutor()
 @Volatile private var generation=0
 private lateinit var status:TextView
 private lateinit var output:TextView
 private lateinit var choose:Button
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Распознавание записи сессии",25f,Palette.green,true))
  root.addView(txt("Выберите локальное видео уже завершенной сессии. Анализ каждые 2 секунды, максимум 120 кадров (4 минуты). Только текстовые обозначения карт, без автоматического разделения на свои и общие. Результат требует проверки.",14f,Palette.muted))
  choose=Button(this).apply{text="Выбрать видео";setOnClickListener{startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("video/*").addCategory(Intent.CATEGORY_OPENABLE),41)}}
  root.addView(choose)
  root.addView(Button(this).apply{text="Остановить";setOnClickListener{generation++;choose.isEnabled=true;status.text="Остановлено"}})
  status=txt("");root.addView(status)
  output=txt("",14f);root.addView(output)
  setContentView(ScrollView(this).apply{addView(root)})
 }
 @Deprecated("Activity result API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
  super.onActivityResult(requestCode,resultCode,data)
  val uri=data?.data?:return
  if(requestCode!=41||resultCode!=RESULT_OK||uri.scheme!="content")return
  val current=++generation
  choose.isEnabled=false;status.text="Открытие записи";output.text=""
  worker.execute{
   val retriever=MediaMetadataRetriever()
   val recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
   val lines=mutableListOf<String>()
   try{
    retriever.setDataSource(this,uri)
    val duration=retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?:error("Неизвестная длительность")
    require(duration>0){"Пустая запись"}
    val count=((duration-1)/2000+1).coerceAtMost(120).toInt()
    var previous:List<String>?=null
    for(i in 0 until count){
     if(current!=generation||Thread.currentThread().isInterrupted)break
     val frame=if(android.os.Build.VERSION.SDK_INT>=27)retriever.getScaledFrameAtTime(i*2000000L,MediaMetadataRetriever.OPTION_CLOSEST,720,720) else retriever.getFrameAtTime(i*2000000L,MediaMetadataRetriever.OPTION_CLOSEST)
     if(frame!=null){
      try{
       val text=Tasks.await(recognizer.process(InputImage.fromBitmap(frame,0)),20,TimeUnit.SECONDS).text
       val cards=OcrTokens.cards(text)
       if(cards!=previous){
        lines.add("%02d:%02d — %s".format(i*2/60,i*2%60,cards.joinToString(" ").ifEmpty{"Нет текстовых карт"}))
        previous=cards
       }
      }finally{frame.recycle()}
     }
     val snapshot=lines.joinToString("\n")
     runOnUiThread{if(current==generation&&!isDestroyed){status.text="Кадры: "+(i+1)+"/"+count;output.text=snapshot}}
    }
    runOnUiThread{if(current==generation&&!isDestroyed){status.text="Готово. Проверьте кандидаты; границы раздач не определены.";choose.isEnabled=true}}
   }catch(e:Exception){runOnUiThread{if(current==generation&&!isDestroyed){status.text="Ошибка чтения или OCR";choose.isEnabled=true}}}
   finally{try{recognizer.close()}finally{retriever.release()}}
  }
 }
 override fun onDestroy(){generation++;worker.shutdownNow();super.onDestroy()}
}
