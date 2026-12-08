package com.pokerassistant.study
import kotlin.random.Random

object StudyMath {
 private val deck="23456789TJQKA".flatMap{r->"shdc".map{s->"$r$s"}}
 private fun encode(category:Int, values:List<Int>):Int {
  var n=category
  repeat(5){i->n=n*15+(values.getOrNull(i)?:0)}
  return n
 }
 private fun five(cards:List<String>):Int {
  val ranks=cards.map{"23456789TJQKA".indexOf(it[0])+2}.sortedDescending()
  val groups=ranks.groupingBy{it}.eachCount().entries.sortedWith(compareByDescending<Map.Entry<Int,Int>>{it.value}.thenByDescending{it.key})
  val flush=cards.all{it[1]==cards[0][1]}
  val straight=if(ranks.distinct().size!=5)0 else if(ranks==listOf(14,5,4,3,2))5 else if(ranks.first()-ranks.last()==4)ranks.first() else 0
  val keys=groups.map{it.key}
  return when{
   flush&&straight>0->encode(8,listOf(straight))
   groups[0].value==4->encode(7,keys)
   groups[0].value==3&&groups[1].value==2->encode(6,keys)
   flush->encode(5,ranks)
   straight>0->encode(4,listOf(straight))
   groups[0].value==3->encode(3,keys)
   groups[0].value==2&&groups[1].value==2->encode(2,keys)
   groups[0].value==2->encode(1,keys)
   else->encode(0,ranks)
  }
 }
 fun rank(cards:List<String>):Int{
  require(cards.size in 5..7 && cards.distinct().size==cards.size && cards.all{it in deck})
  var best=0
  for(a in 0 until cards.size-4)for(b in a+1 until cards.size-3)for(c in b+1 until cards.size-2)for(d in c+1 until cards.size-1)for(e in d+1 until cards.size)best=maxOf(best,five(listOf(cards[a],cards[b],cards[c],cards[d],cards[e])))
  return best
 }
 data class Equity(val wins:Int,val ties:Int,val losses:Int){
  val trials get()=wins+ties+losses
  val share get()=(wins+ties*.5)/trials
 }
 fun equity(hero:List<String>,board:List<String>,trials:Int=1000,seed:Int=42):Equity{
  val known=hero+board
  require(hero.size==2 && board.size in listOf(0,3,4,5) && known.distinct().size==known.size && known.all{it in deck} && trials in 1..10000)
  val available=deck.filter{it !in known}
  val rng=Random(seed)
  var wins=0;var ties=0;var losses=0
  repeat(trials){
   if(Thread.currentThread().isInterrupted)throw java.util.concurrent.CancellationException()
   val draw=available.toMutableList()
   val count=7-board.size
   repeat(count){i->val j=rng.nextInt(i,draw.size);val tmp=draw[i];draw[i]=draw[j];draw[j]=tmp}
   val full=board+draw.take(5-board.size)
   val opponent=draw.subList(5-board.size,count)
   val a=rank(hero+full);val b=rank(opponent+full)
   if(a>b)wins++ else if(a==b)ties++ else losses++
  }
  return Equity(wins,ties,losses)
 }
 data class MultiEquity(val wins:Int,val ties:Int,val losses:Int,val share:Double){
  val trials get()=wins+ties+losses
 }
 fun multiEquity(hero:List<String>,board:List<String>,opponents:Int,trials:Int=1000,seed:Int=42):MultiEquity{
  val known=hero+board
  require(hero.size==2&&board.size in listOf(0,3,4,5)&&known.distinct().size==known.size&&known.all{it in deck}&&opponents in 1..8&&trials in 1..10000)
  val available=deck.filter{it !in known}
  val rng=Random(seed)
  var wins=0;var ties=0;var losses=0;var share=0.0
  repeat(trials){
   if(Thread.currentThread().isInterrupted)throw java.util.concurrent.CancellationException()
   val draw=available.toMutableList();val missing=5-board.size;val count=missing+opponents*2
   repeat(count){i->val j=rng.nextInt(i,draw.size);val tmp=draw[i];draw[i]=draw[j];draw[j]=tmp}
   val full=board+draw.take(missing);val heroRank=rank(hero+full)
   var better=false;var tied=1
   for(i in 0 until opponents){
    val a=missing+i*2;val v=rank(full+draw.subList(a,a+2))
    if(v>heroRank){better=true;break}
    if(v==heroRank)tied++
   }
   if(better)losses++ else if(tied==1){wins++;share+=1.0}else{ties++;share+=1.0/tied}
  }
  return MultiEquity(wins,ties,losses,share/trials)
 }
 fun exactRiver(hero:List<String>,board:List<String>):Equity{
  val known=hero+board
  require(hero.size==2&&board.size==5&&known.distinct().size==7&&known.all{it in deck})
  val remaining=deck.filter{it !in known};val a=rank(known)
  var wins=0;var ties=0;var losses=0
  for(i in 0 until remaining.size-1)for(j in i+1 until remaining.size){
   if(Thread.currentThread().isInterrupted)throw java.util.concurrent.CancellationException()
   val b=rank(board+listOf(remaining[i],remaining[j]))
   if(a>b)wins++ else if(a==b)ties++ else losses++
  }
  return Equity(wins,ties,losses)
 }
 fun potOdds(pot:Double,call:Double):Double{
  require(pot.isFinite()&&call.isFinite()&&pot>=0&&call>=0&&pot+call>0&& (pot+call).isFinite())
  return call/(pot+call)
 }
 fun callEv(equity:Double,pot:Double,call:Double):Double{
  require(equity in 0.0..1.0);potOdds(pot,call)
  return equity*(pot+call)-call
 }
}
