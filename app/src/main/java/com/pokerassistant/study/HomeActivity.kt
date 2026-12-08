package com.pokerassistant.study

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.*

internal object Palette {
    val bg=Color.rgb(15,23,39)
    val panel=Color.rgb(30,43,62)
    val green=Color.rgb(116,227,173)
    val white=Color.rgb(238,243,250)
    val muted=Color.rgb(171,190,209)
}
internal fun Activity.dp(v:Int)=(v*resources.displayMetrics.density+0.5f).toInt()
internal fun Activity.column()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(20),dp(20),dp(24));setBackgroundColor(Palette.bg)}
internal fun Activity.txt(s:String,size:Float=16f,color:Int=Palette.white,bold:Boolean=false)=TextView(this).apply{text=s;textSize=size;setTextColor(color);if(bold)setTypeface(typeface,Typeface.BOLD);setPadding(0,dp(4),0,dp(4))}
internal fun Activity.tile(title:String,desc:String,action:()->Unit):LinearLayout=LinearLayout(this).apply{
    orientation=LinearLayout.VERTICAL;setPadding(dp(16),dp(14),dp(16),dp(14))
    background=GradientDrawable().apply{setColor(Palette.panel);cornerRadius=dp(16).toFloat()}
    addView(txt(title,19f,Palette.green,true));addView(txt(desc,14f,Palette.muted))
    layoutParams=LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(12)}
    isClickable=true;isFocusable=true;contentDescription="$title. $desc";setOnClickListener{action()}
}
class HomeActivity:Activity(){
    private lateinit var count:TextView
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        val root=column()
        root.addView(txt("♠  Poker Assistant",28f,Palette.green,true))
        root.addView(txt("Персональная студия покера · 1.14 RC1",15f,Palette.muted))
        count=txt("",18f,Palette.white,true);root.addView(count)
        root.addView(tile("Теория игр · CFR","Равновесие в Кун-покере и проверка NashConv"){startActivity(Intent(this,EquilibriumActivity::class.java))})
        root.addView(tile("Тренер решений","Адаптивные упражнения: теория игр, когнитивные ошибки, риск и уверенность"){startActivity(Intent(this,DecisionCoachActivity::class.java))})
        root.addView(tile("Наблюдение и подсказки","Экран или видео: текущая рука и подсказки в процессе просмотра"){startActivity(Intent(this,ObserveActivity::class.java))})
        root.addView(tile("Распознать запись сессии","Последовательный OCR кадров завершенной записи"){startActivity(Intent(this,ReplayScanActivity::class.java))})
        root.addView(tile("Нейросетевая лаборатория","Синтетические сценарии: fold, call, raise; проверка прогноза формулой"){startActivity(Intent(this,StrategyLabActivity::class.java))})
        root.addView(tile("Разобрать скриншот","OCR и расчет завершенной руки без захвата экрана и без обязательного сохранения."){startActivity(Intent(this,ScreenshotActivity::class.java))})
        root.addView(tile("Импорт истории клуба","Пакетный импорт завершенных раздач из англоязычного TXT PokerStars"){startActivity(Intent(this,HistoryImportActivity::class.java))})
        root.addView(tile("Мои раздачи","История, импорт, экспорт и ручная корректировка"){startActivity(Intent(this,ArchiveActivity::class.java))})
        root.addView(tile("Тренировка по истории","Определите комбинацию в одной из сохраненных раздач"){startActivity(Intent(this,PracticeActivity::class.java))})
        root.addView(tile("Разбор истории","Комбинации и учебные вопросы по завершенным рукам"){startActivity(Intent(this,CoachActivity::class.java))})
        root.addView(tile("Защищенная копия","Шифрованный экспорт и восстановление архива"){startActivity(Intent(this,BackupActivity::class.java))})
        root.addView(tile("Мой профиль","Статистика по позициям, размер выборки и темы повторения"){startActivity(Intent(this,ProfileActivity::class.java))})
        root.addView(tile("Компактный просмотр","Маленькое окно с сохраненной раздачей, режим PiP"){startActivity(Intent(this,ReviewActivity::class.java))})
        root.addView(tile("Плавающая статистика","Слева сверху; перетащите PA. Архив или учебный анализ."){
            if(android.provider.Settings.canDrawOverlays(this))startService(Intent(this,HistoryOverlay::class.java))
            else startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+packageName)))
        })
        root.addView(tile("Отключить плавающую статистику","Закрыть системное окно"){stopService(Intent(this,HistoryOverlay::class.java))})
        root.addView(tile("Математика раздачи","Учебный расчет equity, pot odds и EV колла"){startActivity(Intent(this,MathActivity::class.java))})
        root.addView(tile("Учебный стол · текущая рука","Верхняя панель: equity, pot odds, EV и учебный выбор действия"){startActivity(Intent(this,StudyActivity::class.java))})
        root.addView(txt("Работает с завершенными раздачами. Личные данные хранятся на устройстве.",13f,Palette.muted))
        setContentView(ScrollView(this).apply{addView(root)})
    }
    override fun onResume(){super.onResume();val db=ArchiveDb(this);try{count.text="В архиве: ${db.all().size} раздач"}finally{db.close()}}
}
