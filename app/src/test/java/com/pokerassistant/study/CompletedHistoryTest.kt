package com.pokerassistant.study
import org.junit.Test
import org.junit.Assert.*
class CompletedHistoryTest{
 @Test fun foldedAndIncomplete(){
 val raw="PokerStars Hand #123: Hold'em\nDealt to Hero [As Kh]\nHero: folds\nOther collected 10 from pot\n*** SUMMARY ***\nTotal pot 10\nPokerStars Hand #124: Hold'em\nDealt to Hero [2s 3h]"
 val b=CompletedHistory.parse(raw,"Hero")
 assertEquals(1,b.hands.size);assertEquals("fold",b.hands[0].result);assertEquals("pokerstars:123",b.hands[0].id);assertEquals(1,b.skipped)
 }
 @Test fun win(){val b=CompletedHistory.parse("PokerStars Hand #9: Hold'em\nDealt to Hero [As Ah]\nHero collected 12 from pot\n*** SUMMARY ***\nTotal pot 12\nBoard [2s 3h 4c]","Hero");assertEquals("win",b.hands.single().result)}
}
