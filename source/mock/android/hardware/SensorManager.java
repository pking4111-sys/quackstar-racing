package android.hardware;
import java.util.*;
/** Counts steps from when the watch was switched on, and tells whoever listens. */
public class SensorManager{public static final int SENSOR_DELAY_NORMAL=3;public static final SensorManager I=new SensorManager();public static float steps=100000;public static final List<SensorEventListener> on=Collections.synchronizedList(new ArrayList<>());public Sensor getDefaultSensor(int t){return new Sensor();}
public boolean registerListener(SensorEventListener l,Sensor s,int d){if(!android.content.Context.allowed.contains("android.permission.ACTIVITY_RECOGNITION"))return false;on.add(l);android.os.Handler.Q.add(new Object[]{android.os.SystemClock.now+100,(Runnable)()->{if(on.contains(l))l.onSensorChanged(new SensorEvent(steps));}});return true;}
public boolean registerListener(SensorEventListener l,Sensor s,int d,android.os.Handler h){on.add(l);new Thread(()->l.onSensorChanged(new SensorEvent(steps))).start();return true;}public void unregisterListener(SensorEventListener l){on.remove(l);}
public static void walk(int n){steps+=n;for(SensorEventListener l:new ArrayList<>(on))l.onSensorChanged(new SensorEvent(steps));}}
