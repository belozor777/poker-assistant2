package com.pokerassistant.study
object OcrTokens {
    fun cards(text:String):List<String> = Regex("(?<![A-Za-z0-9])(10|[2-9TJQKA])([shdc♠♥♦♣])(?![A-Za-z0-9])",RegexOption.IGNORE_CASE).findAll(text).map { m ->
        val rank=m.groupValues[1].uppercase().replace("10","T")
        val suit=when(m.groupValues[2].lowercase()){"♠"->"s";"♥"->"h";"♦"->"d";"♣"->"c";else->m.groupValues[2].lowercase()}
        rank+suit
    }.distinct().toList()
}
