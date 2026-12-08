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
    private lateinit var own:EditText
    private lateinit var board:EditText
    private lateinit var pot:EditText
    private lateinit var call:EditText
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        val root=column()
        root.addView(txt("Разбор скриншота",26f,Palette.green,true))
        root.addView(txt("Только завершенные раздачи. OCR читает текст; карты и ставки необходимо сверить вручную.",15f,Palette.muted))
        root.addView(tile("Выбрать изображение","Из галереи или файлов"){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),20)})
        status=txt("Изображение не выбрано");root.addView(status)
        output=EditText(this).apply{hint="Распознанный текст";minLines=5;isSaveEnabled=false};root.addView(output)
        candidates=txt("",14f,Palette.muted);root.addView(candidates)
        root.addView(tile("Найти обозначения карт","Только текстовые обозначения; расположение и масти нужно проверить"){candidates.text=OcrTokens.cards(output.text.toString()).joinToString("  ").ifEmpty{"Текстовые обозначения карт не найдены"}})
        own=EditText(this).apply{hint="Подтвержденные свои карты: As Kh";setSingleLine(true);isSaveEnabled=false}
        board=EditText(this).apply{hint="Подтвержденный стол: 2c 7d Th";setSingleLine(true);isSaveEnabled=false}
        root.addView(own);root.addView(board)
        pot=EditText(this).apply{hint="Банк (если известен)";setSingleLine(true);isSaveEnabled=false}
        call=EditText(this).apply{hint="Цена колла (если известна)";setSingleLine(true);isSaveEnabled=false}
        root.addView(pot);root.addView(call)
        root.addView(tile("Проверить и рассчитать","Анализ завершенной руки без записи в архив"){
          val a=own.text.toString().trim();val b=board.text.toString().trim()
          val cards=(a+" "+b).trim().split(Regex("\\s+")).filter{it.isNotBlank()}
          if(a.split(Regex("\\s+")).size!=2||cards.size !in listOf(2,5,6,7)||cards.distinct().size!=cards.size||cards.any{!it.matches(Regex("[2-9TJQKA][shdc]"))}){status.text="Проверьте свои и общие карты";return@tile}
          startActivity(Intent(this,MathActivity::class.java).putExtra("cards",a).putExtra("board",b).putExtra("pot",pot.text.toString().trim()).putExtra("call",call.text.toString().trim()).putExtra("auto",true))
        })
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
    
    @Deprecated("Activity result API")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
        super.onActivityResult(requestCode,resultCode,data)
        val uri=data?.data ?: return
        if(requestCode!=20||resultCode!=RESULT_OK)return
        recognize(uri)
    }
    private fun recognize(uri:android.net.Uri){
        val current=++generation
        status.text="Распознавание…";output.setText("");own.setText("");board.setText("");pot.setText("");call.setText("");candidates.text=""
        try{
            val image=InputImage.fromFilePath(this,uri)
            started=true
            recognizer.process(image).addOnSuccessListener(this){ result ->
                if(current==generation){output.setText(result.text.take(12000));candidates.text=OcrTokens.cards(result.text).joinToString("  ").ifEmpty{"Карты не распознаны"};val lines=result.textBlocks.flatMap{it.lines}.mapNotNull{line->line.boundingBox?.let{b->LiveTable.Line(line.text,b.exactCenterX().toDouble()/image.width,b.exactCenterY().toDouble()/image.height)}};val hand=LiveTable.parse(lines);if(hand!=null){own.setText(hand.hero.joinToString(" "));board.setText(hand.board.joinToString(" "));pot.setText(hand.pot?.toString()?:"");call.setText(hand.call?.toString()?:"")};status.text=if(result.text.isBlank())"Текст не найден" else if(hand==null)"Проверьте кандидаты и заполните свои и общие карты." else "Предварительные данные заполнены. Сверьте их со снимком и нажмите Проверить и рассчитать."}
            }.addOnFailureListener(this){if(current==generation)status.text="Ошибка распознавания. Выберите другое изображение."}
        }catch(e:Exception){status.text="Не удалось открыть изображение"}
    }
    override fun onDestroy(){if(started)recognizer.close();super.onDestroy()}
}
