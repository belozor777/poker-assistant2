package com.pokerassistant.study
object OverlayBounds {
 fun clamp(x:Int,y:Int,screenW:Int,screenH:Int,windowW:Int,windowH:Int):Pair<Int,Int>{
  val maxX=(screenW-windowW).coerceAtLeast(0)
  val maxY=(screenH*3/5-windowH).coerceAtLeast(0)
  return x.coerceIn(0,maxX) to y.coerceIn(0,maxY)
 }
}
