package com.astral.keyboard.v3;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public final class Island extends Service {
    final Handler handler=new Handler(Looper.getMainLooper());
    WindowManager windows;
    WindowManager.LayoutParams lp;
    LinearLayout panel,body;
    TextView title,play,timer;
    AudioManager audio;
    SharedPreferences prefs;
    boolean expanded,registered;
    long until;
    int accent;
    int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    public IBinder onBind(Intent i){return null;}
    final BroadcastReceiver screen=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){
            if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){expand(false);panel.setVisibility(View.GONE);handler.removeCallbacks(tick);}
            else refresh();
        }
    };
    final Runnable tick=this::refresh;
    final Runnable fold=()->expand(false);
    public int onStartCommand(Intent i,int f,int id){
        prefs=Prefs.get(this);
        if(i!=null&&"stop".equals(i.getAction()))prefs.edit().putBoolean("island",false).apply();
        if(!prefs.getBoolean("island",false)||!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        try{
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("island","Островок",NotificationManager.IMPORTANCE_LOW));
            PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,Island.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
            PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,SettingsActivity.class).putExtra("tab",4),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            startForeground(68,new Notification.Builder(this,"island").setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("ASTRAL Island").setContentText("Заряд и управление поверх приложений")
                .setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_delete,"Выключить",stop).build()).build());
            if(panel==null)createPanel();
            lp.y=dp(prefs.getInt("offset",6));
            windows.updateViewLayout(panel,lp);
            refresh();
            return START_STICKY;
        }catch(RuntimeException e){stopSelf();return START_NOT_STICKY;}
    }
    void createPanel(){
        windows=getSystemService(WindowManager.class);audio=getSystemService(AudioManager.class);
        lp=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
        panel=new LinearLayout(this);panel.setOrientation(1);panel.setGravity(Gravity.CENTER);
        accent=new Prefs.Skin(this).accent;
        if(android.graphics.Color.luminance(accent)<.29)accent=ThemeCatalog.blend(accent,0xffffffff,.48f);
        GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(24));g.setColor(0xff07070b);g.setStroke(dp(1),Prefs.alpha(accent,115));
        panel.setBackground(g);panel.setElevation(dp(6));
        title=control(panel,"",()->expand(!expanded));title.setTextColor(accent);
        title.setOnLongClickListener(v->{stopIsland();return true;});
        body=new LinearLayout(this);body.setOrientation(1);body.setGravity(Gravity.CENTER);
        panel.addView(body);body.setVisibility(View.GONE);
        LinearLayout music=line();
        control(music,"◀◀",()->media(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        play=control(music,"▶",()->media(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        control(music,"▶▶",()->media(KeyEvent.KEYCODE_MEDIA_NEXT));
        LinearLayout volume=line();
        control(volume,"−",()->volume(-1));control(volume,"Медиа",()->volume(0));control(volume,"+",()->volume(1));
        LinearLayout times=line();
        timer=control(times,"5 мин",()->{until=until>0?0:SystemClock.elapsedRealtime()+300000;refresh();});
        control(times,"+1 мин",()->{until=Math.max(until,SystemClock.elapsedRealtime())+60000;refresh();});
        control(times,"Выкл.",this::stopIsland);
        panel.setVisibility(View.GONE);windows.addView(panel,lp);
        IntentFilter filter=new IntentFilter(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);filter.addAction(Intent.ACTION_USER_PRESENT);
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(screen,filter);registered=true;
    }
    LinearLayout line(){LinearLayout row=new LinearLayout(this);body.addView(row);return row;}
    TextView control(LinearLayout row,String s,Runnable r){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(14);t.setGravity(Gravity.CENTER);
        t.setTextColor(0xfff6f5ff);t.setPadding(dp(14),0,dp(14),0);
        t.setOnClickListener(v->{handler.removeCallbacks(fold);if(expanded)handler.postDelayed(fold,9000);r.run();});
        row.addView(t,new LinearLayout.LayoutParams(row==panel?-2:dp(80),dp(row==panel?36:44)));
        return t;
    }
    void stopIsland(){prefs.edit().putBoolean("island",false).apply();stopSelf();}
    void expand(boolean value){
        handler.removeCallbacks(fold);expanded=value;
        body.setVisibility(value?View.VISIBLE:View.GONE);
        if(value){body.setAlpha(0);body.animate().alpha(1).setDuration(180);handler.postDelayed(fold,9000);}
        refresh();
    }
    void volume(int direction){
        try{audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,direction,AudioManager.FLAG_SHOW_UI);}catch(RuntimeException ignored){}
    }
    void media(int key){
        try{audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,key));audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,key));}catch(RuntimeException ignored){}
        handler.postDelayed(tick,350);
    }
    void refresh(){
        handler.removeCallbacks(tick);
        if(!Settings.canDrawOverlays(this)){stopSelf();return;}
        if(!getSystemService(PowerManager.class).isInteractive()||getSystemService(KeyguardManager.class).isKeyguardLocked()){
            panel.setVisibility(View.GONE);return;
        }
        panel.setVisibility(View.VISIBLE);
        BatteryManager b=getSystemService(BatteryManager.class);
        int percent=b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        boolean active=audio.isMusicActive();
        long seconds=Math.max(0,(until-SystemClock.elapsedRealtime()+999)/1000);
        String left=until==0?(active?"♫  •  ":"●   "):String.format(Locale.ROOT,"%02d:%02d   ",seconds/60,seconds%60);
        if(until>0&&seconds==0){left="Готово   ";until=0;panel.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);}
        title.setText(left+(b.isCharging()?"ϟ ":"")+(percent>=0&&percent<=100?percent+"%":"—")+(expanded?"   ⌃":""));
        play.setText(active?"Ⅱ":"▶");timer.setText(until==0?"5 мин":"Стоп");
        handler.postDelayed(tick,until>0||expanded?1000:6000);
    }
    public void onDestroy(){
        handler.removeCallbacksAndMessages(null);
        if(registered)unregisterReceiver(screen);
        if(panel!=null&&panel.isAttachedToWindow())try{windows.removeViewImmediate(panel);}catch(RuntimeException ignored){}
        super.onDestroy();
    }
}
