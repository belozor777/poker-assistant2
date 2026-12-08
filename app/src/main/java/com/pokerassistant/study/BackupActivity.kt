package com.pokerassistant.study
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class BackupActivity:Activity(){
 private lateinit var password:EditText
 private lateinit var status:TextView
 override fun onCreate(state:Bundle?){
  super.onCreate(state);val root=column()
  root.addView(txt("Защищенная копия",26f,Palette.green,true))
  root.addView(txt("AES-256-GCM. Пароль не сохраняется. Выберите локальную папку или облачный диск в системном диалоге. Утерянный пароль восстановить нельзя."))
  password=EditText(this).apply{hint="Пароль (12+ символов)";inputType=129;isSaveEnabled=false};root.addView(password)
  status=txt("");root.addView(status)
  root.addView(tile("Создать копию","Шифрованный файл .pab"){pick(30)})
  root.addView(tile("Восстановить","Добавляет отсутствующие ID, не удаляет архив"){pick(31)})
  setContentView(ScrollView(this).apply{addView(root)})
 }
 private fun pick(code:Int){
  if(password.length()<12){status.text="Введите пароль от 12 символов";return}
  val intent=Intent(if(code==30)Intent.ACTION_CREATE_DOCUMENT else Intent.ACTION_OPEN_DOCUMENT).setType(if(code==30)"application/octet-stream" else "*/*").addCategory(Intent.CATEGORY_OPENABLE)
  if(code==30)intent.putExtra(Intent.EXTRA_TITLE,"poker-archive.pab")
  startActivityForResult(intent,code)
 }
 @Deprecated("Activity result API")
 override fun onActivityResult(code:Int,result:Int,data:Intent?){
  super.onActivityResult(code,result,data)
  val uri=data?.data ?: return
  if(result!=RESULT_OK||code !in 30..31)return
  val secret=password.text.toString().toCharArray();password.text.clear()
  if(secret.size<12){secret.fill(' ');status.text="Введите пароль и повторите";return}
  status.text="Обработка…"
  Thread{
   val db=ArchiveDb(applicationContext)
   try{
    if(code==30){
     val raw=JSONArray(db.all()).toString().toByteArray(Charsets.UTF_8)
     require(raw.size<=9_999_952)
     val encrypted=BackupCrypto.encrypt(raw,secret)
     contentResolver.openOutputStream(uri)?.use{it.write(encrypted)}?:error("Файл недоступен")
    }else{
     val bytes=contentResolver.openInputStream(uri)?.use{stream->java.io.ByteArrayOutputStream().use{out->val b=ByteArray(8192);while(true){val n=stream.read(b);if(n<0)break;require(out.size()+n<=10_000_000);out.write(b,0,n)};out.toByteArray()}}?:error("Файл недоступен")
     val arr=JSONArray(BackupCrypto.decrypt(bytes,secret).toString(Charsets.UTF_8))
     val items=(0 until arr.length()).map{arr.getJSONObject(it)}
     items.forEach{validate(it)};db.insertAll(items)
    }
    runOnUiThread{if(!isDestroyed)status.text="Готово"}
   }catch(e:Exception){runOnUiThread{if(!isDestroyed)status.text="Ошибка файла, пароля или содержимого. Архив не заменен."}}finally{secret.fill(' ');db.close()}
  }.start()
 }
 private fun validate(h:JSONObject){
  require(h.getString("id").isNotBlank())
  val a=h.getString("cards").split(" ");val b=h.optString("board").let{if(it.isBlank())emptyList() else it.split(" ")}
  require(a.size==2&&b.size in listOf(0,3,4,5)&&(a+b).all{it.matches(Regex("[2-9TJQKA][shdc]"))}&&(a+b).distinct().size==a.size+b.size)
  require(h.getString("result") in listOf("fold","win","loss","tie"))
  require(h.isNull("net")||(h.get("net") is Number&&h.getDouble("net").isFinite()))
 }
}
