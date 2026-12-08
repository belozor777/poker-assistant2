package com.pokerassistant.study
import org.junit.Test
import org.junit.Assert.assertEquals
class HandCategoryTest {
 @Test fun categories(){
 val cases=listOf("As Kd 9c 5h 2s" to 0,"As Ad 9c 5h 2s" to 1,"As Ad 9c 9h 2s" to 2,"As Ad Ac 5h 2s" to 3,"As 2d 3c 4h 5s" to 4,"As Ks 9s 5s 2s" to 5,"As Ad Ac 5h 5s" to 6,"As Ad Ac Ah 2s" to 7,"As Ks Qs Js Ts" to 8,"As Ad Ac Ks Kd Kc 2s" to 6)
 cases.forEach{(cards,rank)->assertEquals(rank,HandCategory.rank(cards.split(" ")))}
 }
 @Test(expected=IllegalArgumentException::class) fun rejectsDuplicates(){HandCategory.rank("As As 9c 5h 2s".split(" "))}
}
