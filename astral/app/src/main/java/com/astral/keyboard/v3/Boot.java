package com.astral.keyboard.v3;
import android.content.*;
import android.provider.Settings;

public final class Boot extends BroadcastReceiver {
    public void onReceive(Context c, Intent intent){
        if((Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction()))
            &&Prefs.get(c).getBoolean("island",false)&&Prefs.get(c).getBoolean("autoBoot",true)&&Settings.canDrawOverlays(c)){
            try{c.startForegroundService(new Intent(c,Island.class));}catch(RuntimeException ignored){}
        }
    }
}
