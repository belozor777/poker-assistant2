package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.concurrent.Executors
import java.util.concurrent.Future
import kotlin.random.Random

class StudyActivity:Activity(){
 private val worker=Executors.newSingleThreadExecutor()
 private var pending:Future<*>?=null
 private var generation=0
 private var seed=0
 private lateinit var round:StudyRound
 private fun pretty(cards:List<String>)=cards.joinToString("  "){it[0].toString()+when(it[1]){'s'->"♠";'h'->"♥";'d'->"♦";else->"♣"}}
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  seed=state?.getInt("seed")?:Random.nextInt()
  round=StudyRound(seed);repeat((state?.getInt("street")?:0).coerceIn(0,3)){round.advance()}
  val frame=FrameLayout(this).apply{setBackgroundColor(Palette.bg)}
  val table=column()
  table.addView(txt("Учебный стол · текущая рука",24f,Palette.green,true))
  table.addView(txt("Симулятор без денежных ставок и подключения к клубу. Банк и колл заданы учебным сценарием.",14f,Palette.muted))
  val felt=LinearLayout(this).apply{
   orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(dp(12),dp(20),dp(12),dp(20))
   background=GradientDrawable().apply{setColor(Color.rgb(18,75,55));cornerRadius=dp(30).toFloat()}
  }
  val street=txt("",19f,Palette.white,true);felt.addView(street)
  felt.addView(txt("Общие карты",14f))
  val board=txt("",25f,Palette.white,true);felt.addView(board)
  val bank=txt("",16f);felt.addView(bank)
  felt.addView(txt("Ваши карты",14f))
  val hero=txt("",30f,Palette.white,true);felt.addView(hero)
  table.addView(felt)
  val next=Button(this);table.addView(next)
  val newHand=Button(this).apply{text="Новая учебная раздача"};table.addView(newHand)
  frame.addView(ScrollView(this).apply{addView(table)},FrameLayout.LayoutParams(-1,-1))
  val panel=LinearLayout(this).apply{
   orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(10),dp(14),dp(10))
   background=GradientDrawable().apply{setColor(Color.rgb(30,43,62));cornerRadius=dp(14).toFloat()}
  }
  val bubble=Button(this).apply{text="PA";contentDescription="Открыть статистику текущей учебной руки"}
  val heading=txt("Статистика текущей руки",18f,Palette.green,true);panel.addView(heading)
  val info=txt("",13f);panel.addView(ScrollView(this).apply{addView(info)},LinearLayout.LayoutParams(-1,dp(160)))
  panel.addView(txt("Учебная модель: 1 соперник, 1000 симуляций.",12f,Palette.muted))
  panel.addView(Button(this).apply{text="Свернуть";setOnClickListener{panel.visibility=View.GONE;bubble.visibility=View.VISIBLE}})
  val slider=SeekBar(this).apply{max=30;progress=5;contentDescription="Прозрачность панели"}
  panel.addView(slider)
  slider.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
   override fun onProgressChanged(bar:SeekBar?,value:Int,fromUser:Boolean){panel.alpha=1f-value/100f}
   override fun onStartTrackingTouch(bar:SeekBar?){}
   override fun onStopTrackingTouch(bar:SeekBar?){}
  })
  panel.alpha=.95f
  frame.addView(panel,FrameLayout.LayoutParams(dp(216),-2,Gravity.START or Gravity.TOP).apply{marginStart=dp(8);topMargin=dp(8)})
  frame.addView(bubble,FrameLayout.LayoutParams(dp(60),dp(52),Gravity.START or Gravity.TOP))
  bubble.setOnClickListener{bubble.visibility=View.GONE;panel.visibility=View.VISIBLE}
  panel.visibility=View.GONE
  fun render(){
   val current=++generation
   pending?.cancel(true)
   val cognitive=CognitivePrompt.forContext(this)
   val a=round.hero;val b=round.board;val p=round.pot;val c=round.call;val stage=round.streetName
   street.text=stage;hero.text=pretty(a);board.text=pretty(b).ifEmpty{"Карты еще не открыты"}
   bank.text="Банк: "+p.toInt()+" · колл: "+c.toInt()
   next.text=when(round.street){0->"Открыть флоп";1->"Открыть терн";2->"Открыть ривер";else->"Ривер открыт"}
   next.isEnabled=round.street<3
   info.text=stage+"\nРасчет…"
   pending=worker.submit{
    try{
     val e=StudyMath.equity(a,b,1000,seed)
     val category=if(b.isEmpty())"Две стартовые карты" else HandCategory.names[HandCategory.rank(a+b)]
     val comparison=StrategyModel.compare(e.share,c/p,.5,.25)
     val best=comparison.exact.indices.maxByOrNull{comparison.exact[it]}?:0
     val example="\nУчебный вариант: "+listOf("Fold","Call","Raise")[best]+"\nРейз: +0,5 банка; шанс фолда: 25% (условно)."
     val result=stage+" · "+category+"\n"+("Equity %.1f%%\nВыигрыш %.1f%% · ничья %.1f%%\nПроигрыш %.1f%%\nPot odds %.1f%%\nEV колла %.2f фишек".format(e.share*100,100.0*e.wins/e.trials,100.0*e.ties/e.trials,100.0*e.losses/e.trials,StudyMath.potOdds(p,c)*100,StudyMath.callEv(e.share,p,c)))+example+"\n\n"+cognitive
     runOnUiThread{if(current==generation&&!isDestroyed)info.text=result}
    }catch(e:Exception){runOnUiThread{if(current==generation&&!isDestroyed)info.text="Не удалось рассчитать"}}
   }
  }
  next.setOnClickListener{if(round.advance())render()}
  newHand.setOnClickListener{seed=Random.nextInt();round=StudyRound(seed);render()}
  setContentView(frame);render()
 }
 override fun onSaveInstanceState(out:Bundle){out.putInt("seed",seed);out.putInt("street",round.street);super.onSaveInstanceState(out)}
 override fun onDestroy(){generation++;pending?.cancel(true);worker.shutdownNow();super.onDestroy()}
}
