package com.pokerassistant.study
import kotlin.random.Random
class StudyRound(seed:Int){
 private val deck="23456789TJQKA".flatMap{r->"shdc".map{s->"$r$s"}}.shuffled(Random(seed))
 val hero=deck.take(2)
 private val community=deck.drop(2).take(5)
 var street=0
  private set
 val board get()=community.take(listOf(0,3,4,5)[street])
 val streetName get()=listOf("Префлоп","Флоп","Терн","Ривер")[street]
 val pot get()=listOf(60.0,240.0,420.0,600.0)[street]
 val call get()=listOf(20.0,80.0,120.0,150.0)[street]
 fun advance():Boolean{if(street==3)return false;street++;return true}
}
