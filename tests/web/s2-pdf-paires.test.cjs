'use strict';
// PDF du planning S2 : une page par jour partagé (les classes qui alternent sont sur la même feuille).
const test=require('node:test');const assert=require('node:assert/strict');
const fs=require('node:fs');const path=require('node:path');const vm=require('node:vm');
const WEB=path.join(__dirname,'..','..','web');
const C=require(path.join(WEB,'v33-s2-core.js'));

function data(mode){
  const settings={academic_year:'2026/2027',start_date:'2027-01-11',end_date:'2027-04-30',group_count:5,manip_count:5};
  const mk=(c,w,k,o,m)=>({class_name:c,weekday:w,start_time:'14:00:00',end_time:'17:00:00',pair_key:k,pair_order:o,mode:m,active:true});
  const slots=[mk('MPI1-A',1,'lundi',1,'alternance'),mk('MPI1-E',1,'lundi',2,'alternance'),mk('MPI1-C',4,'jeudi',1,'alternance'),mk('MPI1-D',4,'jeudi',2,'alternance'),mk('MPI1-B',5,'vendredi',1,mode),mk('PC1-A',5,'vendredi',2,mode)];
  const excluded=[{starts_on:'2027-02-22',ends_on:'2027-02-28',label:'DS',kind:'ds',validated:true},{starts_on:'2027-04-09',ends_on:'2027-04-09',label:'عيد الشهداء',kind:'ferie',validated:true}];
  const stations=[1,4,5].flatMap(w=>['M1','M2','M3','M4','M5'].map(m=>({weekday:w,manipulation_code:m,teacher_id:null,room:'A'})));
  const {sessions}=C.generatePlan({settings,classSlots:slots,stations,manipulations:['M1','M2','M3','M4','M5'].map(code=>({code,active:true})),excluded,kept:[]});
  sessions.forEach((s,i)=>{s.id='s'+i;s.slots.forEach((g,j)=>{g.id=`g${i}_${j}`;});});
  return {settings,slots,excluded,sessions};
}
function load(){
  const jspdf=require(path.join(WEB,'vendor','jspdf.umd.min.js'));
  const out=[];
  jspdf.jsPDF.API.save=function(name){out.push({name,pages:this.getNumberOfPages(),text:Buffer.from(this.output('arraybuffer')).toString('latin1')});};
  const ctx={jspdf,console,setTimeout,localStorage:{getItem(){},setItem(){}},addEventListener(){},dispatchEvent(){},CustomEvent:function(){},setInterval(){},clearInterval(){},
    document:{readyState:'loading',querySelectorAll:()=>[],addEventListener(){},getElementById(){return null;},body:{dataset:{}}}};
  ctx.window=ctx;vm.createContext(ctx);
  for(const f of ['v33-s2-core.js','v33-semestres.js'])vm.runInContext(fs.readFileSync(path.join(WEB,f),'utf8'),ctx,{filename:f});
  return {api:ctx.V33Semestres,out};
}
const ALL=['MPI1-A','MPI1-B','MPI1-C','MPI1-D','MPI1-E','PC1-A'];

test('PDF S2 : 3 pages pour 6 classes (une par jour partagé)',async()=>{
  const {api,out}=load();await api.exportPdf(ALL,data('alternance'));
  assert.equal(out.length,1);assert.equal(out[0].pages,3);
});
test('PDF S2 : une classe exporte la feuille de sa paire',async()=>{
  const {api,out}=load();await api.exportPdf(['PC1-A'],data('bloc'));
  assert.equal(out[0].name,'Planning_MPI1-B_PC1-A_TP_Physique_S2.pdf');assert.equal(out[0].pages,1);
});
test('Partage « comme au S1 » : toutes les séances de MPI1-B avant celles de PC1-A',()=>{
  const fri=data('bloc').sessions.filter(s=>['MPI1-B','PC1-A'].includes(s.class_name));
  const lastB=fri.filter(s=>s.class_name==='MPI1-B').pop().session_date,firstP=fri.find(s=>s.class_name==='PC1-A').session_date;
  assert.ok(lastB<firstP);
  const alt=data('alternance').sessions.filter(s=>['MPI1-B','PC1-A'].includes(s.class_name)).map(s=>s.class_name);
  assert.deepEqual(alt.slice(0,4),['MPI1-B','PC1-A','MPI1-B','PC1-A']);
});

test('Cahier de présence S2 : page de garde + une page par classe et par groupe',async()=>{
  const {api,out}=load();const d=data('alternance');
  d.members=[];d.studentById=new Map();let k=0;
  for(const c of ALL)for(let g=1;g<=5;g++)for(let i=0;i<7;i++){const id='st'+(k++);d.members.push({student_id:id,class_name:c,group_no:g,status:'actif'});d.studentById.set(id,{name:`ETUDIANT ${c} G${g} N${i}`});}
  d.members.push({student_id:'x',class_name:'MPI1-A',group_no:1,status:'exclu'});d.studentById.set('x',{name:'MIS DE COTE'});
  d.manips=['M1','M2','M3','M4','M5'].map(code=>({code,title:null}));d.stations=[];
  await api.exportBook(['MPI1-A'],d);
  assert.equal(out[0].name,'Cahier_presence_lundi_MPI1-A_MPI1-E_S2.pdf');
  assert.equal(out[0].pages,1+2*5);
  assert.ok(!out[0].text.includes('MIS DE COTE'),'un étudiant mis de côté ne figure pas dans le cahier');
  await api.exportBook(ALL,d);
  assert.equal(out[1].pages,3*(1+2*5));
});

test('PDF S2 : la légende longue tient dans sa case, sans couper un intitulé',async()=>{
  const {api,out}=load();const d=data('alternance');const jspdf=require(path.join(WEB,'vendor','jspdf.umd.min.js'));
  const T=['Étude du champ et du potentiel électriques','Étude du champ magnétique créé par des bobines','Étude des oscillations libres et forcées du pendule de Pohl','Étude de la chute libre par chronophotographie','Étude du circuit RLC série : régimes transitoires et résonance'];
  d.manips=T.map((title,i)=>({code:'M'+(i+1),title,active:true}));d.stations=[];
  const rects=[],texts=[],ev=jspdf.jsPDF.API.events;
  // jsPDF crée ses méthodes pour chaque document : on les observe à la création.
  const hook=['initialized',function(){const t=this.text,r=this.rect,me=this;this.text=function(x,X,Y){texts.push({t:String(x),y:Y,w:me.getTextWidth(String(x))});return t.apply(me,arguments);};this.rect=function(x,y,w,h){rects.push({y,h});return r.apply(me,arguments);};}];
  ev.push(hook);try{await api.exportPdf(['MPI1-A'],d);}finally{ev.splice(ev.indexOf(hook),1);}
  const leg=texts.filter(t=>/M\d : Étude/.test(t.t));
  assert.ok(leg.length>=2,'plusieurs lignes');
  for(const t of T)assert.equal(leg.filter(l=>l.t.includes(t)).length,1,t);
  for(const l of leg)assert.ok(l.w<=269-6&&rects.some(r=>l.y-2.6>=r.y&&l.y+0.8<=r.y+r.h),l.t);
  assert.ok(Math.max(...rects.map(r=>r.y+r.h))<=200,'tout tient dans la page');
  assert.equal(out[0].pages,1);
});
