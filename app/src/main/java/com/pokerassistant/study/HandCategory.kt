package com.pokerassistant.study

object HandCategory {
    val names=listOf("Старшая карта","Пара","Две пары","Тройка","Стрит","Флеш","Фулл-хаус","Каре","Стрит-флеш")
    fun rank(cards:List<String>):Int {
        require(cards.size in 5..7 && cards.distinct().size==cards.size && cards.all{it.matches(Regex("[2-9TJQKA][shdc]"))})
        var best=0
        for(a in 0 until cards.size-4) for(b in a+1 until cards.size-3) for(c in b+1 until cards.size-2) for(d in c+1 until cards.size-1) for(e in d+1 until cards.size) {
            val five=listOf(cards[a],cards[b],cards[c],cards[d],cards[e])
            val ranks=five.map{"23456789TJQKA".indexOf(it[0])+2}.sorted()
            val counts=ranks.groupingBy{it}.eachCount().values.sortedDescending()
            val flush=five.map{it[1]}.distinct().size==1
            val straight=ranks.distinct().size==5 && (ranks.last()-ranks.first()==4 || ranks==listOf(2,3,4,5,14))
            val category=when{flush&&straight->8;counts[0]==4->7;counts[0]==3&&counts[1]==2->6;flush->5;straight->4;counts[0]==3->3;counts.count{it==2}==2->2;counts[0]==2->1;else->0}
            best=maxOf(best,category)
        }
        return best
    }
}
