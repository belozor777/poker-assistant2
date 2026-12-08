function profile(hands){
 const groups=Object.create(null);
 for(const h of hands){const key=h.position||'Неизвестно';const g=groups[key]||(groups[key]={count:0,folds:0,known:0,net:0});g.count++;if(h.result==='fold')g.folds++;if(Number.isFinite(h.net)){g.known++;g.net+=h.net}}
 return Object.entries(groups).map(([position,g])=>({position,...g,foldRate:g.folds/g.count})).sort((a,b)=>b.count-a.count);
}
function reviewTopics(hands){const p=profile(hands);return p.length?p.map(g=>g.position+': '+g.count+' рук, фолды '+Math.round(g.foldRate*100)+'%, итог известных рук '+g.net+' фишек ('+g.known+'/'+g.count+'). '+(g.count<100?'Малая выборка.':'Изучите контекст решений, не только исход.')):['Добавьте завершенные раздачи.']}
if(typeof module!=='undefined')module.exports={profile,reviewTopics};
