package com.ffturbox;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(7, 11, 9);
    private final int PANEL = Color.rgb(19, 29, 23);
    private final int GREEN = Color.rgb(57, 255, 20);
    private final int WHITE = Color.rgb(242, 247, 243);
    private final int MUTED = Color.rgb(165, 183, 171);
    private TextView ramValue, displayValue, networkValue, thermalValue, batteryValue, deviceValue, gameValue, latencyValue, healthValue;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean latencyRunning = false;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            updateDashboard();
            handler.postDelayed(this, 2500);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        buildDashboard();
        updateDashboard();
    }

    private void buildDashboard() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(28));
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = label("FF TURBO X", 30, GREEN, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand, match());
        TextView subtitle = label("ULTIMATE GAMING COMPANION", 12, MUTED, true);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(4), 0, dp(16));
        root.addView(subtitle, match());

        TextView live = label("●  LIVE DEVICE DASHBOARD", 13, GREEN, true);
        live.setPadding(dp(4), dp(8), 0, dp(10));
        root.addView(live, match());

        ramValue = addMetric(root, "AVAILABLE MEMORY", "Reading…");
        displayValue = addMetric(root, "DISPLAY REFRESH RATE", "Reading…");
        networkValue = addMetric(root, "NETWORK CONNECTION", "Reading…");
        thermalValue = addMetric(root, "THERMAL CONDITION", "Reading…");
        batteryValue = addMetric(root, "BATTERY", "Reading…");
        deviceValue = addMetric(root, "DEVICE", "Reading…");

        gameValue = addMetric(root, "FREE FIRE STATUS", "Checking installation…");
        latencyValue = addMetric(root, "INTERNET RESPONSE TEST", "Not tested");
        healthValue = addMetric(root, "GAMING READINESS", "Checking…");

        TextView actions = label("QUICK ACTIONS", 14, GREEN, true);
        actions.setPadding(dp(4), dp(18), 0, dp(8));
        root.addView(actions, match());

        addAction(root, "▶  LAUNCH FREE FIRE", v -> launchFreeFire());
        addAction(root, "📶  OPEN NETWORK SETTINGS", v -> openSettings(Settings.ACTION_WIRELESS_SETTINGS));
        addAction(root, "🔋  BATTERY SETTINGS", v -> openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS));
        addAction(root, "☀  DISPLAY SETTINGS", v -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        addAction(root, "↻  TEST INTERNET RESPONSE", v -> testLatency());

        TextView footer = label("FF TURBO X monitors your phone and opens Android settings. It does not alter Free Fire, force FPS, kill other apps, or change game-server routing. Internet response time is not the same as Free Fire server ping.", 11, MUTED, false);
        footer.setPadding(dp(5), dp(18), dp(5), dp(8));
        root.addView(footer, match());
    }

    private TextView addMetric(LinearLayout root, String title, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(11), dp(15), dp(12));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(PANEL);
        shape.setCornerRadius(dp(12));
        shape.setStroke(dp(1), Color.rgb(34, 62, 41));
        card.setBackground(shape);
        TextView heading = label(title, 10, MUTED, true);
        TextView data = label(value, 19, WHITE, true);
        data.setPadding(0, dp(4), 0, 0);
        card.addView(heading, match());
        card.addView(data, match());
        LinearLayout.LayoutParams lp = match();
        lp.bottomMargin = dp(8);
        root.addView(card, lp);
        return data;
    }

    private void addAction(LinearLayout root, String text, android.view.View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(13);
        b.setTextColor(Color.BLACK);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = match();
        lp.height = dp(52);
        lp.bottomMargin = dp(8);
        root.addView(b, lp);
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void updateDashboard() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager am = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
        am.getMemoryInfo(mi);
        ramValue.setText(String.format(Locale.US, "%.0f MB free of %.0f MB", mi.availMem / 1048576.0, mi.totalMem / 1048576.0));

        float hz = getWindowManager().getDefaultDisplay().getRefreshRate();
        displayValue.setText(String.format(Locale.US, "%.0f Hz screen refresh", hz));

        String net = "Offline";
        try {
            ConnectivityManager cm = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
            Network active = cm.getActiveNetwork();
            NetworkCapabilities caps = active == null ? null : cm.getNetworkCapabilities(active);
            if (caps != null) {
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) net = "Wi-Fi connected";
                else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) net = "Mobile data connected";
                else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) net = "Ethernet connected";
                else net = "Other connection";
                if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) net += " (internet unverified)";
            }
        } catch (Exception ignored) {}
        networkValue.setText(net);

        String thermal = "Not available";
        if (Build.VERSION.SDK_INT >= 29) {
            int t = getSystemService(PowerManager.class).getCurrentThermalStatus();
            String[] names = {"Normal", "Light", "Moderate", "Severe", "Critical", "Emergency", "Shutdown"};
            if (t >= 0 && t < names.length) thermal = names[t];
        }
        thermalValue.setText(thermal);

        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            String charging = (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL) ? " • Charging" : "";
            String tempText = temp >= 0 ? String.format(Locale.US, " • %.1f°C", temp / 10.0) : "";
            batteryValue.setText((level >= 0 ? (level * 100 / Math.max(scale, 1)) + "%" : "Unknown") + charging + tempText);
        }

        deviceValue.setText(Build.MANUFACTURER + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE);

        boolean installed = getPackageManager().getLaunchIntentForPackage("com.dts.freefireth") != null;
        gameValue.setText(installed ? "Free Fire installed" : "Free Fire not detected");
        int readiness = 0;
        if (mi.availMem > 700L * 1024L * 1024L) readiness++;
        if (!"Severe".equals(thermal) && !"Critical".equals(thermal) && !"Emergency".equals(thermal) && !"Shutdown".equals(thermal)) readiness++;
        if (!"Offline".equals(net)) readiness++;
        healthValue.setText(readiness == 3 ? "READY • Basic checks look good" : readiness == 2 ? "FAIR • Check device conditions" : "CHECK DEVICE • Improve connection / cooling");
    }

    private void launchFreeFire() {
        Intent launch = getPackageManager().getLaunchIntentForPackage("com.dts.freefireth");
        if (launch == null) {
            android.widget.Toast.makeText(this, "Free Fire (global) not found. Install/open your game manually.", android.widget.Toast.LENGTH_LONG).show();
        } else {
            try { startActivity(launch); }
            catch (Exception e) { android.widget.Toast.makeText(this, "Could not launch Free Fire.", android.widget.Toast.LENGTH_SHORT).show(); }
        }
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
    }

    private void testLatency() {
        if (latencyRunning) return;
        latencyRunning = true;
        latencyValue.setText("Testing internet response…");
        executor.execute(() -> {
            long start = System.nanoTime();
            String result;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection)new URL("https://www.google.com/generate_204").openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestMethod("GET");
                connection.connect();
                long ms = (System.nanoTime() - start) / 1000000L;
                result = ms + " ms • Internet endpoint response";
            } catch (Exception e) {
                result = "Test failed • Check internet";
            } finally {
                if (connection != null) connection.disconnect();
            }
            final String finalResult = result;
            handler.post(() -> {
                latencyValue.setText(finalResult);
                latencyRunning = false;
            });
        });
    }

    @Override protected void onResume() {
        super.onResume();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }

    @Override protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}