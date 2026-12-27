package com.importmaster.app;
import android.webkit.*;
public class PrintClient extends WebViewClient{final MainActivity a;final String title;PrintClient(MainActivity a,String t){this.a=a;this.title=t;}
  @Override public void onPageFinished(WebView v,String url){a.doPrint(v,title);}}
