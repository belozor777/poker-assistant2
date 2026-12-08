package com.pokerassistant.study
import org.json.JSONObject
internal object HistoryMetrics {
 fun describe(hands:List<JSONObject>):String {
  val n=hands.size
  val known=hands.mapNotNull { h -> h.optDouble("net").takeIf { it.isFinite() } }
  val wins=hands.count{it.optString("result")=="win"}
  val folds=hands.count{it.optString("result")=="fold"}
  fun pct(x:Int)=if(n==0) "—" else "%.1f%%".format(100.0*x/n)
  return "Раздач: $n\nВыигрыши: $wins (${pct(wins)})\nФолды: $folds (${pct(folds)})\nПроигрыши: ${hands.count{it.optString("result")=="loss"}}\nИтог: ${if(known.isEmpty()) "нет данных" else "%.2f".format(known.sum())} фишек\nИзвестный итог: ${known.size}/$n"
 }
}
