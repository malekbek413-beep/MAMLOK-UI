package com.mamlok.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int background = Color.rgb(13, 14, 19);
    private final int gold = Color.rgb(218, 184, 112);
    private final int surface = Color.rgb(25, 26, 32);
    private final Handler clockHandler = new Handler();
    private TextView clockView;
    private TextView dateView;
    private List<ResolveInfo> installedApps = new ArrayList<>();

    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            if (clockView != null) {
                Date now = new Date();
                clockView.setText(DateFormat.getTimeInstance(DateFormat.SHORT).format(now));
                if (dateView != null) dateView.setText(DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault()).format(now));
                clockHandler.postDelayed(this, 15000);
            }
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        showHome();
    }

    @Override protected void onResume() {
        super.onResume();
        clockHandler.removeCallbacks(clockTick);
        clockHandler.post(clockTick);
    }

    @Override protected void onPause() {
        clockHandler.removeCallbacks(clockTick);
        super.onPause();
    }

    private GradientDrawable panel(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, Color.rgb(67, 62, 52));
        return d;
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        v.setPadding(12, 12, 12, 12);
        return v;
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(22, 28, 22, 18);
        root.setBackgroundColor(background);

        TextView brand = label("☾  MAMLOK", 30, gold, true);
        root.addView(brand, new LinearLayout.LayoutParams(-1, 72));
        root.addView(label("MAMLOK UI  •  1.0 BETA", 12, Color.LTGRAY, false));

        clockView = label("", 42, Color.WHITE, true);
        root.addView(clockView, new LinearLayout.LayoutParams(-1, 78));
        dateView = label("", 14, Color.LTGRAY, false);
        root.addView(dateView);

        TextView appsTitle = label("YOUR APPS", 13, gold, true);
        appsTitle.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(appsTitle, new LinearLayout.LayoutParams(-1, 54));

        String[] names = {"OPEN APP DRAWER", "WALLPAPERS", "MAMLOKIAN AI  •  COMING SOON"};
        for (int i = 0; i < names.length; i++) {
            final int action = i;
            TextView item = label(names[i], 15, i == 2 ? Color.GRAY : Color.WHITE, true);
            item.setBackground(panel(surface, 22));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 62);
            lp.bottomMargin = 12;
            root.addView(item, lp);
            item.setOnClickListener(v -> {
                if (action == 0) showApps();
                else if (action == 1) openWallpapers();
                else new AlertDialog.Builder(this)
                    .setTitle("MAMLOKIAN AI")
                    .setMessage("MAMLOKIAN MALEK and MAMLOKIAN MALAK are planned for a future release.")
                    .setPositiveButton("OK", null).show();
            });
        }

        TextView footer = label("ROYAL  •  SIMPLE  •  YOURS", 11, gold, false);
        root.addView(footer, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        clockHandler.removeCallbacks(clockTick);
        clockHandler.post(clockTick);
    }

    private void showApps() {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        installedApps = pm.queryIntentActivities(query, 0);
        Collections.sort(installedApps, new Comparator<ResolveInfo>() {
            @Override public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString());
            }
        });

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(20, 22, 20, 16);
        page.setBackgroundColor(background);

        TextView heading = label("MAMLOK  /  APP DRAWER", 21, gold, true);
        page.addView(heading, new LinearLayout.LayoutParams(-1, 58));

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.GRAY);
        search.setHint("Search installed apps");
        search.setPadding(18, 8, 18, 8);
        search.setBackground(panel(surface, 18));
        page.addView(search, new LinearLayout.LayoutParams(-1, 52));

        ScrollView scroll = new ScrollView(this);
        LinearLayout appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        appList.setPadding(0, 12, 0, 12);
        scroll.addView(appList);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Runnable renderApps = () -> {
            appList.removeAllViews();
            String filter = search.getText().toString().trim().toLowerCase(Locale.ROOT);
            int shown = 0;
            for (ResolveInfo info : installedApps) {
                String title = info.loadLabel(pm).toString();
                if (!title.toLowerCase(Locale.ROOT).contains(filter)) continue;
                if (info.activityInfo.packageName.equals(getPackageName())) continue;

                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(12, 5, 12, 5);
                row.setBackground(panel(surface, 16));
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, 64);
                rowParams.bottomMargin = 8;
                appList.addView(row, rowParams);

                ImageView icon = new ImageView(this);
                icon.setImageDrawable(info.loadIcon(pm));
                row.addView(icon, new LinearLayout.LayoutParams(42, 42));
                TextView name = label(title, 16, Color.WHITE, false);
                name.setGravity(Gravity.CENTER_VERTICAL);
                row.addView(name, new LinearLayout.LayoutParams(0, -1, 1));
                row.setOnClickListener(v -> {
                    Intent launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName);
                    if (launch != null) startActivity(launch);
                });
                shown++;
            }
            if (shown == 0) {
                TextView empty = label("No apps found", 15, Color.LTGRAY, false);
                appList.addView(empty, new LinearLayout.LayoutParams(-1, 70));
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { renderApps.run(); }
            @Override public void afterTextChanged(Editable e) {}
        });
        renderApps.run();

        TextView back = label("←  BACK TO HOME", 14, gold, true);
        page.addView(back, new LinearLayout.LayoutParams(-1, 54));
        back.setOnClickListener(v -> showHome());
        setContentView(page);
    }

    private void openWallpapers() {
        Intent intent = new Intent(Intent.ACTION_SET_WALLPAPER);
        try {
            startActivity(Intent.createChooser(intent, "Choose wallpaper"));
        } catch (Exception e) {
            new AlertDialog.Builder(this)
                .setMessage("Wallpaper picker is not available on this device.")
                .setPositiveButton("OK", null).show();
        }
    }
}
