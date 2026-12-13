'use strict';
// Économie de transfert : l'onglet Semestres se met à jour toutes les 60 s, pas toutes les 15 s.
const test=require('node:test');const assert=require('node:assert/strict');const fs=require('node:fs');const path=require('node:path');
test('Semestres : mise à jour automatique espacée (60 s) et retour sur la page limité',()=>{
  const ui=fs.readFileSync(path.join(__dirname,'..','..','web','v33-semestres.js'),'utf8');
  assert.ok(/SYNC_MS=60000/.test(ui));
  assert.ok(/REFOCUS_MS=20000/.test(ui));
  assert.ok(!/setInterval\(sync,15000\)/.test(ui));
});
