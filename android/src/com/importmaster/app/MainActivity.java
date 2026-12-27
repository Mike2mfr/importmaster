package com.importmaster.app;
import android.Manifest;import android.app.*;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.os.Build;import android.os.Bundle;
import android.print.PrintAttributes;import android.print.PrintManager;import android.provider.MediaStore;
import android.speech.RecognizerIntent;import android.speech.tts.TextToSpeech;import android.webkit.*;import android.widget.Toast;
import java.io.*;import java.util.ArrayList;import java.util.Locale;import org.json.*;
public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
  WebView w, pw; ValueCallback<Uri[]> cb; PermissionRequest pending; TextToSpeech tts; boolean ttsOk;
  static final int PICK=1, SPEECH=2, MIC=3, NOTIF=4;
  @Override protected void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
    WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setAllowFileAccess(true);
    s.setAllowUniversalAccessFromFileURLs(true);s.setMediaPlaybackRequiresUserGesture(false);
    w.addJavascriptInterface(new Bridge(this),"Native");w.setWebViewClient(new Client(this));w.setWebChromeClient(new Chrome(this));
    tts=new TextToSpeech(this,this);
    if(b!=null)w.restoreState(b);else w.loadUrl("file:///android_asset/index.html");}
  @Override public void onInit(int st){ttsOk=st==TextToSpeech.SUCCESS;}
  void speak(String text,String lang){if(!ttsOk){toast("Synthèse vocale indisponible");return;}tts.setLanguage(Locale.forLanguageTag(lang));tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"im");}
  void dictate(String lang){Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,lang);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,lang);
    try{startActivityForResult(i,SPEECH);}catch(Exception e){toast("Reconnaissance vocale indisponible : installez l'app Google");js("onDictation('')");}}
  void toast(String m){Toast.makeText(this,m,Toast.LENGTH_LONG).show();}
  void js(String code){w.evaluateJavascript(code,null);}
  /* share a file (backup) + keep a copy in Downloads */
  void shareFile(String name,String mime,String text){try{File dir=new File(getCacheDir(),"share");dir.mkdirs();File f=new File(dir,name);
      try(OutputStream o=new FileOutputStream(f)){o.write(text.getBytes("UTF-8"));}
      if(Build.VERSION.SDK_INT>=29){ContentValues v=new ContentValues();v.put(MediaStore.MediaColumns.DISPLAY_NAME,name);v.put(MediaStore.MediaColumns.MIME_TYPE,mime);v.put(MediaStore.MediaColumns.RELATIVE_PATH,"Download/ImportMaster");
        Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);if(u!=null){try(OutputStream o=getContentResolver().openOutputStream(u)){o.write(text.getBytes("UTF-8"));}toast("Copie enregistrée dans Téléchargements/ImportMaster");}}
      Uri cu=Uri.parse("content://com.importmaster.app.files/"+Uri.encode(name));
      Intent i=new Intent(Intent.ACTION_SEND);i.setType(mime);i.putExtra(Intent.EXTRA_STREAM,cu);i.putExtra(Intent.EXTRA_SUBJECT,name);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      startActivity(Intent.createChooser(i,"Envoyer la sauvegarde"));}catch(Exception e){toast("Échec : "+e.getMessage());}}
  /* print / save as PDF */
  void printHtml(final String title,String html){pw=new WebView(this);pw.setWebViewClient(new PrintClient(this,title));pw.loadDataWithBaseURL(null,html,"text/html","utf-8",null);}
  void doPrint(WebView v,String title){PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
    pm.print(title,v.createPrintDocumentAdapter(title),new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());}
  /* reminders */
  void schedule(String json){try{if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
        SharedPreferences sp=getSharedPreferences("im",0);if(!sp.getBoolean("asked",false)){sp.edit().putBoolean("asked",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},NOTIF);}}
      AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);SharedPreferences sp=getSharedPreferences("im",0);int old=sp.getInt("n",0);
      for(int i=0;i<old;i++){PendingIntent p=PendingIntent.getBroadcast(this,i,new Intent(this,Notifier.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_NO_CREATE);if(p!=null){am.cancel(p);p.cancel();}}
      JSONArray a=new JSONArray(json);for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Intent in=new Intent(this,Notifier.class);in.putExtra("title",o.optString("title"));in.putExtra("text",o.optString("text"));in.putExtra("id",i);
        PendingIntent p=PendingIntent.getBroadcast(this,i,in,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,o.getLong("t"),p);}
      sp.edit().putInt("n",a.length()).apply();}catch(Exception e){}}
  Uri camUri;
  boolean pick(ValueCallback<Uri[]> c,WebChromeClient.FileChooserParams p){if(cb!=null)cb.onReceiveValue(null);cb=c;camUri=null;
    boolean img=false;for(String t:p.getAcceptTypes())if(t==null||t.isEmpty()||t.contains("image"))img=true;
    android.content.Intent cam=null;
    if(img){try{java.io.File dir=new java.io.File(getCacheDir(),"share");dir.mkdirs();String n="cap_"+System.currentTimeMillis()+".jpg";new java.io.File(dir,n).createNewFile();camUri=Uri.parse("content://com.importmaster.app.files/"+n);
      cam=new android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);cam.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,camUri);
      cam.addFlags(android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION|android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);cam.setClipData(android.content.ClipData.newRawUri("",camUri));}catch(Exception e){cam=null;}}
    android.content.Intent i;
    if(cam!=null&&p.isCaptureEnabled())i=cam;
    else{android.content.Intent f=p.createIntent();if(cam!=null){i=android.content.Intent.createChooser(f,"Photo ou fichier");i.putExtra(android.content.Intent.EXTRA_INITIAL_INTENTS,new android.content.Intent[]{cam});}else i=f;}
    try{startActivityForResult(i,PICK);}catch(Exception e){cb=null;return false;}return true;}
  Uri[] pickResult(int rs,android.content.Intent d){if(rs!=RESULT_OK)return null;
    if(d!=null&&(d.getData()!=null||d.getClipData()!=null))return WebChromeClient.FileChooserParams.parseResult(rs,d);
    if(camUri!=null){java.io.File f=new java.io.File(new java.io.File(getCacheDir(),"share"),camUri.getLastPathSegment());if(f.length()>0)return new Uri[]{camUri};}
    return null;}
  void askMic(PermissionRequest r){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){r.grant(r.getResources());return;}
    pending=r;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC);}
  @Override public void onRequestPermissionsResult(int rq,String[] p,int[] g){if(rq==MIC&&pending!=null){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)pending.grant(pending.getResources());else pending.deny();pending=null;}}
  @Override protected void onActivityResult(int rq,int rs,Intent d){
    if(rq==PICK&&cb!=null){cb.onReceiveValue(pickResult(rs,d));cb=null;}
    if(rq==SPEECH){String t="";if(rs==RESULT_OK&&d!=null){ArrayList<String> r=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty())t=r.get(0);}
      js("onDictation("+JSONObject.quote(t)+")");}}
  @Override protected void onSaveInstanceState(Bundle o){super.onSaveInstanceState(o);w.saveState(o);}
  @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
  @Override protected void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}
}
