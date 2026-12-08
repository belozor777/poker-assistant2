package com.pokerassistant.study

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class ScreenshotActivity:Activity(){
    private val recognizer by lazy{TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)}
    private var started=false
    private var generation=0
    private lateinit var status:TextView
    private lateinit var output:EditText
    private lateinit var candidates:TextView
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        val root=column()
        root.addView(txt("Разбор скриншота",26f,Palette.green,true))
        root.addView(txt("Только завершенные раздачи. OCR читает текст; карты и ставки необходимо сверить вручную.",15f,Palette.muted))
        root.addView(tile("Выбрать изображение","Из галереи или файлов"){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),20)})
        status=txt("Изображение не выбрано");root.addView(status)
        output=EditText(this).apply{hint="Распознанный текст";minLines=5;setText(state?.getString("ocr") ?: "")};root.addView(output)
        candidates=txt("",14f,Palette.muted);root.addView(candidates)
        root.addView(tile("Найти обозначения карт","Только текстовые обозначения; расположение и масти нужно проверить"){candidates.text=OcrTokens.cards(output.text.toString()).joinToString("  ").ifEmpty{"Текстовые обозначения карт не найдены"}})
        val own=EditText(this).apply{hint="Подтвержденные свои карты: As Kh";setSingleLine(true)}
        val board=EditText(this).apply{hint="Подтвержденный стол: 2c 7d Th";setSingleLine(true)}
        root.addView(own);root.addView(board)
        root.addView(tile("Перенести в архив","Разделите найденные карты на свои и общие; проверьте итог перед сохранением"){
          startActivity(Intent(this,ArchiveActivity::class.java).putExtra("recognizedText",output.text.toString().take(12000)).putExtra("confirmedCards",own.text.toString().trim()).putExtra("confirmedBoard",board.text.toString().trim()))
        })
        setContentView(ScrollView(this).apply{addView(root)})
        if(state==null && intent.action==Intent.ACTION_SEND){
            @Suppress("DEPRECATION")
            val uri=intent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
            if(uri!=null && uri.scheme=="content")recognize(uri) else status.text="Изображение недоступно"
        }
    }
    override fun onSaveInstanceState(out:Bundle){out.putString("ocr",output.text.toString().take(12000));super.onSaveInstanceState(out)}
    @Deprecated("Activity result API")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
        super.onActivityResult(requestCode,resultCode,data)
        val uri=data?.data ?: return
        if(requestCode!=20||resultCode!=RESULT_OK)return
        recognize(uri)
    }
    private fun recognize(uri:android.net.Uri){
        val current=++generation
        status.text="Распознавание…";output.setText("")
        try{
            val image=InputImage.fromFilePath(this,uri)
            started=true
            recognizer.process(image).addOnSuccessListener(this){ result ->
                if(current==generation){output.setText(result.text.take(12000));candidates.text=OcrTokens.cards(result.text).joinToString("  ").ifEmpty{"Карты не распознаны"};status.text=if(result.text.isBlank())"Текст не найден" else "Текст получен. Проверьте его вручную."}
            }.addOnFailureListener(this){if(current==generation)status.text="Ошибка распознавания. Выберите другое изображение."}
        }catch(e:Exception){status.text="Не удалось открыть изображение"}
    }
    override fun onDestroy(){if(started)recognizer.close();super.onDestroy()}
}
