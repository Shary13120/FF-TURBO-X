package com.ffturbox;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Debug;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.app.ActivityManager;
import android.os.PowerManager;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView stats;
    private final int bg = Color.rgb(8,12,10), green = Color.rgb(57,255,20), muted = Color.rgb(190,205,194);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(22,28,22,22); root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(this); scroll.addView(root); setContentView(scroll);

        TextView title = new TextView(this); title.setText("FF TURBO X"); title.setTextColor(green); title.setTextSize(30); title.setTypeface(null,Typeface.BOLD); title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());
        TextView sub = new TextView(this); sub.setText("GAMING DEVICE MONITOR"); sub.setTextColor(muted); sub.setTextSize(12); sub.setGravity(Gravity.CENTER); sub.setPadding(0,4,0,24); root.addView(sub,matchWrap());

        stats = new TextView(this); stats.setTextColor(Color.WHITE); stats.setTextSize(16); stats.setLineSpacing(12,1); stats.setPadding(18,20,18,20); stats.setBackgroundColor(Color.rgb(20,29,23)); root.addView(stats,matchWrap());

        Button refresh = new Button(this); refresh.setText("REFRESH DEVICE STATUS"); refresh.setTextColor(Color.BLACK); refresh.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green)); refresh.setOnClickListener(v -> updateStats()); root.addView(refresh,matchWrap());
        TextView note = new TextView(this); note.setTextColor(muted); note.setTextSize(12); note.setPadding(4,22,4,4);
        note.setText("Safety note: This app monitors your phone only. It does not modify Free Fire, unlock FPS, change server routing, or guarantee lower ping. Actual game FPS depends on the game, device temperature and supported settings.");
        root.addView(note,matchWrap());
        updateStats();
    }

    private LinearLayout.LayoutParams matchWrap(){ return new LinearLayout.LayoutParams(-1,-2); }

    private void updateStats() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
        double freeRam = mi.availMem / 1048576.0;
        float hz = getWindowManager().getDefaultDisplay().getRefreshRate();
        String network = "Unknown";
        try {
            ConnectivityManager cm=(ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n=cm.getActiveNetwork();
            NetworkCapabilities c=cm.getNetworkCapabilities(n);
            if(c!=null) network=c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Mobile data":"Other";
            else network="Offline";
        } catch(Exception ignored){}
        String thermal="Not available";
        if(Build.VERSION.SDK_INT>=29){
            int t=getSystemService(PowerManager.class).getCurrentThermalStatus();
            String[] names={"None","Light","Moderate","Severe","Critical","Emergency","Shutdown"};
            if(t>=0 && t<names.length) thermal=names[t];
        }
        stats.setText("DEVICE STATUS\n\nAvailable RAM: "+String.format("%.0f MB",freeRam)
            +"\nDisplay refresh rate: "+String.format("%.0f Hz",hz)
            +"\nNetwork: "+network
            +"\nThermal status: "+thermal
            +"\nAndroid version: "+Build.VERSION.RELEASE
            +"\nDevice: "+Build.MANUFACTURER+" "+Build.MODEL
            +"\n\nTip: Close unused apps, keep the phone cool, and use a stable Wi-Fi or mobile connection.");
    }
}
