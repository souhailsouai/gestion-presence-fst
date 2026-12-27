/* V57 — PDF au style LaTeX (académique) sur tout le site, sans toucher à chaque générateur :
   - police Times partout (comme les avis des TP) ;
   - tableaux « booktabs » : filet épais en haut et en bas, filet fin sous l'en-tête, pas de traits verticaux,
     lignes très fines entre les étudiants pour la lecture une fois imprimé ;
   - couleurs sobres : fonds de couleur remplacés par des gris très clairs (les différences restent visibles),
     texte noir, rouge sombre gardé uniquement pour ce qui est rouge (absences, « aucun TP »).
   Chargé après V49 (tailles minimales), dont il garde les seuils. */
(function(root){
  'use strict';
  const FAMILY='times';
  const RULE_THICK=0.45,RULE_MID=0.25,RULE_HAIR=0.1;
  const lum=(r,g,b)=>0.299*r+0.587*g+0.114*b;
  const rgbOf=args=>{
    if(args.length>=3)return [Number(args[0]),Number(args[1]),Number(args[2])];
    const v=args[0];
    if(Array.isArray(v))return v.length>=3?v.slice(0,3).map(Number):[Number(v[0]),Number(v[0]),Number(v[0])];
    if(typeof v==='string'&&/^#?[0-9a-f]{6}$/i.test(v)){const h=v.replace('#','');return [0,2,4].map(i=>parseInt(h.slice(i,i+2),16));}
    if(typeof v==='number')return [v,v,v];
    return null;
  };
  /** Fond : blanc reste blanc ; toute couleur devient un gris clair (plus la couleur est foncée, plus le gris est marqué). */
  function fill(rgb){
    if(!rgb)return rgb;
    const [r,g,b]=rgb,L=lum(r,g,b),sat=Math.max(r,g,b)-Math.min(r,g,b);
    if(L>=252&&sat<6)return [255,255,255];
    const v=Math.round(L<140?226:Math.min(247,228+(L-140)/115*19));
    return [v,v,v];
  }
  /** Texte : noir, sauf le rouge (gardé rouge sombre) ; le blanc (sur fond foncé devenu clair) passe en noir. */
  function ink(rgb){
    if(!rgb)return rgb;
    const [r,g,b]=rgb;
    if(r>140&&g<90&&b<90)return [150,0,0];
    if(lum(r,g,b)>200)return [0,0,0];
    const grey=Math.max(r,g,b)-Math.min(r,g,b)<25;
    return grey&&lum(r,g,b)>60?[60,60,60]:[0,0,0];
  }
  const style=s=>{const t=String(s||'normal').toLowerCase();return /bold/.test(t)&&/italic|oblique/.test(t)?'bolditalic':/bold/.test(t)?'bold':/italic|oblique/.test(t)?'italic':'normal';};

  /** Options autoTable au style booktabs (fonction pure pour la partie options, testée sous Node). */
  function academicTable(opts){
    if(!opts||typeof opts!=='object')return opts;
    const o={...opts};
    o.theme='plain';
    o.styles={...(o.styles||{}),font:FAMILY,lineWidth:0,textColor:0,valign:(o.styles&&o.styles.valign)||'middle'};
    if(o.styles.fillColor)o.styles.fillColor=fill(rgbOf([o.styles.fillColor]));
    o.headStyles={...(o.headStyles||{}),font:FAMILY,fontStyle:'bold',fillColor:false,textColor:0,lineWidth:0};
    if(o.footStyles)o.footStyles={...o.footStyles,font:FAMILY,fillColor:false,textColor:0,lineWidth:0};
    if(o.bodyStyles)o.bodyStyles={...o.bodyStyles,font:FAMILY,lineWidth:0,...(o.bodyStyles.fillColor?{fillColor:fill(rgbOf([o.bodyStyles.fillColor]))}:{}),...(o.bodyStyles.textColor!=null?{textColor:ink(rgbOf([o.bodyStyles.textColor]))}:{})};
    delete o.alternateRowStyles;
    if(o.columnStyles&&typeof o.columnStyles==='object'){
      const cs={};for(const [k,v] of Object.entries(o.columnStyles)){const c={...v,lineWidth:0};if(c.fillColor)c.fillColor=fill(rgbOf([c.fillColor]));if(c.textColor!=null)c.textColor=ink(rgbOf([c.textColor]));cs[k]=c;}o.columnStyles=cs;
    }
    const userParse=o.didParseCell,userDraw=o.didDrawCell,userPage=o.didDrawPage;
    o.didParseCell=function(data){
      if(typeof userParse==='function')userParse.call(this,data);
      const st=data.cell&&data.cell.styles;if(!st)return;
      st.font=FAMILY;st.lineWidth=0;
      if(st.fillColor&&st.fillColor!==false)st.fillColor=fill(rgbOf([st.fillColor]));
      if(data.section==='head'){st.fillColor=false;st.textColor=0;st.fontStyle='bold';}
      else if(st.textColor!=null)st.textColor=ink(rgbOf([st.textColor]));
    };
    o.didDrawCell=function(data){
      if(typeof userDraw==='function')userDraw.call(this,data);
      const doc=data.doc,c=data.cell;if(!doc||!c)return;
      const x1=c.x,x2=c.x+c.width;
      doc.setDrawColor(0);
      if(data.section==='head'){
        if(data.row.index===0){doc.setLineWidth(RULE_THICK);doc.line(x1,c.y,x2,c.y);}
        const last=data.table&&data.table.head?data.row.index===data.table.head.length-1:true;
        if(last){doc.setLineWidth(RULE_MID);doc.line(x1,c.y+c.height,x2,c.y+c.height);}
      }else if(data.section==='body'){
        doc.setDrawColor(200);doc.setLineWidth(RULE_HAIR);doc.line(x1,c.y+c.height,x2,c.y+c.height);doc.setDrawColor(0);
      }
    };
    o.didDrawPage=function(data){
      if(typeof userPage==='function')userPage.call(this,data);
      const doc=data.doc,t=data.table;if(!doc||!t||!data.cursor)return;
      const m=t.settings&&t.settings.margin||{left:14,right:14};
      const w=(doc.internal.pageSize.getWidth?doc.internal.pageSize.getWidth():doc.internal.pageSize.width);
      const width=typeof t.getWidth==='function'?t.getWidth(w):(w-m.left-m.right);
      doc.setDrawColor(0);doc.setLineWidth(RULE_THICK);doc.line(m.left,data.cursor.y,m.left+width,data.cursor.y);
    };
    return o;
  }

  function patch(){
    const J=root.jspdf&&root.jspdf.jsPDF;if(!J||J.__v57)return !!J;
    const API=J.API;
    /* Les réglages de police et de couleur appartiennent à chaque document : on les enveloppe à sa création. */
    const wrapDoc=doc=>{
      const wrap=(name,fn)=>{const f=doc[name];if(typeof f==='function'&&!f.__v57){const g=function(...a){return fn.call(this,f,a);};g.__v57=true;doc[name]=g;}};
      wrap('setFont',function(f,a){return f.call(this,FAMILY,style(a[1]),a[2]);});
      wrap('setFillColor',function(f,a){const c=rgbOf(a);return c?f.call(this,...fill(c)):f.apply(this,a);});
      wrap('setTextColor',function(f,a){const c=rgbOf(a);return c?f.call(this,...ink(c)):f.apply(this,a);});
      wrap('setDrawColor',function(f,a){const c=rgbOf(a);if(!c)return f.apply(this,a);const L=lum(...c);return L>235?f.call(this,...c):f.call(this,L>170?180:0);});
      try{doc.setFont(FAMILY,'normal');}catch(e){}
    };
    if(Array.isArray(API.events))API.events.push(['initialized',function(){wrapDoc(this);}]);
    const autoTable=API.autoTable;
    if(typeof autoTable==='function'&&!autoTable.__v57){
      const g=function(opts,...rest){
        if(rest.length&&rest[rest.length-1]&&typeof rest[rest.length-1]==='object'&&!Array.isArray(rest[rest.length-1])){rest[rest.length-1]=academicTable(rest[rest.length-1]);return autoTable.call(this,opts,...rest);}
        return autoTable.call(this,academicTable(opts),...rest);
      };g.__v57=true;API.autoTable=g;
    }
    J.__v57=true;return true;
  }
  /* Logos UTM (à gauche) et FST (à droite), chargés une fois depuis le site, pour l'en-tête des PDF. */
  const LOGOS={};
  function preload(){
    if(!root.document||typeof fetch!=='function')return;
    for(const [k,f] of [['utm','./assets/utm-logo.jpg'],['fst','./assets/fst-logo.jpg']]){
      if(LOGOS[k])continue;
      fetch(f).then(r=>r.ok?r.blob():null).then(b=>{if(!b)return;const rd=new FileReader();rd.onload=()=>{LOGOS[k]=rd.result;};rd.readAsDataURL(b);}).catch(()=>{});
    }
  }
  /** Dessine les deux logos aux extrémités d'un bandeau (x, y, largeur w, hauteur h) ; rien si non chargés. */
  function logos(doc,x,y,w,h){
    try{
      const s=Math.max(6,h-2);
      const draw=(img,right)=>{let iw=s;try{const p=doc.getImageProperties(img);iw=s*p.width/p.height;}catch(e){}doc.addImage(img,'JPEG',right?x+w-1.5-iw:x+1.5,y+(h-s)/2,iw,s);};
      if(LOGOS.utm)draw(LOGOS.utm,false);
      if(LOGOS.fst)draw(LOGOS.fst,true);
    }catch(e){}
  }
  preload();
  if(!patch()&&root.document){let n=0;const t=setInterval(()=>{if(patch()||++n>40)clearInterval(t);},250);}
  const api={academicTable,fill,ink,style,patch,logos,_setLogo:(k,v)=>{LOGOS[k]=v;}};
  root.V57PdfAcademique=api;
  if(typeof module!=='undefined')module.exports=api;
})(typeof window!=='undefined'?window:globalThis);
