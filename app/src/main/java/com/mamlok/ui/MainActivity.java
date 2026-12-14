package com.mamlok.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {
    private final int background = Color.rgb(13, 14, 19);
    private final int gold = Color.rgb(218, 184, 112);
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        showHome();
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
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(22, 28, 22, 18);
        root.setBackgroundColor(background);

        TextView brand = label("☾  MAMLOK", 30, gold, true);
        root.addView(brand, new LinearLayout.LayoutParams(-1, 72));
        TextView edition = label("MAMLOK UI  •  1.0 BETA", 12, Color.LTGRAY, false);
        root.addView(edition);

        TextView clock = label(DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date()), 42, Color.WHITE, true);
        root.addView(clock, new LinearLayout.LayoutParams(-1, 78));
        TextView date = label(DateFormat.getDateInstance(DateFormat.FULL).format(new Date()), 14, Color.LTGRAY, false);
        root.addView(date);

        TextView appsTitle = label("YOUR APPS", 13, gold, true);
        appsTitle.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(appsTitle, new LinearLayout.LayoutParams(-1, 54));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        String[] names = {"OPEN APP DRAWER", "WALLPAPERS", "MAMLOKIAN AI  •  COMING SOON"};
        for (int i = 0; i < names.length; i++) {
            final int action = i;
            TextView item = label(names[i], 15, i == 2 ? Color.GRAY : Color.WHITE, true);
            item.setBackground(panel(Color.rgb(25, 26, 32), 22));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 62);
            lp.bottomMargin = 12;
            actions.addView(item, lp);
            item.setOnClickListener(v -> {
                if (action == 0) showApps();
                else if (action == 1) openWallpapers();
                else new AlertDialog.Builder(this).setMessage("MAMLOKIAN AI is planned for a future release.")
                    .setPositiveButton("OK", null).show();
            });
        }
        root.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        TextView footer = label("ROYAL • SIMPLE • YOURS", 11, gold, false);
        root.addView(footer, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private void showApps() {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(20, 24, 20, 20);
        list.setBackgroundColor(background);
        TextView heading = label("INSTALLED APPS", 22, gold, true);
        list.addView(heading);
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        for (android.content.pm.ResolveInfo info : pm.queryIntentActivities(query, 0)) {
            String packageName = info.activityInfo.packageName;
            if (packageName.equals(getPackageName())) continue;
            TextView app = label(info.loadLabel(pm).toString(), 17, Color.WHITE, false);
            app.setGravity(Gravity.CENTER_VERTICAL);
            list.addView(app, new LinearLayout.LayoutParams(-1, 52));
            app.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(packageName);
                if (launch != null) startActivity(launch);
            });
        }
        TextView back = label("← BACK TO HOME", 14, gold, true);
        list.addView(back);
        back.setOnClickListener(v -> showHome());
        setContentView(list);
    }

    private void openWallpapers() {
        Intent intent = new Intent(Intent.ACTION_SET_WALLPAPER);
        try { startActivity(Intent.createChooser(intent, "Choose wallpaper")); }
        catch (Exception e) {
            new AlertDialog.Builder(this).setMessage("Wallpaper picker is not available on this device.")
                .setPositiveButton("OK", null).show();
        }
    }
}
