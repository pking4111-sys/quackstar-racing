package android.net;
import java.io.*;import java.net.*;
/** Test switchboard: is there internet without asking, and can Wi-Fi be had. */
public class Net{public static boolean direct=true,wifi=true,paid;public static int viaWifi,asked,open;public static URLConnection open(URL u)throws IOException{return u.openConnection();}}
