package com.ringbreakers.game;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Plays the watch build on a computer and saves pictures or numbers. */
public final class Shot {
  static List<BufferedImage> im=new ArrayList<>(); static Game g; static long now=1000; static int px=480;
  static BufferedImage snap(){BufferedImage b=new BufferedImage(px,px,BufferedImage.TYPE_INT_ARGB);Pen p=new Pen();p.frame(b,px/480f);g.draw(p,1/60f);if(p.top!=0)throw new RuntimeException("unbalanced save "+p.top);BufferedImage o=new BufferedImage(px,px,BufferedImage.TYPE_INT_ARGB);Graphics2D c=o.createGraphics();c.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);c.setPaint(new TexturePaint(b,new Rectangle(0,0,px,px)));c.fillOval(0,0,px,px);return o;}
  static void run(float s){for(int i=0;i<Math.round(s*60);i++){g.update(1/60f);now+=16;if(g.trouble.length()>0)throw new RuntimeException(g.trouble);}}
  static void tap(float x,float y){snap();g.down(x,y,now);run(.05f);g.up(x,y,now);}
  static void drag(float x,float y,float x2,float y2,float d){snap();g.down(x,y,now);int k=Math.max(2,Math.round(d*60));for(int i=1;i<=k;i++){run(1/60f);g.move(x+(x2-x)*i/k,y+(y2-y)*i/k,now);}g.up(x2,y2,now);}
  static void sheet(String f,int cols,int z)throws Exception{BufferedImage o=new BufferedImage(cols*z,z*((im.size()+cols-1)/cols),BufferedImage.TYPE_INT_RGB);Graphics2D c=o.createGraphics();c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);for(int i=0;i<im.size();i++)c.drawImage(im.get(i),i%cols*z,i/cols*z,z,z,null);ImageIO.write(o,"png",new File(f));im.clear();}
  static Game make(long seed){Base.rnd.setSeed(seed);g=new Game();g.fresh();g.begin();g.fps=60;return g;}
  static Rules.Trip trip(int d,double left,int[] ids){final Rules.Trip t=new Rules.Trip();t.d=d;t.m=Grind.TRIPM[d];t.left=left;t.ids=ids;for(int i:ids)if(g.own[i]==null)g.own[i]=new Rules.Own();return t;}
  /** A save from the middle of the game. */
  static void rich(){
    for(int i=0;i<Rules.N;i++)if(i!=4&&i!=8&&i!=13&&(i<26||i>32&&i<43)&&i%6!=5){Rules.Own o=g.own[i]=new Rules.Own();o.aw=i%4;o.lv=Math.min(Rules.CAP[o.aw],18+i*4);o.st=i%6;for(int k=0;k<5;k++)o.sl[k]=1+(i+k)%5;}
    g.own[0].aw=3;g.own[0].lv=85;g.own[0].z=2;g.own[1].aw=2;g.own[1].lv=60;g.own[1].z=1;g.own[12].aw=2;g.own[12].lv=52;g.bm=new int[]{12,31,4,9,36};g.tr=new int[]{4,6,2,1,0};g.pity2=31;g.coins=48210;g.gems=1240;g.med=62;g.scr=37;g.max=43;g.stage=43;g.tier=3;g.pity=12;g.team=new int[]{Data.KIRO_,Data.MARIS_,Data.DAX_};g.n=new int[]{640,212,14,9,3,22,8,1,13,3,1,4,23,6,17,3,2,9,31};g.mt=new int[]{4,3,3,1,1,2,0,1,0,0,0,0,0,0,1,1,1,0,0};g.ore=23;g.met=3420;g.trail=180;g.streak=4;for(int i=0;i<20;i++)g.alb[i]=true;g.own[0].p=4;g.orb=new int[]{31,12,9,44,18};g.tt=new int[]{14,3,0,26,0};g.steps=4210;g.trips[0]=trip(2,71,new int[]{15,33,10});g.trips[1]=trip(1,9,new int[]{36,19});
    for(int i=0;i<3;i++){Rules.Gear q=g.gear[i]=new Rules.Gear();q.p=new int[]{64,41,88}[i];q.r=i+1;q.up=i==1?10:i*3;q.k=2-i;}
    for(int i=0;i<Rules.N;i++)g.units[i]=null;g.cool=g.farm=0;g.jump=true;
  }
  /** Real streets for the map: a folder of tiles named x.y, as the watch keeps them. */
  static void streets(String dir,double lat,double lng)throws Exception{
    g.fix(lat,lng,6,System.currentTimeMillis());final int x=(int)g.rx>>4,y=(int)g.ry>>4;for(int j=-1;j<2;j++)for(int i=-1;i<2;i++){final File f=new File(dir,(x+i)+"."+(y+j));if(!f.exists())continue;byte[] b=java.nio.file.Files.readAllBytes(f.toPath());if((b[0]&255)==31)b=new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(b)).readAllBytes();final long t=System.nanoTime();final Atlas m=Atlas.read(b,x+i,y+j);if(m==null)throw new RuntimeException("unread "+f);System.out.printf("%s: %d lines, %d areas, %d places, %.0f ms%n",f.getName(),m.lines.length,m.areas.length,m.places.length,(System.nanoTime()-t)/1e6);g.tiles.put(Roam.piece(x+i,y+j),m);}g.sheet++;
  }
  /** Does what a list says: page n[/arg], wait s, tap x/y, spin n, snap, town, at lat/lng, walk metres/degrees, zoom n, head degrees, dusk n, set what/n. */
  static void does(String list)throws Exception{
    for(String s:list.split(",")){final String[] q=s.split(":"),v=q.length>1?q[1].split("/"):new String[0];switch(q[0]){
      case "page":g.show(Integer.parseInt(v[0]),v.length>1?Integer.parseInt(v[1]):0);snap();run(.8f);break;case "wait":{final int k=Math.round(Float.parseFloat(v[0])*60);for(int i=0;i<k;i++){run(1/60f);if(i%2==0)snap();}break;}case "tap":tap(Float.parseFloat(v[0]),Float.parseFloat(v[1]));run(.1f);break;case "spin":g.spin(Float.parseFloat(v[0]));run(.7f);break;case "snap":im.add(snap());break;
      case "town":g.act(Menu.DO_TOWN,1);break;case "at":streets("/tmp/tiles",Double.parseDouble(v[0]),Double.parseDouble(v[1]));break;case "walk":{final double m=Double.parseDouble(v[0]),d=Math.toRadians(Double.parseDouble(v[1]));for(double k=0;k<m;k+=1.4){final double x=g.tx+Math.sin(d)*1.4/g.cellM,y=g.ty-Math.cos(d)*1.4/g.cellM;g.at(Roam.lat(y),Roam.lng(x),6,false);g.anchored-=900;for(int i=0;i<12;i++){run(1/60f);}snap();}break;}
      case "fly":g.flyIn=0;break;case "zoom":g.zoom=Integer.parseInt(v[0]);break;case "head":g.heading=(float)Math.toRadians(Float.parseFloat(v[0]));break;case "dusk":g.dusk=Float.parseFloat(v[0]);break;case "hush":g.hushed=Float.parseFloat(v[0]);break;case "shade":g.shade=Float.parseFloat(v[0]);break;case "act":g.act(Integer.parseInt(v[0]),v.length>1?Integer.parseInt(v[1]):0);break;case "near":{Roam.Spot b=null;for(Roam.Spot o:g.spots)if(o.k==Integer.parseInt(v[0])&&(b==null||g.far(o)<g.far(b)))b=o;if(b==null)throw new RuntimeException("no such spot");if(v.length>1){g.rx=g.tx=b.x;g.ry=g.ty=b.y;run(.1f);}else{g.chosen=b.id;g.show(Menu.SPOT,0);snap();run(.8f);}break;}
      case "set":{final int n=Integer.parseInt(v[1]);switch(v[0]){case "ore":g.ore=n;break;case "gems":g.gems=n;break;case "steps":g.steps=n;break;case "day":g.day=n;break;case "streak":g.streak=n;break;case "max":g.max=g.stage=n;break;case "speed":g.speed=n;break;case "trail":g.trail=n;break;case "coins":g.coins=n;break;case "alb":for(int i=0;i<n;i++)g.alb[i]=true;break;case "rank":for(Rules.Gear e:g.gear){e.k=n;}break;case "forge":for(Rules.Gear e:g.gear){e.up=n;}break;case "grade":for(Rules.Gear e:g.gear){e.r=n;}break;case "yesterday":{final Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_MONTH,-1);g.day=c.get(1)*10000+(c.get(2)+1)*100+c.get(5);g.streak=n;break;}default:throw new RuntimeException(s);}break;}
      default:throw new RuntimeException("what is "+s);}}
  }
  public static void main(String[] a)throws Exception{
    Chart.inline=true;
    Pen.fonts(a[0]);make(Long.parseLong(a[2]));String m=a[1],out=a[3];
    if(m.equals("pages")){rich();run(2);int[] p={Menu.HUB,Menu.TEAM,Menu.HERO,Menu.SUMMON,Menu.EVENTS,Menu.FUS,Menu.DUO,Menu.RUSH,Menu.GEAR,Menu.MIS,Menu.GIFT,Menu.STAGES,Menu.SET,Menu.GRIND,Menu.EXP,Menu.RAIDS};for(int q:p){g.show(q,q==Menu.HERO?Data.KIRO_:q==Menu.EXP?2:0);snap();run(.9f);im.add(snap());}g.away(3*3600000L,4200,System.currentTimeMillis());snap();run(.8f);im.add(snap());sheet(out,4,Integer.parseInt(a[4]));}
    else if(m.equals("page")){ // page, argument, how many screens
      if(a[7].equals("rich"))rich();run(2);g.show(Integer.parseInt(a[5]),Integer.parseInt(a[6]));snap();run(.8f);im.add(snap());for(int i=1;i<Integer.parseInt(a[8]);i++){g.spin(2.6f);run(.7f);im.add(snap());}sheet(out,Integer.parseInt(a[9]),Integer.parseInt(a[4]));}
    else if(m.equals("do")){if(a[5].equals("rich"))rich();run(1);does(a[6]);sheet(out,Integer.parseInt(a[7]),Integer.parseInt(a[4]));}
    else if(m.equals("odd")){rich();run(2);g.newsText=Game.NOTES;g.show(Menu.NEWS,0);snap();run(.8f);im.add(snap());g.newsText="";g.shut();g.tboss=1;g.tlev=6;g.climb=false;g.away(5*3600000L,4200,System.currentTimeMillis());snap();run(.8f);im.add(snap());g.shut();g.tboss=-1;
      final int[] id={20,16,8,31,10,0,24,3,5,18};g.got=new Rules.Got[10];for(int i=0;i<10;i++){final Rules.Got q=g.got[i]=new Rules.Got();q.id=id[i];if(g.own[id[i]]==null)g.own[id[i]]=new Rules.Own();q.fresh=i%3==0;q.t=q.fresh?"New fighter!":i%3==1?"Bond 3 of 5: +10% stats":"Max bond: +40 scrolls";}g.show(Menu.RES,0);snap();run(.8f);im.add(snap());for(int i=0;i<3;i++){g.spin(2.6f);run(.7f);im.add(snap());}
      g.show(Menu.HERO,18);snap();run(.8f);im.add(snap());g.act(Menu.DO_FORM,3);run(.6f);im.add(snap());g.show(Menu.HERO,22);g.act(Menu.DO_FORM,2);run(.6f);im.add(snap());g.act(Menu.DO_FORM,3);run(.6f);im.add(snap());g.show(Menu.SET,0);run(.5f);g.spin(30);run(1);im.add(snap());sheet(out,4,Integer.parseInt(a[4]));}
    else if(m.equals("fight")){if(a[5].equals("rich"))rich();for(String s:a[6].split(",")){run(Float.parseFloat(s));im.add(snap());}sheet(out,4,Integer.parseInt(a[4]));}
    else if(m.equals("pull")){rich();run(1);Rules.Got[] r=new Rules.Got[a[5].split(",").length];for(int i=0;i<r.length;i++){r[i]=new Rules.Got();r[i].id=Integer.parseInt(a[5].split(",")[i]);r[i].t="New fighter!";r[i].fresh=true;}g.pullStart(r);for(String s:a[6].split(",")){run(Float.parseFloat(s));im.add(snap());}sheet(out,5,Integer.parseInt(a[4]));}
    else if(m.equals("scene")){
      if(!a[5].equals("fresh"))rich();run(1);
      if(a[5].equals("awaken")){g.show(Menu.HERO,0);g.med=99;g.act(Menu.DO_AWAKEN,0);}else if(a[5].equals("rush"))g.act(Menu.DO_RUSH,0);else if(a[5].equals("lose")){g.max=g.stage=60;g.cool=0;g.act(Menu.DO_STAGE,60);}else if(a[5].equals("farm"))g.act(Menu.DO_FARM,30);
      else if(a[5].equals("zenith")){g.show(Menu.HERO,0);g.act(Menu.DO_ZENITH,0);}else if(a[5].equals("fuse")){g.own[25]=null;g.act(Menu.DO_FUSE,0);}else if(a[5].equals("trial"))g.act(Menu.DO_CLIMB,1);else if(a[5].startsWith("raid")){g.tt=new int[5];g.act(Menu.DO_RAID,a[5].charAt(4)-'0');}else if(a[5].equals("bye"))g.leave(true);
      else if(a[5].startsWith("form")||a[5].equals("grip")||a[5].equals("duofuse")||a[5].startsWith("boss")||a[5].startsWith("super")){
        g.act(Menu.DO_STAGE,a[5].equals("boss4")?50:a[5].startsWith("boss")?10*(1+a[5].charAt(4)-'0'):43);for(int i=0;i<600&&!(g.E!=null&&g.E.q==0&&g.E.x==330);i++)run(1/60f);
        final Script old=g.script;final String w=a[5];g.tws.clear();g.fx.clear();g.banner=null;g.cut=null;final Stage.Actor foe=g.E;foe.x=foe.lx=330;foe.y=0;foe.au=0;foe.trail.clear();g.cam.reset();
        g.script=new Script(new Runnable(){public void run(){
          final int id=w.startsWith("super")?Integer.parseInt(w.substring(5).split("-")[0]):w.startsWith("form")?Integer.parseInt(w.substring(4).split("-")[0]):w.equals("duofuse")?0:2,f=w.startsWith("form")||w.startsWith("super")?Integer.parseInt(w.split("-")[1].replace("u","")):1;
          for(int k:new int[]{id,0,1,25}){if(g.own[k]==null)g.own[k]=new Rules.Own();g.own[k].aw=4;g.own[k].lv=100;g.own[k].z=7;}g.team=w.equals("duofuse")?new int[]{0,1,12}:id==0?new int[]{0,2,3}:new int[]{id,3,5};if(g.own[3]==null)g.own[3]=new Rules.Own();if(g.own[5]==null)g.own[5]=new Rules.Own();
          final Stage.Unit u=g.unit(id);u.form=f;u.fu=0;u.ki=0;u.ft=6;g.E=foe;g.H=g.hero(u);g.H.x=g.H.lx=150;g.cast(foe,g.H);foe.hp=foe.mx=1e12;g.hp=g.mx=1e9;foe.atk=10;foe.k=0;g.Y(.3f);
          if(w.startsWith("form"))g.transform(g.H,Fight.look(id,f+1),Data.FIGHTERS[id].form[f+1].name,null);else if(w.startsWith("super")){final boolean ult=w.endsWith("u");g.special(g.H,foe,999,Data.FIGHTERS[id].move,ult?Data.FIGHTERS[id].ult:Data.FIGHTERS[id].sup,ult,true,0);}else if(w.equals("grip"))g.catchIt(foe,g.H,1e9,0);else if(w.startsWith("boss")){for(int i=1;i<foe.fs.length;i++){g.transform(foe,foe.fs[i],foe.fs[i].name,"It changed form!");g.Y(.4f);}}else{g.link=9;g.heroTurn(u);for(int i=0;i<5;i++){g.enemyTurn(g.H.u);g.heroTurn(g.H.u);}}
          while(true)g.Y(1);}});old.stop();
      }
      for(String s:a[6].split(",")){final int k=Math.round(Float.parseFloat(s)*60);for(int i=0;i<k;i++){run(1/60f);if(k-i<150)snap();}im.add(snap());}sheet(out,Integer.parseInt(a[7]),Integer.parseInt(a[4]));}
    else if(m.equals("all")){rich();for(int i=0;i<15;i++){if(g.own[i]==null)g.own[i]=new Rules.Own();g.own[i].aw=3;g.own[i].lv=70;}run(1);for(int i=0;i<15;i++){g.show(Menu.HERO,i);snap();run(.8f);im.add(snap());}g.trouble="java.lang.RuntimeException: Fell over on purpose at com.ringbreakers.game.GameView.doFrame(GameView.java:48) at com.ringbreakers.game.Game.step(Game.java:148)";g.show(Menu.SET,0);snap();for(int i=0;i<8;i++){g.spin(3);for(int k=0;k<40;k++)g.menuTick(1/60f);}im.add(snap());sheet(out,Integer.parseInt(a[5]),Integer.parseInt(a[4]));}
    else if(m.equals("worlds")){rich();g.max=99;for(int i=5;i<8;i++){g.act(Menu.DO_STAGE,i*10+1);run(2.2f);im.add(snap());g.act(Menu.DO_STAGE,i*10+10);run(2.6f);im.add(snap());}g.walking=true;run(1);im.add(snap());g.leave(true);run(2);im.add(snap());sheet(out,4,Integer.parseInt(a[4]));}
    else if(m.equals("speed")){rich();run(1);int[] p={0,Menu.HUB,Menu.TEAM,Menu.HERO,Menu.SUMMON,Menu.DUO,Menu.GEAR,Menu.MIS,Menu.STAGES,Menu.SET};for(int q:p){if(q==0)g.shut();else g.show(q,0);run(1);snap();Pen.calls=Pen.paths=0;long t=System.nanoTime();for(int i=0;i<60;i++){g.spin(.3f);run(1/60f);snap();}System.out.printf("page %d: %d calls, %d paths a frame, %.1f ms here%n",q,Pen.calls/60,Pen.paths/60,(System.nanoTime()-t)/6e7);}}
    System.exit(0);
  }
}
