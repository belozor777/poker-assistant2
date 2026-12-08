package com.pokerassistant.study
import android.content.Context
object CognitivePrompt {
 private val advice=listOf("Проверьте первое впечатление и исходные данные.","Оцените решение без знания результата.","Отделите объективный риск от неприятия потерь.","Не переоценивайте последнюю яркую раздачу.","Не пытайтесь компенсировать прошлые потери.","Сравните альтернативы и допущения о сопернике.")
 fun choose(stats:Map<String,DecisionLearning.Stats>):String{
  val topic=DecisionLearning.topics.filter{(stats[it]?.n?:0)>=5}.minByOrNull{stats.getValue(it).estimate}
  if(topic==null)return "Проверка решения: достаточно ли информации? Отделите исход от качества выбора."
  val s=stats.getValue(topic)
  if(s.estimate>.7)return "Проверка решения: перечислите допущения и альтернативы."
  return "Учебное напоминание ("+s.correct+"/"+s.n+"): "+advice[DecisionLearning.topics.indexOf(topic)]
 }
 fun forContext(context:Context):String{
  val prefs=context.getSharedPreferences("decision-learning-v1",Context.MODE_PRIVATE)
  if(!prefs.getBoolean("optin",false))return choose(emptyMap())
  return choose(DecisionLearning.topics.mapIndexed{i,t->val n=prefs.getInt("n"+i,0).coerceAtLeast(0);t to DecisionLearning.Stats(n,prefs.getInt("k"+i,0).coerceIn(0,n))}.toMap())
 }
}
