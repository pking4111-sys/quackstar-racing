package android.hardware; public class SensorEvent{public final float[] values;public Sensor sensor;public SensorEvent(int type,float... v){values=v;sensor=new Sensor(type);}}
