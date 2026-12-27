package com.importmaster.app;
import android.app.*;import android.content.*;import android.os.Build;
public class Notifier extends BroadcastReceiver{
  @Override public void onReceive(Context c,Intent in){NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("rem","Rappels",NotificationManager.IMPORTANCE_DEFAULT));
    PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"rem"):new Notification.Builder(c);
    b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(in.getStringExtra("title")).setContentText(in.getStringExtra("text")).setStyle(new Notification.BigTextStyle().bigText(in.getStringExtra("text"))).setAutoCancel(true).setContentIntent(open);
    try{nm.notify(1000+in.getIntExtra("id",0),b.build());}catch(Exception e){}}}
