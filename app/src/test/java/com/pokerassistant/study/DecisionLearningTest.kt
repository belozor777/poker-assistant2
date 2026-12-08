package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class DecisionLearningTest{
 @Test fun confidence(){val s=DecisionLearning.Stats().update(false,.9).update(true,.8);assertEquals(2,s.n);assertEquals(1,s.correct);assertEquals(.85,s.brierSum,1e-9)}
 @Test fun coverage(){val s=DecisionLearning.topics.associateWith{DecisionLearning.Stats(4,4,0.0)}.toMutableMap();s["Искажения"]=DecisionLearning.Stats(4,0,0.0);val q=DecisionLearning.select(s,emptyMap(),null);assertEquals("Искажения",q.topic);assertNotEquals(q.id,DecisionLearning.select(s,emptyMap(),q.id).id)}
 @Test fun bank(){assertEquals(6,DecisionLearning.topics.size);assertEquals(12,DecisionLearning.questions.map{it.id}.distinct().size);assertTrue(DecisionLearning.questions.all{it.correct in it.options.indices})}
}
