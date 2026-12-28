package android.app;
import java.util.*;
public class NotificationManager{public static final NotificationManager I=new NotificationManager();public static final Map<String,NotificationChannel> channels=new TreeMap<>();public static final Map<Integer,Notification> shown=new TreeMap<>();public static int posted;public void createNotificationChannel(NotificationChannel c){channels.put(c.id,c);}
public void notify(int i,Notification n){if(n.icon==0)throw new IllegalArgumentException("Invalid notification (no valid small icon)");if(!channels.containsKey(n.channel))throw new RuntimeException("no channel");if(android.content.Context.allowed.contains("android.permission.POST_NOTIFICATIONS")){shown.put(i,n);posted++;}}public void cancel(int i){shown.remove(i);}}
