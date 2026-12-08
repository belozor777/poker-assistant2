package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class MultiEquityTest{
 @Test fun sharedBoard(){val e=StudyMath.multiEquity(listOf("2h","3d"),listOf("As","Ks","Qs","Js","Ts"),3,80);assertEquals(80,e.ties);assertEquals(.25,e.share,1e-9)}
 @Test fun nuts(){val e=StudyMath.multiEquity(listOf("As","Ks"),listOf("Qs","Js","Ts","2d","3c"),8,80);assertEquals(80,e.wins);assertEquals(1.0,e.share,0.0)}
 @Test fun headsUpMatches(){val a=listOf("As","Kh");val b=listOf("2c","7d","Th");val e=StudyMath.equity(a,b,80);val m=StudyMath.multiEquity(a,b,1,80);assertEquals(e.wins,m.wins);assertEquals(e.ties,m.ties);assertEquals(e.share,m.share,0.0)}
 @Test(expected=IllegalArgumentException::class) fun invalid(){StudyMath.multiEquity(listOf("As","Kh"),emptyList(),9)}
}
