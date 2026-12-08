package com.pokerassistant.study
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import org.json.JSONObject
class HistoryImportActivity:Activity(){
 private lateinit var name:EditText
 private lateinit var status:TextView
 private var pending:CompletedHistory.Batch?=null
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Импорт истории",26f,Palette.green,true))
  root.addView(txt("Англоязычный экспорт PokerStars завершенных раздач. Не поддерживает все форматы и разделенные банки. Данные остаются на телефоне.",14f,Palette.muted))
  name=EditText(this).apply{hint="Ваше точное имя в истории";setSingleLine(true)};root.addView(name)
  root.addView(tile("Выбрать файл","TXT, до 5 МБ"){if(name.text.isBlank()){status.text="Укажите имя"}else startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("text/*").addCategory(Intent.CATEGORY_OPENABLE),31)})
  status=txt("");root.addView(status)
  root.addView(tile("Сохранить весь распознанный пакет","Повторные ID раздач игнорируются"){
   val batch=pending
   if(batch==null){status.text="Сначала выберите файл"}else{
    val db=ArchiveDb(this)
    try{
     val before=db.all().size
     db.insertAll(batch.hands.map{h->JSONObject().put("id",h.id).put("date","").put("cards",h.cards).put("board",h.board).put("position","Неизвестно").put("result",h.result).put("net",JSONObject.NULL).put("notes",h.notes)})
     status.text="Добавлено: "+(db.all().size-before)+"; пропущено при разборе: "+batch.skipped
     pending=null
    }catch(e:Exception){status.text=e.message?:"Ошибка сохранения"}finally{db.close()}
   }
  })
  setContentView(ScrollView(this).apply{addView(root)})
 }
 @Deprecated("Activity result API")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
  super.onActivityResult(requestCode,resultCode,data)
  if(requestCode!=31||resultCode!=RESULT_OK)return
  pending=null
  try{
   val uri=data?.data?:error("Нет файла")
   val raw=contentResolver.openInputStream(uri)?.use{input->java.io.ByteArrayOutputStream().also{out->val buffer=ByteArray(8192);while(true){val n=input.read(buffer);if(n<0)break;require(out.size()+n<=5_000_000){"Файл слишком большой"};out.write(buffer,0,n)}}.toString("UTF-8")}?:error("Нет доступа")
   val batch=CompletedHistory.parse(raw,name.text.toString().trim());pending=batch
   status.text="Распознано: "+batch.hands.size+"; пропущено: "+batch.skipped+"\n"+batch.hands.take(8).joinToString("\n"){it.cards+" | "+it.board+" | "+it.result}
  }catch(e:Exception){status.text=e.message?:"Ошибка импорта"}
 }
}
