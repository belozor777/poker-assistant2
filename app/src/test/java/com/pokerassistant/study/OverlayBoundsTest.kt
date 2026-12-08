package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class OverlayBoundsTest{
 @Test fun clamps(){assertEquals(0 to 0,OverlayBounds.clamp(-20,-30,1000,2000,200,300));assertEquals(800 to 900,OverlayBounds.clamp(9999,9999,1000,2000,200,300))}
 @Test fun smallScreen(){assertEquals(0 to 0,OverlayBounds.clamp(40,40,100,100,200,300))}
}
