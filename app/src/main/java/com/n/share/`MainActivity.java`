package com.n.share;
import android.app.*;
import android.content.*;
import android.net.wifi.p2p.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
public class MainActivity extends Activity {
 EditText name,pass; TextView status; WifiP2pManager m; WifiP2pManager.Channel ch; boolean proxyOn=false;
 public void onCreate(Bundle b){super.onCreate(b);
  if(Build.VERSION.SDK_INT>=33) requestPermissions(new String[]{"android.permission.NEARBY_WIFI_DEVICES","android.permission.POST_NOTIFICATIONS"},1);
  else requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION"},1);
  LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(50,80,50,50); l.setGravity(Gravity.CENTER_HORIZONTAL);
  TextView t=new TextView(this); t.setText("n-share"); t.setTextSize(42); l.addView(t);
  name=new EditText(this); name.setText("DIRECT-n"); l.addView(name);
  pass=new EditText(this); pass.setText("12345678"); l.addView(pass);
  Button btn=new Button(this); btn.setText("تشغيل البث"); btn.setTextSize(22); l.addView(btn);
  Button stop=new Button(this); stop.setText("ايقاف"); l.addView(stop);
  Button vpn=new Button(this); vpn.setText("وضع الاستقبال VPN"); l.addView(vpn);
  status=new TextView(this); status.setText("البروكسي: 192.168.49.1 : 8080"); status.setTextSize(18); l.addView(status);
  setContentView(l);
  m=(WifiP2pManager)getSystemService(WIFI_P2P_SERVICE); ch=m.initialize(this,getMainLooper(),null);
  btn.setOnClickListener(v->startShare());
  stop.setOnClickListener(v->{m.removeGroup(ch,null); status.setText("توقف البث");});
  vpn.setOnClickListener(v->{Intent i=android.net.VpnService.prepare(this); if(i!=null) startActivityForResult(i,2); else startService(new Intent(this,MyVpnService.class));});
 }
 void startShare(){
  String n=name.getText().toString().trim(); String p=pass.getText().toString().trim();
  if(!n.startsWith("DIRECT-")){status.setText("الاسم لازم يبدي DIRECT-");return;}
  if(p.length()<8){status.setText("الرمز اقل شي 8");return;}
  WifiP2pConfig c=new WifiP2pConfig.Builder().setNetworkName(n).setPassphrase(p).build();
  m.createGroup(ch,c,new WifiP2pManager.ActionListener(){
   public void onSuccess(){status.setText("البث اشتغل: "+n+"\nالبروكسي: 192.168.49.1 : 8080"); startProxy();}
   public void onFailure(int r){status.setText("فشل البث، رمز الخطا: "+r+"\nطفي الوايفاي وشغله وجرب");}
  });
 }
 void startProxy(){ if(proxyOn)return; proxyOn=true;
  new Thread(()->{try{ServerSocket s=new ServerSocket(8080); while(true){Socket c=s.accept(); new Thread(()->handle(c)).start();}}catch(Exception e){}}).start();
 }
 void handle(Socket c){try{
  BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()));
  String line=r.readLine(); if(line==null)return; String[] a=line.split(" ");
  String host; int port=80;
  if(a[0].equals("CONNECT")){String[] h=a[1].split(":"); host=h[0]; port=Integer.parseInt(h[1]);}
  else {URL u=new URL(a[1]); host=u.getHost(); if(u.getPort()>0)port=u.getPort();}
  String h; while((h=r.readLine())!=null && !h.isEmpty()){}
  Socket s=new Socket(host,port);
  if(a[0].equals("CONNECT")) c.getOutputStream().write("HTTP/1.1 200 OK\r\n\r\n".getBytes());
  else {s.getOutputStream().write((a[0]+" "+a[1]+" HTTP/1.1\r\nHost: "+host+"\r\n\r\n").getBytes());}
  Thread t=new Thread(()->pipe(c,s)); t.start(); pipe(s,c);
 }catch(Exception e){try{c.close();}catch(Exception x){}}}
 void pipe(Socket a,Socket b){try{InputStream i=a.getInputStream(); OutputStream o=b.getOutputStream(); byte[] buf=new byte[8192]; int n; while((n=i.read(buf))>0){o.write(buf,0,n); o.flush();}}catch(Exception e){}}
}
