package com.pokerassistant.study
import android.app.Activity
import android.content.Intent
import android.os.Bundle
class ObserveActivity:Activity(){
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  val root=column()
  root.addView(txt("Наблюдение и подсказки",26f,Palette.green,true))
  root.addView(txt("Один учебный аналитический движок, два источника кадров. Подсказки появляются в процессе анализа, без обязательной записи раздач.",15f,Palette.muted))
  root.addView(tile("Экран браузера","Для разрешенной учебной игры без денежных ставок. Системный захват и окно PA слева сверху."){startActivity(Intent(this,ScreenScanActivity::class.java))})
  root.addView(tile("Видео с телефона","Встроенный проигрыватель с подсказками по текущему моменту. Не нужен захват экрана."){startActivity(Intent(this,ObserveVideoActivity::class.java))})
  setContentView(android.widget.ScrollView(this).apply{addView(root)})
 }
}
