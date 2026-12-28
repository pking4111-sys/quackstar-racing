package com.ringbreakers.game;

import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.File;
import java.util.HashMap;

/** Desktop stand-in for the Android drawing layer, for looking at the watch build on a computer. */
final class Pen {
  static final class Img { final BufferedImage b; Img(BufferedImage b){this.b=b;} }
  static final class Shape { final Path2D.Float p=new Path2D.Float(Path2D.WIND_EVEN_ODD); }
  static final class Grad { final Paint s; Grad(Paint s){this.s=s;} }
  private static final class St { int fill,line,face; float width,alpha,size; boolean roundCap,roundJoin,add,center; Grad shader; AffineTransform t; java.awt.Shape clip; }
  static Font[] FACE=new Font[3]; static final HashMap<Integer,Img> GLOW=new HashMap<>(); static int calls,paths;
  static void fonts(String dir)throws Exception{FACE[0]=Font.createFont(0,new File(dir,"bangers.ttf"));FACE[1]=Font.createFont(0,new File(dir,"barlow.ttf"));FACE[2]=Font.createFont(0,new File(dir,"barlow500.ttf"));}
  int fill,line,face; float width=1,alpha=1,size=20; boolean roundCap,roundJoin,add,center; Grad shader;
  Graphics2D c; BufferedImage bmp; boolean open; int top; St[] stack=new St[40]; Path2D.Float p=new Path2D.Float(Path2D.WIND_NON_ZERO);
  void frame(BufferedImage to,float k){bmp=to;c=to.createGraphics();c.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);c.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);c.scale(k,k);top=0;fill=line=0xff000000;width=1;alpha=1;roundCap=roundJoin=add=center=false;shader=null;open=false;}
  static Pen off(int w,int h){Pen q=new Pen();q.frame(new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB),1);return q;}
  Img img(){return new Img(bmp);}
  void save(){St z=stack[top++]=new St();z.fill=fill;z.line=line;z.face=face;z.width=width;z.alpha=alpha;z.size=size;z.roundCap=roundCap;z.roundJoin=roundJoin;z.add=add;z.center=center;z.shader=shader;z.t=c.getTransform();z.clip=c.getClip();}
  void restore(){St z=stack[--top];fill=z.fill;line=z.line;face=z.face;width=z.width;alpha=z.alpha;size=z.size;roundCap=z.roundCap;roundJoin=z.roundJoin;add=z.add;center=z.center;shader=z.shader;c.setTransform(z.t);c.setClip(z.clip);}
  void translate(float x,float y){c.translate(x,y);} void rotate(float a){c.rotate(a);} void scale(float x,float y){c.scale(x,y);}
  void transform(float a,float b,float d,float e,float x,float y){c.transform(new AffineTransform(a,b,d,e,x,y));}
  void begin(){p=new Path2D.Float(Path2D.WIND_NON_ZERO);open=false;} void moveTo(float x,float y){p.moveTo(x,y);open=true;} void lineTo(float x,float y){if(open)p.lineTo(x,y);else moveTo(x,y);}
  void quad(float a,float b,float x,float y){if(!open)moveTo(a,b);p.quadTo(a,b,x,y);} void close(){p.closePath();} void rect(float x,float y,float w,float h){p.append(new Rectangle2D.Float(x,y,w,h),false);open=true;}
  void arc(float x,float y,float q,float a0,float a1){ellipse(x,y,q,q,a0,a1,false);} void arc(float x,float y,float q,float a0,float a1,boolean ccw){ellipse(x,y,q,q,a0,a1,ccw);}
  void ellipse(float x,float y,float rx,float ry,float a0,float a1,boolean ccw){
    final float TAU=6.2831855f;float w=a1-a0;if(rx<0||ry<0)throw new RuntimeException("radius "+rx);
    if(Math.abs(w)>=TAU&&(w>0)!=ccw){p.append(new Ellipse2D.Float(x-rx,y-ry,2*rx,2*ry),false);open=true;return;}
    w%=TAU;if(!ccw&&w<0)w+=TAU;if(ccw&&w>0)w-=TAU;p.append(new Arc2D.Float(x-rx,y-ry,2*rx,2*ry,(float)-Math.toDegrees(a0),(float)-Math.toDegrees(w),Arc2D.OPEN),open);open=true;}
  private void go(boolean ln){calls++;int col=ln?line:fill;float a=Math.max(0,Math.min(1,alpha));if(shader!=null){c.setPaint(shader.s);c.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,a));}else{c.setPaint(new Color(col>>16&255,col>>8&255,col&255,Math.round((col>>>24)*a)));c.setComposite(AlphaComposite.SrcOver);}
    if(ln)c.setStroke(new BasicStroke(width,roundCap?BasicStroke.CAP_ROUND:BasicStroke.CAP_BUTT,roundJoin?BasicStroke.JOIN_ROUND:BasicStroke.JOIN_MITER,10,dots,0));}
  private float[] dots; void dash(float on,float off){dots=on>0?new float[]{on,off}:null;}
  void fill(){if(alpha>0){paths++;go(false);c.fill(p);}} void stroke(){if(alpha>0&&width>0){paths++;go(true);c.draw(p);}} void clip(){c.clip(p);} void clipRect(float x,float y,float w,float h){c.clip(new Rectangle2D.Float(x,y,w,h));}
  void fillRect(float x,float y,float w,float h){if(alpha>0){go(false);c.fill(new Rectangle2D.Float(Math.min(x,x+w),Math.min(y,y+h),Math.abs(w),Math.abs(h)));}}
  void circle(float x,float y,float q){if(q>0&&alpha>0){go(false);c.fill(new Ellipse2D.Float(x-q,y-q,2*q,2*q));}} void ring(float x,float y,float q){if(q>0&&alpha>0&&width>0){go(true);c.draw(new Ellipse2D.Float(x-q,y-q,2*q,2*q));}}
  void oval(float x,float y,float rx,float ry,boolean l){if(alpha<=0)return;if(rx<0||ry<0)throw new RuntimeException("oval "+rx);go(l);Ellipse2D.Float e=new Ellipse2D.Float(x-rx,y-ry,2*rx,2*ry);if(l)c.draw(e);else c.fill(e);}
  void seg(float a,float b,float x,float y){if(alpha>0&&width>0){go(true);c.draw(new Line2D.Float(a,b,x,y));}}
  void sweep(float x,float y,float q,float a0,float a1){if(alpha>0&&width>0){go(true);c.draw(new Arc2D.Float(x-q,y-q,2*q,2*q,(float)-Math.toDegrees(a0),(float)-Math.toDegrees(a1-a0),Arc2D.OPEN));}}
  void arcLine(float rx,float ry,float a0,float w){if(alpha>0&&width>0){go(true);c.draw(new Arc2D.Float(-rx,-ry,2*rx,2*ry,(float)-Math.toDegrees(a0),(float)-Math.toDegrees(w),Arc2D.OPEN));}}
  void font(int k,float z){face=k;size=z;} private static final FontRenderContext FRC=new FontRenderContext(null,true,true);
  float measure(String q){return (float)FACE[face].deriveFont(size).getStringBounds(q,FRC).getWidth();}
  void text(String q,float x,float y){put(q,x,y,false);} void outline(String q,float x,float y){put(q,x,y,true);}
  private void put(String q,float x,float y,boolean o){if(alpha<=0)return;Font f=FACE[face].deriveFont(size);LineMetrics m=f.getLineMetrics(q,FRC);java.awt.Shape s=f.createGlyphVector(FRC,q).getOutline(x-(center?measure(q)/2:0),y+(m.getAscent()-m.getDescent())/2);boolean j=roundJoin;roundJoin=true;go(o);roundJoin=j;if(o)c.draw(s);else c.fill(s);}
  void image(Img g,float x,float y,float w,float h){if(alpha<=0)return;calls++;AffineTransform t=new AffineTransform();t.translate(x,y);t.scale(w/g.b.getWidth(),h/g.b.getHeight());c.setComposite(add?new Add(alpha):AlphaComposite.getInstance(AlphaComposite.SRC_OVER,Math.min(1,alpha)));c.drawImage(g.b,t,null);}
  void round(float x,float y,float w,float h,float q){if(alpha>0&&w>0&&h>0){go(false);c.fill(new RoundRectangle2D.Float(x,y,w,h,2*q,2*q));}}
  void roundPath(float x,float y,float w,float h,float q){p.append(new RoundRectangle2D.Float(x,y,w,h,2*q,2*q),false);open=true;}
  void image(Img g,float sx,float sy,float sw,float sh,float x,float y,float w,float h){if(alpha<=0)return;calls++;c.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,Math.min(1,alpha)));AffineTransform o=c.getTransform();c.translate(x,y);c.scale(w/sw,h/sh);c.drawImage(g.b.getSubimage((int)sx,(int)sy,(int)sw,(int)sh),0,0,null);c.setTransform(o);}
  static Grad band(float len,int... k){float[] f=new float[k.length];Color[] q=new Color[k.length];for(int i=0;i<k.length;i++){f[i]=i/(k.length-1f);q[i]=new Color(k[i],true);}return new Grad(new LinearGradientPaint(0,0,len,len*.2f,f,q,MultipleGradientPaint.CycleMethod.REFLECT));}
  static Grad radial(float x,float y,float q,int[] k,float[] s){Color[] z=new Color[k.length];for(int i=0;i<z.length;i++)z[i]=new Color(k[i],true);return new Grad(new RadialGradientPaint(x,y,q,s,z));}
  static Grad grad(float x0,float y0,int c0,float x1,float y1,int c1){return new Grad(new GradientPaint(x0,y0,new Color(c0,true),x1,y1,new Color(c1,true)));}
  static Img glow(int col){Img g=GLOW.get(col);if(g!=null)return g;int k=col&0xffffff;BufferedImage b=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D q=b.createGraphics();q.setPaint(new RadialGradientPaint(32,32,32,new float[]{0,.25f,.4375f,.625f,.8125f,1},new Color[]{Color.WHITE,new Color(0xff000000|k),new Color(0x8f000000|k,true),new Color(0x40000000|k,true),new Color(0x10000000|k,true),new Color(k,true)}));q.fillRect(0,0,64,64);g=new Img(b);GLOW.put(col,g);return g;}
  static Shape shape(float[] d){Shape z=new Shape();for(int k=0;k<d.length;)switch((int)d[k]){case 0:z.p.moveTo(d[k+1],d[k+2]);k+=3;break;case 1:z.p.lineTo(d[k+1],d[k+2]);k+=3;break;case 2:z.p.curveTo(d[k+1],d[k+2],d[k+3],d[k+4],d[k+5],d[k+6]);k+=7;break;default:z.p.closePath();k++;}return z;}
  void fillShape(Shape z){paths++;go(false);c.fill(z.p);} void strokeShape(Shape z){paths++;go(true);c.draw(z.p);}
  /** Adds light, as the watch does for glows. */
  private static final class Add implements Composite,CompositeContext { final float a; Add(float a){this.a=Math.min(1,a);} public CompositeContext createContext(ColorModel s,ColorModel d,RenderingHints h){return this;} public void dispose(){}
    public void compose(Raster s,Raster d,WritableRaster o){int w=Math.min(s.getWidth(),d.getWidth()),h=Math.min(s.getHeight(),d.getHeight());int[] p=new int[4],q=new int[4];for(int y=0;y<h;y++)for(int x=0;x<w;x++){s.getPixel(x+s.getMinX(),y+s.getMinY(),p);d.getPixel(x+d.getMinX(),y+d.getMinY(),q);float k=p[3]/255f*a;for(int i=0;i<3;i++)q[i]=Math.min(255,(int)(q[i]+p[i]*k));o.setPixel(x+o.getMinX(),y+o.getMinY(),q);}}}
}
