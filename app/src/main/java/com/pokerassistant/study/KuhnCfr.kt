package com.pokerassistant.study
import kotlin.math.abs
object KuhnCfr {
 data class Result(val policy:Map<String,List<Double>>,val value:Double,val gap:Double)
 private val deals=(0..2).flatMap{a->(0..2).filter{it!=a}.map{b->a to b}}
 private val keys0=(0..2).flatMap{listOf(it.toString()+":",it.toString()+":cb")}
 private val keys1=(0..2).flatMap{listOf(it.toString()+":c",it.toString()+":b")}
 private val keys=keys0+keys1
 private fun terminal(a:Int,b:Int,h:String):Double?{
  val sign=if(a>b)1.0 else -1.0
  return when(h){"cc"->sign;"bf"->1.0;"bc","cbc"->2*sign;"cbf"->-1.0;else->null}
 }
 private fun actions(h:String)=if(h=="b"||h=="cb")listOf("f","c") else listOf("c","b")
 private fun key(a:Int,b:Int,h:String)=if(h.length%2==0)a.toString()+":"+h else b.toString()+":"+h
 private fun average(map:Map<String,DoubleArray>)=map.mapValues{(_,v)->val sum=v.sum();if(sum>0)v.map{it/sum} else listOf(.5,.5)}
 private fun value(policy:Map<String,List<Double>>):Double{
  fun walk(a:Int,b:Int,h:String):Double{
   terminal(a,b,h)?.let{return it}
   val q=policy.getValue(key(a,b,h))
   return actions(h).mapIndexed{i,x->q[i]*walk(a,b,h+x)}.sum()
  }
  return deals.sumOf{(a,b)->walk(a,b,"")}/deals.size
 }
 fun solve(iterations:Int=10000):Result{
  require(iterations in 1..50000)
  val regret=keys.associateWith{DoubleArray(2)}
  val totals=keys.associateWith{DoubleArray(2)}
  repeat(iterations){
   if(Thread.currentThread().isInterrupted)throw java.util.concurrent.CancellationException()
   val strategy=average(regret.mapValues{(_,v)->DoubleArray(2){i->v[i].coerceAtLeast(0.0)}})
   val delta=keys.associateWith{DoubleArray(2)}
   fun walk(a:Int,b:Int,h:String,r0:Double,r1:Double):Double{
    terminal(a,b,h)?.let{return it}
    val p=h.length%2;val k=key(a,b,h);val q=strategy.getValue(k)
    val u=actions(h).mapIndexed{i,x->walk(a,b,h+x,if(p==0)r0*q[i] else r0,if(p==1)r1*q[i] else r1)}
    val v=q[0]*u[0]+q[1]*u[1]
    for(i in 0..1){
     delta.getValue(k)[i]+=(if(p==0)r1 else -r0)*(u[i]-v)/6
     totals.getValue(k)[i]+=(if(p==0)r0 else r1)*q[i]/6
    }
    return v
   }
   deals.forEach{(a,b)->walk(a,b,"",1.0,1.0)}
   keys.forEach{k->for(i in 0..1)regret.getValue(k)[i]+=delta.getValue(k)[i]}
  }
  val policy=average(totals);val v=value(policy)
  fun best(ks:List<String>,max:Boolean):Double{
   var out=if(max)Double.NEGATIVE_INFINITY else Double.POSITIVE_INFINITY
   for(mask in 0 until (1 shl ks.size)){
    val candidate=policy.toMutableMap()
    ks.forEachIndexed{i,k->candidate[k]=if(mask and (1 shl i)==0)listOf(1.0,0.0) else listOf(0.0,1.0)}
    val x=value(candidate);out=if(max)maxOf(out,x) else minOf(out,x)
   }
   return out
  }
  return Result(policy,v,(best(keys0,true)-best(keys1,false)).coerceAtLeast(0.0))
 }
}
