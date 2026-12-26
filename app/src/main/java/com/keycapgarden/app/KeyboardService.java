package com.keycapgarden.app;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.provider.Settings;
import java.util.ArrayList;
import java.util.List;

public class KeyboardService extends InputMethodService {
    private boolean english = false;
    private boolean symbols = false;
    private LinearLayout root;
    private MediaPlayer player;
    private SharedPreferences prefs;

    @Override public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("my_key_garden", MODE_PRIVATE);
    }

    @Override public View onCreateInputView() {
        buildKeyboard();
        return root;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(9));
        d.setStroke(dp(1), 0xFFD8DED2);
        return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private void buildKeyboard() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(5), dp(6), dp(5), dp(7));
        root.setBackgroundColor(0xFFF0F3EB);
        addToolbar();
        String layout = prefs.getString("layout", "두벌식");
        if (symbols) {
            addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"});
            addRow(new String[]{"@","#","$","%","&","-","+","(",")","/"});
        } else if (english) {
            addRow(new String[]{"q","w","e","r","t","y","u","i","o","p"});
            addRow(new String[]{"a","s","d","f","g","h","j","k","l"});
            addRow(new String[]{"⇧","z","x","c","v","b","n","m","⌫"});
        } else if ("천지인".equals(layout)) {
            addRow(new String[]{"ㅣ","ㆍ","ㅡ","⌫"});
            addRow(new String[]{"ㄱㅋ","ㄴㄹ","ㄷㅌ","ㅂㅍ"});
            addRow(new String[]{"ㅅㅎ","ㅈㅊ","ㅇㅁ","ㅠㅜ"});
        } else if ("단모음".equals(layout)) {
            addRow(new String[]{"ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"});
            addRow(new String[]{"ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"});
            addRow(new String[]{"ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ","⌫"});
        } else {
            addRow(new String[]{"ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"});
            addRow(new String[]{"ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"});
            addRow(new String[]{"⇧","ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ","⌫"});
        }
        addBottomRow();
    }

    private void addToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        String[] labels = {"😊","📋","번역","⚙"};
        for (String s: labels) {
            Button b = key(s, 12);
            bar.addView(b, new LinearLayout.LayoutParams(0, dp(37), 1));
            b.setOnClickListener(v -> {
                if ("😊".equals(s)) insert("😀 😍 🥰 😂 😊 🌷 ✨ ❤️ ");
                else if ("📋".equals(s)) pasteClipboard();
                else if ("번역".equals(s)) insert("[번역 기능은 다음 업데이트에서 연결됩니다] ");
                else {
                    try { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch(Exception ignored) {}
                }
            });
        }
        root.addView(bar);
    }

    private void addRow(String[] keys) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (String label: keys) {
            Button b = key(label, label.length()>1?12:16);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(43), 1);
            lp.setMargins(dp(2), dp(3), dp(2), dp(3));
            row.addView(b, lp);
            b.setOnClickListener(v -> handle(label));
        }
        root.addView(row);
    }

    private Button key(String label, int size) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(size); b.setTextColor(0xFF344333);
        b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setPadding(0,0,0,0); b.setMinWidth(0); b.setMinimumWidth(0);
        b.setBackground(shape(0xFFFFFEFA));
        return b;
    }

    private void addBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        String[] labels = {"?123", english ? "한/영" : "한/영", "🌐", "쉼표", "띄어쓰기", ".", "↵"};
        float[] weights = {1.2f,1.1f,0.9f,0.8f,3.2f,0.8f,1.1f};
        for (int i=0;i<labels.length;i++) {
            final String s=labels[i];
            Button b=key(s, s.length()>3?11:13);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(43),weights[i]);
            lp.setMargins(dp(2),dp(3),dp(2),dp(2)); row.addView(b,lp);
            b.setOnClickListener(v -> {
                if ("?123".equals(s)) { symbols=!symbols; buildKeyboard(); }
                else if ("한/영".equals(s) || "🌐".equals(s)) { english=!english; symbols=false; buildKeyboard(); }
                else if ("띄어쓰기".equals(s)) insert(" ");
                else if ("쉼표".equals(s)) insert(",");
                else if (".".equals(s)) insert(".");
                else if ("↵".equals(s)) { InputConnection ic=getCurrentInputConnection(); if(ic!=null) ic.commitText("\n",1); }
            });
        }
        root.addView(row);
    }

    private void handle(String s) {
        if ("⌫".equals(s)) { InputConnection ic=getCurrentInputConnection(); if(ic!=null) ic.deleteSurroundingText(1,0); return; }
        if ("⇧".equals(s)) return;
        if (s.length()>1 && !english) {
            // Multi-character Cheonjiin keys are shown as selectable syllable groups.
            insert(s.substring(0,1)); return;
        }
        insert(s);
    }
    private void insert(String s) {
        InputConnection ic=getCurrentInputConnection();
        if(ic!=null) ic.commitText(s,1);
        String sound=prefs.getString("sound_uri","");
        if(!sound.isEmpty()) {
            try {
                if(player!=null) { player.release(); player=null; }
                player=MediaPlayer.create(this, Uri.parse(sound));
                if(player!=null) player.start();
            } catch(Exception ignored) {}
        }
    }
    private void pasteClipboard() {
        try {
            ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            if(cm!=null && cm.hasPrimaryClip()) {
                ClipData clip=cm.getPrimaryClip();
                if(clip!=null && clip.getItemCount()>0) {
                    CharSequence text=clip.getItemAt(0).coerceToText(this);
                    if(text!=null) insert(text.toString());
                }
            }
        } catch(Exception ignored) {}
    }
    @Override public void onDestroy() {
        if(player!=null) { player.release(); player=null; }
        super.onDestroy();
    }
}
