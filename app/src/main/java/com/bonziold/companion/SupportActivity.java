package com.bonziold.companion;
import android.app.Activity;import android.os.Bundle;import android.webkit.WebView;import android.webkit.WebViewClient;
public final class SupportActivity extends Activity{
 @Override public void onCreate(Bundle b){super.onCreate(b);WebView w=new WebView(this);w.setWebViewClient(new WebViewClient());w.getSettings().setJavaScriptEnabled(false);setContentView(w);w.loadUrl("file:///android_asset/support.html");}
}