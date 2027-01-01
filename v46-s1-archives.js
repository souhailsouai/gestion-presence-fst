/* V46 — Fin du S1 : à partir du 12/12/2026, le S1 disparaît du site pour tout le monde.
   Les séances et le planning datés d'avant le 12/12/2026 ne sont plus chargés ; le planning S1, LPC3
   et le sélecteur S1/S2 sont masqués. Un administrateur affiche le S1 avec « Archives S1 »
   (onglet Administration) : la page se recharge et tout le S1 réapparaît, avec un bandeau. */
(function(root){
  'use strict';
  if(root.V46S1Archives)return;
  const HIDE_FROM='2026-12-12';
  const KEY='fst_s1_archives';
  const DATE_COL={sessions:'session_date',session_plans:'plan_date'};
  const pad=n=>String(n).padStart(2,'0');
  const today=()=>{if(root.V46_TODAY)return root.V46_TODAY;const d=new Date();return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}`;};
  function me(){try{return typeof currentTeacher!=='undefined'?currentTeacher:root.currentTeacher;}catch(_){return root.currentTeacher||null;}}
  const archiveOn=()=>{try{return root.sessionStorage.getItem(KEY)==='1';}catch(_){return false;}};
  /* Archives : seulement pour un administrateur. */
  const hidden=()=>today()>=HIDE_FROM&&!(archiveOn()&&me()?.isAdmin);

  /* Filtre posé sur toute lecture des séances et du planning (fonction pure, testée sous Node). */
  function wrapClient(client){
    if(!client||client.__v46)return client;
    const from=client.from.bind(client);
    client.fromRaw=from; // lecture sans filtre : sauvegarde complète (S1 et S2)
    client.from=function(table){
      const qb=from(table);const col=DATE_COL[table];
      // Présences lues avec leur séance (fiche étudiant, « À rattraper », statistiques) : pas celles du S1.
      if(table==='attendance'&&qb&&typeof qb.select==='function'){
        const sel=qb.select.bind(qb);
        qb.select=function(cols,opt){
          // Liste complète des présences : celles du S1 ne sont plus lues (elles dépassaient la limite de 1000 lignes).
          if(hidden()&&String(cols||'').trim()==='*'&&!opt){const g=sel.call(qb,'*,sessions!inner(session_date)');return g&&typeof g.gte==='function'?g.gte('sessions.session_date',HIDE_FROM):g;}
          const f=sel.apply(qb,arguments);return hidden()&&f&&typeof f.gte==='function'&&/sessions!inner\([^)]*session_date/.test(String(cols||''))?f.gte('sessions.session_date',HIDE_FROM):f;};
        return qb;
      }
      if(!col||!qb||typeof qb.select!=='function')return qb;
      const select=qb.select.bind(qb);
      qb.select=function(){const f=select.apply(qb,arguments);return hidden()&&f&&typeof f.gte==='function'?f.gte(col,HIDE_FROM):f;};
      return qb;
    };
    client.__v46=true;return client;
  }

  function apply(){
    const doc=root.document;if(!doc?.body)return;
    const h=hidden();
    doc.body.dataset.s1Hidden=h?'1':'0';
    if(h&&root.V33Semester?.get?.()==='S1')root.V33Semester.set('S2');
    // Le menu et le titre ne parlent plus du S1 tant qu'il est masqué.
    const label=doc.querySelector('#fst-sidebar-nav [data-tab="semestres"] .fst-nav-label');
    if(label){if(!label.dataset.v46Orig)label.dataset.v46Orig=label.textContent;label.textContent=h?'Semestre 2 (S2)':label.dataset.v46Orig;}
    const nb=doc.querySelector('#fst-sidebar-nav [data-tab="semestres"]');if(nb){nb.title=h?'Semestre 2 (S2)':(label?.dataset.v46Orig||nb.title);nb.setAttribute('aria-label',nb.title);}
    const title=doc.getElementById('fst-page-title');
    if(title&&!title.dataset.v46Watch){title.dataset.v46Watch='1';
      const fix=()=>{if(doc.body.dataset.s1Hidden==='1'&&/Semestres S1 \/ S2/.test(title.textContent))title.textContent='Semestre 2 (S2)';};
      new root.MutationObserver(fix).observe(title,{childList:true,characterData:true,subtree:true});fix();}
    banner();adminCard();
  }
  function banner(){
    const doc=root.document;let b=doc.getElementById('v46-banner');
    const show=today()>=HIDE_FROM&&archiveOn()&&me()?.isAdmin;
    if(!show){b?.remove();return;}
    if(b)return;
    b=doc.createElement('div');b.id='v46-banner';b.className='v46-banner';b.setAttribute('role','status');
    b.innerHTML='<i class="fas fa-box-archive"></i> <b>Archives S1 affichées</b> — le S1 est visible pour vous seulement. <button type="button" class="btn btn-sm" data-v46-off>Masquer le S1</button>';
    b.querySelector('[data-v46-off]').onclick=()=>setArchive(false);
    (doc.querySelector('.main-content')||doc.body).prepend(b);
  }
  function adminCard(){
    const doc=root.document,host=doc.getElementById('administration');
    if(!host||today()<HIDE_FROM){doc.getElementById('v46-admin')?.remove();return;}
    const on=archiveOn();let c=doc.getElementById('v46-admin');
    if(!c){c=doc.createElement('section');c.id='v46-admin';c.className='v46-admin';host.prepend(c);}
    c.innerHTML=`<h3><i class="fas fa-box-archive"></i> Archives S1</h3><p>${on?'Le S1 est affiché (archives) : séances, présences, planning S1, LPC3 et Bilan S1.':'Le S1 est terminé : il est masqué partout. Affichez-le pour consulter ou corriger une séance du S1, ou générer le Bilan S1.'}</p>
      <button type="button" class="btn ${on?'btn-primary':'btn-warning'}" data-v46-toggle>${on?'Masquer le S1':'Afficher le S1 (archives)'}</button>`;
    c.querySelector('[data-v46-toggle]').onclick=()=>setArchive(!on);
  }
  function setArchive(on){
    try{if(on)root.sessionStorage.setItem(KEY,'1');else root.sessionStorage.removeItem(KEY);}catch(_){}
    root.location.reload();
  }

  if(root.supabaseClient)wrapClient(root.supabaseClient);
  if(root.document){
    const start=()=>{apply();setInterval(apply,4000);};
    if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',start,{once:true});else start();
    root.addEventListener('v16:role-changed',apply);
  }
  root.V46S1Archives={wrapClient,hidden,HIDE_FROM,apply};
  if(typeof module!=='undefined')module.exports={wrapClient,HIDE_FROM,_set:(o)=>Object.assign(root,o)};
})(typeof window!=='undefined'?window:globalThis);
