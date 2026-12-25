package android.app;
import android.content.*;
public class Activity extends Context{public android.view.View v;public Intent in=new Intent();public boolean wantsNew,left;protected void onCreate(android.os.Bundle b){}protected void onResume(){}protected void onPause(){}protected void onDestroy(){}protected void onNewIntent(Intent i){}public void onBackPressed(){}public void setContentView(android.view.View x){v=x;}public Intent getIntent(){return in;}public void setIntent(Intent i){in=i;}public void recreate(){wantsNew=true;}public boolean moveTaskToBack(boolean b){return left=true;}
public void c(){onCreate(null);}public void r(){onResume();}public void p(){onPause();}public void d(){onDestroy();}public void n(Intent i){onNewIntent(i);}}
