package com.ringbreakers.game;

import java.nio.file.*;
import java.util.*;

/** Reads save lines written by the browser game, each followed by what it should say, and writes them again. */
public final class Codes {
  static String j(int[] v){final StringBuilder s=new StringBuilder();for(int i=0;i<v.length;i++)s.append(i>0?",":"").append(v[i]);return s.toString();}
  static String tell(Game g){
    final StringBuilder o=new StringBuilder(),q=new StringBuilder();for(int i=0;i<Rules.N;i++){final Rules.Own w=g.own[i];if(i>0)o.append(' ');if(w==null)o.append('-');else{o.append(w.lv+"/"+w.aw+"/"+w.st+"/");for(int v:w.sl)o.append(v);o.append("/"+w.z+"/"+w.p);}}
    final StringBuilder x=new StringBuilder();for(int i=0;i<3;i++){final Rules.Trip t=g.trips[i];if(i>0)x.append(' ');if(t==null)x.append('-');else{x.append(t.d+"/"+Math.round(t.left)+"/"+t.m+"/");for(int k=0;k<t.ids.length;k++)x.append(k>0?"+":"").append(t.ids[k]);}}
    for(int i=0;i<3;i++){final Rules.Gear e=g.gear[i];if(i>0)q.append(' ');q.append(e==null?"-":e.p+"/"+e.r+"/"+e.up+"/"+e.k);}
    final StringBuilder al=new StringBuilder(),di=new StringBuilder(),db=new StringBuilder();for(boolean v:g.alb)al.append(v?1:0);for(int i=0;i<g.dqI.length;i++){di.append(i>0?"+":"").append(g.dqI[i]);db.append(i>0?"+":"").append(g.dqB[i]);}
    return String.format("%.0f",g.coins)+";"+g.gems+";"+g.med+";"+g.scr+";"+g.stage+";"+g.max+";"+g.tier+";"+g.pity+";"+j(g.team)+";"+o+";"+q+";"+j(g.n)+";"+j(Arrays.copyOf(g.mt,Fight.MISSIONS))+";"+g.day+";"+g.auto+";"+g.speed+";"+g.pity2+";"+j(g.bm)+";"+j(g.tr)+";"+(g.tboss<0?"-":g.tboss+"/"+g.tlev)+";"+j(g.orb)+";"+j(g.tt)+";"+x+";"+g.loop+";"+g.ore+";"+Math.round(g.met)+";"+Math.round(g.trail)+";"+g.streak+";"+g.dqDay+";"+di+";"+db+";"+g.dqDone+";"+g.cupDay+";"+g.cupUsed+";"+al;
  }
  public static void main(String[] a)throws Exception{
    int ok=0,bad=0;for(String l:Files.readAllLines(Paths.get(a[0]))){final String[] p=l.split("\\|");final Game g=new Game();g.fresh();final boolean r=g.load(p[0])&&tell(g).equals(p[1])&&g.code().equals(p[0]);if(r)ok++;else if(bad++<2)System.out.println(p[0]+"\n"+p[1]+"\n"+tell(g)+"\n"+g.code());}
    System.out.println("browser saves read and written the same: "+ok+", different: "+bad);
    // saves from the versions before: they load, lose nothing, and a full line gives back what an old one lacks
    for(int v=1;v<a.length;v++){
      final int knew=v==1?15:v==2?33:Rules.N;int k=0,w=0,i=0,part=0;final List<String> now=Files.readAllLines(Paths.get(a[0]));
      for(String l:Files.readAllLines(Paths.get(a[v]))){
        final String[] p=l.split("\\|"),f=p[1].split(";");final Game g=new Game();g.fresh();boolean r=g.load(p[0])&&g.gems==Integer.parseInt(f[1])&&g.max==Integer.parseInt(f[5]);final String[] o=f[9].split(" ");for(int e=0;e<Rules.N;e++){final Rules.Own x=g.own[e];r&=e>=knew?x==null:o[e].equals("-")?x==null:x!=null&&o[e].startsWith(x.lv+"/"+x.aw+"/"+x.st+"/")&&(v==3||x.p==0);}if(v==3)r&=g.ore==0&&g.met==0&&g.streak==0&&g.dqDay==0;
        String full=null;for(int t=0;t<now.size()&&full==null;t++){final String c=now.get(i++%now.size()).split("\\|")[0];final Game q=new Game();q.fresh();q.load(c);if(q.max<=g.max)full=c;}
        if(full!=null){final String both=Rules.join(p[0],full);final Game h=new Game(),q=new Game();h.fresh();q.fresh();q.load(full);if(h.load(both)){part++;r&=h.gems==g.gems&&h.max==g.max&&Arrays.equals(h.orb,(v==3?g:q).orb)&&Arrays.equals(h.tt,(v==3?g:q).tt);for(int e=33;e<Rules.N;e++)r&=(h.own[e]==null)==((v==3?g:q).own[e]==null);r&=h.code().equals(Rules.join(h.code(),full))&&h.ore==q.ore&&h.streak==q.streak&&Arrays.equals(h.alb,q.alb);for(int e=0;e<3;e++)if(h.gear[e]!=null&&q.gear[e]!=null)r&=h.gear[e].k==q.gear[e].k;}}
        if(r)k++;else if(w++<2)System.out.println(p[0]);
      }
      System.out.println("saves from version "+v+" fine: "+k+", wrong: "+w+", put back together: "+part);
    }
    System.exit(0);
  }
}
