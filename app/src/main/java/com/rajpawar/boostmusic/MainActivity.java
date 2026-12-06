package com.rajpawar.boostmusic;
import android.app.Activity;import android.os.*;import android.view.*;import android.webkit.*;import android.graphics.Color;
public class MainActivity extends Activity{
 WebView w;
 @Override protected void onCreate(Bundle s){super.onCreate(s);
  
  if(Build.VERSION.SDK_INT>=28){WindowManager.LayoutParams a=getWindow().getAttributes();a.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;getWindow().setAttributes(a);}
  w=new WebView(this);w.setBackgroundColor(Color.parseColor("#000000"));setContentView(w);
  WebSettings t=w.getSettings();t.setJavaScriptEnabled(true);t.setDomStorageEnabled(true);t.setAllowFileAccess(true);
  t.setMediaPlaybackRequiresUserGesture(false);t.setSupportZoom(false);t.setBuiltInZoomControls(false);t.setDisplayZoomControls(false);
  w.setWebViewClient(new WebViewClient());w.setWebChromeClient(new WebChromeClient());
  w.loadUrl("https://raj.raj-pawar091206.workers.dev/");
 }
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);
  if(f)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
 }
}
