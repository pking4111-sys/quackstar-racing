package com.ringbreakers.game;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Draws every fighter in every form, to look the cast over. */
public final class Cast {
  public static void main(String[] a)throws Exception{ // fonts, out, first, last (99 = bosses), pose, scale
    Pen.fonts(a[0]);final int from=Integer.parseInt(a[2]),to=Integer.parseInt(a[3]),pose=Integer.parseInt(a[4]);final boolean boss=from==99;final int cols=boss?3:8,n=boss?33:(to-from+1)*4,z=boss?260:200,rows=(n+cols-1)/cols;
    final BufferedImage o=new BufferedImage(cols*z,rows*z,BufferedImage.TYPE_INT_ARGB);final Pen c=new Pen();c.frame(o,1);c.fill=0xff3a4a6a;c.fillRect(0,0,cols*z,rows*z);
    for(int i=0;i<n;i++){
      final Look l;if(boss){final Look[] f=Data.WORLDS[Math.min(7,i/3)].form;if(i>=24){final int q=i-24;if(q>=5)continue;l=Data.TITANS[q].look;l.name=Data.TITANS[q].name;}else{if(i%3>=f.length)continue;l=f[i%3];}}else l=Data.FIGHTERS[from+i/4].form[i%4];
      c.save();c.translate(i%cols*z+z*.5f,i/cols*z+z*.9f);final float s=z/(boss?180f:158f);c.scale(s,s);People.body(c,l,People.P[pose],.7f,0,0,0);c.restore();c.font(1,15);c.center=true;c.fill=-1;c.text(l.name,i%cols*z+z/2f,i/cols*z+12);
    }
    ImageIO.write(o,"png",new File(a[1]));System.exit(0);
  }
}
