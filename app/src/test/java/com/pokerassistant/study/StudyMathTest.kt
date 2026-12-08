package com.pokerassistant.study
import org.junit.Test
import org.junit.Assert.*
class StudyMathTest{
 @Test fun kicker(){assertTrue(StudyMath.rank(listOf("As","Ad","Kh","9c","2s"))>StudyMath.rank(listOf("Ah","Ac","Qh","9d","2c")))}
 @Test fun wheel(){assertTrue(StudyMath.rank(listOf("2s","3d","4h","5c","6s"))>StudyMath.rank(listOf("As","2d","3h","4c","5s")))}
 @Test fun boardTie(){val e=StudyMath.equity(listOf("2h","3d"),listOf("As","Ks","Qs","Js","Ts"),50);assertEquals(50,e.ties);assertEquals(.5,e.share,0.0)}
 @Test fun exactRiverTie(){val e=StudyMath.exactRiver(listOf("2h","3d"),listOf("As","Ks","Qs","Js","Ts"));assertEquals(990,e.trials);assertEquals(990,e.ties);assertEquals(.5,e.share,0.0)}
 @Test fun exactRiverNuts(){val e=StudyMath.exactRiver(listOf("As","Ks"),listOf("Qs","Js","Ts","2d","3c"));assertEquals(990,e.wins);assertEquals(1.0,e.share,0.0)}
 @Test fun odds(){assertEquals(.25,StudyMath.potOdds(240.0,80.0),1e-9);assertEquals(48.0,StudyMath.callEv(.4,240.0,80.0),1e-9)}
 @Test(expected=IllegalArgumentException::class) fun duplicate(){StudyMath.equity(listOf("As","As"),emptyList())}
}
