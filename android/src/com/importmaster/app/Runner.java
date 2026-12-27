package com.importmaster.app;
public class Runner implements Runnable{final MainActivity a;final int k;final String x,text,y;Runner(MainActivity a,int k,String x,String text,String y){this.a=a;this.k=k;this.x=x;this.text=text;this.y=y;}
  public void run(){switch(k){case 0:a.dictate(x);break;case 1:a.speak(text,x);break;case 2:a.shareFile(x,y,text);break;case 3:a.printHtml(x,text);break;case 4:a.schedule(text);break;}}}
