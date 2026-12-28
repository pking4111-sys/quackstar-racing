package android.app;
public class AlarmManager{public static final int RTC_WAKEUP=0;public static final AlarmManager I=new AlarmManager();public static long at=-1;public void setAndAllowWhileIdle(int t,long when,PendingIntent p){at=when;}public void cancel(PendingIntent p){at=-1;}}
