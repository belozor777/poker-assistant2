package com.pokerassistant.study
object CompletedHistory {
 data class Hand(val id:String,val cards:String,val board:String,val result:String,val notes:String)
 data class Batch(val hands:List<Hand>,val skipped:Int)
 private val token=Regex("[2-9TJQKA][shdc]")
 private fun cards(s:String)=s.trim().split(Regex("\\s+")).filter{it.isNotEmpty()}
 fun parse(text:String,hero:String):Batch{
  require(hero.isNotBlank())
  val starts=Regex("(?m)^PokerStars Hand #(\\d+):").findAll(text).toList()
  val out=mutableListOf<Hand>();var skipped=0
  starts.forEachIndexed { i,m ->
   val block=text.substring(m.range.first,starts.getOrNull(i+1)?.range?.first?:text.length)
   val summary=block.substringAfter("*** SUMMARY ***","")
   val own=Regex("(?m)^Dealt to "+Regex.escape(hero)+" \\[([^\\]]+)\\]").find(block)?.groupValues?.get(1)
   val board=Regex("(?m)^Board \\[([^\\]]+)\\]").find(summary)?.groupValues?.get(1) ?: ""
   val a=cards(own?:"");val b=cards(board)
   val valid=block.lineSequence().first().contains("Hold'em") && summary.contains("Total pot ") && a.size==2 && b.size in listOf(0,3,4,5) && (a+b).all{token.matches(it)} && (a+b).distinct().size==a.size+b.size
   val fold=Regex("(?m)^"+Regex.escape(hero)+": folds(?:\\s|$)").containsMatchIn(block)
   val collected=Regex("(?m)^"+Regex.escape(hero)+" collected ").containsMatchIn(block)
   val collectionCount=Regex("(?m)^.+ collected .+ from (?:main |side )?pot").findAll(block).count()
   if(!valid || collectionCount!=1){skipped++}else{
    val result=when{fold&&!collected->"fold";collected&&!fold->"win";!collected&&!fold->"loss";else->null}
    if(result==null){skipped++}else out.add(Hand("pokerstars:"+m.groupValues[1],a.joinToString(" "),b.joinToString(" "),result,block.take(12000)))
   }
  }
  return Batch(out,skipped)
 }
}
