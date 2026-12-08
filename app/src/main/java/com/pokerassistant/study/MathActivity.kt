package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.*
import java.util.concurrent.Executors
class MathActivity:Activity(){
 private val worker=Executors.newSingleThreadExecutor()
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Математика раздачи",26f,Palette.green,true))
  root.addView(txt("Учебный сценарий или завершенная раздача. Один случайный соперник, без рейка и будущих ставок. Не прогноз прибыли.",14f,Palette.muted))
  fun field(label:String,value:String):EditText{root.addView(txt(label));return EditText(this).apply{setSingleLine(true);setText(value);isSaveEnabled=false;root.addView(this)}}
  val own=field("Две свои карты",intent.getStringExtra("cards")?:"Ah Ks")
  val board=field("Общие карты",intent.getStringExtra("board")?:"As 9h 4c")
  val fromHistory=intent.hasExtra("cards")
  val pot=field("Банк до колла",intent.getStringExtra("pot")?:if(fromHistory)"" else "240")
  val call=field("Цена колла",intent.getStringExtra("call")?:if(fromHistory)"" else "80")
  val output=txt("");root.addView(output)
  val button=Button(this).apply{text="Рассчитать учебный сценарий"};root.addView(button)
  button.setOnClickListener{
   fun parse(s:String)=s.trim().split(Regex("\\s+")).filter{it.isNotBlank()}
   val a=parse(own.text.toString());val b=parse(board.text.toString())
   val p=pot.text.toString().toDoubleOrNull();val c=call.text.toString().toDoubleOrNull()
   
   button.isEnabled=false;output.text="Расчет…"
   worker.execute{
    val result=try{
     val e=StudyMath.equity(a,b)
     val base="Equity: %.1f%%\nВыигрыш: %.1f%% · ничья: %.1f%% · проигрыш: %.1f%%\nМодель: %d симуляций, один случайный соперник.".format(e.share*100,100.0*e.wins/e.trials,100.0*e.ties/e.trials,100.0*e.losses/e.trials,e.trials)
     base+if(p==null||c==null||!p.isFinite()||!c.isFinite()||p<0||c<0||p+c<=0||!(p+c).isFinite())"\nБанк или цена колла неизвестны: EV не рассчитан." else "\nPot odds: %.1f%%\nEV колла: %.2f фишек\nEV фолда: 0\nБез рейка и будущих ставок.".format(StudyMath.potOdds(p,c)*100,StudyMath.callEv(e.share,p,c))
    }catch(ex:IllegalArgumentException){"Проверьте карты, дубликаты, банк и цену колла."}
    runOnUiThread{if(!isDestroyed){output.text=result;button.isEnabled=true}}
   }
  }
  setContentView(ScrollView(this).apply{addView(root)})
  if(intent.getBooleanExtra("auto",false))button.performClick()
 }
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}
