package com.ymqf233.whitedragon.keepawake;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) && context.getSharedPreferences("prefs",0).getBoolean("boot",false)) {
            Intent service=new Intent(context,KeepAwakeService.class).setAction(KeepAwakeService.ACTION_START);
            if(Build.VERSION.SDK_INT>=26)context.startForegroundService(service);else context.startService(service);
        }
    }
}
