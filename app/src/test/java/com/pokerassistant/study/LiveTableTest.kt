package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class LiveTableTest{
 private fun line(s:String,y:Double)=LiveTable.Line(s,.5,y)
 @Test fun flop(){val h=LiveTable.parse(listOf(line("As Kh",.72),line("2c 7d Th",.43),line("Pot 240",.55),line("Call 80",.91)))!!;assertEquals(listOf("As","Kh"),h.hero);assertEquals(3,h.board.size);assertEquals(240.0,h.pot!!,0.0);assertEquals(80.0,h.call!!,0.0)}
 @Test fun missingBoard(){assertNull(LiveTable.parse(listOf(line("As Kh",.72))))}
 @Test fun duplicate(){assertNull(LiveTable.parse(listOf(line("As Kh",.72),line("As 7d Th",.43))))}
 @Test fun stable(){val h=LiveTable.Hand(listOf("As","Kh"),emptyList(),null,null);val s=LiveTable.Stability();assertNull(s.accept(h));assertEquals(h,s.accept(h));assertNull(s.accept(null));assertNull(s.accept(h))}
}
