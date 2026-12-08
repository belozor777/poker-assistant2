package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.ScrollView

class ProfileActivity:Activity(){
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        val root=column()
        root.addView(txt("Мой профиль",26f,Palette.green,true))
        val db=ArchiveDb(this);val hands=try{db.all()}finally{db.close()}
        root.addView(txt(HistoryMetrics.describe(hands),20f,Palette.white,true))
        root.addView(txt("Статистика описывает сохраненные руки, а не качество решений. Неизвестные результаты не считаются нулевыми.",14f,Palette.muted))
        if(hands.isEmpty())root.addView(txt("Добавьте завершенные раздачи, включая фолды."))
        hands.groupBy{it.optString("position","Неизвестно")}.toList().sortedByDescending{it.second.size}.forEach{(position,group)->
            val known=group.filter{!it.isNull("net")}
            val folds=group.count{it.optString("result")=="fold"}
            root.addView(txt(position,20f,Palette.green,true))
            root.addView(txt("${group.size} рук · фолды: $folds · известный итог: ${known.sumOf{it.optDouble("net",0.0)}} фишек (${known.size}/${group.size})"))
            root.addView(txt(if(group.size<100)"Малая выборка: не делайте устойчивых выводов." else "Для оценки решений необходим контекст ставок и действий.",14f,Palette.muted))
        }
        setContentView(ScrollView(this).apply{addView(root)})
    }
}
