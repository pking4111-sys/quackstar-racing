package android.content;
import java.io.File;import java.util.*;
public class Context{public static final String VIBRATOR_SERVICE="vibrator",CONNECTIVITY_SERVICE="connectivity";static final HashMap<String,SharedPreferences> P=new HashMap<>();public static File FILES=new File("/tmp/wt/files");public static List<long[]> buzzes=new ArrayList<>();
public android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}public ContentResolver getContentResolver(){return new ContentResolver();}public File getFilesDir(){return FILES;}public Context getApplicationContext(){return this;}
public SharedPreferences getSharedPreferences(String n,int m){return P.computeIfAbsent(n,k->new SharedPreferences.Mem());}public static void wipe(){P.clear();}
public Object getSystemService(String n){return n.equals(VIBRATOR_SERVICE)?new android.os.Vibrator():n.equals(CONNECTIVITY_SERVICE)?new android.net.ConnectivityManager():null;}}
