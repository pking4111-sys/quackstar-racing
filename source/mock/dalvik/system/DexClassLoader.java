package dalvik.system;
import java.io.File;import java.net.*;import java.nio.file.*;import java.nio.file.attribute.*;
/** Like Android 14: refuses code that could still be written to. */
public class DexClassLoader extends URLClassLoader{public DexClassLoader(String p,String o,String l,ClassLoader parent){super(new URL[]{url(p)},parent);}static URL url(String p){try{if(!new File(p).exists())throw new RuntimeException("no file "+p);if(Files.getPosixFilePermissions(Paths.get(p)).contains(PosixFilePermission.OWNER_WRITE))throw new SecurityException("Writable dex file '"+p+"' is not allowed.");return new File(p).toURI().toURL();}catch(java.io.IOException e){throw new RuntimeException(e);}}}
