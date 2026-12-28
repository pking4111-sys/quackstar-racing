package android.app;
import android.content.*;
public class PendingIntent{public static final int FLAG_UPDATE_CURRENT=1<<27;public Intent i;static PendingIntent of(Intent i,int f){if((f&0x04000000)==0)throw new IllegalArgumentException("Targeting S+ requires that one of FLAG_IMMUTABLE or FLAG_MUTABLE be specified");final PendingIntent p=new PendingIntent();p.i=i;return p;}public static PendingIntent getBroadcast(Context c,int k,Intent i,int f){return of(i,f);}public static PendingIntent getActivity(Context c,int k,Intent i,int f){return of(i,f);}}
