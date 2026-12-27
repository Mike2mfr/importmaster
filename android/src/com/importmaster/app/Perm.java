package com.importmaster.app;
import android.webkit.PermissionRequest;
public class Perm implements Runnable{final MainActivity a;final PermissionRequest r;Perm(MainActivity a,PermissionRequest r){this.a=a;this.r=r;}public void run(){a.askMic(r);}}
