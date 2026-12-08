package com.pokerassistant.study
import org.junit.Test
import org.junit.Assert.*
import kotlin.random.Random
import kotlin.math.abs
class StrategyModelTest{
 @Test fun heldOut(){val rng=Random(2027);var sum=0.0;var matches=0
 repeat(1000){
  val z=StrategyModel.compare(rng.nextDouble(),rng.nextDouble(),2*rng.nextDouble(),rng.nextDouble())
  sum+=abs(z.predicted[1]-z.exact[1])+abs(z.predicted[2]-z.exact[2])
  if(z.predicted.indices.maxByOrNull{z.predicted[it]}==z.exact.indices.maxByOrNull{z.exact[it]})matches++
 }
 assertTrue(sum/2000<.03);assertTrue(matches>=950)
 }
 @Test(expected=IllegalArgumentException::class) fun bounds(){StrategyModel.compare(1.1,.5,.5,.5)}
}
