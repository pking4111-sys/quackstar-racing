package android.content;
public abstract class BroadcastReceiver{public static volatile int open;public static class PendingResult{public void finish(){open--;}}public abstract void onReceive(Context c,Intent i);public final PendingResult goAsync(){open++;return new PendingResult();}}
