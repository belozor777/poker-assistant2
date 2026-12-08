package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.ScrollView

class CoachActivity:Activity(){
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Разбор завершенных рук",26f,Palette.green,true))
  root.addView(txt("Контекстный учебный анализ по позиции, улице и исходу; локальные правила, не языковая модель. Исход руки не доказывает качество решения.",14f,Palette.muted))
  val db=ArchiveDb(this);val hands=try{db.all()}finally{db.close()}
  if(hands.isEmpty())root.addView(txt("Добавьте завершенные раздачи."))
  hands.take(100).forEach{h->
    val cards=(h.optString("cards")+" "+h.optString("board")).trim().split(Regex("\\s+"))
    val category=try{HandCategory.names[HandCategory.rank(cards)]}catch(e:IllegalArgumentException){"Недостаточно подтвержденных карт"}
    root.addView(txt(h.optString("cards")+" | "+h.optString("board"),20f,Palette.green,true))
    root.addView(txt(category))
    root.addView(txt("Позиция: "+h.optString("position")+" • Итог: "+h.optString("result"),14f,Palette.muted))
    val board=h.optString("board").trim().split(Regex("\\s+")).filter{it.isNotBlank()}
    root.addView(tile("Математический разбор","Укажите исторический банк и цену колла"){startActivity(android.content.Intent(this,MathActivity::class.java).putExtra("cards",h.optString("cards")).putExtra("board",h.optString("board")))})
    ReviewGuide.lessons(h.optString("position"),h.optString("result"),board.size,h.optString("notes")).forEach{lesson->
      root.addView(txt(lesson.title,16f,Palette.green,true))
      root.addView(txt(lesson.instruction,15f))
    }
  }
  setContentView(ScrollView(this).apply{addView(root)})
 }
}
