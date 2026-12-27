package com.importmaster.app;
import android.net.Uri;import android.webkit.*;
public class Chrome extends WebChromeClient{final MainActivity a;Chrome(MainActivity a){this.a=a;}
  @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){return a.pick(c,p);}
  @Override public void onPermissionRequest(PermissionRequest r){a.runOnUiThread(new Perm(a,r));}}
