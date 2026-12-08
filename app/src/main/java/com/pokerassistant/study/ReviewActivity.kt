package com.pokerassistant.study

import android.app.Activity
import android.app.PictureInPictureParams
import android.os.Bundle
import android.util.Rational
import android.widget.*
import android.content.pm.PackageManager
import android.graphics.Color

class ReviewActivity: Activity() {
    private lateinit var content:TextView
    private lateinit var controls:LinearLayout
    private var index=0
    private var hands:List<org.json.JSONObject> = emptyList()
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        val db=ArchiveDb(this)
        try { hands=db.all() } finally { db.close() }
        index=(state?.getInt("index") ?: 0).coerceIn(0,(hands.size-1).coerceAtLeast(0))
        val root=LinearLayout(this).apply {orientation=LinearLayout.VERTICAL;setPadding(16,16,16,16);setBackgroundColor(Color.rgb(16,24,39))}
        content=TextView(this).apply {textSize=18f;setTextColor(Color.WHITE)}
        root.addView(content)
        controls=LinearLayout(this).apply {orientation=LinearLayout.VERTICAL}
        root.addView(controls)
        fun button(title:String, action:()->Unit){controls.addView(Button(this).apply {text=title;setOnClickListener{action()}})}
        button("Предыдущая"){if(index>0)index--;render()}
        button("Следующая"){if(index+1<hands.size)index++;render()}
        button("Свернуть в маленькое окно"){
            if(packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)){
                try { if(!enterPictureInPictureMode(PictureInPictureParams.Builder().setAspectRatio(Rational(4,3)).build()))Toast.makeText(this,"Режим недоступен",Toast.LENGTH_SHORT).show() }catch(e:Exception){Toast.makeText(this,"Режим недоступен",Toast.LENGTH_SHORT).show()}
            }else Toast.makeText(this,"Устройство не поддерживает этот режим",Toast.LENGTH_SHORT).show()
        }
        button("Закрыть"){finish()}
        setContentView(root);render()
    }
    private fun render(){
        val h=hands.getOrNull(index)
        content.text=if(h==null)"Архив пуст" else "Завершенная раздача ${index+1}/${hands.size}\nКарты: ${h.optString("cards")}\nСтол: ${h.optString("board")}\nПозиция: ${h.optString("position")}\nИтог: ${when(h.optString("result")){"fold"->"Фолд";"win"->"Выигрыш";"loss"->"Проигрыш";else->"Ничья"}}"
    }
    override fun onSaveInstanceState(out:Bundle){out.putInt("index",index);super.onSaveInstanceState(out)}
    override fun onPictureInPictureModeChanged(inPip:Boolean,config:android.content.res.Configuration){super.onPictureInPictureModeChanged(inPip,config);controls.visibility=if(inPip)android.view.View.GONE else android.view.View.VISIBLE}
}
