
package com.alphax.mobile;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    private static final int BG = 0xFF080D16;
    private static final int PANEL = 0xFF121D2B;
    private static final int GREEN = 0xFF00E5A8;

    private LinearLayout content;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(BG);

        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(10, 20, 10, 10);
        menu.setBackgroundColor(PANEL);

        root.addView(menu, new LinearLayout.LayoutParams(dp(125), -1));

        TextView logo = makeText("ALPHA X", 23, GREEN);
        logo.setGravity(Gravity.CENTER);
        menu.addView(logo, new LinearLayout.LayoutParams(-1, dp(75)));

        addMenu(menu, "الرئيسية", this::home);
        addMenu(menu, "الأداء", this::performance);
        addMenu(menu, "التدريب", this::training);
        addMenu(menu, "الإعدادات", this::settings);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(16, 20, 16, 20);
        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));

        setContentView(root);
        home();
    }

    private int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView makeText(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(10, 12, 10, 12);
        return t;
    }

    private void addMenu(LinearLayout menu, String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        menu.addView(b, new LinearLayout.LayoutParams(-1, dp(55)));
    }

    private void heading(String title) {
        content.removeAllViews();
        TextView t = makeText(title, 27, GREEN);
        content.addView(t);
    }

    private void card(String message) {
        TextView t = makeText(message, 17, Color.WHITE);
        t.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(7), 0, dp(7));
        content.addView(t, p);
    }

    private void addButton(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        content.addView(b);
    }

    private void home() {
        heading("ALPHA X");
        card("مرحباً بك في ALPHA X");
        card("لوحة معلومات وتدريب للجهاز.");
        card("استمتع بتجربة بسيطة وسريعة.");
        addButton("فتح PUBG Mobile", this::openGame);
    }

    private void performance() {
        heading("معلومات الجهاز");

        ActivityManager am =
            (ActivityManager)getSystemService(ACTIVITY_SERVICE);

        if (am != null) {
            ActivityManager.MemoryInfo memory =
                new ActivityManager.MemoryInfo();
            am.getMemoryInfo(memory);
            card("الذاكرة المتاحة: " +
                (memory.availMem / 1024 / 1024) + " MB");
        }

        card("الشركة: " + Build.MANUFACTURER);
        card("الجهاز: " + Build.MODEL);
        card("إصدار Android: " + Build.VERSION.RELEASE);
        card("عدد الأنوية: " +
            Runtime.getRuntime().availableProcessors());
        card("معدل تحديث الشاشة: " +
            getWindowManager().getDefaultDisplay().getRefreshRate() + " Hz");
    }

    private void training() {
        heading("اختبار النقر اليدوي");
        card("اختبر سرعة استجابتك لمدة 10 ثوانٍ.");

        TextView result = makeText("عدد النقرات: 0", 20, GREEN);
        content.addView(result);

        Button start = new Button(this);
        start.setText("ابدأ الاختبار");
        start.setAllCaps(false);
        content.addView(start);

        start.setOnClickListener(v -> {
            final int[] taps = {0};
            final long end = System.currentTimeMillis() + 10000;

            start.setText("المس هنا للتدريب");
            result.setText("النقرات: 0 | الوقت: 10");

            start.setOnClickListener(x -> {
                if (System.currentTimeMillis() < end) {
                    taps[0]++;
                    long left = Math.max(0,
                        (end - System.currentTimeMillis() + 999) / 1000);
                    result.setText("النقرات: " + taps[0] +
                        " | الوقت: " + left);
                }
            });

            if (timerTask != null) handler.removeCallbacks(timerTask);

            timerTask = new Runnable() {
                @Override
                public void run() {
                    long left = end - System.currentTimeMillis();

                    if (left <= 0) {
                        start.setText("إعادة الاختبار");
                        start.setOnClickListener(x -> training());
                        result.setText("انتهى الاختبار! مجموع النقرات: " + taps[0]);
                    } else {
                        result.setText("النقرات: " + taps[0] +
                            " | الوقت: " + ((left + 999) / 1000));
                        handler.postDelayed(this, 200);
                    }
                }
            };

            handler.postDelayed(timerTask, 200);
        });
    }

    private void settings() {
        heading("الإعدادات");
        card("إعدادات ALPHA X");

        SeekBar seek = new SeekBar(this);
        seek.setMax(24);
        seek.setProgress(9);
        content.addView(seek);

        TextView value = makeText("قيمة التدريب: 10", 18, GREEN);
        content.addView(value);

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar s, int p, boolean user) {
                    value.setText("قيمة التدريب: " + (p + 1));
                }
                @Override
                public void onStartTrackingTouch(SeekBar s) {}
                @Override
                public void onStopTrackingTouch(SeekBar s) {}
            });
    }

    private void openGame() {
        String[] packages = {
            "com.tencent.ig",
            "com.pubg.krmobile",
            "com.vng.pubgmobile",
            "com.rekoo.pubgm"
        };

        for (String name : packages) {
            Intent intent = getPackageManager().getLaunchIntentForPackage(name);
            if (intent != null) {
                startActivity(intent);
                return;
            }
        }

        Toast.makeText(this, "لم يتم العثور على اللعبة",
            Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        if (timerTask != null) handler.removeCallbacks(timerTask);
        super.onDestroy();
    }
}
