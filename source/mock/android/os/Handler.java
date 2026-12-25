package android.os;
import java.util.*;public class Handler{public static final List<Object[]> Q=Collections.synchronizedList(new ArrayList<>());public Handler(Looper l){}public boolean post(Runnable r){return postDelayed(r,0);}public boolean postDelayed(Runnable r,long d){Q.add(new Object[]{SystemClock.now+d,r});return true;}public void removeCallbacks(Runnable r){Q.removeIf(q->q[1]==r);}
public static void run(){for(;;){Runnable r=null;synchronized(Q){for(int i=0;i<Q.size();i++)if((Long)Q.get(i)[0]<=SystemClock.now){r=(Runnable)Q.remove(i)[1];break;}}if(r==null)return;r.run();}}}
