package android.app;
public class NotificationChannel{public final String id;public final int importance;public boolean buzz;public NotificationChannel(String i,CharSequence n,int k){id=i;importance=k;}public void setSound(android.net.Uri u,android.media.AudioAttributes a){}public void enableVibration(boolean b){buzz=b;}public void setVibrationPattern(long[] p){}}
