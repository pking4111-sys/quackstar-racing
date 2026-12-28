package com.ringbreakers.game;

import java.util.*;

/** Plays for hours with a simple plan, the same one the browser game was balanced with. */
public final class Bot {
  /** How good a fighter could be, whatever their level is now. */
  static double worth(Game g,int i){final Data.Fighter f=Data.FIGHTERS[i];final Rules.Own o=g.own[i];return (f.atk*6+f.hp)*Fight.RM[f.rare]*(1+.1*o.st)*Math.pow(Rules.ZM,o.z)*Math.pow(1.38,o.aw);}
  static boolean plan(Game g,int m){
    if(g.gems>=450||g.n[5]<1&&g.gems>=50){g.act(Menu.DO_PULL,g.gems>=450?10:1);for(int i=0;i<60&&g.pq!=null;i++)g.pullEnd();}g.shut();
    for(int i=0;i<Data.FUSES.length;i++)if(g.canFuse(i)){g.act(Menu.DO_FUSE,i);return true;}
    for(int id:g.team)if(g.canZenith(id)){g.show(Menu.HERO,id);g.act(Menu.DO_ZENITH,0);return true;}
    for(int id:g.team)if(g.canAwaken(id)){g.show(Menu.HERO,id);g.act(Menu.DO_AWAKEN,0);return true;}
    if(m%10==0){List<Integer> best=new ArrayList<>();for(int i=0;i<Rules.N;i++)if(g.own[i]!=null)best.add(i);best.sort((x,y)->Double.compare(worth(g,y),worth(g,x)));best=best.subList(0,3);for(int c:best)if(!g.inTeam(c)&&g.busy(c)<0)for(int j=0;j<3;j++)if(!best.contains(g.team[j])){g.show(Menu.HERO,c);g.act(Menu.DO_PUT,j);break;}}
    for(int id:g.team)for(int q=0;q<3;q++)if(g.canGrow(id)){g.show(Menu.HERO,id);g.act(Menu.DO_GROW,0);}if(m%10==5)for(int i=0;i<3;i++)if(g.trips[i]==null&&g.max>Grind.TRIPO[i]&&g.bench().length>0){g.show(Menu.EXP,i);g.act(Menu.DO_SEND,new int[]{1,2,4}[(i+m/10)%3]);}g.shut();
    for(int i=0;i<Fight.MISSIONS;i++)if(g.done(i))g.act(Menu.DO_CLAIM,i);for(int i=0;i<3;i++)if(g.gear[i]!=null){g.act(Menu.DO_FORGE,i);g.act(Menu.DO_ASCEND,i);}g.daily();for(int i=0;i<4;i++)g.act(Menu.DO_TASK,i);if(g.max>9)g.act(Menu.DO_ALBUM,0);if(m%40==35&&g.raid==null&&g.tboss<0&&g.max>9&&g.cupLeft()>0){g.act(Menu.DO_CUP,0);return false;}
    for(int id:g.team)for(int i=0;i<5;i++)if(g.own[id].lv>=Rules.SKL[i]&&g.own[id].sl[i]<3&&g.scr>=g.own[id].sl[i]*2+24){g.show(Menu.HERO,id);g.act(Menu.DO_SKILL,i);}g.shut();
    if(g.max>10){
      final List<Integer> t=new ArrayList<>();for(int id:g.team)if(g.own[id].aw>=2)t.add(Rules.WB[Data.FIGHTERS[id].type]);
      if(m%30==0&&t.size()>0)g.act(Menu.DO_CLIMB,t.get(m/30%t.size()));else if(m%30==8&&g.tboss<0&&t.size()>0)g.act(Menu.DO_REPEAT,t.get(m/30%t.size()));else if(m%30==15&&g.tboss>=0)g.act(Menu.DO_STAGE,g.max);else if(m%60==45&&g.tboss<0)g.act(Menu.DO_RUSH,0);else if(m%30==22){final int ty=Data.FIGHTERS[g.team[m/30%3]].type;for(int i=0;i<5;i++)if(Data.TITANS[i].type==ty)g.act(Menu.DO_RAID,i);}else if(m%30==27&&g.raid!=null)g.act(Menu.DO_STAGE,g.max);
    }
    return false;
  }
  public static void main(String[] a)throws Exception{
    Pen.fonts(a[0]);int mins=Integer.parseInt(a[1]);boolean lazy=a.length>3;
    for(String seed:a[2].split(",")){
      Base.rnd.setSeed(Long.parseLong(seed));final Game g=new Game();g.fresh();g.begin();StringBuilder log=new StringBuilder();int nx=5;
      for(int m=1;m<=mins;m++){
        for(int i=0;i<60*30;i++){g.update(1/30f);if(g.script.error!=null)throw new RuntimeException(g.script.error);if(g.trouble.length()>0)throw new RuntimeException(g.trouble);g.toasts.clear();}
        if(!lazy)plan(g,m);g.shut();
        final String z=sane(g);if(z!=null)throw new RuntimeException(z);if(m==nx){log.append(m+":"+g.max+" ");nx=m<30?m+5:m+30;}
      }
      final StringBuilder t=new StringBuilder();for(int id:g.team){final Rules.Own o=g.own[id];t.append(Data.FIGHTERS[id].name+" "+o.lv+"/"+Rules.RANK[o.aw]+(o.z>0?" Z"+o.z:"")+", ");}int k=0;for(Rules.Own o:g.own)if(o!=null)k++;
      System.out.println("seed "+seed+"  minute:stage "+log+" | medals "+g.med+", scrolls "+g.scr+" | "+t+"| boss medals "+Arrays.toString(g.bm)+", trials "+Arrays.toString(g.tr)+", fighters "+k+", counts "+Arrays.toString(g.n)+", titans "+Arrays.toString(g.tt)+", orbs "+Arrays.toString(g.orb)+", potential "+g.own[g.team[0]].p+"/"+g.own[g.team[1]].p+"/"+g.own[g.team[2]].p+", ore "+g.ore+", gear "+g.gear[0].p+"/"+g.gear[0].r+"/"+g.gear[0].up+"/"+g.gear[0].k+" "+g.gear[1].p+"/"+g.gear[1].r+"/"+g.gear[1].up+"/"+g.gear[1].k);
    }
    System.exit(0);
  }
  static String sane(Game g){final String c=g.code();final Game h=new Game();h.fresh();return !h.load(c)?"refused "+c:!h.code().equals(c)?"changed "+c+"\n"+h.code():null;}
}
