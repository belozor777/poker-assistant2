package com.pokerassistant.study

object LiveTable {
 data class Line(val text:String,val x:Double,val y:Double)
 data class Hand(val hero:List<String>,val board:List<String>,val pot:Double?,val call:Double?,val opponents:Int?=null)
 data class Detection(val hand:Hand?,val reason:String)
 private val card=Regex("(?i)(10|[2-9TJQKA])\\s*([shdc♠♥♦♣])")
 private val stages=mapOf("preflop" to 0,"префлоп" to 0,"flop" to 3,"флоп" to 3,"turn" to 4,"терн" to 4,"тёрн" to 4,"river" to 5,"ривер" to 5)
 private fun amount(lines:List<Line>,labels:String):Double?{
  val regex=Regex("(?iu)^(?:"+labels+")\\s*[:=]?\\s*([0-9]+(?:[.,][0-9]{1,2})?)\\s*$")
  val values=lines.mapNotNull{regex.matchEntire(it.text.trim())?.groupValues?.get(1)?.replace(',','.')?.toDoubleOrNull()}.distinct()
  return values.singleOrNull()?.takeIf{it.isFinite()&&it>=0}
 }
 private fun tokens(text:String):List<String>{
  val input=text.replace("\uFE0F","").replace("\uFE0E","").trim()
  val matches=card.findAll(input).toList()
  if(matches.isEmpty()||card.replace(input,"").any{!it.isWhitespace()&&it !in ",|;[]"})return emptyList()
  return matches.map{m->
   val rank=m.groupValues[1].uppercase().replace("10","T")
   val suit=when(m.groupValues[2].lowercase()){"♠"->"s";"♥"->"h";"♦"->"d";"♣"->"c";else->m.groupValues[2].lowercase()}
   rank+suit
  }
 }
 private fun zone(lines:List<Line>):List<String>{
  val ordered=lines.sortedBy{it.x}
  return ordered.flatMap{tokens(it.text)}
 }
 fun detect(lines:List<Line>):Detection{
  val valid=lines.filter{it.x in 0.0..1.0&&it.y in 0.0..1.0}
  val center=valid.filter{it.x in .10.. .90}
  val hero=zone(center.filter{it.y in .60.. .88})
  val board=zone(center.filter{it.y in .28.. .57})
  val stage=valid.mapNotNull{stages[it.text.trim().lowercase()]}.distinct()
  if(hero.size!=2)return Detection(null,"Свои карты: "+hero.size+"/2; проверьте расположение и читаемость мастей")
  if(stage.size>1)return Detection(null,"Противоречивые названия улиц")
  if(board.size !in listOf(0,3,4,5))return Detection(null,"Общие карты: "+board.size+"; неполный кадр")
  if(board.isEmpty()&&stage.singleOrNull()!=0)return Detection(null,"Нет подтверждения префлопа")
  if(stage.isNotEmpty()&&stage.single()!=board.size)return Detection(null,"Карты не соответствуют указанной улице")
  if((hero+board).distinct().size!=hero.size+board.size)return Detection(null,"Повтор карты: расчет заблокирован")
  val n=amount(valid,"opponents|соперников")?.takeIf{it in 1.0..8.0&&it==it.toInt().toDouble()}?.toInt()
  return Detection(Hand(hero,board,amount(valid.filter{it.y in .28.. .70},"pot|total pot|банк"),amount(valid.filter{it.y>=.78},"call|to call|колл"),n),"Кандидаты найдены; требуется повтор кадра")
 }
 fun parse(lines:List<Line>):Hand?=detect(lines).hand
 class Stability {
  private var last:Hand?=null
  private var count=0
  fun accept(hand:Hand?):Hand?{
   if(hand==null){last=null;count=0;return null}
   if(hand==last)count=(count+1).coerceAtMost(2) else{last=hand;count=1}
   return if(count>=2)hand else null
  }
 }
}
