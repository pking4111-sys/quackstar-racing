package android.content.pm;
public class PackageManager{public static final int GET_PERMISSIONS=4096,PERMISSION_GRANTED=0;public PackageInfo getPackageInfo(String p,int f){final PackageInfo i=new PackageInfo();i.requestedPermissions=android.content.Context.declared.toArray(new String[0]);return i;}}
