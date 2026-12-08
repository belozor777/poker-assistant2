package com.pokerassistant.study

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class StudyActivity:Activity(){
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        val frame=FrameLayout(this).apply{setBackgroundColor(Palette.bg)}
        val table=column()
        table.addView(txt("Учебный стол",26f,Palette.green,true))
        table.addView(txt("Синтетическая раздача • без подключения к игровым приложениям",14f,Palette.muted))
        val felt=LinearLayout(this).apply{
            orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER
            setPadding(dp(16),dp(40),dp(16),dp(40))
            background=GradientDrawable().apply{setColor(Color.rgb(18,75,55));cornerRadius=dp(48).toFloat()}
            addView(txt("Общие карты",16f))
            addView(txt("A♠  9♥  4♣",30f,Palette.white,true))
            addView(txt("Банк: 240 фишек",18f))
            addView(txt("Ваши карты",16f))
            addView(txt("A♥  K♠",30f,Palette.white,true))
        }
        table.addView(felt)
        frame.addView(ScrollView(this).apply{addView(table)},FrameLayout.LayoutParams(-1,-1))
        val panel=LinearLayout(this).apply{
            orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(10),dp(14),dp(10))
            background=GradientDrawable().apply{setColor(Color.argb(225,30,43,62));cornerRadius=dp(14).toFloat()}
        }
        val bubble=Button(this).apply{text="♠";contentDescription="Открыть учебную панель";minWidth=0;minimumWidth=0}
        val close=Button(this).apply{text="Свернуть";setOnClickListener{panel.visibility=View.GONE;bubble.visibility=View.VISIBLE}}
        panel.addView(txt("Учебный помощник",18f,Palette.green,true))
        panel.addView(txt("Топ-пара с кикером K. Сила руки зависит от диапазона соперника и дальнейших карт.",15f))
        panel.addView(txt("Для разбора решения нужны размеры ставок и действия игроков.",13f,Palette.muted))
        panel.addView(close)
        val slider=SeekBar(this).apply{max=45;progress=20;contentDescription="Прозрачность панели"}
        panel.addView(txt("Прозрачность",13f,Palette.muted));panel.addView(slider)
        slider.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(bar:SeekBar?,value:Int,fromUser:Boolean){panel.alpha=1f-value/100f}
            override fun onStartTrackingTouch(bar:SeekBar?){}
            override fun onStopTrackingTouch(bar:SeekBar?){}
        })
        panel.alpha=.8f
        frame.addView(panel,FrameLayout.LayoutParams(dp(280),-2,Gravity.END or Gravity.CENTER_VERTICAL).apply{marginEnd=dp(8)})
        frame.addView(bubble,FrameLayout.LayoutParams(dp(52),dp(56),Gravity.END or Gravity.CENTER_VERTICAL))
        bubble.setOnClickListener{bubble.visibility=View.GONE;panel.visibility=View.VISIBLE}
        panel.visibility=View.GONE
        setContentView(frame)
    }
}
