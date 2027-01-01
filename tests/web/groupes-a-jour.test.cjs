'use strict';
// Les listes de groupes (PDF, planning, appel) suivent la page « Étudiants », et le PDF ne montre plus les étudiants mis de côté.
const test=require('node:test');const assert=require('node:assert/strict');const fs=require('node:fs');const path=require('node:path');
const R=f=>fs.readFileSync(path.join(__dirname,'..','..',f),'utf8');
const APP='app-native/src/main/java/tn/utm/fst/gestionpresence/nativeapp/';
test('PDF des groupes : aucun nom en pied de page, listes relues avant chaque PDF',()=>{
  const web=R('web/v33-semestres.js'),pdf=R(APP+'feature/s2/GroupsPdf.kt');
  assert.ok(!/absents à tout le S1, réintégrables\) :/.test(web)&&!/Mis de côté/.test(pdf));
  assert.ok(web.includes("if(['pdf','pdfall','book','bookall','groups'].includes(a))d=await fresh(d)"));
  assert.ok(/data-gpdf\]'\);if\(gp\)return fresh\(d\)/.test(web));
  assert.ok(R(APP+'ui/S2AdminScreen.kt').includes('freshSnapshot(viewModel, s)'));
});
test('Un groupe choisi dans « Étudiants » devient le groupe S2, même si la base avait déjà cette classe',async()=>{
  const M=require('../../web/v59-mode-s2.js'),D=M.DEF;globalThis.V46S1Archives={hidden:()=>true};M._setToday('2027-01-20');
  const db={classes:[{id:'g1',name:'MPI1-A-G1',space_id:D},{id:'g2',name:'MPI1-A-G2',space_id:D},{id:'g6',name:'MPI1-A-G6',space_id:D}],
    v33_s2_class_slots:[{space_id:D,class_name:'MPI1-A',weekday:1,start_time:'13:45',end_time:'16:45',active:true}],v33_s2_settings:[{space_id:D,group_count:5,start_date:'2027-01-15'}],
    v33_s2_group_members:[{student_id:'s1',space_id:D,class_name:'MPI1-A',group_no:2,status:'actif'}]};
  const calls=[];
  const builder=(t,patch)=>{const url=new URL('http://x/');const f={url,eq(k,v){url.searchParams.set(k,'eq.'+v);if(patch&&t!=='students')calls.push([t,patch.group_no??patch.status,v]);return f;},select:()=>f,range:()=>f,order:()=>f,
    then:(ok,ko)=>Promise.resolve({data:patch?[{id:1}]:db[t]||[],error:null}).then(ok,ko)};return f;};
  const c=M.wrapClient({from:t=>({select:()=>builder(t),update:p=>builder(t,p)}),rpc:()=>builder('rpc',{ok:1})});
  await c.from('students').update({last_name:'A',first_name:'B',class_id:'g1'}).eq('id','s1').select('id');
  await c.from('students').update({last_name:'A',first_name:'B',class_id:'g6'}).eq('id','s1').select('id');
  await c.from('students').update({last_name:'A',first_name:'B',class_id:'g2'}).eq('id','s1').select('id');
  assert.deepEqual(calls,[['v33_s2_group_members',1,'s1']],'G1 écrit ; G6 n’existe plus au S2 ; G2 déjà à jour');
  calls.length=0;
  await c.rpc('v16_end_student_membership',{p_student_id:'s1',p_effective_to:'2027-01-20'});
  await c.rpc('v16_end_student_membership',{p_student_id:'s1',p_effective_to:'2027-03-01'});
  assert.deepEqual(calls,[['v33_s2_group_members','exclu','s1']],'une date future n’agit pas encore');
  delete globalThis.V46S1Archives;M._setToday(undefined);
});
