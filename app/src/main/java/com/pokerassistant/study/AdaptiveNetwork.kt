package com.pokerassistant.study
import kotlin.math.exp
import kotlin.random.Random
object AdaptiveNetwork {
 data class Answer(val topic:Int,val ok:Boolean)
 data class Evaluation(val train:Int,val validation:Int,val neuralBrier:Double,val baselineBrier:Double,val accepted:Boolean,val probabilities:List<Double>)
 private const val count=6
 private const val hidden=4
 private fun sigmoid(x:Double)=1.0/(1.0+exp(-x))
 private class Net{
  private val rng=Random(42)
  private val w=Array(count){DoubleArray(hidden){rng.nextDouble(-.15,.15)}}
  private val b=DoubleArray(hidden)
  private val v=DoubleArray(hidden){rng.nextDouble(-.15,.15)}
  private var c=0.0
  private fun features(t:Int)=DoubleArray(hidden){sigmoid(w[t][it]+b[it])}
  fun predict(t:Int):Double{val h=features(t);return sigmoid(c+h.indices.sumOf{h[it]*v[it]})}
  fun fit(a:Answer){
   val h=features(a.topic);val p=sigmoid(c+h.indices.sumOf{h[it]*v[it]})
   val d=p-(if(a.ok)1.0 else 0.0)
   val lr=.12
   for(i in 0 until hidden){
    val g=d*v[i]*h[i]*(1-h[i])
    v[i]-=lr*d*h[i];w[a.topic][i]-=lr*g;b[i]-=lr*g
   }
   c-=lr*d
  }
 }
 fun evaluate(history:List<Answer>):Evaluation?{
  require(history.all{it.topic in 0 until count})
  if(history.size<40)return null
  val cut=history.size*7/10
  val training=history.take(cut);val validation=history.drop(cut)
  if(training.map{it.topic}.distinct().size!=count||validation.map{it.topic}.distinct().size<3)return null
  val net=Net();val rng=Random(77)
  repeat(24){training.shuffled(rng).forEach{net.fit(it)}}
  val baseline=List(count){i->val rows=training.filter{it.topic==i};(rows.count{it.ok}+1.0)/(rows.size+2.0)}
  fun loss(p:Double,a:Answer):Double{val d=p-(if(a.ok)1.0 else 0.0);return d*d}
  val neural=validation.map{loss(net.predict(it.topic),it)}.average()
  val base=validation.map{loss(baseline[it.topic],it)}.average()
  val accept=neural+.01<base
  return Evaluation(cut,validation.size,neural,base,accept,List(count){if(accept)net.predict(it) else baseline[it]})
 }
}
