package com.ringbreakers.game;

import java.util.*;

/** Plays the fighters' own attacks: "all [ids]" looks for errors and says how much they ask of the watch, "sheet out cols size spec..." draws them frame by frame. A spec is id[:u][:tN][:r][:j][:fN]. */
public final class Art extends Object {
  static Game g; static volatile boolean done; static double before; static float[] was;
  static String id(int i){return Data.FIGHTERS[i].name;}
  static void start(final int id,final boolean ult,final int titan,final boolean rev,final boolean jab,final int form){
    g.act(Menu.DO_STAGE,43);for(int i=0;i<900&&!(g.E!=null&&g.E.q==0&&g.E.x==330);i++)Shot.run(1/60f);
    final Script old=g.script;g.tws.clear();g.fx.clear();g.banner=null;g.cut=null;g.flash=null;g.cam.reset();done=false;
    final Stage.Actor foe;if(titan>0){foe=new Stage.Actor(Data.TITANS[titan-1].look,388,-1,2.75f);foe.titan=true;foe.lay=9;foe.n="Titan";}else if(rev){foe=new Stage.Actor(Fight.look(id,form),330,-1,1.28f);foe.id=id;foe.n=id(id);}else{foe=g.E;foe.x=foe.lx=330;foe.y=0;foe.au=0;foe.trail.clear();}
    g.script=new Script(new Runnable(){public void run(){
      final int hero=rev?0:id;if(g.own[hero]==null)g.own[hero]=new Rules.Own();g.own[hero].aw=4;g.own[hero].lv=100;g.team=hero==0?new int[]{0,2,3}:new int[]{hero,hero==3?2:3,5};for(int k:g.team)if(g.own[k]==null)g.own[k]=new Rules.Own();
      final Stage.Unit u=new Stage.Unit();u.id=hero;u.form=rev?0:form;g.E=foe;g.H=g.hero(u);g.H.x=g.H.lx=150;g.cast(foe,g.H);foe.hp=foe.mx=1e12;g.hp=g.mx=1e9;foe.k=0;Fight.pose(foe,0);Fight.pose(g.H,0);g.Y(.05f);
      final Stage.Actor a=rev?foe:g.H,b=rev?g.H:foe;if(jab)g.hitting(a,b,999,3,true);else g.special(a,b,999,Data.FIGHTERS[id].move,ult?Data.FIGHTERS[id].ult:Data.FIGHTERS[id].sup,ult,true,0);done=true;while(true)g.Y(1);}});old.stop();
  }
  static float len;
  static int spec(String s,boolean go){
    final String[] q=s.split(":");int id=-1,t=0,f=0;boolean u=false,r=false,j=false;try{id=Integer.parseInt(q[0]);}catch(NumberFormatException e){for(int i=0;i<Data.FIGHTERS.length;i++)if(id(i).toLowerCase().replaceAll(".* ","").equals(q[0]))id=i;}
    if(id<0)throw new RuntimeException("who is "+s);for(int i=1;i<q.length;i++)switch(q[i].charAt(0)){case 'u':u=true;break;case 'r':r=true;break;case 'j':j=true;break;case 't':t=q[i].charAt(1)-'0';break;default:f=q[i].charAt(1)-'0';}
    if(go)start(id,u,t,r,j,f);return id;
  }
  public static void main(String[] a)throws Exception{
    Pen.fonts(a[0]);g=Shot.make(7);Shot.rich();Shot.run(1);
    if(a[1].equals("all")){
      final List<String> l=new ArrayList<>();for(int i=0;i<Data.FIGHTERS.length;i++){if(a.length>2&&!Arrays.asList(a).contains(id(i).toLowerCase().replaceAll(".* ","")))continue;final int t=1+i%5;for(String m:new String[]{"",":u",":t"+t,":u:t"+t,":r"})l.add(i+m);if(Data.FIGHTERS[i].rare>2||a.length>2)for(String m:new String[]{":j",":j:r",":j:t"+t})l.add(i+m);}
      int bad=0;final List<String> rows=new ArrayList<>();float sum=0;
      for(String s:l){
        final int id=spec(s,true);float T=0;int peak=0,n=0,mc=0,mp=0;long calls=0,paths=0,ns=0,mns=0;String err="";
        try{while(!done&&T<15){Shot.run(1/60f);T+=1/60f;peak=Math.max(peak,g.fx.size());if(n++%3==0){Pen.calls=Pen.paths=0;final long q=System.nanoTime();Shot.snap();final long e=System.nanoTime()-q;ns+=e;mns=Math.max(mns,e);calls+=Pen.calls;paths+=Pen.paths;mc=Math.max(mc,Pen.calls);mp=Math.max(mp,Pen.paths);}}Shot.run(.5f);
          final Stage.Actor H=g.H,E=g.E;for(Stage.Actor x:new Stage.Actor[]{H,E}){if(Math.abs(x.y)>.5||Math.abs(x.rot)>.01||Math.abs(x.sq)>.01||x.al!=1||x.ice!=0)err+=(x==H?"H":"E")+" y "+x.y+" rot "+x.rot+" sq "+x.sq+" al "+x.al+" ";if(Math.abs(x.x-Fight.home(x))>1)err+=" x "+x.x;}
          if(H.f!=1||E.f!=-1||H.s!=1.28f)err+=" facing/size";if(g.act.size()!=2)err+=" cast "+g.act.size();for(Stage.Fx o:g.fx){if(o.hold&&!o.bit)err+=" left "+o.k;if(Float.isNaN(o.x+o.y+o.sc+o.rot+o.al))err+=" NaN";}if(T>=15)err+=" never ends";
        }catch(Throwable e){err=e.toString()+(e.getStackTrace().length>0?" at "+e.getStackTrace()[0]:"");g.trouble="";g=Shot.make(7);Shot.rich();Shot.run(1);}
        n=(n+2)/3;final String r=String.format("%-14s %-12s %.2f s  effects %3d  calls %4d (%4d)  paths %3d (%3d)  %.1f ms (%.0f) %s",id(id),s.substring(s.indexOf(':')<0?s.length():s.indexOf(':')),T,peak,calls/Math.max(1,n),mc,paths/Math.max(1,n),mp,ns/1e6/Math.max(1,n),mns/1e6,err);
        rows.add(r);if(err.length()>0){bad++;System.out.println("!! "+r);}sum+=T;
      }
      rows.sort(new Comparator<String>(){public int compare(String x,String y){return Integer.compare(p(y),p(x));}int p(String s){final int i=s.indexOf("paths")+5;return Integer.parseInt(s.substring(i,i+4).trim());}});
      System.out.println(rows.size()+" played, "+bad+" wrong, "+Math.round(sum)+" s in all. The most to draw:");for(int i=0;i<Math.min(a.length>2?99:8,rows.size());i++)System.out.println(rows.get(i));java.nio.file.Files.write(java.nio.file.Paths.get("/tmp/art_rows.txt"),rows);
    }else{ // sheet
      final int cols=Integer.parseInt(a[3]),z=Integer.parseInt(a[4]);
      for(int k=5;k<a.length;k++){final String[] q=a[k].split("/");final int rowsN=q.length>1?Integer.parseInt(q[1]):2;spec(q[0],true);float T=0;while(!done&&T<15){Shot.run(1/60f);T+=1/60f;}final boolean u=q[0].contains(":u"),j=q[0].contains(":j");final float s0=j?.05f:u?1.46f:1f;final int N=rowsN*cols;final float dt=(T-.3f-s0)/N;System.out.printf("%s %.2f s, a frame every %.3f%n",q[0],T,dt);
        spec(q[0],true);float at=0,next=s0;for(int i=0;i<N;){Shot.run(1/60f);at+=1/60f;if(at>=next){Shot.im.add(Shot.snap());i++;next+=dt;}}}
      Shot.sheet(a[2],cols,z);
    }
    System.exit(0);
  }
}
