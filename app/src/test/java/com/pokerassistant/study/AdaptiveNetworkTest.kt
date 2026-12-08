package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class AdaptiveNetworkTest{
 @Test fun insufficient(){assertNull(AdaptiveNetwork.evaluate(List(39){AdaptiveNetwork.Answer(it%6,true)}))}
 @Test fun evaluation(){val rows=List(120){AdaptiveNetwork.Answer(it%6,it%6<3)};val a=AdaptiveNetwork.evaluate(rows)!!;assertEquals(84,a.train);assertEquals(36,a.validation);assertEquals(6,a.probabilities.size);assertTrue(a.probabilities.all{it in 0.0..1.0});assertEquals(a.neuralBrier+.01<a.baselineBrier,a.accepted);assertEquals(a,AdaptiveNetwork.evaluate(rows))}
 @Test fun noPsychDiagnosis(){assertTrue(CognitivePrompt.choose(emptyMap()).contains("Проверка решения"))}
}
