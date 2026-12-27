package com.importmaster.app;
import android.webkit.JavascriptInterface;
public class Bridge{final MainActivity a;Bridge(MainActivity a){this.a=a;}
  @JavascriptInterface public void dictate(String lang){a.runOnUiThread(new Runner(a,0,lang,null,null));}
  @JavascriptInterface public void speak(String text,String lang){a.runOnUiThread(new Runner(a,1,lang,text,null));}
  @JavascriptInterface public void shareFile(String name,String mime,String text){a.runOnUiThread(new Runner(a,2,name,text,mime));}
  @JavascriptInterface public void printHtml(String title,String html){a.runOnUiThread(new Runner(a,3,title,html,null));}
  @JavascriptInterface public void schedule(String json){a.runOnUiThread(new Runner(a,4,null,json,null));}}
