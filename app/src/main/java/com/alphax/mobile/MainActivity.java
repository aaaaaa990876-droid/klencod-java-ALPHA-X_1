
package com.alphax.mobile;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    private final int BG = 0xFF080A10;
    private final int PANEL = 0xFF171B27;
    private final int PANEL2 = 0xFF222938;
    private final int RED = 0xFFFF303F;
    private final int WHITE = Color.WHITE;
    private final int MUTED = 0xFF9BA5B8;

    private LinearLayout gameList;
    private TextView selectedName;
    private TextView overlayStatus;
    private TextView writeStatus;
    private TextView ramStatus;

    private String selectedPackage = "";
    private String selectedLabel = "لم تختر لعبة بعد";

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable refreshTask;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        setRequestedOrientation(
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        );

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        prefs = getSharedPreferences("ALPHA_X", MODE_PRIVATE);

        selectedPackage = prefs.getString("selected_package", "");
        selectedLabel = prefs.getString("selected_label", "لم تختر لعبة بعد");

        splash();

        handler.postDelayed(() -> dashboard(), 1800);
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

    private GradientDrawable borderShape(int color, int stroke) {
        GradientDrawable d = shape(color, 16);
        d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(10), dp(7), dp(10), dp(7));
        return t;
    }

    private Button button(String value, Runnable action, boolean primary) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(WHITE);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(5), 0, dp(5), 0);
        b.setBackground(shape(primary ? RED : PANEL2, 13));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(10), dp(10), dp(10), dp(10));
        p.setBackground(borderShape(PANEL, 0xFF303849));
        return p;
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

        TextView welcome = text("مرحباً بك في عالم ALPHA X", 18, WHITE);
        welcome.setGravity(Gravity.CENTER);
        page.addView(welcome);

        TextView dev = text("المطور علي 👑", 15, RED);
        dev.setGravity(Gravity.CENTER);
        page.addView(dev);

        setContentView(page);
    }

    private void dashboard() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(9), dp(7), dp(9), dp(7));
        root.setBackgroundColor(BG);

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(10), 0, dp(10), 0);
        header.setBackground(shape(PANEL, 13));

        TextView developer = text("👑 المطور علي", 15, RED);
        developer.setTypeface(null, Typeface.BOLD);
        header.addView(developer,
            new LinearLayout.LayoutParams(0, dp(48), 1));

        TextView logo = text("ALPHA X", 22, WHITE);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        header.addView(logo);

        root.addView(header,
            new LinearLayout.LayoutParams(-1, dp(48)));

        // MAIN HORIZONTAL AREA
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setPadding(0, dp(8), 0, 0);

        // LEFT: GAMES
        LinearLayout left = panel();

        TextView gamesTitle = text("ألعابي", 19, RED);
        gamesTitle.setTypeface(null, Typeface.BOLD);
        left.addView(gamesTitle);

        left.addView(button("＋ إضافة لعبة", this::chooseApp, true),
            new LinearLayout.LayoutParams(-1, dp(43)));

        TextView gamesHint = text("اختر اللعبة لتشغيلها", 11, MUTED);
        left.addView(gamesHint);

        ScrollView gameScroll = new ScrollView(this);
        gameList = new LinearLayout(this);
        gameList.setOrientation(LinearLayout.VERTICAL);
        gameList.setPadding(0, dp(5), 0, dp(5));
        gameScroll.addView(gameList);

        left.addView(gameScroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        // CENTER: SELECTED GAME
        LinearLayout center = panel();
        center.setGravity(Gravity.CENTER);
        center.setBackground(borderShape(0xFF111722, RED));

        TextView centerLogo = text("ALPHA X", 28, RED);
        centerLogo.setTypeface(null, Typeface.BOLD);
        centerLogo.setGravity(Gravity.CENTER);
        center.addView(centerLogo);

        TextView gameLabel = text("اللعبة المختارة", 13, MUTED);
        gameLabel.setGravity(Gravity.CENTER);
        center.addView(gameLabel);

        selectedName = text(selectedLabel, 20, WHITE);
        selectedName.setTypeface(null, Typeface.BOLD);
        selectedName.setGravity(Gravity.CENTER);
        center.addView(selectedName);

        TextView description = text(
            "اختر لعبتك من القائمة ثم اضغط بدء اللعب",
            12, MUTED
        );
        description.setGravity(Gravity.CENTER);
        center.addView(description);

        View gap = new View(this);
        center.addView(gap, new LinearLayout.LayoutParams(1, dp(12)));

        center.addView(button("▶  بدء اللعب", this::startSelectedGame, true),
            new LinearLayout.LayoutParams(dp(190), dp(52)));

        center.addView(button("تحديث قائمة الألعاب", this::refreshGames, false),
            new LinearLayout.LayoutParams(dp(190), dp(43)));

        // RIGHT: TOOLS AND PERMISSIONS
        LinearLayout right = panel();

        TextView toolsTitle = text("الأدوات والصلاحيات", 17, RED);
        toolsTitle.setTypeface(null, Typeface.BOLD);
        right.addView(toolsTitle);

        right.addView(text("حالة الجهاز", 13, WHITE));

        ramStatus = text("الذاكرة: ...", 12, MUTED);
        right.addView(ramStatus);

        overlayStatus = text("", 12, MUTED);
        right.addView(overlayStatus);

        writeStatus = text("", 12, MUTED);
        right.addView(writeStatus);

        View line = new View(this);
        line.setBackgroundColor(0xFF303849);
        right.addView(line,
            new LinearLayout.LayoutParams(-1, dp(1)));

        right.addView(text("إعدادات الأدوات", 13, WHITE));

        right.addView(button("إذن الظهور فوق التطبيقات",
            this::overlayPermission, false),
            new LinearLayout.LayoutParams(-1, dp(40)));

        right.addView(button("إذن تعديل إعدادات النظام",
            this::writePermission, false),
            new LinearLayout.LayoutParams(-1, dp(40)));

        right.addView(button("إمكانية الوصول",
            this::accessibilitySettings, false),
            new LinearLayout.LayoutParams(-1, dp(40)));

        right.addView(button("معلومات التطبيق",
            this::appInfo, false),
            new LinearLayout.LayoutParams(-1, dp(40)));

        TextView note = text(
            "النقر والرمي العائم يحتاجان ربط خدمة إمكانية الوصول.",
            10, MUTED
        );
        right.addView(note);

        // PANEL WIDTHS
        body.addView(left,
            new LinearLayout.LayoutParams(0, -1, 0.27f));

        LinearLayout.LayoutParams centerParams =
            new LinearLayout.LayoutParams(0, -1, 0.46f);
        centerParams.setMargins(dp(7), 0, dp(7), 0);
        body.addView(center, centerParams);

        body.addView(right,
            new LinearLayout.LayoutParams(0, -1, 0.27f));

        root.addView(body,
            new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);

        refreshGames();
        refreshStatus();
        startStatusRefresh();
    }

    // APP PICKER
    private void chooseApp() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> apps =
            pm.queryIntentActivities(intent, 0);

        Collections.sort(apps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()
            )
        );

        ArrayList<ResolveInfo> usable = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();

        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName;

            if (pkg.equals(getPackageName())) continue;

            usable.add(info);
            names.add(info.loadLabel(pm).toString());
        }

        if (usable.isEmpty()) {
            Toast.makeText(this, "ماكو تطبيقات قابلة للتشغيل",
                Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("اختار اللعبة أو التطبيق")
            .setItems(names.toArray(new String[0]), (dialog, which) -> {
                ResolveInfo info = usable.get(which);

                selectedPackage = info.activityInfo.packageName;
                selectedLabel = info.loadLabel(pm).toString();

                prefs.edit()
                    .putString("selected_package", selectedPackage)
                    .putString("selected_label", selectedLabel)
                    .apply();

                refreshGames();

                Toast.makeText(this, "تم اختيار " + selectedLabel,
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    private void refreshGames() {
        if (gameList == null) return;

        gameList.removeAllViews();

        if (selectedPackage == null || selectedPackage.isEmpty()) {
            TextView empty = text("ماكو لعبة مضافة حالياً", 12, MUTED);
            gameList.addView(empty);
            return;
        }

        if (!isInstalled(selectedPackage)) {
            selectedPackage = "";
            selectedLabel = "لم تختر لعبة بعد";

            prefs.edit()
                .remove("selected_package")
                .remove("selected_label")
                .apply();

            selectedName.setText(selectedLabel);
            return;
        }

        Button game = button(
            "●  " + selectedLabel,
            () -> {
                selectedName.setText(selectedLabel);
                Toast.makeText(this, "تم تحديد " + selectedLabel,
                    Toast.LENGTH_SHORT).show();
            },
            true
        );

        gameList.addView(game,
            new LinearLayout.LayoutParams(-1, dp(48)));

        Button remove = button("إزالة اللعبة المختارة", () -> {
            selectedPackage = "";
            selectedLabel = "لم تختر لعبة بعد";

            prefs.edit()
                .remove("selected_package")
                .remove("selected_label")
                .apply();

            selectedName.setText(selectedLabel);
            refreshGames();
        }, false);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(42));
        p.setMargins(0, dp(5), 0, 0);
        gameList.addView(remove, p);

        selectedName.setText(selectedLabel);
    }

    private boolean isInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void startSelectedGame() {
        if (selectedPackage == null || selectedPackage.isEmpty()) {
            Toast.makeText(this, "أضف لعبة أولاً",
                Toast.LENGTH_SHORT).show();
            chooseApp();
            return;
        }

        Intent launch =
            getPackageManager().getLaunchIntentForPackage(selectedPackage);

        if (launch == null) {
            Toast.makeText(this, "تعذر فتح اللعبة",
                Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        } catch (Exception e) {
            Toast.makeText(this, "حدث خطأ أثناء فتح اللعبة",
                Toast.LENGTH_SHORT).show();
        }
    }

    // PERMISSIONS
    private void overlayPermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "إذن الظهور فوق التطبيقات مفعّل",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            } catch (Exception e) {
                openAppDetails();
            }
        }
    }

    private void writePermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (Settings.System.canWrite(this)) {
                Toast.makeText(this, "إذن تعديل النظام مفعّل",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            } catch (Exception e) {
                openAppDetails();
            }
        }
    }

    private void accessibilitySettings() {
        try {
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS
            ));
        } catch (Exception e) {
            openAppDetails();
        }
    }

    private void appInfo() {
        openAppDetails();
    }

    private void openAppDetails() {
        try {
            Intent i = new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            );
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Exception ignored) {}
    }

    // DEVICE STATUS
    private void refreshStatus() {
        if (Build.VERSION.SDK_INT >= 23) {
            overlayStatus.setText(
                "الظهور فوق التطبيقات: " +
                (Settings.canDrawOverlays(this) ? "مفعّل ✓" : "غير مفعّل")
            );

            writeStatus.setText(
                "تعديل إعدادات النظام: " +
                (Settings.System.canWrite(this) ? "مفعّل ✓" : "غير مفعّل")
            );
        }

        ActivityManager am =
            (ActivityManager)getSystemService(ACTIVITY_SERVICE);

        if (am != null) {
            ActivityManager.MemoryInfo info =
                new ActivityManager.MemoryInfo();

            am.getMemoryInfo(info);

            ramStatus.setText(
                "الذاكرة المتاحة: " +
                (info.availMem / 1024 / 1024) + " MB"
            );
        }
    }

    private void startStatusRefresh() {
        refreshTask = new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) {
                    refreshStatus();
                    handler.postDelayed(this, 3000);
                }
            }
        };

        handler.post(refreshTask);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (overlayStatus != null) {
            refreshStatus();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
