'use strict';
// PDF au style LaTeX (V57) : police Times, tableaux booktabs, couleurs sobres.
const test=require('node:test');const assert=require('node:assert/strict');
const P=require('../../web/v57-pdf-academique.js');
test('tableaux : thème sobre, Times, en-tête sans fond, pas de lignes alternées',()=>{
  const o=P.academicTable({head:[['A']],body:[['1']],headStyles:{fillColor:[28,61,94],textColor:255},alternateRowStyles:{fillColor:[240,240,240]},styles:{fontSize:9}});
  assert.equal(o.theme,'plain');assert.equal(o.styles.font,'times');assert.equal(o.headStyles.fillColor,false);assert.equal(o.headStyles.textColor,0);
  assert.equal(o.alternateRowStyles,undefined);assert.equal(typeof o.didDrawCell,'function');assert.equal(typeof o.didDrawPage,'function');
});
test('couleurs : fonds en gris clairs, blanc conservé, texte noir sauf le rouge',()=>{
  assert.deepEqual(P.fill([255,255,255]),[255,255,255]);
  const y=P.fill([255,242,0]);assert.ok(y[0]===y[1]&&y[1]===y[2]&&y[0]>=228&&y[0]<=247);
  assert.deepEqual(P.ink([31,73,125]),[0,0,0]);assert.deepEqual(P.ink([255,255,255]),[0,0,0]);assert.deepEqual(P.ink([190,0,0]),[150,0,0]);
});
test('styles de police : gras, italique, gras italique',()=>{
  assert.equal(P.style('bold'),'bold');assert.equal(P.style('italic'),'italic');assert.equal(P.style('bolditalic'),'bolditalic');assert.equal(P.style(),'normal');
});
