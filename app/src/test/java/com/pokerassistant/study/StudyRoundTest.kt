package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class StudyRoundTest{
 @Test fun stages(){
  val r=StudyRound(17);assertEquals(2,r.hero.size);assertEquals(0,r.board.size)
  val hero=r.hero.toList()
  assertTrue(r.advance());val flop=r.board.toList();assertEquals(3,flop.size)
  assertTrue(r.advance());assertEquals(flop,r.board.take(3));assertEquals(4,r.board.size)
  assertTrue(r.advance());assertEquals(5,r.board.size);assertFalse(r.advance())
  assertEquals(hero,r.hero);assertEquals(7,(r.hero+r.board).distinct().size)
  assertEquals(StudyRound(17).hero,hero)
 }
 @Test fun odds(){val r=StudyRound(9);repeat(4){assertTrue(StudyMath.potOdds(r.pot,r.call) in 0.0..1.0);r.advance()}}
}
