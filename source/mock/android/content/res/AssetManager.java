package android.content.res;
import java.io.*;public class AssetManager{public static File DIR=new File("/tmp/wt/assets");public InputStream open(String n)throws IOException{return new FileInputStream(new File(DIR,n));}}
