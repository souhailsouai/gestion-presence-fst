/* V59 — Tout le site au S2 (le S1 ne reste que dans « Archives S1 »).
   Actif quand le S1 est masqué (V46). Affichage seulement : aucune donnée du S1 n'est modifiée ni supprimée.
   - Classes : LPC3 et les groupes qui n'existent plus au S2 (ex. G6) sont cachés ; jour et horaire = créneau S2.
   - Étudiants : affichés dans leur groupe S2 (onglet Groupes) ; « mis de côté » visibles dans Semestre 2 → Groupes.
   - Administration : « Configuration des intervenants — S2 » (jours, puis manipulation quand elle est donnée).
   - Enseignants, emploi du temps global, filtres et dates : S2. */
(function(root){
  'use strict';
  if(root.V59S2)return;
  const DEF='00000000-0000-4000-8000-000000000001';
  const S2_START='2027-01-11',S2_END='2027-04-30',HIDE_FROM='2026-12-12';
  const DAY={1:'Lundi',2:'Mardi',3:'Mercredi',4:'Jeudi',5:'Vendredi',6:'Samedi'};
  const PAGE=1000;
  const esc=v=>String(v??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const hm=t=>String(t||'').slice(0,5);
  const manipNo=c=>Number(String(c||'').slice(1))||99;
  const active=()=>!!root.V46S1Archives?.hidden?.();
  function me(){try{return typeof currentTeacher!=='undefined'?currentTeacher:root.currentTeacher;}catch(_){return root.currentTeacher||null;}}
  const adminMode=()=>{const t=me();return !!(t&&t.isAdmin&&t.activeMode==='admin');};
  const section=()=>root.V54Espaces?.section?.()||DEF;
  const pad=n=>String(n).padStart(2,'0');
  const today=()=>{if(root.V46_TODAY)return root.V46_TODAY;const d=new Date();return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}`;};

  /* ---------- Index S2 (fonctions pures, testées sous Node) ---------- */
  function buildIndex({classes=[],slots=[],settings=[],members=[]}){
    const byId=new Map(),byName=new Map(),slot=new Map(),groups=new Map(),member=new Map();
    const def=new Map(settings.map(s=>[s.space_id,Number(s.group_count)||5]));
    for(const s of slots){if(s.active===false)continue;const k=`${s.space_id}|${s.class_name}`;slot.set(k,s);groups.set(k,Number(s.group_count)||def.get(s.space_id)||5);}
    for(const c of classes){const sp=c.space_id||DEF;byId.set(String(c.id),{id:c.id,name:String(c.name||''),space:sp});if(!c.deleted_at)byName.set(`${sp}|${c.name}`,c.id);}
    for(const m of members)member.set(String(m.student_id),m);
    return {byId,byName,slot,groups,member,start:new Map(settings.map(s=>[s.space_id,s.start_date]))};
  }
  const split=name=>{const m=/^(.+)-G(\d+)$/.exec(String(name||''));return m?{base:m[1],group:Number(m[2])}:{base:String(name||''),group:null};};
  const isLpc3=name=>/^LPC3\b/i.test(String(name||''));
  /* Classe au S2 : null = cachée (LPC3, groupe qui n'existe plus). Classe inconnue ou sans créneau S2 : inchangée. */
  function viewClass(row,ix){
    const known=ix.byId.get(String(row?.id));const name=row?.name??known?.name;if(!name)return row;
    const sp=known?.space||DEF;
    if(sp===DEF&&isLpc3(name))return null;
    const {base,group}=split(name),k=`${sp}|${base}`,s=ix.slot.get(k);
    if(!s)return row;
    if(group&&group>ix.groups.get(k))return null;
    const out={...row};
    if('day' in out)out.day=DAY[s.weekday]||out.day;
    if('start_time' in out)out.start_time=s.start_time;
    if('end_time' in out)out.end_time=s.end_time;
    return out;
  }
  /* Étudiant au S2 : rangé dans son groupe S2 ; null = caché (LPC3, ou mis de côté dans une liste de classe). */
  function viewStudent(row,ix){
    if(!row)return row;
    const cls=row.class_id?ix.byId.get(String(row.class_id)):null,name=row.classes?.name||cls?.name;
    if(name&&isLpc3(name)&&(!cls||cls.space===DEF))return null;
    const m=row.id?ix.member.get(String(row.id)):null;if(!m)return row;
    if(m.status==='exclu'&&!row.classes)return null;   // une recherche par nom retrouve toujours l'étudiant
    const target=`${m.class_name}-G${m.group_no}`,id=ix.byName.get(`${m.space_id||DEF}|${target}`);
    if(!id)return row;
    const out={...row};
    if('class_id' in out)out.class_id=id;
    if(out.classes&&'name' in out.classes)out.classes={...out.classes,name:target};
    return out;
  }
  /* Affectations par jour : jours de présence + manipulations données (une station donne aussi le jour). */
  function assignments(days,stations,activeCodes){
    const out=new Map();
    const add=(w,t)=>{const k=`${t}|${w}`;if(!out.has(k))out.set(k,{teacher_id:t,weekday:Number(w),codes:[]});return out.get(k);};
    for(const d of days||[])add(d.weekday,d.teacher_id);
    for(const s of stations||[])if(s.teacher_id&&(!activeCodes||activeCodes.includes(s.manipulation_code)))add(s.weekday,s.teacher_id).codes.push(s.manipulation_code);
    for(const a of out.values())a.codes.sort((a1,b)=>manipNo(a1)-manipNo(b));
    return [...out.values()].sort((a,b)=>a.weekday-b.weekday);
  }
  /* Vérifie un choix : une manipulation n'a qu'un intervenant par jour. */
  function checkConfig(rows){
    const errs=[],seen=new Set();
    for(const r of rows)for(const c of r.codes){const k=`${r.weekday}|${c}`;if(seen.has(k))errs.push(`${DAY[r.weekday]} ${c}`);seen.add(k);}
    return [...new Set(errs)];
  }

  /* ---------- Lecture de l'index ---------- */
  let index=null,indexAt=0,loading=null;
  const rawFrom=()=>{const c=root.supabaseClient;return c?.fromAll||c?.from?.bind(c);};
  async function all(from,table,cols){
    const out=[];
    for(let a=0;;a+=PAGE){const {data,error}=await from(table).select(cols).range(a,a+PAGE-1);if(error)throw error;out.push(...(data||[]));if(!data||data.length<PAGE)return out;}
  }
  async function loadIndex(from){
    if(index&&Date.now()-indexAt<300000)return index;
    if(loading)return loading;
    loading=(async()=>{
      const [classes,slots,settings,members]=await Promise.all([all(from,'classes','id,name,space_id,deleted_at'),all(from,'v33_s2_class_slots','space_id,class_name,weekday,start_time,end_time,group_count,active'),
        all(from,'v33_s2_settings','space_id,group_count,start_date'),all(from,'v33_s2_group_members','student_id,space_id,class_name,group_no,status')]);
      index=buildIndex({classes,slots,settings,members});indexAt=Date.now();return index;
    })().finally(()=>{loading=null;});
    return loading;
  }
  const forget=()=>{index=null;};
  let lastStart=null; // début du S2 de l'espace affiché (Semestre 2 → Paramètres)
  const start=()=>{const s=index?.start.get(section());if(s)lastStart=s;return s||lastStart||S2_START;};

  /* Filtre posé sur les lectures de listes. Une lecture qui demande « space_id » n'est pas touchée (module Semestres). */
  const isList=(table,cols)=>(table==='classes'||table==='students')&&!/space_id/.test(String(cols||''));
  const WRITES=['insert','update','upsert','delete'];
  /* La liste des étudiants et les groupes S2 disent toujours la même chose : un groupe changé dans « Étudiants »
     (ou dans la recherche) est écrit aussi dans les groupes S2, d'où viennent les PDF, le planning et l'appel. */
  const changed=()=>{forget();try{root.dispatchEvent(new CustomEvent('v59:students'));}catch(_){}};
  async function syncMember(from,id,classId){
    forget();const ix=await loadIndex(from),c=ix.byId.get(String(classId)),m=ix.member.get(String(id));if(!c||!m)return false;
    const {base,group}=split(c.name),max=ix.groups.get(`${c.space}|${base}`);
    if(!group||!max||group>max||(m.space_id||DEF)!==c.space||(m.class_name===base&&Number(m.group_no)===group))return false;
    const {error}=await from('v33_s2_group_members').update({class_name:base,group_no:group,updated_at:new Date().toISOString()}).eq('student_id',id).select('student_id');
    if(error)throw error;return true;
  }
  /* « Rendre inactif » : l'étudiant quitte aussi les groupes S2 (réintégrable dans Semestre 2 → Groupes). */
  async function setAside(from,id,date){
    const limit=today()>start()?today():start();if(!date||date>limit)return false;
    const {error}=await from('v33_s2_group_members').update({status:'exclu',reason:'Rendu inactif le '+date.split('-').reverse().join('/'),updated_at:new Date().toISOString()}).eq('student_id',id).select('student_id');
    if(error)throw error;return true;
  }
  function after(f,job){
    if(!f||typeof f.then!=='function')return f;
    const then=f.then.bind(f);
    f.then=function(ok,ko){return then(async res=>{if(active()&&res&&!res.error&&res.data?.ok!==false){try{await job(f);}catch(e){root.showAlert?.('Groupe S2 non mis à jour : '+(e.message||e),'warning');}}changed();return res;}).then(ok,ko);};
    return f;
  }
  function wrapClient(client){
    if(!client||client.__v59)return client;
    const from=client.from.bind(client),raw=()=>client.fromAll||from;
    if(typeof client.rpc==='function'){
      const rpc=client.rpc.bind(client);
      client.rpc=function(name,args){
        const f=rpc.apply(null,arguments);
        if(name==='v30_teacher_assign_student')return after(f,()=>syncMember(raw(),args.p_student_id,args.p_class_id));
        if(name==='v16_end_student_membership')return after(f,()=>setAside(raw(),args.p_student_id,args.p_effective_to));
        return /^v\d+_add_student/.test(name)?after(f,()=>{}):f;
      };
    }
    client.from=function(table){
      const qb=from(table);if(!qb)return qb;
      if(table==='classes'||table==='students'||/^v33_s2_(group_members|class_slots|settings)$/.test(table))
        WRITES.forEach(w=>{if(typeof qb[w]==='function'){const f=qb[w].bind(qb);qb[w]=function(row){
          forget();const r=f.apply(null,arguments);if(table!=='students')return r;
          // Fiche modifiée (nom + groupe) : le groupe S2 suit, même si la base avait déjà cette classe.
          return after(r,b=>{const id=/^eq\.(.+)$/.exec(b.url?.searchParams?.get('id')||'')?.[1];return w==='update'&&row&&row.class_id&&'last_name' in row&&id?syncMember(raw(),id,row.class_id):null;});};}});
      if(!['classes','students','sessions','attendance'].includes(table)||typeof qb.select!=='function')return qb;
      const select=qb.select.bind(qb);
      qb.select=function(cols,opt){
        const f=select.apply(qb,arguments);
        if(!f||typeof f.then!=='function'||opt?.head)return f;
        const then=f.then.bind(f);
        f.then=function(ok,ko){
          return then(async res=>{
            if(!active()||!res||!Array.isArray(res.data)||!res.data.length)return res;
            // Le serveur s'arrête à 1000 lignes : on lit la suite (sinon des présences manqueraient sans prévenir).
            try{if(res.data.length===PAGE&&f.url?.searchParams&&!f.url.searchParams.has('limit')&&!f.url.searchParams.has('offset'))res=await readAll(f,then,res);}catch(_){}
            if(isList(table,cols)){
              try{const ix=await loadIndex(client.fromAll||from);const v=table==='classes'?viewClass:viewStudent;res.data=res.data.map(r=>v(r,ix)).filter(Boolean);}catch(_){/* en cas de doute, on n'enlève rien */}
            }
            return res;
          }).then(ok,ko);
        };
        return f;
      };
      return qb;
    };
    client.__v59=true;return client;
  }
  async function readAll(f,then,first){
    if(typeof f.order==='function')f.order('id');
    const rows=[];
    for(let a=0;;a+=PAGE){f.range(a,a+PAGE-1);const r=await then(x=>x);if(r.error)return first;rows.push(...(r.data||[]));if(!r.data||r.data.length<PAGE)break;}
    first.data=rows;return first;
  }

  /* ---------- Configuration des intervenants — S2 ---------- */
  async function q(p){const {data,error}=await p;if(error)throw error;return data||[];}
  async function readConfig(space){
    const c=root.supabaseClient;
    const [settings,manips,slots,stations,days,profiles,members,sessions]=await Promise.all([
      q(c.from('v33_s2_settings').select('space_id,start_date,end_date,group_count').eq('space_id',space)),
      q(c.from('v33_s2_manipulations').select('code,title,room,active,space_id').eq('space_id',space)),
      q(c.from('v33_s2_class_slots').select('space_id,class_name,weekday,start_time,end_time,pair_order,group_count,active').eq('space_id',space).order('weekday').order('pair_order')),
      q(c.from('v33_s2_stations').select('space_id,weekday,manipulation_code,teacher_id,room').eq('space_id',space)),
      q(c.from('v33_s2_day_teachers').select('space_id,weekday,teacher_id').eq('space_id',space)),
      teachers(),
      q(c.from('space_members').select('profile_id').eq('space_id',space)).catch(()=>[]),
      q(c.from('v33_s2_sessions').select('id').eq('space_id',space).limit(1)).catch(()=>[])]);
    const act=manips.filter(m=>m.active!==false).sort((a,b)=>manipNo(a.code)-manipNo(b.code));
    const on=slots.filter(s=>s.active!==false),wd=[...new Set(on.map(s=>Number(s.weekday)))].sort();
    const ids=new Set(members.map(m=>m.profile_id));const used=new Set([...days,...stations].map(x=>x.teacher_id));
    const staff=(space===DEF||!ids.size?profiles:profiles.filter(p=>ids.has(p.id)||used.has(p.id))).slice().sort((a,b)=>String(a.full_name).localeCompare(String(b.full_name),'fr'));
    return {space,settings:settings[0]||{start_date:S2_START,group_count:5},manips:act,slots:on,weekdays:wd,stations,days,staff,names:new Map(profiles.map(p=>[p.id,p.full_name||'—'])),planned:sessions.length>0};
  }
  /* Administrateur : profils actifs ; enseignant : annuaire (les profils ne lui sont pas lisibles). */
  async function teachers(){
    const c=root.supabaseClient;
    const rows=await q(c.from('profiles').select('id,full_name,username,email,role,account_state').in('role',['teacher','admin']).eq('account_state','active').is('deleted_at',null).order('full_name')).catch(()=>[]);
    if(rows.length>1)return rows.map(p=>({...p,full_name:p.full_name||p.username||p.email}));
    const dir=await q(c.rpc('planning_teacher_directory')).catch(()=>[]);
    const m=new Map(rows.map(p=>[p.id,p]));for(const r of dir)if(r.teacher_id&&!m.has(r.teacher_id))m.set(r.teacher_id,{id:r.teacher_id,full_name:r.teacher_name});
    return [...m.values()];
  }
  const codesOf=(d,t,w)=>d.stations.filter(s=>Number(s.weekday)===w&&s.teacher_id===t&&d.manips.some(m=>m.code===s.manipulation_code)).map(s=>s.manipulation_code).sort((a,b)=>manipNo(a)-manipNo(b));
  const present=(d,t,w)=>d.days.some(x=>Number(x.weekday)===w&&x.teacher_id===t)||codesOf(d,t,w).length>0;
  function configHtml(d,admin,title){
    const n=w=>d.staff.filter(p=>present(d,p.id,w)).length;
    const rows=admin?d.staff:d.staff.filter(p=>d.weekdays.some(w=>present(d,p.id,w)));
    const cell=(p,w)=>{const cs=codesOf(d,p.id,w),on=present(d,p.id,w);
      if(!admin)return on?`<span class="v59-day on">${cs.length?esc(cs.join(' + ')):'à définir'}</span>`:'<span class="v59-off">—</span>';
      const multi=cs.length>1?`<option value="${cs.join('+')}" selected>${cs.join(' + ')}</option>`:'';
      return `<label class="v59-cell ${on?'on':''}"><input type="checkbox" data-t="${esc(p.id)}" data-w="${w}" ${on?'checked':''} aria-label="${esc(p.full_name)} — ${DAY[w]}"><select data-t="${esc(p.id)}" data-w="${w}" ${on?'':'disabled'} aria-label="Manipulation de ${esc(p.full_name)} le ${DAY[w]}"><option value="">À définir</option>${multi}${d.manips.map(m=>`<option value="${m.code}" ${cs.length===1&&m.code===cs[0]?'selected':''}>${m.code}${m.title?' — '+esc(m.title):''}</option>`).join('')}</select></label>`;};
    return `<h3 class="v59-h"><i class="fas fa-user-group"></i> ${esc(title)}</h3>
      <p class="v59-p">${admin?'Cochez les jours de chaque intervenant. La manipulation peut rester « À définir » tant qu’elle n’est pas donnée.':'Jours et manipulation de chaque intervenant au S2.'}</p>
      <div class="v59-counts" data-v59-counts>${d.weekdays.map(w=>`<span class="v59-count" data-w="${w}"><b>${DAY[w]}</b> ${n(w)} intervenant${n(w)>1?'s':''}</span>`).join('')}</div>
      <p class="v59-status" data-v59-status role="status"></p>
      <div class="table-responsive"><table class="table v59-table"><thead><tr><th>Intervenant</th>${d.weekdays.map(w=>`<th>${DAY[w]}</th>`).join('')}</tr></thead><tbody>${rows.map(p=>`<tr><td><b>${esc(p.full_name)}</b></td>${d.weekdays.map(w=>`<td data-label="${DAY[w]}">${cell(p,w)}</td>`).join('')}</tr>`).join('')||`<tr><td colspan="${d.weekdays.length+1}">Aucun intervenant pour l’instant.</td></tr>`}</tbody></table></div>
      ${admin?'<div class="v59-actions"><button type="button" class="btn btn-success" data-v59-save><i class="fas fa-floppy-disk"></i> Enregistrer les intervenants</button><button type="button" class="btn btn-info" data-v59-reload><i class="fas fa-rotate"></i> Recharger</button></div>':''}`;
  }
  function readForm(host){
    return [...host.querySelectorAll('input[data-w]')].filter(x=>x.checked).map(x=>{const s=host.querySelector(`select[data-t="${x.dataset.t}"][data-w="${x.dataset.w}"]`);return {teacher_id:x.dataset.t,weekday:Number(x.dataset.w),codes:s?.value?s.value.split('+'):[]};});
  }
  function missingText(d,rows){
    const none=rows.filter(r=>!r.codes.length).length;
    const holes=d.weekdays.map(w=>{const got=new Set(rows.filter(r=>r.weekday===w).flatMap(r=>r.codes));const l=d.manips.filter(m=>!got.has(m.code)).map(m=>m.code);return !l.length?'':got.size?`${DAY[w]} ${l.join(', ')}`:`${DAY[w]} (toutes)`;}).filter(Boolean);
    if(!holes.length)return {kind:'ok',text:'Toutes les manipulations ont un intervenant.'};
    return {kind:'warn',text:`${none?`${none} intervenant${none>1?'s':''} sans manipulation. `:''}Manipulations à donner : ${holes.join(' · ')}.`};
  }
  async function mountConfig(host,opt){
    const o=opt||{};let d;
    const status=(kind,text)=>{const el=host.querySelector('[data-v59-status]');if(el){el.className='v59-status '+kind;el.textContent=text;}};
    async function show(){
      try{d=await readConfig(o.space||section());}catch(e){host.innerHTML=`<p class="v59-status err">Intervenants S2 indisponibles : ${esc(e.message||e)}</p>`;return;}
      host.innerHTML=configHtml(d,!!o.admin,o.title||'Intervenants par jour');host.dataset.dirty='';
      const m=missingText(d,assignments(d.days,d.stations,d.manips.map(x=>x.code)));status(m.kind,m.text);
    }
    host.onchange=e=>{
      const t=e.target.closest('[data-w]');if(!t)return;host.dataset.dirty='1';
      if(t.matches('input')){const s=host.querySelector(`select[data-t="${t.dataset.t}"][data-w="${t.dataset.w}"]`);s.disabled=!t.checked;if(!t.checked)s.value='';t.closest('.v59-cell').classList.toggle('on',t.checked);}
      const rows=readForm(host);
      host.querySelectorAll('.v59-count').forEach(c=>{const n=rows.filter(r=>r.weekday===Number(c.dataset.w)).length;c.innerHTML=`<b>${DAY[c.dataset.w]}</b> ${n} intervenant${n>1?'s':''}`;});
      const errs=checkConfig(rows);if(errs.length)status('err',`Une manipulation ne peut avoir qu’un intervenant par jour : ${errs.join(' · ')}.`);else status('warn','Modifications non enregistrées. '+missingText(d,rows).text);
    };
    host.onclick=async e=>{
      if(e.target.closest('[data-v59-reload]')){if(host.dataset.dirty&&!root.confirm('Annuler les modifications non enregistrées ?'))return;return show();}
      const b=e.target.closest('[data-v59-save]');if(!b)return;
      const rows=readForm(host),errs=checkConfig(rows);if(errs.length){status('err',`Une manipulation ne peut avoir qu’un intervenant par jour : ${errs.join(' · ')}.`);return;}
      b.disabled=true;status('info','Enregistrement…');
      try{const changed=await saveConfig(d,rows);await show();status('ok','Intervenants du S2 enregistrés.');
        root.renderTeachersDirectory?.();renderTimetable();
        if(changed&&d.planned&&root.confirm('Les manipulations ont changé. Recalculer le planning du S2 maintenant ?\n\nUne sauvegarde est faite avant ; les séances verrouillées ou déjà ouvertes sont conservées.')){
          status('info','Recalcul du planning…');const r=await q(root.supabaseClient.rpc('v37_s2_auto_replan',{p_from:d.settings.start_date||S2_START,p_reason:'intervenants',p_force:false,p_space:d.space}));
          status('ok',`Intervenants enregistrés et planning recalculé (${r?.inserted??0} séance(s)).`);}
        await o.onSaved?.();
      }catch(err){b.disabled=false;status('err','Échec : '+(err.message||err));}
    };
    await show();
  }
  /* Enregistre jours et manipulations. Renvoie true si une manipulation a changé. */
  async function saveConfig(d,rows){
    const c=root.supabaseClient,now=new Date().toISOString();
    const st=[];let changed=false;
    for(const w of d.weekdays)for(const m of d.manips){
      const who=rows.find(r=>r.weekday===w&&r.codes.includes(m.code))?.teacher_id||null,old=d.stations.find(s=>Number(s.weekday)===w&&s.manipulation_code===m.code);
      if((old?.teacher_id||null)===who)continue;
      changed=true;st.push({space_id:d.space,weekday:w,manipulation_code:m.code,teacher_id:who,room:old?.room||null,updated_at:now});}
    const key=x=>`${x.weekday}|${x.teacher_id}`,had=new Set(d.days.map(key)),want=new Set(rows.map(key));
    const add=rows.filter(r=>!had.has(key(r))).map(r=>({space_id:d.space,weekday:r.weekday,teacher_id:r.teacher_id,updated_at:now}));
    const del=d.days.filter(x=>d.weekdays.includes(Number(x.weekday))&&!want.has(key(x)));
    if(add.length)await q(c.from('v33_s2_day_teachers').upsert(add,{onConflict:'space_id,weekday,teacher_id'}).select('weekday'));
    if(st.length)await q(c.from('v33_s2_stations').upsert(st,{onConflict:'space_id,weekday,manipulation_code'}).select('weekday'));
    for(const x of del)await q(c.from('v33_s2_day_teachers').delete().eq('space_id',d.space).eq('weekday',x.weekday).eq('teacher_id',x.teacher_id).select('weekday'));
    try{await c.from('v33_s2_audit').insert({space_id:d.space,action:'day_teachers',detail:{added:add.map(key),removed:del.map(key),stations:st.length}});}catch(_){}
    return changed;
  }

  /* ---------- Pages ---------- */
  function adminCard(){
    const s1=root.document.getElementById('v21-intervenants-config');if(!s1||today()<HIDE_FROM)return;
    let c=root.document.getElementById('v59-intervenants');
    if(!adminMode()){c?.remove();return;}
    if(!c){c=root.document.createElement('section');c.id='v59-intervenants';c.className='card v59-config';s1.before(c);c.dataset.space='';}
    if(c.dataset.space!==section()&&root.document.getElementById('administration')?.classList.contains('active')){c.dataset.space=section();mountConfig(c,{space:section(),admin:true,title:'Configuration des intervenants — S2'});}
    const h=s1.querySelector('h3');if(h&&!/S1/.test(h.textContent))h.innerHTML='<i class="fas fa-user-group"></i> Configuration des intervenants — S1 (archives)';
  }
  async function renderTeachers(){
    const box=root.document.getElementById('teacher-directory-list'),msg=root.document.getElementById('teacher-directory-message');if(!box||!me())return false;
    if(msg)msg.style.display='none';
    try{
      const d=await readConfig(section()),a=assignments(d.days,d.stations,d.manips.map(m=>m.code)),by=new Map();
      for(const x of a){if(!by.has(x.teacher_id))by.set(x.teacher_id,[]);by.get(x.teacher_id).push(x);}
      const classes=w=>d.slots.filter(s=>Number(s.weekday)===w).map(s=>s.class_name).join(' · ');
      const card=p=>{const l=by.get(p.id)||[];return `<section class="card v17-teacher-card"><h3 style="margin:0 0 8px"><i class="fas fa-user-tie"></i> ${esc(p.full_name||'Enseignant')}</h3><div>${l.length?l.map(x=>`<span class="v59-chip ${x.codes.length?'set':''}">${DAY[x.weekday]} — ${x.codes.length?esc(x.codes.join(' + ')):'manipulation à définir'}</span>`).join(''):'<span class="v59-off">Aucun jour au S2</span>'}</div></section>`;};
      box.innerHTML=`<div class="v59-days">${d.weekdays.map(w=>`<section class="card v59-daycard"><h3>${DAY[w]}</h3><p>${esc(classes(w))}</p><ul>${a.filter(x=>x.weekday===w).map(x=>({n:d.names.get(x.teacher_id)||'—',c:x.codes})).sort((x,y)=>x.n.localeCompare(y.n,'fr')).map(x=>`<li><span>${esc(x.n)}</span><b>${x.c.length?esc(x.c.join(' + ')):'à définir'}</b></li>`).join('')||'<li>Aucun intervenant</li>'}</ul></section>`).join('')}</div>
        <div class="v17-teacher-grid">${d.staff.slice().sort((x,y)=>(by.has(y.id)-by.has(x.id))||String(x.full_name).localeCompare(String(y.full_name),'fr')).map(card).join('')}</div>`;
      return true;
    }catch(e){box.innerHTML='';if(msg){msg.textContent='Impossible de charger les intervenants du S2 : '+(e?.message||e);msg.style.display='flex';}return false;}
  }
  async function renderTimetable(){
    const tbody=root.document.querySelector('#admin-timetable-table tbody');if(!tbody||!active())return false;
    try{const d=await readConfig(section());const rooms=[...new Set(d.manips.map(m=>m.room).filter(Boolean))].sort().join(', ');
      tbody.innerHTML=d.slots.map(s=>{const w=Number(s.weekday),n=Number(s.group_count)||Number(d.settings.group_count)||5,who=d.staff.filter(p=>present(d,p.id,w)).map(p=>p.full_name);
        return `<tr><td>${DAY[w]}</td><td>${hm(s.start_time)} - ${hm(s.end_time)}</td><td>${esc(s.class_name)} · G1 à G${n}</td><td>TP Physique S2</td><td>${esc(rooms||'—')}</td><td>${esc(who.join(', ')||'—')}</td></tr>`;}).join('')||'<tr><td colspan="6">Aucun créneau S2.</td></tr>';return true;
    }catch(e){tbody.innerHTML=`<tr><td colspan="6">Emploi du temps S2 indisponible : ${esc(e.message||e)}</td></tr>`;return false;}
  }

  /* « Séances planifiées » : une ligne par séance du planning S2 (un enseignant ne voit que ses groupes). */
  async function renderPlanned(){
    const mount=root.document.getElementById('v17-planned-sessions-list'),t=me();if(!mount||!t)return false;
    try{
      const c=root.supabaseClient,sp=section(),dir=await teachers();const names=new Map(dir.map(p=>[p.id,p.full_name]));
      const [ses,slots]=await Promise.all([q(c.from('v33_s2_sessions').select('id,space_id,class_name,session_date,start_time,end_time').eq('space_id',sp).order('session_date')),
        q(c.from('v33_s2_slots').select('id,space_id,session_id,group_no,manipulation_code,teacher_id,room,attendance_session_id').eq('space_id',sp))]);
      const by=new Map();for(const s of slots){if(!t.isAdmin&&s.teacher_id!==t.id)continue;if(!by.has(s.session_id))by.set(s.session_id,[]);by.get(s.session_id).push(s);}
      const rows=ses.filter(s=>by.has(s.id)).sort((a,b)=>a.session_date.localeCompare(b.session_date)||a.class_name.localeCompare(b.class_name));
      mount.innerHTML=rows.map(s=>{const l=by.get(s.id).sort((a,b)=>a.group_no-b.group_no),open=l.filter(x=>x.attendance_session_id).length,[y,m,d]=s.session_date.split('-');
        return `<div class="student-item"><div><strong>${esc(s.class_name)}</strong> · ${d}/${m}/${y}<br><small>${hm(s.start_time)}–${hm(s.end_time)} · ${l.map(x=>`G${x.group_no} ${esc(x.manipulation_code||'—')}${x.teacher_id&&t.isAdmin?' '+esc(String(names.get(x.teacher_id)||'').replace(/^Dr\.\s*/,'')):''}`).join(' · ')}</small></div><div><span class="badge ${open?'badge-present':'badge-info'}">${open?`${open}/${l.length} ouverte${open>1?'s':''}`:'Planifiée'}</span></div></div>`;}).join('')
        ||`<div class="alert alert-info">${t.isAdmin?'Le planning du S2 n’est pas encore généré.':'Aucune séance du S2 à votre nom pour l’instant : les manipulations ne sont pas encore données.'}</div>`;
      return true;
    }catch(e){mount.innerHTML=`<div class="alert alert-danger">Séances du S2 indisponibles : ${esc(e.message||e)}</div>`;return false;}
  }

  /* « Mon emploi du temps » : mes jours du S2, puis mes séances datées dès que ma manipulation est donnée. */
  async function renderMine(){
    const tab=root.document.getElementById('emploi'),old=root.document.getElementById('emploi-content'),t=me();if(!tab||!old||!t)return false;
    const sub=tab.querySelector('.sub');if(sub)sub.textContent='Vos jours et vos séances du S2.';
    let box=root.document.getElementById('v59-emploi');if(!box){box=root.document.createElement('div');box.id='v59-emploi';old.before(box);}
    try{
      const c=root.supabaseClient,sp=section(),d=await readConfig(sp);
      const mine=assignments(d.days.filter(x=>x.teacher_id===t.id),d.stations.filter(x=>x.teacher_id===t.id),d.manips.map(m=>m.code));
      const [ses,slots]=await Promise.all([q(c.from('v33_s2_sessions').select('id,space_id,class_name,session_date,start_time,end_time').eq('space_id',sp).order('session_date')),
        q(c.from('v33_s2_slots').select('id,space_id,session_id,group_no,manipulation_code,room').eq('space_id',sp).eq('teacher_id',t.id))]);
      const S=new Map(ses.map(x=>[x.id,x])),rows=slots.map(x=>({x,s:S.get(x.session_id)})).filter(r=>r.s).sort((a,b)=>a.s.session_date.localeCompare(b.s.session_date)||a.x.group_no-b.x.group_no);
      const card=a=>{const sl=d.slots.filter(s=>Number(s.weekday)===a.weekday),h=[...new Set(sl.map(s=>`${hm(s.start_time)}–${hm(s.end_time)}`))].join(' / ');return `<section class="card v59-daycard"><h3>${DAY[a.weekday]}</h3><p>${h} · ${esc(sl.map(s=>s.class_name).join(' · '))}</p><span class="v59-chip ${a.codes.length?'set':''}">${a.codes.length?esc(a.codes.join(' + ')):'manipulation à définir'}</span></section>`;};
      box.innerHTML=(mine.length?`<div class="v59-days">${mine.map(card).join('')}</div>`:'<div class="alert alert-info">Aucun jour au S2 à votre nom pour l’instant.</div>')
        +(rows.length?`<div class="table-responsive"><table class="table"><thead><tr><th>Date</th><th>Horaire</th><th>Groupe</th><th>Manipulation</th><th>Salle</th></tr></thead><tbody>${rows.map(({x,s})=>{const [y,m,j]=s.session_date.split('-');return `<tr><td>${j}/${m}/${y}</td><td>${hm(s.start_time)}–${hm(s.end_time)}</td><td>${esc(s.class_name)}-G${x.group_no}</td><td>${esc(x.manipulation_code||'—')}</td><td>${esc(x.room||'—')}</td></tr>`;}).join('')}</tbody></table></div>`:'');
      return true;
    }catch(e){box.innerHTML=`<div class="alert alert-danger">Emploi du temps S2 indisponible : ${esc(e.message||e)}</div>`;return false;}
  }

  /* Textes et formulaires encore écrits pour le S1. */
  let codes=null,tried=0;
  function texts(){
    const doc=root.document,g=doc.getElementById('class-group-number'),max=index?Math.max(...[...index.groups].filter(([k])=>k.startsWith(section()+'|')).map(([,n])=>n),0)||5:5;
    if(g&&g.options.length!==max)g.innerHTML=Array.from({length:max},(_,i)=>`<option value="${i+1}">G${i+1}</option>`).join('');
    const small=doc.querySelector('#file-upload small');if(small)small.textContent=`Format : Nom, Prénom, Email, Classe/Groupe (G1-G${max})`;
    ['class-day','class-start','class-end'].forEach(id=>{const f=doc.getElementById(id)?.closest('.form-group');if(f)f.hidden=true;});
    const row=doc.getElementById('class-room')?.closest('.form-row');
    if(row&&!doc.getElementById('v59-class-note')){const p=doc.createElement('p');p.id='v59-class-note';p.className='v59-p';p.textContent='Jour et horaire : ceux du S2 (Semestre 2 → Paramètres → Créneaux des classes).';row.after(p);}
    const h2=doc.querySelector('#semestres h2');if(h2&&/Semestres/.test(h2.textContent))h2.innerHTML='<i class="fas fa-layer-group"></i> Semestre 2';
    const info=doc.querySelector('#seances .alert-info > div');
    if(info&&index&&info.dataset.v59!==start()&&(info.dataset.v59||/Planning des séances/.test(info.textContent))){info.dataset.v59=start();info.innerHTML='<strong>Séances du S2 — à partir du '+start().split('-').reverse().join('/')+'</strong><br>Les dates viennent du planning du S2. Pour changer un enseignant, une manipulation ou une salle : « Semestre 2 ». La séance est créée quand elle est ouverte depuis « Présence ».';}
  }
  function apply(){
    if(!root.document?.body||!me())return;
    adminCard();
    if(!active())return;
    if((!index||!codes)&&Date.now()-tried>60000){tried=Date.now(); // au plus un essai par minute (économie de transfert)
    if(!index)loadIndex(rawFrom()).then(texts).catch(()=>{});
    if(!codes)root.supabaseClient&&q(root.supabaseClient.from('v33_s2_manipulations').select('code,active,space_id').eq('space_id',section())).then(l=>{codes=l.filter(m=>m.active!==false).map(m=>manipNo(m.code)).sort((a,b)=>a-b);}).catch(()=>{});}
    texts();
  }

  /* ---------- Sauvegardes : tout est lu, sans filtre et par pages ---------- */
  async function everything(table){
    const c=root.supabaseClient,from=c.fromRaw||c.fromAll||c.from.bind(c),out=[];
    for(let a=0;;a+=PAGE){let r=from(table).select('*');if(!/^v33_s2_(settings|class_slots|stations|day_teachers|manipulations|group_members)$/.test(table)&&typeof r.order==='function')r=r.order('id');
      const {data,error}=await r.range(a,a+PAGE-1);if(error)throw new Error(`${table} : ${error.message}`);out.push(...(data||[]));if(!data||data.length<PAGE)return out;}
  }
  function download(text,type,name){const url=URL.createObjectURL(new Blob([text],{type})),a=root.document.createElement('a');a.href=url;a.download=name;a.click();URL.revokeObjectURL(url);}
  const BACKUP=['profiles','classes','students','sessions','attendance','session_plans','v16_student_group_memberships','v33_s2_settings','v33_s2_class_slots','v33_s2_manipulations','v33_s2_stations','v33_s2_day_teachers','v33_s2_group_members','v33_s2_excluded_dates','v33_s2_sessions','v33_s2_slots'];
  async function exportAll(){
    try{const b={exportedAt:new Date().toISOString(),academicYear:'2026/2027',semesters:'S1 + S2'};for(const t of BACKUP)b[t]=await everything(t);
      download(JSON.stringify(b,null,2),'application/json',`sauvegarde_supabase_${today()}.json`);root.showAlert?.(`Sauvegarde complète : ${b.sessions.length} séances et ${b.attendance.length} présences (S1 et S2).`,'success');
    }catch(e){root.showAlert?.('Export impossible : '+e.message,'danger');}
  }
  function csvRows(t,from){
    const by=a=>new Map(a.map(x=>[x.id,x])),S=by(t.sessions),ST=by(t.students),C=by(t.classes),P=by(t.profiles),cell=v=>String(v??'').replace(/[;\r\n]+/g,', ');
    return t.attendance.filter(x=>{const s=S.get(x.session_id);return !x.deleted_at&&s&&!s.deleted_at&&(!from||s.session_date>=from);})
      .map(x=>{const s=S.get(x.session_id),st=ST.get(x.student_id),c=C.get(s.class_id),p=P.get(x.teacher_id);return [p?.full_name||p?.email,c?.name,c?.module,s.session_date,s.start_time,s.end_time,st?.last_name,st?.first_name,x.status,x.comment].map(cell).join(';');});
  }
  async function exportCsv(){
    try{const t={};for(const k of ['attendance','sessions','students','classes','profiles'])t[k]=await everything(k);
      const s2=active(),rows=csvRows(t,s2?HIDE_FROM:null);
      if(!rows.length)return root.showAlert?.(s2?'Aucune présence du S2 pour l’instant. Pour le S1 : Administration → Archives S1.':'Aucune présence.','warning');
      download('\ufeffEnseignant;Classe;Module;Date;Heure debut;Heure fin;Etudiant Nom;Etudiant Prenom;Statut;Commentaire\n'+rows.join('\n')+'\n','text/csv;charset=utf-8;',s2?'presences_S2.csv':'toutes_presences.csv');
    }catch(e){root.showAlert?.('Export impossible : '+e.message,'danger');}
  }

  /* Manipulation des séances S2 ouvertes, pour les rapports (au S1 elle vient de session_plans). */
  async function addPlanMeta(meta){
    if(!root.supabaseClient||today()<HIDE_FROM)return meta;
    const rows=await q(root.supabaseClient.from('v33_s2_slots').select('id,manipulation_code,room,teacher_id,attendance_session_id,session:v33_s2_sessions!inner(session_date)').not('attendance_session_id','is',null)).catch(()=>[]);
    for(const r of rows)meta[String(r.attendance_session_id)]={id:String(r.id),manipulation:r.manipulation_code||'',room:r.room||'',classId:'',teacherId:String(r.teacher_id||''),date:r.session?.session_date};
    return meta;
  }

  if(root.supabaseClient)wrapClient(root.supabaseClient);
  if(root.document){
    root.adminExportAll=exportAll;root.adminExportAllAttendanceCsv=exportCsv;
    const start=()=>{apply();setInterval(apply,3000);};
    if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',start,{once:true});else start();
    const planned=root.refreshPlannedSessionsV17;
    root.refreshPlannedSessionsV17=function(){return active()?renderPlanned():planned?.apply(this,arguments);};
    const sw=root.switchTab;if(typeof sw==='function')root.switchTab=function(tab){const r=sw.apply(this,arguments);setTimeout(()=>{apply();if(tab==='emploi'&&active())renderMine();},0);return r;};
  }
  root.V59S2={active,wrapClient,mountConfig,renderTeachers,renderTimetable,renderPlanned,addPlanMeta,exportAll,exportCsv,apply,
    manipNumbers:()=>active()&&codes?.length?codes:null,
    startDate:()=>active()?start():null,
    editDate:()=>active()?(today()>start()?today():start()):null};
  if(typeof module!=='undefined')module.exports={buildIndex,viewClass,viewStudent,assignments,_setToday:d=>{root.V46_TODAY=d;},checkConfig,csvRows,missingText,DEF,wrapClient,S2_START,S2_END};
})(typeof window!=='undefined'?window:globalThis);
