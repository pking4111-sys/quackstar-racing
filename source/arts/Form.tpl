package com.ringbreakers.game;

import java.util.LinkedHashMap;
import java.util.Map;

/** The shapes the super attacks are built from. Made by arts/arts.js from arts/forms.txt: change that, not this. */
final class Form {
  static final int /*NAMES*/;
  // every part: kind, copies turned round the middle (-1 = mirrored), fill, line, how wide the line is, points
  private static final String[] SRC={
/*DATA*/
  };
  private static final class Part { char k,f,s; int n,fill,line; float w; float[] q; }
  private static final Part[][] PART=new Part[SRC.length][];
  private static final float[][] BOUNDS=new float[SRC.length][];

  private static Part[] part(int i){
    if(PART[i]!=null)return PART[i];final String[] a=SRC[i].split(";");final Part[] r=new Part[a.length];
    for(int j=0;j<a.length;j++){
      final String[] t=a[j].split(" ");final Part p=r[j]=new Part();p.k=t[0].charAt(0);p.n=Integer.parseInt(t[1]);p.f=t[2].charAt(0);p.s=t[3].charAt(0);p.fill=hex(t[2]);p.line=hex(t[3]);p.w=Float.parseFloat(t[4]);
      p.q=new float[t.length-5];for(int k=5;k<t.length;k++)p.q[k-5]=Float.parseFloat(t[k]);
    }
    return PART[i]=r;
  }
  private static int hex(String s){return s.charAt(0)=='#'?0xff000000|Integer.parseInt(s.substring(1),16):s.length()>1?Base.GOLD:0;}
  /** What a part's letter stands for: main colour, lighter, darker, white, ink, second colour, that lighter and darker. */
  private static int tone(char k,int own,int c,int e){
    switch(k){case 'A':return c;case 'L':return Base.mix(c,Base.WHITE,.38);case 'D':return Base.shade(c,-.3);case 'W':return Base.WHITE;case 'K':return Base.INK;case 'S':return e;case 'T':return Base.mix(e,Base.WHITE,.4);case 'U':return Base.shade(e,-.3);default:return own;}
  }
  private static boolean light(int c){return (c>>16&255)*.3+(c>>8&255)*.59+(c&255)*.11>205;}
  private static int two(char k,int own,int fg,int rim){return k=='K'||k=='W'||k=='#'&&light(own)?rim:fg;}

  /** Draws a shape where the pen stands. With fg set it comes in two tones only, for the impact frames. */
  static void paint(Pen g,int i,int c,int e,int fg,int rim){
    g.roundCap=g.roundJoin=true;
    for(Part p:part(i)){
      final int N=p.n<0?2:p.n;final boolean f=p.f!='X',s=p.s!='X';
      if(f)g.fill=fg!=0?two(p.f,p.fill,fg,rim):tone(p.f,p.fill,c,e);if(s){g.line=fg!=0?two(p.s,p.line,fg,rim):tone(p.s,p.line,c,e);g.width=p.w;}
      for(int j=0;j<N;j++){
        if(j>0){g.save();if(p.n<0)g.scale(-1,1);else g.rotate(j*2*Base.PI/N);}
        final float[] q=p.q;
        if(p.k=='b'){if(f)g.circle(q[0],q[1],q[2]);if(s)g.ring(q[0],q[1],q[2]);}
        else if(p.k=='e'){if(f)g.oval(q[0],q[1],q[2],q[3],false);if(s)g.oval(q[0],q[1],q[2],q[3],true);}
        else if(p.k=='l'&&q.length==4)g.seg(q[0],q[1],q[2],q[3]);
        else{
          g.begin();g.moveTo(q[0],q[1]);if(p.k=='p'||p.k=='l')for(int a=2;a<q.length;a+=2)g.lineTo(q[a],q[a+1]);else for(int a=2;a<q.length;a+=4)g.quad(q[a],q[a+1],q[a+2],q[a+3]);
          if(p.k=='p'||p.k=='c')g.close();if(f)g.fill();if(s)g.stroke();
        }
        if(j>0)g.restore();
      }
    }
  }
  /** x, y, width and height of a shape. */
  static float[] box(int i){
    if(BOUNDS[i]!=null)return BOUNDS[i];float a=1e9f,b=1e9f,c=-1e9f,d=-1e9f;
    for(Part p:part(i)){
      final float m=p.s!='X'?p.w/2+1:1;final float[] q=p.q;final boolean round=p.k=='b'||p.k=='e';final int n=round?2:q.length/2;
      for(int j=0;j<n;j++){
        final float rx=round?q[2]:0,ry=round?p.k=='b'?q[2]:q[3]:0,x=round?q[0]+(j==0?-rx:rx):q[j*2],y=round?q[1]+(j==0?-ry:ry):q[j*2+1];
        if(p.n>1){final float r=(float)Math.hypot(x,y)+m;a=Math.min(a,-r);b=Math.min(b,-r);c=Math.max(c,r);d=Math.max(d,r);}
        else{a=Math.min(a,p.n<0?-Math.abs(x)-m:x-m);b=Math.min(b,y-m);c=Math.max(c,p.n<0?Math.abs(x)+m:x+m);d=Math.max(d,y+m);}
      }
    }
    return BOUNDS[i]=new float[]{a,b,c-a,d-b};
  }

  private static final float FINE=1.4; private static final int ROOM=2400000; private static int used; // pictures are this much finer than the screen, and may take this many dots together
  private static final LinkedHashMap<Long,Pen.Img> PIC=new LinkedHashMap<Long,Pen.Img>(64,.75,true);
  private static final LinkedHashMap<Long,Integer> SIZE=new LinkedHashMap<Long,Integer>();
  /** A shape painted once and kept. */
  static Pen.Img pic(int i,int c,int e){
    final long key=((long)(c&0xffffff)<<24|e&0xffffff)<<8|i;Pen.Img g=PIC.get(key);if(g!=null)return g;
    final float[] b=box(i);final int w=(int)Math.ceil(b[2]*FINE),h=(int)Math.ceil(b[3]*FINE);final Pen p=Pen.off(w,h);p.save();p.scale(FINE,FINE);p.translate(-b[0],-b[1]);paint(p,i,c,e,0,0);p.restore();g=p.img();PIC.put(key,g);SIZE.put(key,w*h);used+=w*h;
    while(used>ROOM&&PIC.size()>1){final Map.Entry<Long,Pen.Img> old=PIC.entrySet().iterator().next();used-=SIZE.remove(old.getKey());PIC.remove(old.getKey());}
    return g;
  }
}
