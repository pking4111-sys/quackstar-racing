// node arts.js [page]: turns forms.txt, supers.txt and jabs.txt into src/game/Arts.java.in and src/game/Form.java, and into the
// part of the browser game between /*ARTS*/ and /*END ARTS*/. The language is a small Java: see the top of supers.txt.
const fs=require('fs'),path=require('path'),at=f=>path.join(__dirname,f);
const TYPES=['int','float','boolean','String','Prop','Actor'],POSES='IDLE IDLE2 DASH P1 P2 KICK KNEE UP CAST HOLD POWER CROUCH CURL BURST IAI WP WK WU FLY SLIDE CUT DIVE FLOAT OVER HURT KO WIN GUARD CATCH SMASH'.split(' ');
const KEYS={PX:'x',PY:'y',ROT:'rot',SQ:'sq',AU:'au',AL:'al',FR:'r',CZ:'z',FU:'fu',FW:'w',SZ:'s',SC:'sc',SX:'sx',SY:'sy',ORX:'orx',ORY:'ory',AMP:'amp',WD:'wd'},EASE={OUT:'OUT',IN:'EI',IN3:'EI3',BOTH:'EIO',BACK:'EB',LIN:'EL',HOP:'HOP',OUT3:'OUT3'};

/* ---------- shapes ---------- */
const forms=[];
for(const raw of fs.readFileSync(at('forms.txt'),'utf8').split('\n')){
  const l=raw.trim();if(!l||l[0]=='#')continue;let t=l.split(/\s+/);if(t[0]=='form'){forms.push({n:t[1],p:[]});continue}
  const F=forms[forms.length-1];let cop='';if(/^x\d+$/.test(t[0])||t[0]=='mir')cop=t.shift();
  let k=t.shift();
  if(k=='star'){const n=+t.shift(),[f,s,w,r,q]=t,a=[];for(let i=0;i<n*2;i++){const g=i*Math.PI/n-Math.PI/2,z=i%2?+q:+r;a.push(+(Math.cos(g)*z).toFixed(1),+(Math.sin(g)*z).toFixed(1))}k='p';t=[f,s,w,...a]}
  if(k=='rect'){const[f,s,w,x,y,W,H]=t;k='p';t=[f,s,w,+x,+y,+x+ +W,+y,+x+ +W,+y+ +H,+x,+y+ +H].map(String)}
  const [f,s,w,...q]=t;if(!/^[pcolbe]$/.test(k)||q.some(v=>isNaN(+v)))throw new Error('form '+F.n+': '+l);
  if(k=='c'&&((q.length-2)%4))throw new Error('curve in '+F.n+': '+l);if(k=='o'&&((q.length-2)%4))throw new Error('open curve in '+F.n+': '+l);
  F.p.push([k,cop=='mir'?'-1':cop?cop.slice(1):'1',f,s,w,...q].join(' '));
}
const SHAPE=new Map(forms.map((f,i)=>[f.n,i]));if(SHAPE.size!=forms.length)throw new Error('a shape is there twice');

/* ---------- the language ---------- */
function lex(src){
  const out=[],re=/\s+|\/\/[^\n]*|"(?:\\.|[^"\\])*"|#[0-9a-fA-F]{6}\b|\d*\.\d+|\d+|[A-Za-z_]\w*|\+\+|--|[-+*\/]=|[<>=!]=|&&|\|\||./gy;let m;
  while((m=re.exec(src))){const v=m[0];if(/^\s+$/.test(v)){if(v.includes('\n'))out.push({k:'nl',v:'\n'});continue}if(v.startsWith('//')){out.push({k:'com',v});continue}
    out.push({k:v[0]=='"'?'str':v[0]=='#'?'col':/^[\d.]/.test(v)&&/\d/.test(v)?'num':/^[A-Za-z_]/.test(v)?'id':'op',v})}
  return out}
// one thing after another; a call knows its arguments, so that go(...) can become what each version wants
function parse(t){let i=0;
  const list=end=>{const a=[];while(i<t.length&&t[i].v!=end){const x=t[i++];if(x.v=='('||x.v=='['||x.v=='{'){const b=list(x.v=='('?')':x.v=='['?']':'}');i++;a.push({k:'grp',o:x.v,b})}else a.push(x)}return a};
  return list(null)}
const args=b=>{const a=[[]];for(const x of b)x.v==','&&x.k=='op'?a.push([]):a[a.length-1].push(x);return a.length==1&&!a[0].length?[]:a};
const isType=x=>x&&x.k=='id'&&TYPES.includes(x.v);
const word=(a,b)=>/[\w$]$/.test(a)&&/^[\w$]/.test(b);
const join=p=>{let o='';for(const x of p)if(x!=='')o+=(word(o,x)?' ':'')+x;return o};

function js(n,ctx){const o=[];
  for(let i=0;i<n.length;i++){const x=n[i],y=n[i+1],z=n[i+2];
    if(x.k=='nl'){o.push(ctx.tight?'':'\n ');continue}if(x.k=='com')continue;
    if(x.k=='col'){o.push("'"+x.v.toLowerCase()+"'");continue}
    if(x.k=='str'){o.push("'"+x.v.slice(1,-1).replace(/'/g,"\\'")+"'");continue}
    if(x.k=='num'){o.push(x.v.replace(/^0+(?=\.\d)/,'').replace(/\.0+$/,''));continue}
    // (int)(...)
    if(x.k=='grp'&&x.o=='('&&x.b.length==1&&x.b[0].v=='int'&&y&&y.k=='grp'){o.push('Math.floor');continue}
    if(x.v=='new'&&isType(y)){const g=n[i+2],h=n[i+3];if(g&&g.k=='grp'&&g.o=='['){if(h&&h.k=='grp'&&h.o=='{'){o.push(arr(h,ctx));i+=3}else{o.push('[]');i+=2}continue}throw new Error('new '+y.v)}
    if(isType(x)&&(y&&(y.k=='id'||y.k=='grp'&&y.o=='['&&!y.b.length))){let j=i+1;while(n[j].k=='grp'&&n[j].o=='['&&!n[j].b.length)j++;if(n[j].k!='id')throw new Error('type '+x.v);
      const col=n[j+1]&&n[j+1].v==':';o.push(col?'const':'let');i=j-1;if(col){ctx.of=true}continue}
    if(x.v==':'&&ctx.of){ctx.of=false;o.push(' of ');continue}
    if(x.v=='='&&y&&y.k=='grp'&&y.o=='{'){o.push('=',arr(y,ctx));i++;continue}
    if(x.k=='id'&&y&&y.k=='grp'&&y.o=='('&&!(o.length&&o[o.length-1]=='.')){
      const a=args(y.b).map(q=>js(q,{...ctx,tight:true})),kv=(f,cam)=>{const r=[];for(let j=f;j<a.length;j+=2){const k=a[j];if(!KEYS[k])throw new Error('key '+k+' in '+x.v+'('+a+')');r.push((cam&&k=='ROT'?'r':KEYS[k])+':'+a[j+1])}return'{'+r.join(',')+'}'};
      if(x.v=='wait'){o.push('yield',' '+a[0]);i++;continue}
      if(x.v=='go'||x.v=='tb'){o.push(`${x.v}(${a[0]},${kv(3)},${a[1]}${a[2]=='OUT'?'':','+(EASE[a[2]]||a[2])})`);i++;continue}
      if(x.v=='eye'){o.push(`cm(${kv(2,1)},${a[0]}${a[1]=='BOTH'?'':','+(EASE[a[1]]||a[1])})`);i++;continue}
      if(x.v=='mix'){o.push(`mixH(${a.join(',')})`);i++;continue}
    }
    if(x.v=='run'&&y&&y.k=='id'){o.push('yield*');continue}
    if(x.k=='id'&&POSES.includes(x.v)){o.push("'"+x.v.toLowerCase()+"'");continue}
    if(x.k=='id'&&SHAPE.has(x.v)){o.push(String(SHAPE.get(x.v)));continue}
    if(x.k=='grp'){const c={'(':')','[':']','{':'}'}[x.o];const q=x.o=='{'?ctx:{...ctx,tight:true};o.push(x.o+js(x.b,q)+c);continue}
    o.push(x.v)}
  return join(o)}
const arr=(g,ctx)=>'['+args(g.b).filter(a=>a.some(q=>q.k!='nl')).map(a=>{a=a.filter(q=>q.k!='nl');return a.length==1&&a[0].k=='grp'&&a[0].o=='{'?arr(a[0],ctx):js(a,{...ctx,tight:true})}).join(',')+']';

function java(n){const o=[];
  for(let i=0;i<n.length;i++){const x=n[i],y=n[i+1];
    if(x.k=='nl'){o.push('\n    ');continue}if(x.k=='com'){o.push(x.v);continue}
    if(x.k=='col'){o.push('0xff'+x.v.slice(1).toLowerCase());continue}
    if(x.k=='id'&&y&&y.k=='grp'&&y.o=='('&&!(o.length&&o[o.length-1]=='.')){
      if(x.v=='wait'){o.push('Y');continue}if(x.v=='eye'){o.push('cm');continue}}
    if(x.v=='run'&&y&&y.k=='id'){continue}
    if(x.v=='Prop'){o.push('Fx');continue}
    if(x.k=='id'&&SHAPE.has(x.v)){o.push('Form.'+x.v);continue}
    if(x.k=='id'&&o.length&&o[o.length-1]=='.'&&x.v=='fu'){o.push('a1');continue}
    if(x.k=='grp'){o.push(x.o+java(x.b)+{'(':')','[':']','{':'}'}[x.o]);continue}
    o.push(x.v)}
  return join(o)}

const units=[];
for(const f of['supers.txt','jabs.txt']){let cur=null;const L=fs.readFileSync(at(f),'utf8').split('\n');L.forEach((l,i)=>{
  const m=/^(gen|fn|art|jab) (.*)$/.exec(l);if(m){if(cur)throw new Error(f+':'+(i+1)+' the one before has no end');cur={kind:m[1],head:m[2],src:[],at:f+':'+(i+1)};return}
  if(l.trim()=='end'){if(!cur)throw new Error(f+':'+(i+1)+' end of nothing');units.push(cur);cur=null;return}if(cur)cur.src.push(l);else if(l.trim()&&l[0]!='#')throw new Error(f+':'+(i+1)+' stray line')});if(cur)throw new Error(cur.at+' has no end')}
const J=[],K=[],arts=[],jabs=[];
for(const u of units)try{
  const tree=parse(lex(u.src.join('\n'))),body=js(tree,{}).trim(),jb=java(tree).trim();
  if(u.kind=='art'||u.kind=='jab'){const id=u.head.trim(),ult=u.kind=='art';(ult?arts:jabs).push(id);
    J.push([u.kind,id,`*${id}(a,b,c,dir,${ult?'ult,':''}h){let x0=home(a),hy=GY-46*a.s,[bx,by]=hitPt(b);\n ${body}}`]);
    K.push(`  private void ${id}${ult?'Art':'Jab'}(Actor a,Actor b,int c,float dir,${ult?'boolean ult,':''}Hit h){\n    float x0=home(a),hy=GY-46*a.s,bx=midX(b),by=mid(b);\n    ${jb}\n  }`)}
  else{const m=/^(?:(\w+) )?(\w+)\((.*)\)$/.exec(u.head);const ps=m[3].split(',').filter(Boolean).map(p=>p.trim().split(' '));
    J.push(['fn',m[2],`const ${m[2]}=function${u.kind=='gen'?'*':''}(${ps.map(p=>p[1]).join(',')}){${body}};`]);
    K.push(`  private ${m[1]?m[1].replace('Prop','Fx'):'void'} ${m[2]}(${ps.map(p=>p[0].replace('Prop','Fx')+' '+p[1]).join(',')}){\n    ${jb}\n  }`)}
}catch(e){throw new Error(u.at+' ('+u.head+'): '+e.message)}

/* ---------- the browser game ---------- */
const page=process.argv[2]||at('../../ring/index.html');
if(fs.existsSync(page)){let s=fs.readFileSync(page,'utf8');const A='/*ARTS*/',B='/*END ARTS*/',i=s.indexOf(A),j=s.indexOf(B);if(i<0||j<0)throw new Error('no place for the attacks in '+page);
  const pick=k=>J.filter(q=>q[0]==k).map(q=>q[2]);
  s=s.slice(0,i+A.length)+'\nconst FORM='+JSON.stringify(forms.map(f=>f.p.join(';'))).replace(/","/g,'",\n"')+';\nconst[ART,JAB,stepP,sweep,still,inkP]=(()=>{\n'+fs.readFileSync(at('engine.js'),'utf8').trim()+'\n'+pick('fn').join('\n')+'\nreturn[{\n'+pick('art').join(',\n')+'},{\n'+pick('jab').join(',\n')+'},stepP,sweep,still,inkP]})();\n'+s.slice(j);fs.writeFileSync(page,s)}

/* ---------- the watch ---------- */
const NAMES=arts.concat('');
const ID=id=>id.toUpperCase()+'_';
fs.writeFileSync(at('../src/game/Arts.java.in'),`package com.ringbreakers.game;

import static com.ringbreakers.game.Data.*;

/** Every fighter's own super attack, and how Mythic, Cosmic and fused fighters hit when they aren't using one. Made by arts/arts.js from arts/supers.txt and arts/jabs.txt: change those, not this. */
abstract class Arts extends Fight {
  @Override boolean art(int id,Actor a,Actor b,int c,float dir,boolean ult,Hit h){
    switch(id){
${arts.map(i=>`      case ${ID(i)}:${i}Art(a,b,c,dir,ult,h);return true;`).join('\n')}
      default:return false;
    }
  }
  @Override boolean jab(int id,Actor a,Actor b,int c,float dir,Hit h){
    switch(id){
${jabs.filter(i=>i!='fusion').map(i=>`      case ${ID(i)}:${i}Jab(a,b,c,dir,h);return true;`).join('\n')}
      default:if(id<0||FIGHTERS[id].rare!=5)return false;fusionJab(a,b,c,dir,h);return true;
    }
  }

${K.join('\n\n')}
}
`);
fs.writeFileSync(at('../src/game/Form.names'),forms.map((f,i)=>f.n+'='+i).join(','));
const jstr=s=>'"'+s+'"';
const tpl=fs.existsSync(at('Form.tpl'))?fs.readFileSync(at('Form.tpl'),'utf8'):'';
fs.writeFileSync(at('../src/game/Form.java.in'),tpl.replace('/*NAMES*/',forms.map((f,i)=>f.n+'='+i).join(',').replace(/(.{150,}?,)/g,'$1\n    ')).replace('/*DATA*/',forms.map(f=>'    '+jstr(f.p.join(';'))).join(',\n')));
fs.unlinkSync(at('../src/game/Form.names'));
console.log(forms.length+' shapes, '+arts.length+' supers, '+jabs.length+' normal attacks');
