package dev.capsule.extender;
import android.app.*; import android.content.*; import android.os.*; import android.service.notification.*; import java.util.*;
public class Bridge extends NotificationListenerService {
 static final String CHANNEL="capsule_live"; static final int TEST=900; static Bridge instance;
 static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("rules",0);}
 static NotificationManager nm(Context c){return c.getSystemService(NotificationManager.class);}
 static void channel(Context c){NotificationChannel ch=new NotificationChannel(CHANNEL,"Capsule live",NotificationManager.IMPORTANCE_DEFAULT); ch.setSound(null,null); ch.enableVibration(false); nm(c).createNotificationChannel(ch);}
 static Notification.Builder builder(Context c,String title,String detail){channel(c); Notification.Builder b=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_capsule).setContentTitle(title).setContentText(detail).setOngoing(true).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PRIVATE); if(Build.VERSION.SDK_INT>=36){Bundle extras=new Bundle(); extras.putBoolean("android.requestPromotedOngoing",true); b.addExtras(extras); b.setStyle(new Notification.BigTextStyle().bigText(detail));} return b;}
 static void test(Context c){nm(c).notify(TEST,builder(c,"Capsule Test","Đang thử nghiệm • 45%").setProgress(100,45,false).setTimeoutAfter(120000).build());}
 @Override public void onListenerConnected(){instance=this; refresh();}
 @Override public void onListenerDisconnected(){instance=null; clear();}
 @Override public void onDestroy(){if(instance==this)instance=null; clear(); super.onDestroy();}
 void clear(){for(StatusBarNotification n:nm(this).getActiveNotifications())if(n.getTag()!=null)nm(this).cancel(n.getTag(),n.getId());}
 void refresh(){clear(); try{for(StatusBarNotification s:getActiveNotifications())onNotificationPosted(s);}catch(RuntimeException ignored){}}
 @Override public void onNotificationRemoved(StatusBarNotification s){if(!getPackageName().equals(s.getPackageName()))nm(this).cancel(s.getKey(),1);}
 @Override public void onNotificationPosted(StatusBarNotification s){String pkg=s.getPackageName(); if(pkg.equals(getPackageName()))return; Notification n=s.getNotification(); String key=s.getKey(); if(!prefs(this).getStringSet("apps",Collections.emptySet()).contains(pkg)||!prefs(this).getBoolean("enabled",false)||(n.flags&Notification.FLAG_GROUP_SUMMARY)!=0||!s.isOngoing()||Notification.CATEGORY_MESSAGE.equals(n.category)||Notification.CATEGORY_EMAIL.equals(n.category)||Notification.CATEGORY_PROMO.equals(n.category)){nm(this).cancel(key,1);return;}
 String label=pkg; try{label=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}
 Bundle e=n.extras; boolean privateMode=prefs(this).getBoolean("private",true); CharSequence detail=e.getCharSequence(Notification.EXTRA_TEXT); Notification.Builder b=builder(this,label,privateMode||detail==null?"Tác vụ đang diễn ra":detail.toString()); int max=e.getInt(Notification.EXTRA_PROGRESS_MAX), progress=e.getInt(Notification.EXTRA_PROGRESS); if(max>0||e.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE))b.setProgress(max,progress,e.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE)); if(n.contentIntent!=null)b.setContentIntent(n.contentIntent); b.setTimeoutAfter(15*60*1000L); try{nm(this).notify(key,1,b.build());}catch(SecurityException ignored){} }
}