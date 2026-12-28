package com.ringbreakers.watch;
import android.app.*;import android.content.*;import android.content.pm.*;import android.location.*;import android.hardware.SensorManager;import android.graphics.Canvas;import android.net.Net;import android.os.*;import android.view.*;
import com.sun.net.httpserver.*;import java.awt.image.BufferedImage;import java.io.*;import java.net.*;import java.nio.file.*;import java.util.*;
/** Runs the shipping app from launch to updates on stand-ins for Android's own classes. */
public class Try{
  static Main m;static BufferedImage b;static int max;static long boot=1000000000L;static final Map<String,byte[]> web=new HashMap<>();static final Random R=new Random(5);static boolean died;static int fails;
  static void ok(boolean c,String s){System.out.println((c?"  ok   ":"  FAIL ")+s);if(!c)fails++;}
  static Class<?> probe()throws Exception{return m.v.getClass().getClassLoader().loadClass(m.v.getClass().getName().replace("GameView","Probe"));}
  static Object get(String k){try{return probe().getMethod("get",Object.class,String.class).invoke(null,m.v,k);}catch(Exception e){throw new RuntimeException(e.getCause()!=null?e.getCause():e);}}
  static void set(String k,int n){try{probe().getMethod("set",Object.class,String.class,int.class).invoke(null,m.v,k,n);}catch(Exception e){throw new RuntimeException(e.getCause()!=null?e.getCause():e);}}
  static void paint(){b=new BufferedImage(View.W,View.W,2);final Canvas c=new Canvas(b);m.v.paint(c);max=Math.max(max,c.max);if(c.depth()!=0)throw new RuntimeException("unbalanced save "+c.depth());}
  /** Plays n frames; like Android, anything thrown on the main thread ends the app. */
  static void frames(int n,int every){
    for(int i=0;i<n&&!died;i++)try{SystemClock.now+=16;Handler.run();if(m.wantsNew){m.wantsNew=false;m.p();m.d();final Main o=m;m=new Main();m.in=o.in;m.c();m.r();}
      final List<Choreographer.FrameCallback> l=Choreographer.ready();if(l.size()>1)throw new RuntimeException("two loops running: "+l.size());for(Choreographer.FrameCallback c:l)c.doFrame(boot+SystemClock.now*1000000L);if(i%every==0)paint();
    }catch(Throwable e){died=true;Thread.getDefaultUncaughtExceptionHandler().uncaughtException(Thread.currentThread(),e);}
  }
  static void frames(int n){frames(n,6);}
  static void ev(int a,float x,float y){m.v.onTouchEvent(new MotionEvent(a,x*View.W/480,y*View.W/480));}
  static void tap(float x,float y){paint();ev(0,x,y);frames(3);ev(1,x,y);frames(2);}
  static void start(Intent i){died=false;Handler.Q.clear();Choreographer.q.clear();m=new Main();if(i!=null)m.in=i;m.c();m.r();}
  static void stop(){m.p();m.d();}
  static void shot(String n)throws Exception{paint();javax.imageio.ImageIO.write(b,"png",new File("/tmp/wt/"+n+".png"));}
  static SharedPreferences shelf(){return m.getSharedPreferences("shelf",0);}
  static void waitFor(int state)throws Exception{for(int i=0;i<600&&m.state()!=state;i++)Thread.sleep(20);Thread.sleep(30);}
  static void put(String dir,int v,String jar,String notes,String sum)throws Exception{final byte[] j=Files.readAllBytes(Paths.get(jar));web.put(dir+"game-"+v+".jar",j);web.put(dir+"latest.txt",("version="+v+"\nfile=game-"+v+".jar\nsha256="+(sum!=null?sum:Updater.sha(j))+"\nnotes="+notes+"\n").getBytes("UTF-8"));}

  static SharedPreferences save(){return m.getSharedPreferences("save",0);}
  /** Makes the last n minutes disappear, as if the watch had been left alone. */
  static void back(int n){final long d=n*60000L;final SharedPreferences.Editor e=save().edit().putLong("seen",save().getLong("seen",System.currentTimeMillis())-d);if(save().getLong("rawAt",0)>0)e.putLong("rawAt",save().getLong("rawAt",0)-d);e.commit();}
  static void settle()throws Exception{for(int i=0;i<200&&BroadcastReceiver.open>0;i++)Thread.sleep(10);Thread.sleep(150);}
  /** The alarm goes off. */
  static void ring()throws Exception{new Herald().onReceive(m,new Intent().setAction("grind"));settle();}
  static void say(){for(Map.Entry<Integer,Notification> e:NotificationManager.shown.entrySet())System.out.println("       "+e.getKey()+" "+e.getValue());}
  /** Closing, grinding alone, steps and notifications. */
  static void away()throws Exception{
    System.out.println("the grind");set("page",19);frames(40);shot("g1");for(int i=0;i<6;i++){m.v.onGenericMotionEvent(new MotionEvent(8,0,0,-1.5f));frames(25);}shot("g2");m.v.onTouchEvent(new MotionEvent(0,1,1));set("page",1);m.onBackPressed();
    Context.allowed.clear();m.p();save().edit().putBoolean("offered",false).commit();set("max",3);m.r();frames(40);ok((Integer)get("pg")==23,"offers news and steps once");shot("g6");m.onBackPressed();m.p();m.r();frames(5);ok((Integer)get("pg")==0,"and not again");
    set("allow",0);ok(m.asked!=null&&m.asked.length==2,"asks for notifications and steps: "+Arrays.toString(m.asked));m.p();Context.allowed.addAll(Context.declared);m.r();Handler.run();frames(20);ok((Integer)get("steps")==0&&SensorManager.on.size()==1,"listens for steps from now on");
    SensorManager.walk(4);frames(3);SensorManager.walk(12);frames(10);ok((Integer)get("steps")>=16&&(Boolean)get("walking"),"notices a walk: "+get("steps")+" steps");shot("g3");frames(900,99);ok(!(Boolean)get("walking"),"and when it ends");
    for(int i=0;i<2200;i++)frames(1,9999);ok((Float)get("shade")>.3f,"goes darker when nobody touches it");tap(240,200);ok((Float)get("shade")==0,"and bright again at a touch");
    final int n0=NotificationManager.posted;long t=0;while(!m.finished&&t++<400000)frames(1,99999);ok(m.finished&&t*16>=295000&&t*16<=305000,"closes itself after "+t*16/1000+" seconds");m.p();m.d();ok(!m.v.keep&&SensorManager.on.isEmpty()&&Choreographer.q.isEmpty(),"nothing of it stays awake");SystemClock.now+=2500;Handler.run();settle();
    ok(NotificationManager.posted>n0&&AlarmManager.at>System.currentTimeMillis()+5*60000L,"the team is off, next look in "+(AlarmManager.at-System.currentTimeMillis())/60000+" min");say();final int was=(Integer)max(save().getString("code",""));
    back(65);SensorManager.steps+=3000;ring();say();ok(NotificationManager.shown.size()>0&&BroadcastReceiver.open==0,"an hour and 3000 steps later");back(180);ring();back(400);SensorManager.steps+=2500;ring();say();final int now=(Integer)max(save().getString("code",""));ok(now>was,"stages went from "+was+" to "+now);
    ok(NotificationManager.channels.get("news").buzz&&!NotificationManager.channels.get("progress").buzz,"big news buzzes, progress doesn't");start(null);ok(NotificationManager.shown.isEmpty(),"opening the game clears them");frames(30);ok((Integer)get("pg")==22&&(Integer)get("logged")>640,"report: "+get("away"));shot("g4");ok((Integer)get("steps")>=5500,"steps today: "+get("steps"));
    ring();ok(NotificationManager.shown.isEmpty(),"an alarm while playing changes nothing");m.onBackPressed();ok((Integer)get("pg")==0,"report closed");frames(20);
    // the same game object comes back after someone else moved the save on
    m.p();back(120);ring();m.r();frames(20);ok((Integer)get("pg")==22,"taken over from the background: "+get("away"));m.onBackPressed();m.p();back(3000);ring();say();ok(AlarmManager.at==-1,"after a day it stops waking the watch");m.r();frames(5);ok((Integer)get("logged")==1440,"a day is the most: "+get("away"));m.onBackPressed();
    set("tell",2);NotificationManager.shown.clear();m.p();back(90);ring();ok(NotificationManager.shown.isEmpty()&&AlarmManager.at==-1,"notifications off: quiet, and no alarms");m.r();frames(5);ok((Integer)get("logged")>=90,"it still grinds: "+get("away"));m.onBackPressed();set("tell",0);
    Context.declared.clear();m.p();m.r();set("page",19);frames(40);for(int i=0;i<3;i++){m.v.onGenericMotionEvent(new MotionEvent(8,0,0,-1.5f));frames(25);}shot("g5");Context.declared.addAll(Context.allowed);Context.declared.add("android.permission.INTERNET");m.p();m.r();m.onBackPressed();m.onBackPressed();frames(30);
  }
  static void feed(int shell,byte[] apk,String sum)throws Exception{web.put("/one/app-"+shell+".apk",apk);web.put("/one/latest.txt",("version="+m.version()+"\nfile=none.jar\nsha256=0\napp=1\nnotes=none\nshell="+shell+"\nshellname=1.4\napk=app-"+shell+".apk\napkkb="+apk.length/1024+"\napksha256="+sum+"\napknotes=The loot map, with everything in it.\n").getBytes("UTF-8"));}
  static void until(java.util.concurrent.Callable<Boolean> c)throws Exception{for(int i=0;i<3000&&!c.call();i++)Thread.sleep(10);frames(12);}
  static void answer(int status,String why,Intent q){new Fitter().onReceive(m,new Intent("fitted").with(PackageInstaller.EXTRA_STATUS,status).put(PackageInstaller.EXTRA_STATUS_MESSAGE,why).with(Intent.EXTRA_INTENT,q));frames(12);}
  /** The app itself is renewed from inside the game. */
  static void renew()throws Exception{
    System.out.println("the app itself");Context.allowed.addAll(Context.declared);Net.direct=true;final byte[] apk=new byte[380000];R.nextBytes(apk);ok((Boolean)get("renews"),"this app can renew itself");m.onBackPressed();m.onBackPressed();frames(10);
    feed(5,apk,Updater.sha(apk));m.check();waitFor(Host.FRESH);frames(20);ok(get("fit").equals(""),"the same app is no news");
    feed(6,apk,"00");m.check();waitFor(Host.CHECKING);waitFor(Host.FRESH);frames(40);ok((Integer)get("pg")==24&&get("fit").equals("1.4: "),"a newer one is offered, page "+get("pg")+", "+get("fit"));shot("u1");
    set("fit",0);until(()->!((String)get("fit")).endsWith("..."));ok(((String)get("fit")).contains("didn't arrive whole")&&PackageInstaller.got==null,"a damaged one is thrown away: "+get("fit"));shot("u2");
    feed(6,apk,Updater.sha(apk));m.check();waitFor(Host.CHECKING);waitFor(Host.FRESH);PackageManager.may=false;final int was=Context.started.size();set("fit",0);frames(12);ok(Context.started.size()==was+1&&Context.started.get(was).action.contains("UNKNOWN_APP"),"asks for the right to install first: "+get("fit"));PackageManager.may=true;
    Net.direct=false;Net.wifi=false;set("fit",0);until(()->((String)get("fit")).contains("No internet"));ok(((String)get("fit")).contains("No internet"),"without internet: "+get("fit"));Net.wifi=true;final int via=Net.viaWifi;
    set("fit",0);until(()->PackageInstaller.got!=null);ok(Arrays.equals(apk,PackageInstaller.got)&&PackageInstaller.action==2&&PackageInstaller.target.equals("com.ringbreakers.watch")&&PackageInstaller.open.size()==1&&Net.viaWifi>via&&Net.open==0,"fetched over Wi-Fi and handed to Android: "+get("fit"));shot("u3");Net.direct=true;
    answer(PackageInstaller.STATUS_PENDING_USER_ACTION,null,new Intent("confirm"));ok(Context.started.get(Context.started.size()-1).action.equals("confirm"),"brings up the watch's own question: "+get("fit"));answer(PackageInstaller.STATUS_FAILURE_ABORTED,"no",null);ok(((String)get("fit")).contains("Cancelled"),"turned down: "+get("fit"));answer(PackageInstaller.STATUS_FAILURE,"INSTALL_FAILED_X",null);ok(((String)get("fit")).contains("INSTALL_FAILED_X"),"refused: "+get("fit"));shot("u4");
    PackageInstaller.full=true;PackageInstaller.got=null;set("fit",0);until(()->((String)get("fit")).contains("no room"));ok(((String)get("fit")).contains("no room")&&PackageInstaller.open.isEmpty(),"no room: "+get("fit"));PackageInstaller.full=false;set("fit",0);until(()->PackageInstaller.got!=null);
    m.onBackPressed();m.p();SystemClock.now+=2500;Handler.run();settle();PackageManager.code=6;NotificationManager.shown.clear();new Herald().onReceive(m,new Intent().setAction("android.intent.action.MY_PACKAGE_REPLACED"));settle();say();ok(NotificationManager.shown.containsKey(2)&&NotificationManager.shown.get(2).title.contains("up to date"),"says when it is in place");NotificationManager.shown.clear();new Herald().onReceive(m,new Intent().setAction("android.intent.action.MY_PACKAGE_REPLACED"));settle();ok(!NotificationManager.shown.containsKey(2),"and only once");
    start(null);frames(30);m.check();waitFor(Host.CHECKING);waitFor(Host.FRESH);frames(30);ok(get("fit").equals("")&&(Integer)get("pg")!=24,"nothing left to offer");PackageManager.code=5;for(int i=0;i<4;i++)m.onBackPressed();
    // the part that looks for loot with the screen off must not trouble a game that has none
    final Walk w=new Walk();w.onStartCommand(new Intent(m,Walk.class),0,1);ok(Service.running&&Service.type==8&&LocationManager.on.isEmpty(),"waits while the game is on screen");m.p();ok(LocationManager.on.size()==1,"takes over when it goes");LocationManager.send(51.5,-.08);ok(!Service.running&&LocationManager.on.isEmpty(),"and gives up quietly when the game has no map");m.r();frames(5);Net.direct=false;
  }
  static Object max(String code){return Integer.parseInt(code.split("\\.")[6],36);}

  public static void main(String[] a){try{all(a);}catch(Throwable e){e.printStackTrace();System.exit(2);}}
  static void all(String[] a)throws Exception{
    View.W=Integer.parseInt(a[0]);final int port=18080+View.W%100;final HttpServer s=HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);s.createContext("/",x->{final byte[] r=web.get(x.getRequestURI().getPath());if(r==null){x.sendResponseHeaders(404,-1);}else{x.sendResponseHeaders(200,r.length);x.getResponseBody().write(r);}x.close();});s.start();
    URL.setURLStreamHandlerFactory(p->p.equals("feed")?new URLStreamHandler(){protected URLConnection openConnection(URL u)throws IOException{if(!Net.direct&&Thread.currentThread().getStackTrace()[3].getClassName().contains("Updater"))throw new UnknownHostException("offline");return new URL("http://127.0.0.1:"+port+u.getPath()).openConnection(Proxy.NO_PROXY);}}:null);
    Updater.FROM=new String[]{"feed://x/one/","feed://x/two/"};final String good="/tmp/wt/jars/2.jar",crashOpen="/tmp/wt/jars/3.jar",crashSoon="/tmp/wt/jars/4.jar",later="/tmp/wt/jars/5.jar";

    if(a.length>3){start(new Intent().put("save",a[1]));frames(60);renew();System.out.println(fails==0?"all good":"FAILED "+fails);System.exit(fails);}
    System.out.println("launch");start(null);ok(m.version()==1&&m.v.getClass().getName().contains(".first."),"starts the game that came with the app");ok(m.v.keep,"screen kept on");frames(400);shot("w1");ok(get("error").equals(""),"no errors "+get("error"));waitFor(Host.FRESH);ok(m.state()==Host.FRESH,"nothing online yet counts as up to date");
    tap(137,405);ok((Integer)get("speed")==2,"speed button");tap(240,436);ok((Integer)get("pg")==1,"menu opens");frames(40);shot("w2");tap(240,67);ok((Integer)get("pg")==2,"team page");frames(40);m.onBackPressed();ok((Integer)get("pg")==1,"back to the ring");m.onBackPressed();ok((Integer)get("pg")==0,"back to the fight");m.onBackPressed();ok(m.left,"back again leaves the app");
    tap(343,405);ok((Float)get("bye")>2,"the moon counts down");frames(60);shot("w3");tap(240,240);ok((Float)get("bye")==0,"a touch stops it");frames(300,99);ok(!m.finished,"and the game stays");
    away();

    System.out.println("summon");set("gems",500);set("page",4);frames(40);shot("w4");tap(328,360);frames(10);ok((Boolean)get("pull"),"ten summons start");final int bz=Context.buzzes.size();frames(500);ok(Context.buzzes.size()>bz,"crystal buzzes ("+(Context.buzzes.size()-bz)+")");for(int i=0;i<60&&(Boolean)get("pull");i++){tap(330,430);frames(20);}ok(!(Boolean)get("pull")&&(Integer)get("pg")==5,"skipping ends on the results");frames(40);shot("w5");m.onBackPressed();m.onBackPressed();m.onBackPressed();

    System.out.println("away and back");m.p();ok(Choreographer.q.isEmpty(),"pause stops the loop");m.getSharedPreferences("save",0).edit().putLong("seen",System.currentTimeMillis()-95*60000L).commit();m.r();ok((Integer)get("pg")==22,"welcome back: "+get("away"));frames(40);shot("w6");m.onBackPressed();
    final String c1=(String)get("code");stop();start(null);ok(get("code").equals(c1),"progress survives a restart");frames(700);ok(shelf().getInt("trying",0)==0,"counts as running well after ten seconds");

    System.out.println("save code from the PC");final String rich=a[1];m.n(new Intent().put("save",rich));frames(40);ok((Integer)get("pg")==14,"asks before replacing: "+get("ask"));shot("w7");final String mine=(String)get("code");for(int i=0;i<3;i++){tap(240,330);frames(30);if((Integer)get("pg")!=14)break;}
    System.out.println("       page "+get("pg")+", stage "+get("max"));stop();start(new Intent().put("save",rich));frames(20);ok((Integer)get("pg")!=14,"the same code is not offered twice");stop();
    m.getSharedPreferences("save",0).edit().putLong("seen",System.currentTimeMillis()-200*60000L).commit();shelf().edit().putString("used","").commit();start(new Intent().put("save",rich));frames(20);ok((Integer)get("pg")==22,"after hours away the report comes first");m.onBackPressed();ok((Integer)get("pg")==14,"then the question about the code");m.onBackPressed();ok((Integer)get("pg")==0,"then the fight");stop();
    Context.wipe();start(new Intent().put("save",rich));frames(20);ok(get("code").equals(rich)||((String)get("code")).startsWith(rich.substring(0,40)),"a fresh game takes the code at once: stage "+get("max")+", "+get("fighters")+" fighters");final String r1=(String)get("code");stop();start(new Intent().put("save",rich));frames(20);ok((Integer)get("pg")==0,"and keeps it");m.n(new Intent().put("save","R1.zz.broken"));ok(((String)get("toasts")).contains("didn't work"),"a broken code is refused");frames(200);

    System.out.println("updates");put("/two/",2,good,"Now with a second version.",null);shot("w8");m.check();waitFor(Host.READY);final int st=(Integer)get("max");frames(60);ok(m.version()==2&&m.v.getClass().getName().contains(".game.")&&m.v.getClass().getClassLoader()!=Main.class.getClassLoader(),"asked for: version 2 starts at once");ok((Integer)get("pg")==15,"says what's new: "+get("news"));shot("w9");ok((Integer)get("max")>=st,"progress kept, stage "+get("max"));m.onBackPressed();frames(700);
    ok(shelf().getInt("trying",0)==0,"version 2 runs well");stop();start(null);ok(m.version()==2,"version 2 after a restart");
    put("/two/",3,crashOpen,"Broken on purpose.",null);m.check();waitFor(Host.READY);frames(60);ok(m.version()==2&&!died,"version 3 can't open, version 2 carries on");m.check();waitFor(Host.FRESH);ok(m.state()==Host.FRESH,"the broken one is not fetched again");
    put("/two/",4,crashSoon,"Falls over after three seconds.",null);m.check();waitFor(Host.READY);frames(400);ok(died,"version 4 falls over");start(null);ok(m.version()==2,"next start goes back to version 2");frames(30);ok(((String)get("about")).contains("Last problem"),"and says what went wrong");m.onBackPressed();
    put("/two/",5,later,"","0000");m.check();waitFor(Host.BROKEN);ok(m.state()==Host.BROKEN&&m.version()==2,"a damaged download is thrown away: "+get("status"));
    put("/two/",5,later,"",null);stop();shelf().edit().putLong("looked",0).commit();start(null);frames(200);waitFor(Host.READY);frames(5);ok((Boolean)get("ready")&&m.version()==2,"unasked: version 5 waits for the end of the fight");for(int i=0;i<900&&m.version()!=5;i++)frames(10,5);ok(m.version()==5,"then starts by itself");ok((Integer)get("pg")==15&&((String)get("news")).length()>10,"and says what's new in its own words: "+get("news"));m.onBackPressed();frames(700);final File[] f=new File(Context.FILES,"games").listFiles();ok(f.length<=3,"old games cleared: "+Arrays.toString(new File(Context.FILES,"games").list()));

    renew();
    System.out.println("Wi-Fi");Net.direct=false;put("/one/",6,good,"Over Wi-Fi",null);m.check();waitFor(Host.READY);frames(60);ok(m.version()==6&&Net.viaWifi>0&&Net.open==0,"turns Wi-Fi on to fetch, and lets go of it");Net.wifi=false;m.onBackPressed();
    System.out.println(fails==0?"all good":"FAILED: "+fails);if(a.length>2){System.out.println("monkey");monkey(Integer.parseInt(a[2]));}s.stop(0);System.exit(fails==0?0:1);
  }
  /** Presses, swipes and turns the bezel at random. */
  static void monkey(int n)throws Exception{
    set("gems",90000);set("coins",50000000);set("med",900);set("scr",900);set("speed",3);final int[] seen=new int[24];
    for(int i=0;i<n;i++){
      final int k=R.nextInt(20);if(k==0)m.onBackPressed();else if(k<4){final float x=60+R.nextInt(360),y=60+R.nextInt(360),x2=x+R.nextInt(200)-60,y2=y+R.nextInt(400)-240;paint();ev(0,x,y);for(int j=1;j<8;j++){frames(1,99);ev(2,x+(x2-x)*j/7,y+(y2-y)*j/7);}ev(1,x2,y2);}
      else if(k<6){m.v.onGenericMotionEvent(new MotionEvent(8,0,0,R.nextInt(5)-2));}else if(k==6){m.p();if(i%5==0){back(R.nextInt(700));ring();}m.r();}else if(k==7&&i%3==0)set("page",new int[]{1,2,3,3,4,6,7,8,9,10,11,12,17,17,18,18,19,19,20,21,21}[R.nextInt(21)]);else{final double r=Math.sqrt(R.nextDouble())*225,q=R.nextDouble()*7;tap((float)(240+Math.cos(q)*r),(float)(240+Math.sin(q)*r));}
      frames(4+R.nextInt(26),9);if(m.finished){stop();start(null);}if(R.nextInt(4)==0)SensorManager.walk(R.nextInt(40));seen[(Integer)get("pg")]++;if(died)throw new RuntimeException("died: "+shelf().getString("crash",""));final Object e=get("error"),z=get("sane");if(!e.equals("")&&!((String)e).contains("Broken")&&!((String)e).contains("purpose"))throw new RuntimeException("error "+e);if(!z.equals("ok"))throw new RuntimeException(""+z);if(i%200==0){set("gems",90000);set("med",900);set("scr",900);set("rich",R.nextInt(1000));}
    }
    System.out.println("  zenith steps, fusions, trials: "+get("new"));System.out.println("  "+n+" random moves, pages seen "+Arrays.toString(seen)+", stage "+get("max")+", fighters "+get("fighters")+", summons "+get("pulls")+", deepest save "+max);
  }
}
