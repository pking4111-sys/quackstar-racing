package android.content;
import java.util.*;public class Intent{public final Map<String,String> x=new HashMap<>();public Intent put(String k,String v){x.put(k,v);return this;}public String getStringExtra(String k){return x.get(k);}}
