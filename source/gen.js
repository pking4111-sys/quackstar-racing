const fs=require('fs'),sp=require('svgpath');const page=[process.env.PAGE,__dirname+'/../browser/index.html',__dirname+'/../ring/index.html'].find(p=>p&&fs.existsSync(p)),s=fs.readFileSync(page,'utf8');
const js=s.slice(s.lastIndexOf('<script>')+8);const cut=(a,b)=>js.slice(js.indexOf(a),js.indexOf(b));
const PI=Math.PI;const D=new Function('PI',cut('/* ---------- data','/* ---------- state').replace('const pairs=','var pairs_=')+cut('const IC={','const ic=')+';const S={team:[]};return{TYPES,F,W,PAIR,MOB,IC,FID,FUSE,LK,TIT}')(PI);
const HS=['pony','braid','hawk','swept','buns','elder','hood','horns','long','bob','dreads','fox','flame','helm','mask','mane','twin','antler','shark','granny','nymph','brute','imago','monk','visor','cap','moss','tophat','tricorn','goggle','sphinx','drake','swan','void','ram','lantern','crystal','laurel'],XT=['','scarf','wings','orbs','halo','plate','cape','blades','fin','tails','scythe','stars','bag','shell','cards','clock','tutu','disc','signs','lamps','shards','rings'],TN=Object.keys(D.TYPES),MV=['beam','barrage','slam','slash','nova','drake','hole','clock'],SH=['mesa','pillars','spires','peaks','thorns','city','crystal','graves'],SKN=['combo','crit','dodge','heal','guard','ki','counter','boss','fury','last'];
const LN=Object.keys(D.LK);
const col=c=>'0xff'+c.slice(1),f=n=>Number.isInteger(n)?n+'':n+'f',q=JSON.stringify;
const at=(a,v,n)=>{const i=a.indexOf(v);if(i<0)throw n+' '+v;return i};
const mixH=(a,b,k)=>{const p=parseInt(a.slice(1),16),q=parseInt(b.slice(1),16),g=v=>Math.round((p>>v&255)+((q>>v&255)-(p>>v&255))*k).toString(16).padStart(2,'0');return '#'+g(16)+g(8)+g(0)},lum=h=>{const n=parseInt(h.slice(1),16);return((n>>16)*3+(n>>8&255)*6+(n&255))/10};
// the form past the last one, made the same way as in the browser game
for(const k in D.F){const x=D.F[k],l=x.f[2];if(x.f.length==3)x.f.push({...l,n:x.z,h:mixH(l.a,'#ffffff',.6),g:lum(l.g)>128?'#1c1236':'#fbf4ff',g2:'#ffd23e',a:mixH(l.a,'#ffffff',.22),zn:1,sz:(l.sz||1)*1.06,hl:1.12})}
// name, hair, colours, skin, muscle, angry eyes, lashes, worn, grand, size, legs, head, hunch, tail, no shirt, zenith, hair length, form, eye colour
const n3=v=>f(+(+v).toFixed(4));
const look=(l,b,sk,g,fm)=>`L(${q(l.n||'')},${at(HS,l.hs,'hair')},${col(l.h)},${col(l.g)},${col(l.g2)},${col(l.a)},${l.skin||sk?col(l.skin||sk):'0xfff0bd92'},${n3(l.bulk||b||1)},${!!l.ev},${!!l.e},${at(XT,l.x||'','worn')},${!!g},${[l.sz||1,l.lg||1,l.hd||1,l.hc||0].map(n3)},${l.tl?col(l.tl):0},${!!l.tn},${!!l.zn},${n3(l.hl||1)},${!!l.bn},${fm||0},${fm&&!l.ev?col(mixH(l.a,'#1a0f18',.25)):0})`;
for(const k in D.F)for(const l of D.F[k].f)for(const c of[l.h,l.g,l.g2,l.a,l.tl||'#000000',l.skin||'#000000'])if(!/^#[0-9a-f]{6}$/.test(c))throw c;
let o=`package com.ringbreakers.game;

/** Fighters, bosses, worlds and icons. Generated from the browser game, so both versions share the same cast. */
final class Data {
  static final int ${HS.map((h,i)=>h.toUpperCase()+'='+i).join(', ')};
  static final int ${XT.slice(1).map((h,i)=>'X_'+h.toUpperCase()+'='+(i+1)).join(', ')};
  static final int ${MV.map((h,i)=>'M_'+h.toUpperCase()+'='+i).join(', ')};
  static final int ${SH.map((h,i)=>'W_'+h.toUpperCase()+'='+i).join(', ')};
  static final int ${SKN.map((h,i)=>'S_'+h.toUpperCase()+'='+i).join(', ')};
  static final String[] TYPE={${TN.map(q)}};
  static final int[] TCOL={${TN.map(t=>col(D.TYPES[t]))}};

  static final class Fighter { String name,sup,ult; int type,rare,atk,hp,move; int[] skills,links; Look[] form; }
  static final class Titan { String name,move; int type,world,super_; Look look; }
  static final class World { String name,boss; int type,sky0,sky1,far,mid,ground,top,shape,sun,bossMove; float bossSize; Look[] form; }

  private static Look L(String n,int hs,int h,int g,int g2,int a,int skin,float bulk,boolean ev,boolean e,int x,boolean grand,float sz,float lg,float hd,float hc,int tl,boolean tn,boolean zn,float hl,boolean bn,int fm,int ir){
    Look l=new Look();l.name=n;l.hs=hs;l.h=h;l.g=g;l.g2=g2;l.a=a;l.skin=skin;l.bulk=bulk;l.ev=ev;l.e=e;l.x=x;l.grand=grand;l.sz=sz;l.lg=lg;l.hd=hd;l.hc=hc;l.tl=tl;l.tn=tn;l.zn=zn;l.hl=hl;l.bn=bn;l.fm=fm;l.ir=ir;return l;}
  private static Fighter F(String n,int ty,int r,int atk,int hp,int mv,String sup,String ult,int[] sk,int[] lk,Look... f){
    Fighter o=new Fighter();o.name=n;o.type=ty;o.rare=r;o.atk=atk;o.hp=hp;o.move=mv;o.sup=sup;o.ult=ult;o.skills=sk;o.links=lk;o.form=f;return o;}
  private static Titan T(String n,int ty,int w,int mv,String mn,Look l){Titan o=new Titan();o.name=n;o.type=ty;o.world=w;o.super_=mv;o.move=mn;o.look=l;return o;}
  private static World W(String n,int ty,int s0,int s1,int far,int mid,int gr,int top,int sh,int sun,String b,int mv,float sz,Look... f){
    World o=new World();o.name=n;o.type=ty;o.sky0=s0;o.sky1=s1;o.far=far;o.mid=mid;o.ground=gr;o.top=top;o.shape=sh;o.sun=sun;o.boss=b;o.bossMove=mv;o.bossSize=sz;o.form=f;return o;}

  static final int ${D.FID.map((h,i)=>h.toUpperCase()+'_='+i).join(', ')};
  static final Fighter[] FIGHTERS={
${D.FID.map(k=>{const x=D.F[k];return`    F(${q(x.n)},${TN.indexOf(x.ty)},${x.r},${x.atk},${x.hp},${MV.indexOf(x.mv)},${q(x.sup)},${q(x.ult)},new int[]{${x.sk.map(s=>at(SKN,s,'skill'))}},new int[]{${x.lk.map(s=>at(LN,s,'link'))}},\n      ${x.f.map((l,i)=>look(l,x.bulk,x.skin,i>1,i)).join(',\n      ')})`}).join(',\n')}};
  static final World[] WORLDS={
${D.W.map(w=>`    W(${q(w.n)},${TN.indexOf(w.ty)},${col(w.sky[0])},${col(w.sky[1])},${col(w.far)},${col(w.mid)},${col(w.gr)},${col(w.top)},${SH.indexOf(w.sh)},${col(w.sun)},${q(w.b.n)},${MV.indexOf(w.b.mv)},${f(w.b.sz)},\n      ${w.b.f.map((l,i)=>look(l,w.b.bulk,null,i==w.b.f.length-1)).join(',\n      ')})`).join(',\n')}};
  static final Titan[] TITANS={
${D.TIT.map(q=>`    T(${JSON.stringify(q.n)},${TN.indexOf(q.ty)},${q.w},${at(MV,q.mv,'move')},${JSON.stringify(q.mn)},${look(q.l)})`).join(',\n')}};
  static final Object[][] PAIRS={${D.PAIR.map(p=>`{${D.FID.indexOf(p[0])},${D.FID.indexOf(p[1])},${q(p[2])}}`)}};
  /** Two fighters and what they become. */
  static final int[][] FUSES={${D.FUSE.map(p=>`{${p.map(i=>at(D.FID,i,'fighter'))}}`)}};
  static final int ${LN.map((h,i)=>'L_'+h.toUpperCase()+'='+i).join(', ')};
  static final String[] LINK={${LN.map(k=>q(D.LK[k][0]))}},LINKT={${LN.map(k=>q(D.LK[k][1]))}},LINKU={${LN.map(k=>q(D.LK[k][3]))}};
  static final float[] LINKV={${LN.map(k=>f(D.LK[k][2]))}};
  static final String[] MOB={${D.MOB.map(m=>q(m[0]))}};
  static final int[] MOB_HAIR={${D.MOB.map(m=>HS.indexOf(m[1]))}};
`;
// icons become absolute move/line/cubic lists: 0 move, 1 line, 2 cubic, 3 close
const names=['Blaze','Gale','Stone','Volt','Tide','heart','duo','up','moon','star','flag','medal','team','skull','gear','robe','charm','mis','gift','coin','gem','scrl','sword','shield','eye','combo','swap','back','crown','lock','check','x','cog','orb','map','titan','shoe','bell','ore','pin','zoom'];
o+=`  static final int ${names.map((n,i)=>'I_'+n.toUpperCase()+'='+i).join(', ')};\n  static final float[][] ICONS={\n`+names.map(n=>{const a=[];let cx=0,cy=0;sp(D.IC[n]).abs().unarc().unshort().round(3).iterate((s,i,x,y)=>{const c=s[0],v=s.slice(1);if(c=='M')a.push(0,...v);else if(c=='L')a.push(1,...v);else if(c=='H')a.push(1,v[0],y);else if(c=='V')a.push(1,x,v[0]);else if(c=='C')a.push(2,...v);else if(c=='Q')a.push(2,x+2/3*(v[0]-x),y+2/3*(v[1]-y),v[2]+2/3*(v[0]-v[2]),v[3]+2/3*(v[1]-v[3]),v[2],v[3]);else if(c=='Z'||c=='z')a.push(3);else throw c});return '    {'+a.map(v=>f(+(+v).toFixed(3))).join(',')+'}'}).join(',\n')+'};\n}\n';
fs.mkdirSync(__dirname+'/gen/game',{recursive:true});fs.writeFileSync(__dirname+'/gen/game/Data.java',o);console.log(o.length,names.length);
