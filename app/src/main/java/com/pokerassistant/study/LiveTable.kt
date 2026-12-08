package com.pokerassistant.study

object LiveTable {
 data class Line(val text:String,val x:Double,val y:Double)
 data class Hand(val hero:List<String>,val board:List<String>,val pot:Double?,val call:Double?)
 private fun amount(lines:List<Line>,labels:String):Double?{
  val regex=Regex("(?i)^(?:"+labels+")\\s*[:=]?\\s*([0-9]+(?:[.,][0-9]{1,2})?)\\s*$")
  val values=lines.mapNotNull{regex.matchEntire(it.text.trim())?.groupValues?.get(1)?.replace(',','.')?.toDoubleOrNull()}.distinct()
  return values.singleOrNull()?.takeIf{it.isFinite()&&it>=0}
 }
 fun parse(lines:List<Line>):Hand?{
  val center=lines.filter{it.x in .10.. .90}
  fun cards(group:List<Line>)=group.sortedBy{it.x}.flatMap{OcrTokens.cards(it.text.replace(Regex("(?i)(10|[2-9TJQKA])\\s+([♠♥♦♣])"),"$1$2"))}
  val hero=cards(center.filter{it.y in .60.. .88})
  val board=cards(center.filter{it.y in .28.. .57})
  val preflop=lines.any{it.text.trim().equals("preflop",true)||it.text.trim().equals("префлоп",true)}
  if(hero.size!=2||board.size !in listOf(0,3,4,5)||(board.isEmpty()&&!preflop)||(hero+board).distinct().size!=hero.size+board.size)return null
  return Hand(hero,board,amount(lines.filter{it.y in .28.. .70},"pot|total pot|банк"),amount(lines.filter{it.y>=.78},"call|to call|колл"))
 }
 class Stability {
  private var last:Hand?=null
  private var count=0
  fun accept(hand:Hand?):Hand?{
   if(hand==null){last=null;count=0;return null}
   if(hand==last)count++ else{last=hand;count=1}
   return if(count>=2)hand else null
  }
 }
}
