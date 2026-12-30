package com.ymqf233.whitedragon.keepawake;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.content.Intent;
import android.os.Build;

public class KeepAwakeTileService extends TileService {
    @Override public void onClick() {
        super.onClick();
        boolean on=getSharedPreferences("prefs",0).getBoolean("enabled",false);
        Intent i=new Intent(this,KeepAwakeService.class).setAction(on?KeepAwakeService.ACTION_STOP:KeepAwakeService.ACTION_START);
        if(on)startService(i); else if(Build.VERSION.SDK_INT>=26)startForegroundService(i); else startService(i);
        updateTileState(!on);
    }
    @Override public void onStartListening(){super.onStartListening();updateTileState(getSharedPreferences("prefs",0).getBoolean("enabled",false));}
    private void updateTileState(boolean on){Tile t=getQsTile();if(t!=null){t.setState(on?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.setLabel(on?"白龙常亮：开启":"白龙常亮");t.updateTile();}}
}
