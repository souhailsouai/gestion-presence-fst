'use strict';
// V59 : tout le site au S2 ; le S1 (LPC3, G6, 14h00–17h00, M6…) ne reste que dans « Archives S1 ».
const test=require('node:test');const assert=require('node:assert/strict');const path=require('node:path');const fs=require('node:fs');
const W=f=>path.join(__dirname,'..','..','web',f);
const M=require(W('v59-mode-s2.js')),D=M.DEF;
const classes=[{id:'a1',name:'MPI1-A-G1',space_id:D},{id:'a2',name:'MPI1-A-G2',space_id:D},{id:'a6',name:'MPI1-A-G6',space_id:D},{id:'l',name:'LPC3-G1',space_id:D},{id:'x',name:'LPHE1',space_id:'sp'}];
const ix=M.buildIndex({classes,slots:[{space_id:D,class_name:'MPI1-A',weekday:1,start_time:'13:45:00',end_time:'16:45:00',group_count:null,active:true}],settings:[{space_id:D,group_count:5}],
  members:[{student_id:'s1',space_id:D,class_name:'MPI1-A',group_no:2,status:'actif'},{student_id:'s2',space_id:D,class_name:'MPI1-A',group_no:1,status:'exclu'}]});
test('Classes : horaire du S2, sans G6 ni LPC3 ; un autre espace ne change pas',()=>{
  const v=x=>M.viewClass(x,ix);
  assert.deepEqual(v({id:'a1',name:'MPI1-A-G1',day:'Jeudi',start_time:'14:00:00',end_time:'17:00:00'}),{id:'a1',name:'MPI1-A-G1',day:'Lundi',start_time:'13:45:00',end_time:'16:45:00'});
  assert.equal(v({id:'a6',name:'MPI1-A-G6'}),null);assert.equal(v({id:'l',name:'LPC3-G1'}),null);
  assert.deepEqual(v({id:'x',name:'LPHE1',day:'Mardi'}),{id:'x',name:'LPHE1',day:'Mardi'});
  assert.deepEqual(v({id:'?',name:'INCONNUE'}),{id:'?',name:'INCONNUE'},'dans le doute, rien n’est caché');
});
test('Étudiants : groupe S2, mis de côté cachés des listes mais trouvés par la recherche',()=>{
  const v=x=>M.viewStudent(x,ix);
  assert.equal(v({id:'s1',class_id:'a6'}).class_id,'a2');
  assert.equal(v({id:'s1',classes:{name:'MPI1-A-G6'}}).classes.name,'MPI1-A-G2');
  assert.equal(v({id:'s2',class_id:'a1'}),null);assert.ok(v({id:'s2',classes:{name:'MPI1-A-G1'}}));
  assert.equal(v({id:'s3',class_id:'a1'}).class_id,'a1','nouvel étudiant');assert.equal(v({id:'s4',class_id:'l'}),null);
});
test('Intervenants : le jour suffit, la manipulation peut être à définir ; un seul intervenant par manipulation et par jour',()=>{
  const a=M.assignments([{weekday:1,teacher_id:'t1'},{weekday:1,teacher_id:'t2'}],[{weekday:1,teacher_id:'t2',manipulation_code:'M2'},{weekday:4,teacher_id:'t1',manipulation_code:'M6'}],['M1','M2']);
  assert.deepEqual(a.map(x=>[x.weekday,x.teacher_id,x.codes]),[[1,'t1',[]],[1,'t2',['M2']]]);
  assert.deepEqual(M.checkConfig([{weekday:1,teacher_id:'a',codes:['M1']},{weekday:1,teacher_id:'b',codes:['M1']},{weekday:4,teacher_id:'b',codes:['M1']},{weekday:1,teacher_id:'c',codes:[]}]),['Lundi M1']);
  assert.match(M.missingText({weekdays:[1],manips:[{code:'M1'},{code:'M2'}]},[{weekday:1,codes:['M1']},{weekday:1,codes:[]}]).text,/1 intervenant sans manipulation.*Lundi M2/);
});
test('Export CSV : seulement le S2, jamais de ligne sans séance',()=>{
  const t={profiles:[{id:'p',full_name:'Dr. X'}],classes:[{id:'a1',name:'MPI1-A-G1',module:'TP'}],students:[{id:'s',last_name:'N;OM',first_name:'P'}],sessions:[{id:'1',class_id:'a1',session_date:'2026-11-23'},{id:'2',class_id:'a1',session_date:'2027-01-11'}],
    attendance:[{session_id:'1',student_id:'s',teacher_id:'p',status:'present'},{session_id:'2',student_id:'s',teacher_id:'p',status:'absent'},{session_id:'9',student_id:'s'}]};
  assert.deepEqual(M.csvRows(t,'2026-12-12').length,1);assert.equal(M.csvRows(t,null).length,2);assert.ok(M.csvRows(t,'2026-12-12')[0].includes('N, OM'));
});
test('Lecture de plus de 1000 lignes : toutes les pages sont lues',async()=>{
  globalThis.V46S1Archives={hidden:()=>true};
  const rows=Array.from({length:2300},(_,i)=>({id:i}));
  const make=()=>{const url=new URL('http://x/');const f={url,order(){return f;},range(a,b){url.searchParams.set('offset',a);url.searchParams.set('limit',b-a+1);return f;},
    then(ok){const o=+(url.searchParams.get('offset')||0),l=Math.min(+(url.searchParams.get('limit')||1000),1000);return Promise.resolve({data:rows.slice(o,o+l),error:null}).then(ok);}};return f;};
  const c=M.wrapClient({from:()=>({select:make})});
  assert.equal((await c.from('attendance').select('*')).data.length,2300);
  delete globalThis.V46S1Archives;
});
test('Le site construit : plus de texte du S1 hors des archives',()=>{
  const html=fs.readFileSync(W('index.html'),'utf8'),v33=fs.readFileSync(W('v33-semestres.js'),'utf8'),css=fs.readFileSync(path.join(__dirname,'..','..','shared','fst-utm-theme.css'),'utf8');
  assert.ok(html.includes('v59-mode-s2.js')&&html.includes('V59S2.renderTeachers()')&&html.includes('V59S2.renderTimetable()'));
  assert.ok(!/omme au S1/.test(v33),'« comme au S1 » retiré');
  assert.ok(v33.includes("settings?.end_date||'2027-04-30'")&&!v33.includes('2027-07-31'));
  assert.ok(css.includes('body[data-s1-hidden="1"] #v21-intervenants-config{display:none!important}'));
  assert.equal((html.match(/effective_from:V17_ACADEMIC_START/g)||[]).length,0,'un changement de groupe au S2 ne réécrit pas le S1');
});
test('Migrations V59/V60 : droits par permission, S1 intact',()=>{
  const dir=path.join(__dirname,'..','..','supabase','migrations');const sql=fs.readdirSync(dir).filter(f=>/_v59_|_v60/.test(f)).map(f=>fs.readFileSync(path.join(dir,f),'utf8')).join('\n');
  assert.ok(sql.includes('enable row level security')&&sql.includes("'{planning.stations}'"));
  assert.ok(!/v21_teacher_day_manipulations/.test(sql)&&!/delete from public\.(sessions|attendance|students)/i.test(sql));
});
