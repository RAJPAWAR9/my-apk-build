package com.example.myapp;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.graphics.*;import android.graphics.drawable.Icon;import android.media.MediaMetadata;import android.media.session.*;import android.os.*;import android.util.Base64;import java.io.InputStream;import java.net.*;
public class MediaService extends Service{
 static String t="",a="",b="",i="";static boolean p;static long pos,dur;static Bitmap art;static MediaService S;
 MediaSession ms;PowerManager.WakeLock wl;
 static void update(Context c,String t_,String a_,String b_,String i_,boolean p_,long pos_,long dur_){
  t=t_;a=a_;b=b_;p=p_;pos=pos_;dur=dur_;
  if(!i_.equals(i)){i=i_;art=null;load(i_);}
  Intent n=new Intent(c,MediaService.class);
  try{if(Build.VERSION.SDK_INT>=26)c.startForegroundService(n);else c.startService(n);}catch(Exception e){MainActivity.toast("Service start failed: "+e);}
 }
 static void load(final String u){new Thread(new Runnable(){public void run(){Bitmap x=null;
  try{if(u.startsWith("data:")){byte[] d=Base64.decode(u.substring(u.indexOf(',')+1),Base64.DEFAULT);x=BitmapFactory.decodeByteArray(d,0,d.length);}
   else if(u.startsWith("http")){HttpURLConnection h=(HttpURLConnection)new URL(u).openConnection();h.setConnectTimeout(8000);h.setReadTimeout(8000);InputStream in=h.getInputStream();x=BitmapFactory.decodeStream(in);in.close();}
   if(x!=null){int m=Math.max(x.getWidth(),x.getHeight());if(m>600){float f=600f/m;x=Bitmap.createScaledBitmap(x,(int)(x.getWidth()*f),(int)(x.getHeight()*f),true);}}
  }catch(Exception e){x=null;}
  if(u.equals(i)){art=x;new Handler(Looper.getMainLooper()).post(new Runnable(){public void run(){if(S!=null)S.refresh();}});}
 }}).start();}
 @Override public IBinder onBind(Intent x){return null;}
 @Override public void onCreate(){super.onCreate();S=this;
  if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel("media","Music playback",NotificationManager.IMPORTANCE_LOW);ch.setShowBadge(false);ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);}
  ms=new MediaSession(this,"BoostMedia");
  ms.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS|MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
  ms.setCallback(new MediaSession.Callback(){
   public void onPlay(){MainActivity.act("play",-1);}
   public void onPause(){MainActivity.act("pause",-1);}
   public void onStop(){MainActivity.act("pause",-1);}
   public void onSkipToNext(){MainActivity.act("nexttrack",-1);}
   public void onSkipToPrevious(){MainActivity.act("previoustrack",-1);}
   public void onSeekTo(long q){MainActivity.act("seekto",q/1000.0);}});
  ms.setActive(true);
  wl=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"boost:media");
 }
 @Override public int onStartCommand(Intent in,int f,int id){
  String ac=in==null?null:in.getAction();
  if(ac!=null){if(ac.equals("PP"))MainActivity.act(p?"pause":"play",-1);else if(ac.equals("NX"))MainActivity.act("nexttrack",-1);else if(ac.equals("PV"))MainActivity.act("previoustrack",-1);}
  refresh();return START_NOT_STICKY;
 }
 PendingIntent pi(String ac,int rc){return PendingIntent.getService(this,rc,new Intent(this,MediaService.class).setAction(ac),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 Notification.Action ac(int ic,String n,String k,int rc){return new Notification.Action.Builder(Icon.createWithResource(this,ic),n,pi(k,rc)).build();}
 static boolean okT;
 void refresh(){try{refresh0();if(!okT){okT=true;MainActivity.toast("Notification posted");}}catch(Throwable e){MainActivity.toast("Notification error: "+e);try{stopSelf();}catch(Exception x){}}}
 void refresh0(){
  MediaMetadata.Builder mb=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,t).putString(MediaMetadata.METADATA_KEY_ARTIST,a).putString(MediaMetadata.METADATA_KEY_ALBUM,b).putLong(MediaMetadata.METADATA_KEY_DURATION,dur>0?dur:-1);
  if(art!=null)mb.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART,art);
  ms.setMetadata(mb.build());
  long ca=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_SEEK_TO|PlaybackState.ACTION_STOP;
  ms.setPlaybackState(new PlaybackState.Builder().setActions(ca).setState(p?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,pos,p?1f:0f,SystemClock.elapsedRealtime()).build());
  Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"media"):new Notification.Builder(this);
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  nb.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(t).setContentText(a).setLargeIcon(art).setContentIntent(open).setVisibility(Notification.VISIBILITY_PUBLIC).setOnlyAlertOnce(true).setShowWhen(false).setCategory(Notification.CATEGORY_TRANSPORT);
  nb.addAction(ac(android.R.drawable.ic_media_previous,"Previous","PV",1));
  nb.addAction(ac(p?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,p?"Pause":"Play","PP",2));
  nb.addAction(ac(android.R.drawable.ic_media_next,"Next","NX",3));
  nb.setStyle(new Notification.MediaStyle().setMediaSession(ms.getSessionToken()).setShowActionsInCompactView(0,1,2));
  Notification n=nb.build();
  if(Build.VERSION.SDK_INT>=29)startForeground(7,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);else startForeground(7,n);
  if(p&&!wl.isHeld())wl.acquire(6*60*60*1000L);else if(!p&&wl.isHeld())wl.release();
 }
 @Override public void onTaskRemoved(Intent r){try{stopForeground(true);}catch(Exception e){}stopSelf();android.os.Process.killProcess(android.os.Process.myPid());}
 @Override public void onDestroy(){S=null;try{ms.setActive(false);ms.release();}catch(Exception e){}if(wl!=null&&wl.isHeld())wl.release();super.onDestroy();}
}
