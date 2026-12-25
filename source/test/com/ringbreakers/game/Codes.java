package com.ringbreakers.game;

import java.nio.file.*;
import java.util.*;

/** Reads save lines written by the browser game, each followed by what it should say, and writes them again. */
public final class Codes {
  static String j(int[] v){final StringBuilder s=new StringBuilder();for(int i=0;i<v.length;i++)s.append(i>0?",":"").append(v[i]);return s.toString();}
  static String tell(Game g){
    final StringBuilder o=new StringBuilder(),q=new StringBuilder();for(int i=0;i<Rules.N;i++){final Rules.Own w=g.own[i];if(i>0)o.append(' ');if(w==null)o.append('-');else{o.append(w.lv+"/"+w.aw+"/"+w.st+"/");for(int v:w.sl)o.append(v);o.append("/"+w.z);}}
    for(int i=0;i<3;i++){final Rules.Gear e=g.gear[i];if(i>0)q.append(' ');q.append(e==null?"-":e.p+"/"+e.r+"/"+e.up);}
    return String.format("%.0f",g.coins)+";"+g.gems+";"+g.med+";"+g.scr+";"+g.stage+";"+g.max+";"+g.tier+";"+g.pity+";"+j(g.team)+";"+o+";"+q+";"+j(g.n)+";"+j(g.mt)+";"+g.day+";"+g.auto+";"+g.speed+";"+g.pity2+";"+j(g.bm)+";"+j(g.tr)+";"+(g.tboss<0?"-":g.tboss+"/"+g.tlev);
  }
  public static void main(String[] a)throws Exception{
    int ok=0,bad=0;for(String l:Files.readAllLines(Paths.get(a[0]))){final String[] p=l.split("\\|");final Game g=new Game();g.fresh();final boolean r=g.load(p[0])&&tell(g).equals(p[1])&&g.code().equals(p[0]);if(r)ok++;else if(bad++<2)System.out.println(p[0]+"\n"+p[1]+"\n"+tell(g)+"\n"+g.code());}
    System.out.println("browser saves read and written the same: "+ok+", different: "+bad);
    if(a.length>1){ // saves from the first version: they load, lose nothing, and a full line gives back what an old one lacks
      int k=0,w=0;final List<String> now=Files.readAllLines(Paths.get(a[0]));int i=0;
      for(String l:Files.readAllLines(Paths.get(a[1]))){
        final String[] p=l.split("\\|"),f=p[1].split(";");final Game g=new Game();g.fresh();boolean r=g.load(p[0])&&g.gems==Integer.parseInt(f[1])&&g.max==Integer.parseInt(f[5])&&j(g.n).equals(f[11]+",0,0,0")&&g.tboss<0;final String[] o=f[9].split(" ");for(int e=0;e<Rules.N;e++){final Rules.Own x=g.own[e];r&=e>=15?x==null:o[e].equals("-")?x==null:x!=null&&o[e].startsWith(x.lv+"/"+x.aw+"/"+x.st+"/")&&x.z==0;}
        final String full=now.get(i++%now.size()).split("\\|")[0],both=Rules.join(p[0],full);final Game h=new Game(),q=new Game();h.fresh();q.fresh();final boolean read=h.load(both);q.load(full);
        if(read){r&=h.gems==g.gems&&h.max==g.max&&Arrays.equals(h.bm,q.bm)&&Arrays.equals(h.tr,q.tr)&&h.pity2==q.pity2;for(int e=15;e<Rules.N;e++)r&=(h.own[e]==null)==(q.own[e]==null);}
        if(r)k++;else if(w++<2)System.out.println(p[0]+"\n"+both+"\nread "+read);if(!read)miss++;
      }
      System.out.println("first-version saves fine: "+k+", wrong: "+w+" (joined lines that can't be read: "+miss+")");
    }
    System.exit(0);
  }
  static int miss;
}
