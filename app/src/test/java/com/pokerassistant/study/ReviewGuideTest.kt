package com.pokerassistant.study
import org.junit.Assert.*
import org.junit.Test
class ReviewGuideTest {
 @Test fun context(){val x=ReviewGuide.lessons("BB","fold",3,"");assertEquals(listOf("Блайнды","Флоп","Фолд","Недостаточно контекста"),x.map{it.title})}
 @Test fun river(){val x=ReviewGuide.lessons("BTN","loss",5,"notes");assertEquals(listOf("Поздняя позиция","Ривер","Проигрыш"),x.map{it.title})}
}
