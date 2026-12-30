'use strict';
// Fin du S1 : à partir du 12/12/2026, les lectures des séances et du planning ne renvoient plus le S1.
const test=require('node:test');const assert=require('node:assert/strict');const path=require('node:path');
const mod=require(path.join(__dirname,'..','..','web','v46-s1-archives.js'));
function fakeClient(log){return{from(t){const f={gte(c,v){log.push([t,c,v]);return f;},eq(){return f;}};return{select(){log.push([t,'select']);return f;},insert(){log.push([t,'insert']);return f;}};}};}
test('Avant le 12/12/2026 : rien ne change',()=>{
  mod._set({V46_TODAY:'2026-12-11'});const log=[];const c=mod.wrapClient(fakeClient(log));
  c.from('sessions').select('*');assert.deepEqual(log,[['sessions','select']]);
});
test('Après : séances et planning S1 filtrés, le reste intact, les écritures aussi',()=>{
  mod._set({V46_TODAY:'2026-12-12'});const log=[];const c=mod.wrapClient(fakeClient(log));
  c.from('sessions').select('*');c.from('session_plans').select('id');c.from('attendance').select('*');c.from('sessions').insert({});
  assert.deepEqual(log,[['sessions','select'],['sessions','session_date','2026-12-12'],['session_plans','select'],['session_plans','plan_date','2026-12-12'],['attendance','select'],['attendance','sessions.session_date','2026-12-12'],['sessions','insert']]);
});
test('Archives S1 : un administrateur voit de nouveau le S1',()=>{
  mod._set({V46_TODAY:'2027-01-20',currentTeacher:{isAdmin:true},sessionStorage:{getItem:()=>'1'}});const log=[];const c=mod.wrapClient(fakeClient(log));
  c.from('sessions').select('*');assert.deepEqual(log,[['sessions','select']]);
  mod._set({currentTeacher:{isAdmin:false}});c.from('sessions').select('*');assert.deepEqual(log.slice(1),[['sessions','select'],['sessions','session_date','2026-12-12']],'un enseignant ne peut pas activer les archives');
});
// 13/12/2026 : le site est passé au S2 — le menu, la fiche étudiant et « À rattraper » ne montrent plus le S1.
test('S1 masqué : libellé « Semestre 2 », présences du S1 filtrées partout',()=>{
  const fs=require('node:fs'),path=require('node:path');
  const v46=fs.readFileSync(path.join(__dirname,'..','..','web','v46-s1-archives.js'),'utf8');
  assert.ok(v46.includes("'Semestre 2 (S2)'"));
  assert.ok(v46.includes("table==='attendance'")&&v46.includes("gte('sessions.session_date',HIDE_FROM)"));
  const v32=fs.readFileSync(path.join(__dirname,'..','..','web','v32-student-search.js'),'utf8');
  assert.ok(v32.includes("s1Hidden==='1'"));
  const kt=fs.readFileSync(path.join(__dirname,'..','..','app-native','src','main','java','tn','utm','fst','gestionpresence','nativeapp','data','repository','PresenceRepository.kt'),'utf8');
  assert.ok(kt.includes('if (module == "LPC" && s1Hidden) return false'),'application : plus de section LPC3 au S2');
});
