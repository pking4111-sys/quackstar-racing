package android.net;
import java.io.*;import java.net.*;public class Network{public URLConnection openConnection(URL u)throws IOException{Net.viaWifi++;return Net.open(u);}}
