package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class KuhnCfrTest{
 @Test fun equilibrium(){val r=KuhnCfr.solve(10000);assertEquals(12,r.policy.size);assertEquals(-1.0/18,r.value,.02);assertTrue(r.gap<.05);r.policy.values.forEach{assertEquals(1.0,it.sum(),1e-9);assertTrue(it.all{x->x in 0.0..1.0})}}
}
