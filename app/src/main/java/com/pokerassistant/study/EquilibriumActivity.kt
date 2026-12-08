package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.*
import java.util.concurrent.Executors
class EquilibriumActivity:Activity(){
 private val worker=Executors.newSingleThreadExecutor()
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Теория игр · CFR",26f,Palette.green,true))
  root.addView(txt("Кун-покер: два игрока, три карты J/Q/K, анте 1, одна возможная ставка 1, без рейзов. Это учебная игра с неполной информацией, не солвер Texas Hold’em.",14f,Palette.muted))
  val result=txt("Нажмите для расчета");root.addView(result)
  val start=Button(this).apply{text="Вычислить равновесие (10 000 итераций)"};root.addView(start)
  start.setOnClickListener{
   start.isEnabled=false;result.text="Расчет CFR…"
   worker.execute{
    val message=try{
     val z=KuhnCfr.solve()
     "EV первого игрока: %.4f (теория: −0,0556)\nNashConv: %.4f (меньше — лучше)\n\n".format(z.value,z.gap)+z.policy.entries.joinToString("\n"){(k,v)->
      val rank=listOf("J","Q","K")[k[0].digitToInt()];val h=k.substringAfter(":")
      val who=when(h){""->"Игрок 1, начало";"c"->"Игрок 2 после чека";"b"->"Игрок 2 против ставки";else->"Игрок 1 против ставки"}
      val labels=if(h=="b"||h=="cb")"Fold / Call" else "Check / Bet"
      "%s · %s\n%s: %.1f%% / %.1f%%".format(who,rank,labels,100*v[0],100*v[1])
     }
    }catch(_:Exception){"Расчет не выполнен"}
    runOnUiThread{if(!isDestroyed){result.text=message;start.isEnabled=true}}
   }
  }
  setContentView(ScrollView(this).apply{addView(root)})
 }
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}
