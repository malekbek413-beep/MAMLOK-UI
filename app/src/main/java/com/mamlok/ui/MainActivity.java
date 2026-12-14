package com.mamlok.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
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
    private static final int BG = Color.rgb(8, 7, 16);
    private static final int CARD = Color.rgb(24, 20, 38);
    private static final int PURPLE = Color.rgb(174, 133, 244);
    private static final int LILAC = Color.rgb(216, 192, 255);
    private TextView clockView, dateView;
    private final android.os.Handler handler = new android.os.Handler();
    private List<ResolveInfo> installedApps = new ArrayList<>();

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (clockView != null) {
                Date now = new Date();
                clockView.setText(DateFormat.getTimeInstance(DateFormat.SHORT).format(now));
                if (dateView != null) dateView.setText(DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault()).format(now));
                handler.postDelayed(this, 15000);
            }
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showHome();
    }
    @Override protected void onResume() { super.onResume(); handler.removeCallbacks(ticker); handler.post(ticker); }
    @Override protected void onPause() { handler.removeCallbacks(ticker); super.onPause(); }

    private GradientDrawable shape(int a, int b, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a,b});
        d.setCornerRadius(radius);
        d.setStroke(1, Color.argb(90, 190, 155, 255));
        return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); t.setPadding(8,8,8,8);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w,h); }

    private void showHome() {
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root=column(); root.setPadding(18,18,18,18); scroll.addView(root);
        LinearLayout top=row();
        LinearLayout clock=column(); clockView=text("",38,Color.WHITE,true); clockView.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        dateView=text("",13,Color.LTGRAY,false); dateView.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        clock.addView(clockView); clock.addView(dateView); top.addView(clock,new LinearLayout.LayoutParams(0,-2,1));
        TextView moon=text("☾",42,LILAC,true); top.addView(moon,lp(58,58)); root.addView(top);

        EditText search=new EditText(this); search.setSingleLine(true); search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.LTGRAY); search.setHint("⌕   Search apps...");
        search.setPadding(18,4,18,4); search.setBackground(shape(0xff211b31,0xff171323,32));
        LinearLayout.LayoutParams sp=lp(-1,52); sp.topMargin=18; sp.bottomMargin=16; root.addView(search,sp);
        search.setOnEditorActionListener((v,a,e)->{ showApps(search.getText().toString()); return true; });
        search.setOnClickListener(v -> showApps(""));

        LinearLayout hero=column(); hero.setGravity(Gravity.CENTER); hero.setPadding(14,16,14,16);
        hero.setBackground(shape(0xff39274f,0xff15101f,28));
        TextView skyline=text("☾\n✦       ♜       ✧       ♜\n\nMAMLOK UI",29,Color.WHITE,true);
        skyline.setLineSpacing(3,1); hero.addView(skyline,lp(-1,145));
        hero.addView(text("—  BEYOND TIME  —",11,LILAC,false));
        LinearLayout.LayoutParams hp=lp(-1,205); hp.bottomMargin=20; root.addView(hero,hp);

        TextView title=text("YOUR KINGDOM",12,LILAC,true); title.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        root.addView(title,lp(-1,34));
        String[][] apps={{"◈","Gallery","gallery"},{"◎","Camera","camera"},{"⚙","Settings","settings"},{"▷","Play Store","store"},
                         {"☎","Phone","phone"},{"●","Messages","messages"},{"◉","Chrome","chrome"},{"▶","YouTube","youtube"}};
        for(int r=0;r<2;r++){
            LinearLayout grid=row();
            for(int c=0;c<4;c++){
                String[] item=apps[r*4+c];
                LinearLayout tile=column(); tile.setGravity(Gravity.CENTER);
                TextView icon=text(item[0],29,LILAC,true); icon.setBackground(shape(0xff211a31,0xff100d18,20));
                tile.addView(icon,lp(62,62)); tile.addView(text(item[1],11,Color.WHITE,false));
                LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,104,1); tp.setMargins(3,5,3,7); grid.addView(tile,tp);
                tile.setOnClickListener(v -> openShortcut(item[2]));
            }
            root.addView(grid);
        }
        TextView all=text("⌃   ALL APPS",13,LILAC,true); root.addView(all,lp(-1,52));
        all.setOnClickListener(v->showApps(""));
        TextView footer=text("M A M L O K   •   KINGDOM OF IDEAS  ♛",10,0xffbba7d8,false);
        root.addView(footer,lp(-1,45));
        setContentView(scroll);
    }

    private void openShortcut(String key) {
        if(key.equals("settings")) { showSettings(); return; }
        String pkg="";
        if(key.equals("chrome")) pkg="com.android.chrome";
        if(key.equals("youtube")) pkg="com.google.android.youtube";
        if(key.equals("store")) pkg="com.android.vending";
        if(key.equals("camera")) { launchIntent(new Intent("android.media.action.IMAGE_CAPTURE")); return; }
        if(key.equals("gallery")) { launchIntent(new Intent(Intent.ACTION_VIEW, Uri.parse("content://media/internal/images/media"))); return; }
        if(key.equals("phone")) { launchIntent(new Intent(Intent.ACTION_DIAL)); return; }
        if(key.equals("messages")) { launchIntent(new Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_MESSAGING")); return; }
        if(!pkg.isEmpty()) {
            Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
            if(i!=null){startActivity(i);return;}
        }
        showApps("");
    }
    private void launchIntent(Intent i) {
        try { startActivity(i); } catch(Exception e) { showApps(""); }
    }

    private void showSettings() {
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(BG);
        LinearLayout root=column(); root.setPadding(18,20,18,24); scroll.addView(root);
        TextView heading=text("Settings",30,Color.WHITE,true); heading.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        root.addView(heading,lp(-1,62));
        EditText search=new EditText(this); search.setSingleLine(true); search.setHint("⌕   Search settings...");
        search.setTextColor(Color.WHITE); search.setHintTextColor(Color.LTGRAY); search.setBackground(shape(0xff211b31,0xff171323,28));
        root.addView(search,lp(-1,50));
        LinearLayout profile=row(); profile.setPadding(12,10,12,10); profile.setBackground(shape(0xff332442,0xff1b1727,25));
        TextView avatar=text("☾",36,LILAC,true); profile.addView(avatar,lp(68,68));
        LinearLayout info=column(); info.addView(text("MAMLOK",20,Color.WHITE,true)); info.addView(text("Kingdom of Ideas  ♛",12,LILAC,false));
        profile.addView(info,new LinearLayout.LayoutParams(0,-2,1)); root.addView(profile,withMargins(-1,92,0,18,0,14));
        addSettingGroup(root,new String[][]{{"◉","Wi-Fi","wifi"},{"ᛒ","Bluetooth","bluetooth"},{"▥","Mobile Networks","network"},{"✿","More Connections","connections"}});
        addSettingGroup(root,new String[][]{{"◈","Wallpaper & Style","wallpaper"},{"☼","Display & Brightness","display"},{"♫","Sounds & Vibration","sound"},{"▣","Notifications & Status Bar","notifications"}});
        addSettingGroup(root,new String[][]{{"⬡","Security & Privacy","security"},{"✿","Privacy Protection","privacy"},{"▤","Apps","apps"}});
        TextView back=text("←   BACK TO MAMLOK HOME",13,LILAC,true); root.addView(back,lp(-1,58)); back.setOnClickListener(v->showHome());
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){
                String q=s.toString().toLowerCase(Locale.ROOT);
                for(int i=0;i<root.getChildCount();i++){ View child=root.getChildAt(i); if(child instanceof LinearLayout && child!=profile) child.setVisibility(q.isEmpty() || child.toString().toLowerCase().contains(q)?View.VISIBLE:View.VISIBLE); }
            }
            public void afterTextChanged(Editable e){}
        });
        setContentView(scroll);
    }
    private LinearLayout.LayoutParams withMargins(int w,int h,int l,int t,int r,int b) {
        LinearLayout.LayoutParams p=lp(w,h); p.setMargins(l,t,r,b); return p;
    }
    private void addSettingGroup(LinearLayout root,String[][] entries) {
        LinearLayout group=column(); group.setPadding(12,5,12,5); group.setBackground(shape(0xff201a2e,0xff171421,22));
        for(String[] e:entries) {
            LinearLayout item=row(); TextView ico=text(e[0],20,LILAC,true); item.addView(ico,lp(46,48));
            TextView name=text(e[1],15,Color.WHITE,false); name.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
            item.addView(name,new LinearLayout.LayoutParams(0,48,1)); item.addView(text("›",23,0xffa99aba,false),lp(28,48));
            item.setOnClickListener(v->settingAction(e[2])); group.addView(item);
        }
        root.addView(group,withMargins(-1,-2,0,0,0,12));
    }
    private void settingAction(String key) {
        Intent i=new Intent(Settings.ACTION_SETTINGS);
        if(key.equals("wifi")) i=new Intent(Settings.ACTION_WIFI_SETTINGS);
        else if(key.equals("bluetooth")) i=new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
        else if(key.equals("display")) i=new Intent(Settings.ACTION_DISPLAY_SETTINGS);
        else if(key.equals("sound")) i=new Intent(Settings.ACTION_SOUND_SETTINGS);
        else if(key.equals("apps")) i=new Intent(Settings.ACTION_APPLICATION_SETTINGS);
        else if(key.equals("security") || key.equals("privacy")) i=new Intent(Settings.ACTION_SECURITY_SETTINGS);
        else if(key.equals("wallpaper")) i=new Intent(Intent.ACTION_SET_WALLPAPER);
        launchIntent(i);
    }

    private void showApps(String initial) {
        PackageManager pm=getPackageManager();
        Intent query=new Intent(Intent.ACTION_MAIN); query.addCategory(Intent.CATEGORY_LAUNCHER);
        installedApps=pm.queryIntentActivities(query,0);
        Collections.sort(installedApps,(a,b)->a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        LinearLayout page=column(); page.setPadding(18,20,18,16); page.setBackgroundColor(BG);
        TextView heading=text("MAMLOK  /  ALL APPS",22,LILAC,true); page.addView(heading,lp(-1,56));
        EditText search=new EditText(this); search.setSingleLine(true); search.setTextColor(Color.WHITE); search.setHintTextColor(Color.GRAY);
        search.setHint("Search installed apps"); search.setText(initial); search.setBackground(shape(0xff211b31,0xff171323,25));
        page.addView(search,lp(-1,52));
        ScrollView scroll=new ScrollView(this); LinearLayout list=column(); list.setPadding(0,12,0,12); scroll.addView(list);
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Runnable render=()->{
            list.removeAllViews(); String q=search.getText().toString().toLowerCase(Locale.ROOT); int count=0;
            for(ResolveInfo app:installedApps){
                String name=app.loadLabel(pm).toString(); if(!name.toLowerCase(Locale.ROOT).contains(q)||app.activityInfo.packageName.equals(getPackageName())) continue;
                LinearLayout item=row(); item.setPadding(12,5,12,5); item.setBackground(shape(0xff211b31,0xff171323,18));
                LinearLayout.LayoutParams p=lp(-1,62); p.bottomMargin=7; list.addView(item,p);
                ImageView icon=new ImageView(this); icon.setImageDrawable(app.loadIcon(pm)); item.addView(icon,lp(42,42));
                TextView label=text(name,15,Color.WHITE,false); label.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL); item.addView(label,new LinearLayout.LayoutParams(0,-1,1));
                item.setOnClickListener(v->{Intent launch=pm.getLaunchIntentForPackage(app.activityInfo.packageName);if(launch!=null)startActivity(launch);});
                count++;
            }
            if(count==0) list.addView(text("No apps found",14,Color.LTGRAY,false),lp(-1,60));
        };
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int b,int c){render.run();} public void afterTextChanged(Editable e){}});
        render.run();
        TextView back=text("←  BACK TO HOME",14,LILAC,true); page.addView(back,lp(-1,54)); back.setOnClickListener(v->showHome());
        setContentView(page);
    }
}
