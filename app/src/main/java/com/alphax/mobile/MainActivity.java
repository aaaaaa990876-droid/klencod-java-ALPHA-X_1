
package com.alphax.mobile;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import java.util.*;

public class MainActivity extends Activity {

    private final int BG = 0xFF080A10;
    private final int PANEL = 0xFF171B27;
    private final int RED = 0xFFFF303F;
    private final int WHITE = Color.WHITE;

    private LinearLayout root, content, appList;
    private int speed = 1;
    private boolean running = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        splash();

        handler.postDelayed(() -> {
            dashboard();
        }, 2000);
    }

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(12), dp(10), dp(12), dp(10));
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setBackground(shape(RED, 14));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void splash() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setBackgroundColor(BG);

        TextView logo = text("ALPHA X", 42, RED);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        page.addView(logo);

        TextView welcome = text("مرحباً بك في عالم ALPHA X", 19, WHITE);
        welcome.setGravity(Gravity.CENTER);
        page.addView(welcome);

        TextView developer = text("المطور علي 👑", 16, RED);
        developer.setGravity(Gravity.CENTER);
        page.addView(developer);

        setContentView(page);
    }

    private void dashboard() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(8), dp(12), dp(8));
        header.setBackgroundColor(PANEL);

        TextView dev = text("👑 المطور علي", 17, RED);
        header.addView(dev, new LinearLayout.LayoutParams(0, dp(55), 1));

        TextView logo = text("ALPHA X", 23, WHITE);
        logo.setTypeface(null, Typeface.BOLD);
        header.addView(logo);

        root.addView(header);

        HorizontalScrollView menuScroll = new HorizontalScrollView(this);
        menuScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout menu = new LinearLayout(this);
        menu.setPadding(dp(5), dp(7), dp(5), dp(7));
        menu.setBackgroundColor(PANEL);

        String[] names = {"الرئيسية", "التطبيقات", "النقر", "الأداء", "الإعدادات"};
        Runnable[] actions = {
            this::home,
            this::applications,
            this::clicker,
            this::performance,
            this::settings
        };

        for (int i = 0; i < names.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(names[i]);
            b.setTextColor(WHITE);
            b.setAllCaps(false);
            b.setTextSize(13);
            b.setBackground(shape(0xFF252B39, 12));
            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(dp(105), dp(48));
            p.setMargins(dp(4), 0, dp(4), 0);
            menu.addView(b, p);
            b.setOnClickListener(v -> actions[index].run());
        }

        menuScroll.addView(menu);
        root.addView(menuScroll);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(15), dp(14), dp(25));
        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
        home();
    }

    private void heading(String title) {
        content.removeAllViews();
        TextView t = text(title, 25, RED);
        t.setTypeface(null, Typeface.BOLD);
        content.addView(t);
    }

    private void card(String message) {
        TextView t = text(message, 16, WHITE);
        t.setBackground(shape(PANEL, 15));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(6), 0, dp(6));
        content.addView(t, p);
    }

    private void addAction(String name, Runnable action) {
        Button b = button(name, action);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(52));
        p.setMargins(0, dp(6), 0, dp(6));
        content.addView(b, p);
    }

    private void home() {
        heading("ALPHA X");
        card("مرحباً بك في ALPHA X");
        card("أهلاً بك في لوحة التحكم الخاصة بالمطور علي.");
        card("اختر تطبيقاتك وأدواتك من القائمة.");
        addAction("＋ إضافة تطبيق", this::applications);
        addAction("أدوات النقر", this::clicker);
        addAction("إعدادات الصلاحيات", this::settings);
    }

    private void applications() {
        heading("تطبيقاتي");

        addAction("＋ إضافة تطبيق من الجهاز", this::showApps);
        card("التطبيقات التي تختارها تظهر هنا.");

        if (appList != null) {
            content.addView(appList);
        }
    }

    private void showApps() {
        heading("اختيار تطبيق");

        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps =
            pm.getInstalledApplications(PackageManager.GET_META_DATA);

        Collections.sort(apps, (a, b) ->
            pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                pm.getApplicationLabel(b).toString()));

        for (ApplicationInfo info : apps) {
            if (info.packageName.equals(getPackageName())) continue;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(shape(PANEL, 12));

            ImageView icon = new ImageView(this);
            try {
                icon.setImageDrawable(pm.getApplicationIcon(info));
            } catch (Exception ignored) {}

            row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

            TextView name = text(
                pm.getApplicationLabel(info).toString(), 15, WHITE);
            row.addView(name, new LinearLayout.LayoutParams(0, dp(55), 1));

            Button open = button("فتح", () -> {
                Intent intent = pm.getLaunchIntentForPackage(info.packageName);
                if (intent != null) {
                    try {
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(this, "تعذر فتح التطبيق",
                            Toast.LENGTH_SHORT).show();
                    }
                }
            });

            row.addView(open, new LinearLayout.LayoutParams(dp(80), dp(48)));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(62));
            p.setMargins(0, dp(4), 0, dp(4));
            content.addView(row, p);
        }
    }

    private void clicker() {
        heading("أدوات النقر");

        card("اختر سرعة النقر من 1 إلى 20 نقرة بالثانية.");

        TextView speedText = text("السرعة: " + speed, 20, RED);
        content.addView(speedText);

        SeekBar seek = new SeekBar(this);
        seek.setMax(19);
        seek.setProgress(speed - 1);
        content.addView(seek);

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean user) {
                    speed = p + 1;
                    speedText.setText("السرعة: " + speed + " نقرة/ثانية");
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });

        addAction("تشغيل النقر", () -> {
            running = true;
            Toast.makeText(this,
                "تم تفعيل اختيار سرعة النقر. خدمة النقر تحتاج إعداداً إضافياً.",
                Toast.LENGTH_LONG).show();
        });

        addAction("إيقاف النقر", () -> {
            running = false;
            Toast.makeText(this, "تم إيقاف النقر",
                Toast.LENGTH_SHORT).show();
        });

        card("زر النقر العادي وزر الرمي يحتاجان خدمة إمكانية الوصول حتى ينفذا اللمس فوق التطبيقات.");
        addAction("إعدادات إمكانية الوصول", () ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    }

    private void performance() {
        heading("الأداء");

        android.app.ActivityManager am =
            (android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE);

        if (am != null) {
            android.app.ActivityManager.MemoryInfo info =
                new android.app.ActivityManager.MemoryInfo();
            am.getMemoryInfo(info);
            card("الذاكرة المتاحة: " +
                (info.availMem / 1024 / 1024) + " MB");
        }

        card("الشركة: " + Build.MANUFACTURER);
        card("الجهاز: " + Build.MODEL);
        card("Android: " + Build.VERSION.RELEASE);
        card("أنوية المعالج: " +
            Runtime.getRuntime().availableProcessors());
    }

    private void settings() {
        heading("الإعدادات والصلاحيات");

        card("فعّل الصلاحيات المطلوبة من هنا.");

        addAction("السماح بالعرض فوق التطبيقات", () -> {
            if (Build.VERSION.SDK_INT >= 23) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });

        addAction("السماح بتعديل إعدادات النظام", () -> {
            if (Build.VERSION.SDK_INT >= 23) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });

        addAction("إعدادات إمكانية الوصول", () ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        addAction("معلومات التطبيق", () -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
