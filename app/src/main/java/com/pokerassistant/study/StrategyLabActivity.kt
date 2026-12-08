package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.*
class StrategyLabActivity:Activity(){
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Нейросеть: учебная лаборатория",24f,Palette.green,true))
  root.addView(txt("Синтетическая модель один на один. Банк принят за 1. Вероятность фолда соперника и equity заданы, а не распознаны. Без рейка, повторных рейзов и будущих ставок. Не солвер.",14f,Palette.muted))
  val scenarios=listOf(
   doubleArrayOf(.20,.50,.50,.10),
   doubleArrayOf(.55,.50,.50,.15),
   doubleArrayOf(.35,.25,.75,.65),
   doubleArrayOf(.80,.25,1.0,.20)
  )
  val titles=listOf("Слабая рука / низкая fold equity","Средняя equity","Условный высокий шанс фолда","Высокая equity")
  val selector=Spinner(this).apply{adapter=ArrayAdapter(this@StrategyLabActivity,android.R.layout.simple_spinner_dropdown_item,titles)}
  root.addView(selector)
  val info=txt("");root.addView(info)
  root.addView(tile("Разобрать учебный пример","Сравнение прогноза нейросети с точной формулой"){
   val x=scenarios[selector.selectedItemPosition]
   val z=StrategyModel.compare(x[0],x[1],x[2],x[3])
   val names=listOf("Fold","Call","Raise")
   val best=z.exact.indices.maxByOrNull{z.exact[it]}?:0
   info.text=("Equity %.0f%%; цена колла %.2f; доп. рейз %.2f; шанс фолда %.0f%%\n".format(x[0]*100,x[1],x[2],x[3]*100))+
    names.indices.joinToString("\n"){i->"%s: нейросеть %.3f | формула %.3f банка".format(names[i],z.predicted[i],z.exact[i])}+
    "\nМаксимум в этой учебной модели: "+names[best]+". Это зависит от заданных предположений, не от реальной стратегии соперника."
  })
  setContentView(ScrollView(this).apply{addView(root)})
 }
}
