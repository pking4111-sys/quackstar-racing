package com.ringbreakers.game;

import java.awt.image.BufferedImage;
import java.util.*;

/** Counts how often the picture flashes, since fast flashing can make some people ill: no more than three flashes in any second over a quarter of the screen. "all [ids]", "one spec..." or "play seconds times". */
public final class Flash {
  static final int B=24; static final float[] LIN=new float[256]; static{for(int i=0;i<256;i++){final float c=i/255f;LIN[i]=c<=.04045f?c/12.92f:(float)Math.pow((c+.055)/1.055,2.4);}}
  /** One kind of change (light, or strong red). Every spot of the round screen is followed by itself: a turn is a change of a tenth of full light the other way than the last, and two turns make a flash. */
  static final class Eye {
    final List<int[]> last=new ArrayList<>(); final int[] when=new int[B*B]; int c; float cat;
    final float[] top=new float[B*B]; final int[] dir=new int[B*B]; final List<List<Integer>> turns=new ArrayList<>(); final float step,cap; boolean first=true; int all,w; float at;
    Eye(float step,float cap){this.step=step;this.cap=cap;for(int i=0;i<B*B;i++){final float x=i%B-B/2f+.5f,y=i/B-B/2f+.5f;turns.add(x*x+y*y>B*B/4f?null:new ArrayList<Integer>());if(turns.get(i)!=null)all++;}}
    void see(float[] v,int f){
      if(first){System.arraycopy(v,0,top,0,v.length);first=false;Arrays.fill(when,-99);last.add(new int[B*B]);return;}
      for(int i=0;i<v.length;i++){final List<Integer> l=turns.get(i);if(l==null)continue;final float d=v[i]-top[i];
        if(dir[i]==1&&d>0||dir[i]==-1&&d<0)top[i]=v[i];
        else if(d>=step&&top[i]<cap){dir[i]=1;top[i]=v[i];when[i]=f;l.add(f);}else if(-d>=step&&v[i]<cap){dir[i]=-1;top[i]=v[i];when[i]=f;l.add(f);}}
      final int[] n=new int[B*B];for(int i=0;i<n.length;i++)if(turns.get(i)!=null&&f-when[i]<4)n[i]=dir[i];last.add(n);
    }
    private static int both(int[] a,int d,int[] b,int e){int k=0;for(int i=0;i<a.length;i++)if((a==null||a[i]==d)&&b[i]==e)k++;return k;}
    /** How many times in the worst second a quarter of the screen turned together, and then the same quarter turned back. */
    int together(){c=0;cat=0;final int need=(all+3)/4;for(int s=0;s<last.size();s++)for(int d=-1;d<2;d+=2){if(both(last.get(s),d,last.get(s),d)<need)continue;int n=1,e=d;int[] now=last.get(s);for(int t=s+1;t<Math.min(last.size(),s+60);t++)if(both(now,e,last.get(t),-e)>=need){n++;e=-e;now=last.get(t);}if(n>c){c=n;cat=s/60f;}}return c;}
    /** How many turns at least a quarter of the screen went through in the worst second. */
    int worst(){w=0;at=0;for(int s=0;s<f;s+=3){final int[] n=new int[all];int k=0;for(List<Integer> l:turns)if(l!=null){for(int t:l)if(t>=s&&t<s+60)n[k]++;k++;}Arrays.sort(n);final int q=n[all-1-all/4];if(q>w){w=q;at=s/60f;}}return w;}
  }
  /** When the light turned, and over how much of the screen. */
  static String line(){final int[] u=new int[f+1],d=new int[f+1];for(List<Integer> l:light.turns)if(l!=null)for(int i=0;i<l.size();i++){}for(int i=0;i<B*B;i++){final List<Integer> l=light.turns.get(i);if(l==null)continue;int e=light.dir[i];for(int k=l.size()-1;k>=0;k--){if(e==1)u[l.get(k)]++;else d[l.get(k)]++;e=-e;}}
    final StringBuilder o=new StringBuilder();for(int i=0;i<f;i++){final int a=u[i]*100/light.all,b=d[i]*100/light.all;if(a>=7||b>=7)o.append(String.format("  %.2f",i/60f)).append(a>=7?" up "+a:"").append(b>=7?" down "+b:"");}return o.toString();}
  static Eye light,red; static int f;
  static void begin(){light=new Eye(.1f,.8f);red=new Eye(.2f,9);f=0;}
  static int off=-1; // for finding out what flashes: one kind of effect that isn't drawn (100 no shaking, 101 no white screen, 102 no impact frames, 103 no white bodies, 104 no dimming)
  static void look(){
    final List<Stage.Fx> kept=new ArrayList<>(Art.g.fx);if(off>=0&&off<100)Art.g.fx.removeIf(o->o.k==off);final float sh=Art.g.cam.sh,fl=Art.g.cam.fl,dm=Art.g.cam.dim;final Ink.Flash fz=Art.g.flash;if(off==100)Art.g.cam.sh=0;if(off==101)Art.g.cam.fl=0;if(off==102)Art.g.flash=null;if(off==104)Art.g.cam.dim=0;final float[] w=new float[Art.g.act.size()];if(off==103)for(int i=0;i<w.length;i++){w[i]=Art.g.act.get(i).fl;Art.g.act.get(i).fl=0;}
    final BufferedImage im=Shot.snap();if(off>=0){Art.g.fx.clear();Art.g.fx.addAll(kept);Art.g.cam.sh=sh;Art.g.cam.fl=fl;Art.g.cam.dim=dm;Art.g.flash=fz;if(off==103)for(int i=0;i<w.length;i++)Art.g.act.get(i).fl=w[i];}final int px=im.getWidth(),z=px/B;final int[] p=im.getRGB(0,0,px,px,null,0,px);final float[] y=new float[B*B],r=new float[B*B];
    for(int j=0;j<B;j++)for(int i=0;i<B;i++){float a=0,b=0,c=0;for(int v=0;v<z;v++)for(int u=0;u<z;u++){final int q=p[(j*z+v)*px+i*z+u];a+=LIN[q>>16&255];b+=LIN[q>>8&255];c+=LIN[q&255];}a/=z*z;b/=z*z;c/=z*z;y[j*B+i]=.2126f*a+.7152f*b+.0722f*c;r[j*B+i]=a+b+c>.02f&&a/(a+b+c)>=.8f?Math.max(0,a-b-c):0;}
    light.see(y,f);red.see(r,f);f++;
  }
  static String told(String n){return String.format("%-22s %5.2f s  together %2d (from %.2f s)   in place %2d (from %.2f s)   red %d",n,f/60f,light.together(),light.cat,light.worst(),light.at,red.together());}
  static float len;
  static void play(String s){Art.spec(s,true);begin();float T=0;while(!Art.done&&T<15){Shot.run(1/60f);look();T+=1/60f;}}
  public static void main(String[] a)throws Exception{
    Pen.fonts(a[0]);Shot.px=120;Art.g=Shot.make(7);Shot.rich();Shot.run(1);final List<String> l=new ArrayList<>();
    if(a[1].equals("play")){for(int r=0;r<Integer.parseInt(a[3]);r++){Art.g=Shot.make(20+r);Shot.rich();if(r%3==1)Art.g.act(Menu.DO_RAID,r%5);else if(r%3==2)Art.g.act(Menu.DO_RUSH,0);Shot.run(1);begin();for(float T=0;T<Float.parseFloat(a[2]);T+=1/60f){Shot.run(1/60f);look();}System.out.println(told(r%3==1?"a raid":r%3==2?"a boss rush":"ordinary stages"));}System.exit(0);}
    if(a[1].equals("one")){for(int i=2;i<a.length;i++)l.add(a[i]);}
    else for(int i=0;i<Data.FIGHTERS.length;i++){if(a.length>2&&!Arrays.asList(a).contains(Art.id(i).toLowerCase().replaceAll(".* ","")))continue;for(String m:new String[]{"",":u",":t1",":u:t2",":j"})l.add(i+m);}
    if(a[1].equals("why")){final int[] ks=new int[45];for(int i=0;i<40;i++)ks[i]=i-1;for(int i=0;i<5;i++)ks[40+i]=100+i;l.clear();for(int i=2;i<a.length;i++)l.add(a[i]);
      for(int k:ks){off=k;final StringBuilder o=new StringBuilder();int sum=0;for(String s:l){Base.rnd.setSeed(5);play(s);final int w=light.together(),v=light.worst();sum+=w*100+v;o.append(String.format("%4d/%2d",w,v));}System.out.println(String.format("without %3d  sum %4d ",k,sum)+o);}System.exit(0);}
    final List<String> bad=new ArrayList<>();int[] n=new int[20],m=new int[20];
    for(String s:l){final int id=Integer.parseInt(s.split(":")[0].matches("\\d+")?s.split(":")[0]:"-1");play(s);final int w=light.together(),w2=light.worst();n[Math.min(19,w)]++;m[Math.min(19,w2)]++;final String o=told((id<0?s:Art.id(id)+s.substring(s.split(":")[0].length())));if(a[1].equals("one"))System.out.println(o+"\n"+line());if(w>5||w2>8||red.together()>5||a[1].equals("one"))bad.add(String.format("%02d %02d",w,w2)+" "+o);}
    bad.sort(Comparator.reverseOrder());System.out.println(l.size()+" looked at. Turns of a quarter of the screen together in the worst second: "+Arrays.toString(n)+" (six turns are three flashes, the most allowed)");System.out.println("turns in place: "+Arrays.toString(m));for(String s:bad)System.out.println(s);
    System.exit(0);
  }
}
