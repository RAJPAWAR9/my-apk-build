package com.example.myapp;
import android.app.Activity;import android.content.pm.PackageManager;import android.os.*;import android.view.*;import android.webkit.*;import android.graphics.Color;import org.json.JSONObject;
public class MainActivity extends Activity{
 WebView w;static MainActivity I;static boolean seen;static final boolean DBG=false;
 static void toast(final String s){final MainActivity m=I;if(!DBG||m==null)return;m.runOnUiThread(new Runnable(){public void run(){android.widget.Toast.makeText(m,s,android.widget.Toast.LENGTH_LONG).show();}});}
 class Br{@JavascriptInterface public void update(String j){try{JSONObject o=new JSONObject(j);if(!seen){seen=true;toast("Media bridge OK: "+o.optString("t"));}MediaService.update(getApplicationContext(),o.optString("t"),o.optString("a"),o.optString("b"),o.optString("i"),o.optBoolean("p"),o.optLong("pos"),o.optLong("dur"));}catch(Exception e){toast("Bridge error: "+e);}}}
 static void act(final String a,final double v){final MainActivity m=I;if(m==null||m.w==null)return;m.runOnUiThread(new Runnable(){public void run(){m.w.evaluateJavascript("window.__nmAct&&__nmAct('"+a+"',"+v+")",null);}});}
 @Override protected void onCreate(Bundle s){super.onCreate(s);I=this;
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(Build.VERSION.SDK_INT>=28){WindowManager.LayoutParams a=getWindow().getAttributes();a.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;getWindow().setAttributes(a);}
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
  w=new WebView(this);w.setBackgroundColor(Color.parseColor("#000000"));setContentView(w);
  WebSettings t=w.getSettings();t.setJavaScriptEnabled(true);t.setDomStorageEnabled(true);t.setAllowFileAccess(true);t.setMediaPlaybackRequiresUserGesture(false);t.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);t.setSupportZoom(false);t.setBuiltInZoomControls(false);t.setDisplayZoomControls(false);
  w.addJavascriptInterface(new Br(),"AndroidMedia");
  w.setWebViewClient(new WebViewClient(){String nm=null;
   void inj(WebView v){try{if(nm==null){java.io.InputStream in=getAssets().open("www/nm.js");java.io.ByteArrayOutputStream o=new java.io.ByteArrayOutputStream();byte[] bf=new byte[4096];int n;while((n=in.read(bf))>0)o.write(bf,0,n);in.close();nm=o.toString("UTF-8");}v.evaluateJavascript(nm,null);}catch(Exception e){}}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    android.net.Uri u=r.getUrl();
    if(u==null||!"appassets.androidplatform.net".equals(u.getHost()))return null;
    try{String pa=u.getPath();if(pa==null||pa.equals("/"))pa="/index.html";
     java.io.InputStream in=getAssets().open("www"+pa);
     String x=android.webkit.MimeTypeMap.getFileExtensionFromUrl(pa).toLowerCase();
     String mt=x.equals("html")||x.equals("htm")?"text/html":x.equals("js")?"application/javascript":x.equals("css")?"text/css":x.equals("json")?"application/json":android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(x);
     return new WebResourceResponse(mt==null?"application/octet-stream":mt,"UTF-8",in);
    }catch(Exception e){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",null,new java.io.ByteArrayInputStream(new byte[0]));}
   }
   @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap f){super.onPageStarted(v,u,f);inj(v);}
   @Override public void onPageFinished(WebView v,String u){super.onPageFinished(v,u);inj(v);if(DBG)v.evaluateJavascript("(function(){try{return 'bridge='+!!window.AndroidMedia+' mediaSession='+!!navigator.mediaSession+' hook='+!!window.__nm+' secure='+window.isSecureContext}catch(e){return 'err '+e}})()",new ValueCallback<String>(){public void onReceiveValue(String r){toast("Page check: "+r);}});}});w.setWebChromeClient(new WebChromeClient());
  try{if(androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT)){java.io.InputStream ei=getAssets().open("www/nm.js");java.io.ByteArrayOutputStream eo=new java.io.ByteArrayOutputStream();byte[] eb=new byte[4096];int en;while((en=ei.read(eb))>0)eo.write(eb,0,en);ei.close();java.util.HashSet<String> er=new java.util.HashSet<String>();er.add("https://raj.raj-pawar091206.workers.dev");androidx.webkit.WebViewCompat.addDocumentStartJavaScript(w,eo.toString("UTF-8"),er);toast("Early media hook on");}}catch(Throwable ex){toast("Early hook failed: "+ex);}
  w.loadUrl("https://raj.raj-pawar091206.workers.dev/");
 }
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else moveTaskToBack(true);}
 @Override protected void onDestroy(){I=null;try{stopService(new android.content.Intent(this,MediaService.class));}catch(Exception e){}if(isFinishing()){try{w.loadUrl("about:blank");w.onPause();w.destroy();}catch(Exception x){}}super.onDestroy();if(isFinishing())android.os.Process.killProcess(android.os.Process.myPid());}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);
  if(f)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
 }
}
