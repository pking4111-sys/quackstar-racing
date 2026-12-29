package com.ringbreakers.game;

import java.awt.image.BufferedImage;
import java.util.*;

/** Random teams, scenes and presses for as long as asked, drawing as it goes, to shake out anything that breaks. */
public final class Soak {
  public static void main(String[] a)throws Exception{ // fonts, scenes, seed
    Chart.inline=true;Pen.fonts(a[0]);final int scenes=Integer.parseInt(a[1]);final Random q=new Random(Long.parseLong(a[2]));Base.rnd.setSeed(q.nextLong());final Game g=new Game();g.fresh();g.begin();final BufferedImage b=new BufferedImage(240,240,BufferedImage.TYPE_INT_ARGB);int shows=0,ink=0,fused=0,frames=0,grips=0,splits=0,raids=0,cups=0,chests=0,maps=0,finds=0;boolean was=false;final int[] saw=new int[Rules.N];
    for(int k=0;k<scenes;k++){
      Arrays.fill(g.trips,null);if(g.raid!=null||g.event!=null)g.act(Menu.DO_STAGE,1);g.cupUsed=0;for(int i=0;i<3;i++){final Rules.Gear e=g.gear[i]=new Rules.Gear();e.p=40+q.nextInt(300);e.r=q.nextInt(6);e.up=q.nextInt(11);e.k=q.nextInt(11);}g.ore=q.nextInt(900);g.dusk=q.nextInt(3)/2f;g.steps=q.nextInt(25000);g.walking=q.nextInt(4)==0;for(int i=0;i<Rules.N;i++){final Rules.Own o=g.own[i]=new Rules.Own();o.aw=1+q.nextInt(4);o.lv=Rules.CAP[o.aw];o.st=q.nextInt(6);o.z=q.nextInt(Rules.ZCAP[o.aw]+1);o.p=q.nextInt(11);for(int j=0;j<5;j++)o.sl[j]=1+q.nextInt(5);}
      final Object[] pr=Data.PAIRS[q.nextInt(Data.PAIRS.length)];final int x=(Integer)pr[0],y=(Integer)pr[1];int z;do z=q.nextInt(Rules.N);while(z==x||z==y);g.team=q.nextBoolean()?new int[]{x,y,z}:new int[]{z,y,x};
      if(k%2==1)for(int[] f:Data.FUSES)if(q.nextBoolean()&&!g.inTeam(f[2]))g.own[f[2]]=null;g.jump=true;g.shut();g.pq=null;g.gems=9000;g.med=g.scr=900;Arrays.fill(g.bm,900);g.max=60+q.nextInt(100);g.stage=Math.min(g.stage,g.max);g.speed=1+q.nextInt(3);g.calm=q.nextInt(9)==0;
      switch(q.nextInt(17)){case 12:case 13:g.max=Math.max(g.max,6);g.act(Menu.DO_CUP,0);cups++;break;case 14:case 15:case 16:{g.show(Menu.HUB,0);g.visit(true);g.show(Menu.MAPP,0);for(int i=0;i<30;i++)g.update(1/60f);Roam.Spot s=new Roam.Spot();s.k=q.nextBoolean()?Roam.RIFT:Roam.CHEST;s.h=q.nextInt(1<<30);s.id=k;s.x=g.rx;s.y=g.ry;s.end=System.currentTimeMillis()+900000;g.spots.add(s);g.chosen=s.id;g.act(Menu.DO_BATTLE,0);if(g.pg!=0)throw new RuntimeException("no fight");chests++;break;}case 9:case 10:for(int i=0;i<5;i++)g.tt[i]=q.nextInt(80);g.act(Menu.DO_RAID,q.nextInt(5));break;case 0:g.act(Menu.DO_RUSH,0);break;case 1:g.act(Menu.DO_CLIMB,q.nextInt(5));break;case 2:Arrays.fill(g.tr,9);g.act(Menu.DO_REPEAT,q.nextInt(5));break;
        case 3:{final int i=q.nextInt(Data.FUSES.length);if(!g.inTeam(Data.FUSES[i][2])){g.own[Data.FUSES[i][2]]=null;for(int j=0;j<2;j++){final Rules.Own o=g.own[Data.FUSES[i][j]];o.aw=3;o.lv=Math.min(85,o.lv);o.z=Math.min(4,o.z);}g.act(Menu.DO_FUSE,i);}break;}
        case 4:{final int i=q.nextInt(Rules.N);if(g.own[i]!=null){g.own[i].aw=4;g.own[i].lv=150;g.own[i].z=q.nextInt(7);g.show(Menu.HERO,i);g.act(Menu.DO_ZENITH,0);}break;}
        case 5:{final int i=q.nextInt(Rules.N);if(g.own[i]!=null){g.own[i].z=0;g.own[i].aw=q.nextInt(4);g.own[i].lv=Rules.CAP[g.own[i].aw];g.show(Menu.HERO,i);g.act(Menu.DO_AWAKEN,0);}break;}
        case 6:g.act(Menu.DO_PULL,10);break;default:g.act(Menu.DO_STAGE,1+q.nextInt(g.max));}
      if(k%7==6){g.act(Menu.DO_SEE,q.nextInt(Rules.N));shows++;}
      for(Stage.Unit u:g.units)if(u!=null){u.fu=q.nextInt(101);u.ki=q.nextInt(12);}if(q.nextInt(3)>0)g.link=9;
      final int n=60*(15+q.nextInt(45));for(int i=0;i<n;i++){
        g.update(1/60f);frames++;if(g.trouble.length()>0)throw new RuntimeException("scene "+k+": "+g.trouble);if(g.flash!=null){ink++;if(g.flash.kind==Ink.F_GRIP&&g.flash.t<.017)grips++;}if(g.raid!=null)raids++;if(g.outside()){maps++;if(q.nextInt(200)==0){final int l=g.n[Fight.LOOTS];for(Roam.Spot s:new ArrayList<Roam.Spot>(g.spots))if(!g.guarded(s)&&s.wait==0&&q.nextInt(12)==0){g.rx=g.tx=s.x;g.ry=g.ty=s.y;g.path.clear();g.chosen=s.id;g.act(Menu.DO_GRAB,0);break;}finds+=g.n[Fight.LOOTS]-l;}}if(g.fz!=null)fused++;if(was&&g.fz==null)splits++;was=g.fz!=null;if(g.H!=null&&g.H.u!=null)saw[g.H.u.id]++;
        if(i%9==0||g.flash!=null&&i%2==0){final Pen p=new Pen();p.frame(b,.5f);g.draw(p,1/60f);if(p.top!=0)throw new RuntimeException("unbalanced save "+p.top);p.c.dispose();}
        if(q.nextInt(120)==0){final float px=q.nextInt(480),py=q.nextInt(480);g.down(px,py,i*16);g.up(px,py,i*16+60);}if(q.nextInt(1500)==0){final int v=q.nextInt(Data.PAIRS.length);if(g.owned((Integer)Data.PAIRS[v][0])&&g.owned((Integer)Data.PAIRS[v][1])&&g.busy((Integer)Data.PAIRS[v][0])<0&&g.busy((Integer)Data.PAIRS[v][1])<0)g.act(Menu.DO_PAIR,v);}if(q.nextInt(900)==0)g.show(new int[]{1,2,4,7,17,18,11,19,20,21,8,9,10,25,26,26}[q.nextInt(16)],0);if(q.nextInt(5000)==0){g.away(q.nextInt(900)*60000L,q.nextInt(9000),System.currentTimeMillis());}if(q.nextInt(6000)==0&&g.canSend())for(int j=0;j<3;j++)if(g.trips[j]==null&&g.max>Grind.TRIPO[j]&&g.bench().length>0&&g.raid==null){g.show(Menu.EXP,j);g.act(Menu.DO_SEND,q.nextInt(8));}if(q.nextInt(900)==0)g.shut();
      }
      final String s=Bot.sane(g);if(s!=null)throw new RuntimeException(s);
    }
    int seen=0;for(int s:saw)if(s>0)seen++;System.out.println(scenes+" scenes, "+frames/3600+" minutes, fused "+fused/60+" s, impact frames "+ink/60+" s, raids "+raids/60+" s, caught punches "+grips+", tournaments "+cups+", chests "+chests+", shows "+shows+", on the map "+maps/60+" s with "+finds+" finds, fighters seen "+seen+" of "+Rules.N+", counts "+Arrays.toString(g.n));System.exit(0);
  }
}
