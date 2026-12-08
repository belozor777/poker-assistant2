package com.pokerassistant.study

import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal class ArchiveDb(context: Context): SQLiteOpenHelper(context,"archive.db",null,1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE hands (id TEXT PRIMARY KEY, payload TEXT NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion:Int,newVersion:Int) { error("Unsupported migration") }
    fun all(): List<JSONObject> {
        val result=mutableListOf<JSONObject>()
        readableDatabase.rawQuery("SELECT payload FROM hands ORDER BY rowid DESC",null).use { c ->
            while(c.moveToNext()) result.add(JSONObject(c.getString(0)))
        }
        return result
    }
    fun insertAll(items: List<JSONObject>) {
        val db=writableDatabase
        db.beginTransaction()
        try {
            items.forEach { h ->
                val v=ContentValues().apply { put("id",h.getString("id"));put("payload",h.toString()) }
                db.insertWithOnConflict("hands",null,v,SQLiteDatabase.CONFLICT_IGNORE)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    fun remove(id:String) { writableDatabase.delete("hands","id=?",arrayOf(id)) }
}
class ArchiveActivity: Activity() {
    private lateinit var db:ArchiveDb
    private lateinit var root:LinearLayout
    private lateinit var list:LinearLayout
    private lateinit var stats:TextView
    private val positions=arrayOf("Неизвестно","BTN","SB","BB","UTG","HJ","CO")
    private val results=arrayOf("fold","win","loss","tie")
    private val resultNames=arrayOf("Фолд","Выигрыш","Проигрыш","Ничья")
    private fun label(s:String)=TextView(this).apply { text=s;textSize=16f;setTextColor(Color.WHITE);setPadding(0,8,0,8) }
    private fun field(s:String)=EditText(this).apply { hint=s;setSingleLine(true) }
    private fun button(s:String, action:()->Unit)=Button(this).apply { text=s;setOnClickListener { action() } }
    private fun notifyUser(s:String){Toast.makeText(this,s,Toast.LENGTH_LONG).show()}
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        db=ArchiveDb(this)
        root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setPadding(24,24,24,24);setBackgroundColor(Color.rgb(16,24,39)) }
        setContentView(ScrollView(this).apply { addView(root) })
        root.addView(label("♠ Poker Assistant · 0.2").apply { textSize=26f })
        root.addView(label("Архив завершенных раздач"))
        val cards=field("Ваши карты: As Kh");val board=field("Стол: 2c 7d Th")
        cards.setText(intent.getStringExtra("confirmedCards") ?: "")
        board.setText(intent.getStringExtra("confirmedBoard") ?: "")
        val position=Spinner(this).apply { adapter=ArrayAdapter(this@ArchiveActivity,android.R.layout.simple_spinner_dropdown_item,positions) }
        val result=Spinner(this).apply { adapter=ArrayAdapter(this@ArchiveActivity,android.R.layout.simple_spinner_dropdown_item,resultNames) }
        val net=field("Итог в фишках (необязательно)")
        val notes=EditText(this).apply { hint="Действия, ставки, заметки";minLines=2;setText(intent.getStringExtra("recognizedText") ?: "") }
        root.addView(cards);root.addView(board);root.addView(position);root.addView(result);root.addView(net);root.addView(notes)
        root.addView(button("Сохранить завершенную раздачу"){
            try {
                val h=JSONObject().put("id",UUID.randomUUID().toString()).put("date",java.time.Instant.now().toString()).put("cards",cards.text.toString().trim()).put("board",board.text.toString().trim()).put("position",positions[position.selectedItemPosition]).put("result",results[result.selectedItemPosition]).put("notes",notes.text.toString())
                val n=net.text.toString().trim()
                h.put("net",if(n.isEmpty()) JSONObject.NULL else n.toDouble())
                validate(h);db.insertAll(listOf(h));cards.text.clear();board.text.clear();net.text.clear();notes.text.clear();refresh()
            } catch(e:Exception){notifyUser(e.message?:"Ошибка сохранения")}
        })
        root.addView(button("Экспорт JSON"){
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json").putExtra(Intent.EXTRA_TITLE,"poker-hands.json"),10)
        })
        root.addView(button("Импорт JSON"){
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE),11)
        })
        root.addView(button("Компактный просмотр архива"){
            startActivity(Intent(this,ReviewActivity::class.java))
        })
        root.addView(button("Старый архив / экспорт из версии 0.1"){startActivity(Intent(this,MainActivity::class.java))})
        stats=label("");root.addView(stats)
        list=LinearLayout(this).apply {orientation=LinearLayout.VERTICAL};root.addView(list);refresh()
    }
    private fun validate(h:JSONObject) {
        require(h.getString("id").isNotBlank()) {"Нет ID"}
        val a=h.getString("cards").split(" ")
        val b=h.optString("board").let {if(it.isBlank()) emptyList() else it.split(" ")}
        require(a.size==2 && b.size in listOf(0,3,4,5) && (a+b).all {it.matches(Regex("[2-9TJQKA][shdc]"))} && (a+b).distinct().size==a.size+b.size) {"Проверьте карты"}
        require(h.getString("result") in results) {"Неизвестный итог"}
        require(h.isNull("net") || (h.get("net") is Number && h.getDouble("net").isFinite())) {"Некорректное число"}
    }
    private fun refresh() {
        val hands=db.all();val known=hands.filter {!it.isNull("net")}
        stats.text="Раздач: ${hands.size} · фолдов: ${hands.count {it.optString("result")=="fold"}}\nИтог известных рук: ${known.sumOf {it.getDouble("net")}} фишек (${known.size}/${hands.size})\n"+hands.groupBy {it.optString("position","Неизвестно")}.entries.joinToString("\n"){(p,g)->"$p: ${g.size} рук; фолды ${g.count {it.optString("result")=="fold"}}"}
        list.removeAllViews()
        hands.forEach {h->
            list.addView(label("${h.optString("cards")} | ${h.optString("board")} | ${h.optString("position")} | ${h.optString("result")}\n${h.optString("notes")}"))
            list.addView(button("Удалить"){AlertDialog.Builder(this).setMessage("Удалить эту раздачу?").setNegativeButton("Отмена",null).setPositiveButton("Удалить"){_,_->db.remove(h.getString("id"));refresh()}.show()})
        }
    }
    @Deprecated("Activity result API")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        val uri=data?.data ?: return
        if(resultCode!=RESULT_OK)return
        try {
            when(requestCode){
                10->contentResolver.openOutputStream(uri)?.use {it.write(JSONArray(db.all()).toString(2).toByteArray(Charsets.UTF_8))} ?: error("Файл недоступен")
                11->{
                    val raw=contentResolver.openInputStream(uri)?.use { java.io.ByteArrayOutputStream().also { out -> val buf=ByteArray(8192); while(true){ val count=it.read(buf); if(count<0)break; require(out.size()+count<=10_000_000){"Файл слишком большой"};out.write(buf,0,count) } }.toByteArray() } ?: error("Файл недоступен")
                    require(raw.size<=10_000_000) {"Файл слишком большой"}
                    val arr=JSONArray(raw.toString(Charsets.UTF_8))
                    val items=(0 until arr.length()).map{arr.getJSONObject(it).also(::validate)}
                    db.insertAll(items);refresh()
                }
            }
            notifyUser("Готово")
        }catch(e:Exception){notifyUser(e.message?:"Ошибка файла")}
    }
    override fun onDestroy(){db.close();super.onDestroy()}
}
