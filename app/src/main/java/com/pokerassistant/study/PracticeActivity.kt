package com.pokerassistant.study
import android.app.Activity
import android.os.Bundle
import android.widget.*

class PracticeActivity:Activity(){
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        val root=column()
        root.addView(txt("Тренировка по истории",26f,Palette.green,true))
        val db=ArchiveDb(this);val archive=try{db.all()}finally{db.close()}
        val exercises=archive.mapNotNull { h ->
            val cards=(h.optString("cards")+" "+h.optString("board")).trim().split(Regex("\\s+"))
            try{cards to HandCategory.rank(cards)}catch(e:IllegalArgumentException){null}
        }
        val prefs=getSharedPreferences("practice",MODE_PRIVATE)
        val deck=exercises.ifEmpty{listOf(listOf("As","Kh","Ac","9d","4c") to 1,listOf("As","2s","3s","4s","5s") to 8,listOf("Ah","Ad","Ac","Ks","Kd") to 6)}.sortedByDescending{prefs.getInt("miss_"+it.second,0)}
        root.addView(txt(if(exercises.isEmpty())"Учебные примеры: в архиве пока нет подходящих рук." else "Упражнения по вашим сохраненным рукам: ${exercises.size}",15f,Palette.muted))
        val question=txt("",22f,Palette.white,true);root.addView(question)
        val answer=Spinner(this).apply{adapter=ArrayAdapter(this@PracticeActivity,android.R.layout.simple_spinner_dropdown_item,HandCategory.names)}
        root.addView(answer)
        val feedback=txt("");root.addView(feedback)
        var index=0
        var answered=false
        fun show(){answered=false;question.text=deck[index].first.joinToString("  ");feedback.text="";answer.setSelection(0)}
        root.addView(tile("Проверить ответ","Определите лучшую категорию из пяти карт"){
            val correct=deck[index].second
            if(!answered){val key="miss_"+correct;val old=prefs.getInt(key,0);prefs.edit().putInt(key,if(answer.selectedItemPosition==correct)(old-1).coerceAtLeast(0) else (old+1).coerceAtMost(1000)).apply();answered=true}
            feedback.text=(if(answer.selectedItemPosition==correct)"Верно!" else "Повторите комбинации.")+" Ответ: "+HandCategory.names[correct]
        })
        root.addView(tile("Следующее упражнение","Перейти к следующей сохраненной руке"){index=(index+1)%deck.size;show()})
        show();setContentView(ScrollView(this).apply{addView(root)})
    }
}
