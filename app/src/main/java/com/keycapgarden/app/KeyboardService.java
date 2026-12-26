package com.keycapgarden.app;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.content.Intent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.provider.Settings;

public class KeyboardService extends InputMethodService {
    private boolean english=false, symbols=false;
    private LinearLayout root;
    private MediaPlayer player;
    private SharedPreferences prefs;
    private int cho=-1, jung=-1, jong=0;
    private static final String[] L={"ㄱ","ㄲ","ㄴ","ㄷ","ㄸ","ㄹ","ㅁ","ㅂ","ㅃ","ㅅ","ㅆ","ㅇ","ㅈ","ㅉ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"};
    private static final String[] V={"ㅏ","ㅐ","ㅑ","ㅒ","ㅓ","ㅔ","ㅕ","ㅖ","ㅗ","ㅘ","ㅙ","ㅚ","ㅛ","ㅜ","ㅝ","ㅞ","ㅟ","ㅠ","ㅡ","ㅢ","ㅣ"};
    private static final String[] T={"","ㄱ","ㄲ","ㄳ","ㄴ","ㄵ","ㄶ","ㄷ","ㄹ","ㄺ","ㄻ","ㄼ","ㄽ","ㄾ","ㄿ","ㅀ","ㅁ","ㅂ","ㅄ","ㅅ","ㅆ","ㅇ","ㅈ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"};
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(){super.onCreate();prefs=getSharedPreferences("my_key_garden",MODE_PRIVATE);}
    @Override public View onCreateInputView(){buildKeyboard();return root;}
    private GradientDrawable shape(){GradientDrawable d=new GradientDrawable();d.setColor(0xFFFFFEFA);d.setCornerRadius(dp(9));d.setStroke(dp(1),0xFFD8DED2);return d;}
    private Button key(String s,int size){Button b=new Button(this);b.setText(s);b.setTextSize(size);b.setTextColor(0xFF344333);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setBackground(shape());return b;}
    private void buildKeyboard(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(5),dp(6),dp(5),dp(7));root.setBackgroundColor(0xFFF0F3EB);
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);
        String[] tools={"😊","📋","번역","⚙"};
        for(String s:tools){Button b=key(s,12);bar.addView(b,new LinearLayout.LayoutParams(0,dp(37),1));b.setOnClickListener(v->{if(s.equals("😊"))commitDirect("😀 😍 🥰 😂 😊 🌷 ✨ ❤️ ");else if(s.equals("📋"))pasteClipboard();else if(s.equals("번역"))commitDirect("번역 기능은 아직 준비 중입니다.");else try{startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});}
        root.addView(bar);
        String layout=prefs.getString("layout","두벌식");
        if(symbols){row(new String[]{"1","2","3","4","5","6","7","8","9","0"});row(new String[]{"@","#","$","%","&","-","+","(",")","/"});}
        else if(english){row(new String[]{"q","w","e","r","t","y","u","i","o","p"});row(new String[]{"a","s","d","f","g","h","j","k","l"});row(new String[]{"⇧","z","x","c","v","b","n","m","⌫"});}
        else if(layout.equals("천지인")){row(new String[]{"ㅣ","ㆍ","ㅡ","⌫"});row(new String[]{"ㄱㅋ","ㄴㄹ","ㄷㅌ","ㅂㅍ"});row(new String[]{"ㅅㅎ","ㅈㅊ","ㅇㅁ","ㅠㅜ"});}
        else if(layout.equals("단모음")){row(new String[]{"ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"});row(new String[]{"ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"});row(new String[]{"ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ","⌫"});}
        else{row(new String[]{"ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"});row(new String[]{"ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"});row(new String[]{"⇧","ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ","⌫"});}
        LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);
        String[] labels={"?123","한/영","🌐",",","띄어쓰기",".","↵"};float[] weights={1.2f,1.1f,.9f,.8f,3.2f,.8f,1.1f};
        for(int i=0;i<labels.length;i++){final String s=labels[i];Button b=key(s,s.length()>3?11:13);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(43),weights[i]);lp.setMargins(dp(2),dp(3),dp(2),dp(2));bottom.addView(b,lp);b.setOnClickListener(v->{if(s.equals("?123")){flush();symbols=!symbols;buildKeyboard();}else if(s.equals("한/영")||s.equals("🌐")){flush();english=!english;symbols=false;buildKeyboard();}else if(s.equals("띄어쓰기"))commitDirect(" ");else if(s.equals("↵")){flush();InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText("\n",1);}else commitDirect(s);});}
        root.addView(bottom);
    }
    private void row(String[] keys){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);for(String s:keys){Button b=key(s,s.length()>1?12:16);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(43),1);lp.setMargins(dp(2),dp(3),dp(2),dp(3));r.addView(b,lp);b.setOnClickListener(v->handle(s));}root.addView(r);}
    private int find(String[] a,String s){for(int i=0;i<a.length;i++)if(a[i].equals(s))return i;return -1;}
    private int combineV(int a,int b){String[][] pairs={{"ㅗ","ㅏ","ㅘ"},{"ㅗ","ㅐ","ㅙ"},{"ㅗ","ㅣ","ㅚ"},{"ㅜ","ㅓ","ㅝ"},{"ㅜ","ㅔ","ㅞ"},{"ㅜ","ㅣ","ㅟ"},{"ㅡ","ㅣ","ㅢ"},{"ㅏ","ㅣ","ㅐ"},{"ㅓ","ㅣ","ㅔ"}};String x=V[a],y=V[b];for(String[] p:pairs)if(p[0].equals(x)&&p[1].equals(y))return find(V,p[2]);return -1;}
    private int finalFor(int l){String c=L[l];return find(T,c);}
    private String syllable(){if(cho<0)return jung>=0?V[jung]:"";if(jung<0)return L[cho];return String.valueOf((char)(0xAC00+(cho*21+jung)*28+jong));}
    private void showComposition(){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.setComposingText(syllable(),1);}
    private void flush(){if(cho!=-1||jung!=-1){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.finishComposingText();}cho=-1;jung=-1;jong=0;}
    private void typeConsonant(String s){int l=find(L,s);if(l<0){commitDirect(s);return;}if(cho<0){cho=l;showComposition();return;}if(jung<0){flush();cho=l;showComposition();return;}if(jong==0){int t=finalFor(l);if(t>0){jong=t;showComposition();}else{flush();cho=l;showComposition();}return;}flush();cho=l;showComposition();}
    private void typeVowel(String s){int v=find(V,s);if(v<0){commitDirect(s);return;}if(cho<0){cho=11;jung=v;showComposition();return;}if(jung<0){jung=v;showComposition();return;}if(jong==0){int cv=combineV(jung,v);if(cv>=0){jung=cv;showComposition();}else{flush();cho=11;jung=v;showComposition();}return;}int oldCho=cho;int oldJong=jong;String finalChar=T[oldJong];int nextL=find(L,finalChar);if(oldJong==1||oldJong==4||oldJong==8||oldJong==16||oldJong==17||oldJong==19||oldJong==21||oldJong==22||oldJong==23||oldJong==24||oldJong==25||oldJong==26||oldJong==27){jong=0;showComposition();flush();cho=nextL;jung=v;showComposition();}else{flush();cho=11;jung=v;showComposition();}}
    private void handle(String s){if(s.equals("⌫")){if(cho!=-1||jung!=-1){flush();InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.deleteSurroundingText(1,0);}else{InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.deleteSurroundingText(1,0);}return;}if(s.equals("⇧"))return;if(english||symbols){commitDirect(s);return;}if(s.length()>1){if(prefs.getString("layout","두벌식").equals("천지인")){String c=s.substring(0,1);typeConsonant(c);}else commitDirect(s);return;}if(find(L,s)>=0)typeConsonant(s);else if(find(V,s)>=0)typeVowel(s);else commitDirect(s);}
    private void commitDirect(String s){flush();InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(s,1);playSound();}
    private void playSound(){String u=prefs.getString("sound_uri","");if(u.isEmpty())return;try{if(player!=null){player.release();player=null;}player=MediaPlayer.create(this,Uri.parse(u));if(player!=null)player.start();}catch(Exception ignored){}}
    private void pasteClipboard(){try{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null&&cm.hasPrimaryClip()){ClipData c=cm.getPrimaryClip();if(c!=null&&c.getItemCount()>0){CharSequence t=c.getItemAt(0).coerceToText(this);if(t!=null)commitDirect(t.toString());}}}catch(Exception ignored){}}
    @Override public void onDestroy(){if(player!=null){player.release();player=null;}super.onDestroy();}
}