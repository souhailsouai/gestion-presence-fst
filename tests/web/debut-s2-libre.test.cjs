'use strict';
// V61 : le début du S2 se choisit librement et le planning se recalcule tout seul (base, site, application).
const test=require('node:test');const assert=require('node:assert/strict');const fs=require('node:fs');const path=require('node:path');
const R=f=>fs.readFileSync(path.join(__dirname,'..','..',f),'utf8');
const C=require('../../web/v33-s2-core.js');
test('Un début avant ou après le 11/01/2027 est respecté',()=>{
  const slots=[{class_name:'MPI1-A',weekday:1,start_time:'13:45',end_time:'16:45',pair_key:'lundi',pair_order:1,mode:'alternance',active:true}];
  const first=start=>C.generatePlan({settings:{start_date:start,end_date:'2027-04-30',group_count:5,manip_count:5},classSlots:slots,stations:[],manipulations:[],excluded:[],kept:[]}).sessions[0].session_date;
  assert.equal(first('2027-01-04'),'2027-01-04');assert.equal(first('2027-01-15'),'2027-01-18');
});
test('Base : début libre, recalcul automatique, séances ouvertes conservées',()=>{
  const sql=R('supabase/migrations/20261230120000_v61_debut_s2_libre.sql');
  for(const x of ['v61_settings_changed after update','v61_slots_changed after update','attendance_session_id is not null',"date '2026-12-12'"])assert.ok(sql.includes(x),x);
});
test('Site et application : plus de blocage au 11/01/2027',()=>{
  const web=R('web/v33-semestres.js'),app=R('app-native/src/main/java/tn/utm/fst/gestionpresence/nativeapp/feature/s2/S2Admin.kt')+R('app-native/src/main/java/tn/utm/fst/gestionpresence/nativeapp/ui/S2AdminScreen.kt');
  assert.ok(!/min="2027-01-11"|avant le 11\/01\/2027/.test(web));assert.ok(!/avant le 11\/01\/2027|précéder le 11\/01/.test(app));
  assert.ok(web.includes('replanned()')&&app.includes('replanMessage(viewModel'));
});
