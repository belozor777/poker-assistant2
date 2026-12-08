package com.pokerassistant.study
object LiveStudyEngine {
 fun describe(h:LiveTable.Hand):String{
  val exact=h.board.size==5&&(h.opponents==null||h.opponents==1)
  val n=h.opponents?:1
  val e=if(exact){val v=StudyMath.exactRiver(h.hero,h.board);StudyMath.MultiEquity(v.wins,v.ties,v.losses,v.share)}else StudyMath.multiEquity(h.hero,h.board,n,1000)
  val stage=when(h.board.size){0->"Префлоп";3->"Флоп";4->"Терн";else->"Ривер"}
  val category=if(h.board.isEmpty())"Стартовые карты" else HandCategory.names[HandCategory.rank(h.hero+h.board)]
  val top="Учебный режим · "+stage+"\nСвои: "+h.hero.joinToString(" ")+"\nСтол: "+h.board.joinToString(" ").ifEmpty{"—"}+"\n"+category+
    "\nEquity %.1f%% · победа %.1f%%\nНичья %.1f%%".format(100*e.share,100.0*e.wins/e.trials,100.0*e.ties/e.trials)+"\nСоперники: "+(h.opponents?.toString()?:"1 (допущение)")+(if(exact)"\n990 комбинаций соперника (точно)" else "\n1000 симуляций; погрешность до ~3 п.п. (95%, прибл.)")
  val p=h.pot;val c=h.call
  if(p==null||c==null||p<=0||!(p+c).isFinite())return top+"\nБанк/колл не распознаны. Нет совета по действию.\nСлучайные руки соперников."
  if(h.opponents==null||n!=1)return top+"\nPot odds %.1f%%. Выбор действия не определен: требуется подтвержденный контекст и диапазоны.".format(100*StudyMath.potOdds(p,c))
  val ev=StudyMath.callEv(e.share,p,c)
  val action=if(c==0.0)"Check (если доступен)" else if(!exact&&kotlin.math.abs(e.share-StudyMath.potOdds(p,c))<=.031)"Неопределенно (близко к порогу)" else if(kotlin.math.abs(ev)<1e-9)"Call/Fold равноценны" else if(ev>0)"Call" else "Fold"
  val result=top+"\nБанк %.2f · колл %.2f\nPot odds %.1f%%\nEV колла %.2f\nУчебный выбор: %s".format(p,c,StudyMath.potOdds(p,c)*100,ev,action)
  return result+"\nRaise: нужны размер рейза и диапазон ответа.\n1 случайный соперник, без будущих ставок и рейка."
 }
}
