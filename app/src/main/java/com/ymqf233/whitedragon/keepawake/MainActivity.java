package com.ymqf233.whitedragon.keepawake;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 41;
    private TextView status;
    private LinearLayout root;
    private android.widget.ImageView wallpaper;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(237,231,255));
        getWindow().setNavigationBarColor(Color.rgb(237,231,255));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        buildUi();
        loadWallpaper();
        refreshStatus();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
    }

    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(22), dp(20), dp(20));
        root.setBackgroundColor(Color.rgb(239,234,255));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this); title.setText("🐉  白龙常亮 Pro"); title.setTextSize(27); title.setTextColor(Color.rgb(75,58,133)); title.setTypeface(null,1); root.addView(title);
        TextView subtitle = new TextView(this); subtitle.setText("WhiteDragon Keep Awake Pro  ·  永远陪伴着你 ♡"); subtitle.setTextSize(13); subtitle.setTextColor(Color.rgb(112,94,164)); root.addView(subtitle, spaced());

        wallpaper = new ImageView(this); wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams imageLp = new LinearLayout.LayoutParams(-1, dp(300)); imageLp.topMargin=dp(18); root.addView(wallpaper,imageLp);
        wallpaper.setBackgroundColor(Color.rgb(218,207,250));

        status = new TextView(this); status.setTextSize(18); status.setTextColor(Color.rgb(67,52,120)); status.setPadding(dp(16),dp(18),dp(16),dp(18)); status.setBackground(roundBg()); root.addView(status,spaced());

        Button toggle = new Button(this); toggle.setText("开启 / 关闭全局常亮"); toggle.setOnClickListener(v -> toggleService()); root.addView(toggle,spaced());
        Button image = new Button(this); image.setText("更换背景图片"); image.setOnClickListener(v -> pickImage()); root.addView(image,spaced());
        Button timer = new Button(this); timer.setText("定时关闭：30 分钟"); timer.setOnClickListener(v -> chooseTimer()); root.addView(timer,spaced());
        Switch boot = new Switch(this); boot.setText("开机后自动恢复常亮"); boot.setTextColor(Color.rgb(75,58,133)); boot.setPadding(dp(8),dp(12),dp(8),dp(12)); boot.setChecked(getPreferences(0).getBoolean("boot",false)); boot.setOnCheckedChangeListener((b,c)->getPreferences(0).edit().putBoolean("boot",c).apply()); root.addView(boot,spaced());
        TextView note = new TextView(this); note.setText("提示：常亮会增加耗电，OLED 屏幕长时间显示静态内容可能产生残影。部分 vivo/iQOO 省电策略仍可能停止后台服务。"); note.setTextSize(12); note.setTextColor(Color.rgb(100,88,137)); note.setPadding(dp(12),dp(16),dp(12),dp(16)); root.addView(note,spaced());
        TextView footer = new TextView(this); footer.setText("Made with ♡ by ChatGPT  ·  v1.0.0"); footer.setGravity(Gravity.CENTER); footer.setTextColor(Color.rgb(120,101,170)); root.addView(footer,spaced());
    }

    private LinearLayout.LayoutParams spaced(){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(12);return p; }
    private android.graphics.drawable.GradientDrawable roundBg(){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(Color.rgb(255,255,255));d.setCornerRadius(dp(20));d.setStroke(dp(1),Color.rgb(221,210,250));return d;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}

    private void toggleService(){
        boolean on=getSharedPreferences("prefs",0).getBoolean("enabled",false);
        Intent i=new Intent(this,KeepAwakeService.class).setAction(on?KeepAwakeService.ACTION_STOP:KeepAwakeService.ACTION_START);
        if(on) startService(i); else if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);
        new Handler(Looper.getMainLooper()).postDelayed(this::refreshStatus,400);
    }
    private void refreshStatus(){boolean on=getSharedPreferences("prefs",0).getBoolean("enabled",false);status.setText(on?"⚡ 服务状态：已开启 · 屏幕常亮中":"♡ 服务状态：尚未开启 · 点击按钮启动");}
    private void pickImage(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_IMAGE);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==PICK_IMAGE&&result==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}getPreferences(0).edit().putString("wallpaper",u.toString()).apply();loadWallpaper();}}
    private void loadWallpaper(){if(wallpaper==null)return;String s=getPreferences(0).getString("wallpaper",null);if(s!=null)try{wallpaper.setImageURI(Uri.parse(s));}catch(Exception ignored){}}
    private void chooseTimer(){String[] options={"30 分钟","1 小时","2 小时","4 小时","取消定时"};new AlertDialog.Builder(this).setTitle("定时关闭常亮").setItems(options,(d,n)->{if(n==4){Toast.makeText(this,"已取消定时关闭",Toast.LENGTH_SHORT).show();return;}long[] mins={30,60,120,240};Intent i=new Intent(this,KeepAwakeService.class).setAction(KeepAwakeService.ACTION_TIMER).putExtra("minutes",mins[n]);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);Toast.makeText(this,"已设置定时关闭",Toast.LENGTH_SHORT).show();}).show();}
}
