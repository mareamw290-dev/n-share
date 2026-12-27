package com.n.share;
import android.content.Intent;
import android.net.*;
import android.os.ParcelFileDescriptor;
import java.io.*;
public class MyVpnService extends VpnService {
 ParcelFileDescriptor tun;
 public int onStartCommand(Intent i,int f,int s){
  try{
   Builder b=new Builder();
   b.setSession("n-share");
   b.addAddress("10.0.0.2",24);
   b.addDnsServer("8.8.8.8");
   b.addRoute("0.0.0.0",0);
   b.setHttpProxy(ProxyInfo.buildDirectProxy("192.168.49.1",8080));
   tun=b.establish();
   new Thread(()->{try{InputStream in=new FileInputStream(tun.getFileDescriptor()); byte[] buf=new byte[32767]; while(in.read(buf)>0){}}catch(Exception e){}}).start();
  }catch(Exception e){}
  return START_STICKY;
 }
 public void onDestroy(){try{if(tun!=null)tun.close();}catch(Exception e){}}
}
