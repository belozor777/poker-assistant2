package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.*
class DecisionCoachActivity:Activity(){
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val prefs=getSharedPreferences("decision-learning-v1",MODE_PRIVATE)
  val root=column()
  root.addView(txt("Тренер решений",26f,Palette.green,true))
  root.addView(txt("Учебные задачи. Адаптация по ответам и уверенности, не диагностика мышления или активности мозга. Без денежных ставок.",14f,Palette.muted))
  val remember=CheckBox(this).apply{text="Хранить прогресс локально";isChecked=prefs.getBoolean("optin",false)};root.addView(remember)
  val stats=mutableMapOf<String,DecisionLearning.Stats>();val seen=mutableMapOf<String,Int>()
  fun load(){
   stats.clear();seen.clear()
   if(remember.isChecked){
    DecisionLearning.topics.forEachIndexed{i,t->val n=prefs.getInt("n"+i,0).coerceAtLeast(0);stats[t]=DecisionLearning.Stats(n,prefs.getInt("k"+i,0).coerceIn(0,n),prefs.getString("b"+i,"0")?.toDoubleOrNull()?.takeIf{it.isFinite()&&it>=0}?:0.0)}
    DecisionLearning.questions.forEach{seen[it.id]=prefs.getInt("q"+it.id,0).coerceAtLeast(0)}
   }
  }
  fun save(){if(!remember.isChecked)return;val e=prefs.edit().putBoolean("optin",true);DecisionLearning.topics.forEachIndexed{i,t->val s=stats[t]?:DecisionLearning.Stats();e.putInt("n"+i,s.n).putInt("k"+i,s.correct).putString("b"+i,s.brierSum.toString())};seen.forEach{(id,n)->e.putInt("q"+id,n)};e.apply()}
  load()
  val summary=txt("",13f,Palette.muted);root.addView(summary)
  val topic=txt("",20f,Palette.green,true);root.addView(topic)
  val question=txt("");root.addView(question)
  val options=RadioGroup(this).apply{orientation=RadioGroup.VERTICAL};root.addView(options)
  root.addView(txt("Уверенность в правильности ответа",14f))
  val confidence=SeekBar(this).apply{max=100;progress=60};root.addView(confidence)
  val percent=txt("60%",14f);root.addView(percent)
  confidence.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
   override fun onProgressChanged(b:SeekBar?,v:Int,fromUser:Boolean){percent.text=v.toString()+"%"}
   override fun onStartTrackingTouch(b:SeekBar?){}
   override fun onStopTrackingTouch(b:SeekBar?){}
  })
  val feedback=txt("");root.addView(feedback)
  val check=Button(this).apply{text="Проверить решение"};root.addView(check)
  val next=Button(this).apply{text="Следующая задача"};root.addView(next)
  var current=DecisionLearning.questions.first();var previous:String?=null
  fun profile(){summary.text=DecisionLearning.topics.joinToString("\n"){t->val s=stats[t]?:DecisionLearning.Stats();t+": "+s.correct+"/"+s.n+(if(s.n>=5)" · Brier %.2f".format(s.brierSum/s.n) else " · мало данных")}}
  fun show(){
   current=DecisionLearning.select(stats,seen,previous);previous=current.id
   topic.text=current.topic;question.text=current.text;options.removeAllViews()
   current.options.forEachIndexed{i,s->options.addView(RadioButton(this).apply{id=i+101;text=s;setTextColor(Palette.white)})}
   options.clearCheck();confidence.progress=60;confidence.isEnabled=true;check.isEnabled=true;next.isEnabled=false;feedback.text="";profile()
  }
  check.setOnClickListener{
   val selected=options.checkedRadioButtonId-101
   if(selected !in current.options.indices){feedback.text="Выберите ответ";return@setOnClickListener}
   val ok=selected==current.correct;val probability=confidence.progress/100.0
   stats[current.topic]=(stats[current.topic]?:DecisionLearning.Stats()).update(ok,probability);seen[current.id]=(seen[current.id]?:0)+1;save()
   feedback.text=(if(ok)"Верно. " else "Ответ: "+current.options[current.correct]+". ")+current.explanation+(if(!ok&&probability>=.8)"\nВысокая уверенность при ошибке: проверьте исходные допущения." else "")
   check.isEnabled=false;confidence.isEnabled=false;for(i in 0 until options.childCount)options.getChildAt(i).isEnabled=false;next.isEnabled=true;profile()
  }
  next.setOnClickListener{show()}
  remember.setOnCheckedChangeListener{_,enabled->if(enabled)save() else prefs.edit().clear().apply()}
  root.addView(Button(this).apply{text="Удалить учебный профиль";setOnClickListener{prefs.edit().clear().apply();remember.isChecked=false;stats.clear();seen.clear();previous=null;show()}})
  show();setContentView(ScrollView(this).apply{addView(root)})
 }
}
