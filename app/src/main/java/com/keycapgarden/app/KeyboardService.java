package com.keycapgarden.app;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import java.io.InputStream;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.os.Handler;
import android.os.Looper;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;
import android.content.Intent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.provider.Settings;
import java.util.HashMap;
import java.util.Map;

public class KeyboardService extends InputMethodService {
    private boolean english=false, symbols=false, shifted=false, emojiMode=false, translationMode=false;
    private LinearLayout root;
    private MediaPlayer player;
    private SharedPreferences prefs;
    private int cho=-1, jung=-1, jong=0;
    private static final String[] L={"ㄱ","ㄲ","ㄴ","ㄷ","ㄸ","ㄹ","ㅁ","ㅂ","ㅃ","ㅅ","ㅆ","ㅇ","ㅈ","ㅉ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"};
    private static final String[] V={"ㅏ","ㅐ","ㅑ","ㅒ","ㅓ","ㅔ","ㅕ","ㅖ","ㅗ","ㅘ","ㅙ","ㅚ","ㅛ","ㅜ","ㅝ","ㅞ","ㅟ","ㅠ","ㅡ","ㅢ","ㅣ"};
    private static final String[] T={"","ㄱ","ㄲ","ㄳ","ㄴ","ㄵ","ㄶ","ㄷ","ㄹ","ㄺ","ㄻ","ㄼ","ㄽ","ㄾ","ㄿ","ㅀ","ㅁ","ㅂ","ㅄ","ㅅ","ㅆ","ㅇ","ㅈ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"};
    private static final Map<String,String> DOUBLE_FINAL=new HashMap<>();
    private static final Map<String,String> VOWELS=new HashMap<>();
    static {
        DOUBLE_FINAL.put("ㄱㅅ","ㄳ"); DOUBLE_FINAL.put("ㄴㅈ","ㄵ"); DOUBLE_FINAL.put("ㄴㅎ","ㄶ");
        DOUBLE_FINAL.put("ㄹㄱ","ㄺ"); DOUBLE_FINAL.put("ㄹㅁ","ㄻ"); DOUBLE_FINAL.put("ㄹㅂ","ㄼ");
        DOUBLE_FINAL.put("ㄹㅅ","ㄽ"); DOUBLE_FINAL.put("ㄹㅌ","ㄾ"); DOUBLE_FINAL.put("ㄹㅍ","ㄿ");
        DOUBLE_FINAL.put("ㄹㅎ","ㅀ"); DOUBLE_FINAL.put("ㅂㅅ","ㅄ");
        VOWELS.put("ㅗㅏ","ㅘ"); VOWELS.put("ㅗㅐ","ㅙ"); VOWELS.put("ㅗㅣ","ㅚ");
        VOWELS.put("ㅜㅓ","ㅝ"); VOWELS.put("ㅜㅔ","ㅞ"); VOWELS.put("ㅜㅣ","ㅟ");
        VOWELS.put("ㅡㅣ","ㅢ"); VOWELS.put("ㅏㅣ","ㅐ"); VOWELS.put("ㅓㅣ","ㅔ");
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(){super.onCreate();prefs=getSharedPreferences("my_key_garden",MODE_PRIVATE);}
    @Override public void onStartInput(EditorInfo attribute, boolean restarting){super.onStartInput(attribute,restarting);flush();resetComposer();}
    @Override public void onFinishInput(){flush();resetComposer();super.onFinishInput();}
    @Override public View onCreateInputView(){buildKeyboard();return root;}
    private void resetComposer(){cho=-1;jung=-1;jong=0;shifted=false;emojiMode=false;}
    private void applyKeyboardBackground(){
        String uri=prefs.getString("background_uri","");
        if(uri.isEmpty()){root.setBackgroundColor(0xFFF0F3EB);return;}
        try(InputStream in=getContentResolver().openInputStream(Uri.parse(uri))){
            Bitmap bitmap=BitmapFactory.decodeStream(in);
            if(bitmap!=null){BitmapDrawable bg=new BitmapDrawable(getResources(),bitmap);bg.setGravity(Gravity.FILL);root.setBackground(bg);}
            else root.setBackgroundColor(0xFFF0F3EB);
        }catch(Exception e){root.setBackgroundColor(0xFFF0F3EB);}
    }
    private GradientDrawable shape(){GradientDrawable d=new GradientDrawable();d.setColor(0xFFFFFEFA);d.setCornerRadius(dp(9));d.setStroke(dp(1),0xFFD8DED2);return d;}
    private Button key(String s,int size){Button b=new Button(this);b.setText(s);b.setTextSize(size);b.setTextColor(0xFF344333);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setBackground(shape());return b;}
    private void buildKeyboard(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(5),dp(6),dp(5),dp(7));applyKeyboardBackground();
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);
        String[] tools={"😊","📋","번역","⚙"};
        for(String s:tools){Button b=key(s,12);bar.addView(b,new LinearLayout.LayoutParams(0,dp(37),1));b.setOnClickListener(v->{if(s.equals("😊")){flush();emojiMode=!emojiMode;translationMode=false;buildKeyboard();}else if(s.equals("📋"))pasteClipboard();else if(s.equals("번역")){flush();translationMode=!translationMode;emojiMode=false;buildKeyboard();}else try{startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});}
        root.addView(bar);
        if(emojiMode){buildEmojiPanel();return;}
        if(translationMode){buildTranslationPanel();return;}
        String layout=prefs.getString("layout","두벌식");
        if(symbols){row(new String[]{"1","2","3","4","5","6","7","8","9","0"});row(new String[]{"@","#","$","%","&","-","+","(",")","/"});}
        else if(english){row(new String[]{"q","w","e","r","t","y","u","i","o","p"});row(new String[]{"a","s","d","f","g","h","j","k","l"});row(new String[]{"⇧","z","x","c","v","b","n","m","⌫"});}
        else if(layout.equals("천지인")){row(new String[]{"ㅣ","ㆍ","ㅡ","⌫"});row(new String[]{"ㄱㅋ","ㄴㄹ","ㄷㅌ","ㅂㅍ"});row(new String[]{"ㅅㅎ","ㅈㅊ","ㅇㅁ","ㅠㅜ"});}
        else if(layout.equals("단모음")){row(new String[]{"ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"});row(new String[]{"ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"});row(new String[]{"⇧","ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ","⌫"});}
        else{row(new String[]{"ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"});row(new String[]{"ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"});row(new String[]{"⇧","ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ","⌫"});}
        LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);
        String[] labels={"?123","한/영","🌐",",","띄어쓰기",".","↵"};float[] weights={1.2f,1.1f,.9f,.8f,3.2f,.8f,1.1f};
        for(int i=0;i<labels.length;i++){final String s=labels[i];Button b=key(s,s.length()>3?11:13);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(43),weights[i]);lp.setMargins(dp(2),dp(3),dp(2),dp(2));bottom.addView(b,lp);b.setOnClickListener(v->{if(s.equals("?123")){flush();symbols=!symbols;buildKeyboard();}else if(s.equals("한/영")||s.equals("🌐")){flush();english=!english;symbols=false;buildKeyboard();}else if(s.equals("띄어쓰기"))commitDirect(" ");else if(s.equals("↵")){flush();InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText("\n",1);}else commitDirect(s);});}
        root.addView(bottom);
    }

    private void buildTranslationPanel(){
        TextView heading=new TextView(this);heading.setText("다국어 번역");heading.setTextSize(16);heading.setTextColor(0xFF344333);heading.setPadding(dp(6),dp(4),dp(6),dp(4));root.addView(heading);
        EditText source=new EditText(this);source.setTextSize(15);source.setMinLines(2);source.setMaxLines(4);source.setHint("번역할 문장을 입력하세요");
        InputConnection ic=getCurrentInputConnection();if(ic!=null){CharSequence selected=ic.getSelectedText(0);if(selected!=null)source.setText(selected);}
        root.addView(source,new LinearLayout.LayoutParams(-1,dp(72)));
        final String[] names={"자동 감지","한국어","영어","일본어","중국어 간체","중국어 번체","스페인어","프랑스어","독일어","이탈리아어","포르투갈어","러시아어","아랍어","힌디어","벵골어","베트남어","태국어","인도네시아어","말레이어","필리핀어","터키어","우크라이나어","폴란드어","네덜란드어","스웨덴어","노르웨이어","덴마크어","핀란드어","그리스어","체코어","슬로바키아어","헝가리어","루마니아어","불가리아어","세르비아어","크로아티아어","슬로베니아어","히브리어","페르시아어","우르두어","타밀어","텔루구어","칸나다어","말라얄람어","마라티어","구자라트어","펀자브어","네팔어","싱할라어","버마어","크메르어","라오어","몽골어","카자흐어","우즈베크어","아제르바이잔어","조지아어","아르메니아어","알바니아어","아이슬란드어","아일랜드어","웨일스어","카탈루냐어","바스크어","갈리시아어","에스토니아어","라트비아어","리투아니아어","스와힐리어","아프리칸스어","암하라어","소말리어","요루바어","줄루어","하우사어","마오리어","라틴어"};
        final String[] codes={"","ko","en","ja","zh-CN","zh-TW","es","fr","de","it","pt","ru","ar","hi","bn","vi","th","id","ms","tl","tr","uk","pl","nl","sv","no","da","fi","el","cs","sk","hu","ro","bg","sr","hr","sl","he","fa","ur","ta","te","kn","ml","mr","gu","pa","ne","si","my","km","lo","mn","kk","uz","az","ka","hy","sq","is","ga","cy","ca","eu","gl","et","lv","lt","sw","af","am","so","yo","zu","ha","mi","la"};
        LinearLayout languageRow=new LinearLayout(this);languageRow.setGravity(Gravity.CENTER);
        Spinner from=new Spinner(this),to=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names);
        from.setAdapter(adapter);to.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));
        from.setSelection(1);to.setSelection(2);
        languageRow.addView(from,new LinearLayout.LayoutParams(0,dp(46),1));TextView arrow=new TextView(this);arrow.setText(" → ");arrow.setTextSize(16);languageRow.addView(arrow);languageRow.addView(to,new LinearLayout.LayoutParams(0,dp(46),1));root.addView(languageRow);
        TextView result=new TextView(this);result.setText("번역 결과가 여기에 표시됩니다.");result.setTextSize(15);result.setTextColor(0xFF344333);result.setPadding(dp(8),dp(8),dp(8),dp(8));result.setBackground(shape());root.addView(result,new LinearLayout.LayoutParams(-1,dp(72)));
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);
        Button translate=key("번역하기",13);Button insert=key("번역문 입력",12);Button back=key("키보드로",12);
        for(Button b:new Button[]{translate,insert,back}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(2),dp(4),dp(2),dp(4));actions.addView(b,lp);}root.addView(actions);
        final String[] translated={""};
        translate.setOnClickListener(v->{
            String text=source.getText().toString().trim();if(text.isEmpty()){result.setText("번역할 문장을 입력해 주세요.");return;}
            int fromIndex=from.getSelectedItemPosition(),toIndex=to.getSelectedItemPosition();
            if(toIndex==0){result.setText("도착 언어를 선택해 주세요.");return;}
            if(fromIndex==toIndex){result.setText("출발 언어와 도착 언어를 다르게 선택해 주세요.");return;}
            translate.setEnabled(false);result.setText("번역 중...");
            String sourceCode=fromIndex==0?"autodetect":codes[fromIndex];String targetCode=codes[toIndex];
            new Thread(()->{
                String answer=null,error=null;
                try{
                    String query=URLEncoder.encode(text,"UTF-8");
                    String pair=sourceCode+"|"+targetCode;
                    URL url=new URL("https://api.mymemory.translated.net/get?q="+query+"&langpair="+URLEncoder.encode(pair,"UTF-8"));
                    HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setRequestMethod("GET");c.setConnectTimeout(10000);c.setReadTimeout(20000);
                    try(BufferedReader reader=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
                        StringBuilder body=new StringBuilder();String line;while((line=reader.readLine())!=null)body.append(line);
                        JSONObject json=new JSONObject(body.toString());JSONObject data=json.optJSONObject("responseData");
                        if(data!=null)answer=data.optString("translatedText",null);
                        if(answer==null||answer.isEmpty()||"null".equals(answer))error="이 언어 조합은 번역 서버에서 지원하지 않거나 결과가 없어요.";
                        else if(json.optInt("responseStatus",200)>=400)error="번역 서버가 이 언어 조합을 지원하지 않아요.";
                    }finally{c.disconnect();}
                }catch(Exception e){error="번역 서버에 연결하지 못했어요. 인터넷 연결이나 서버 지원 여부를 확인해 주세요.";}
                final String value=answer,problem=error;
                new Handler(Looper.getMainLooper()).post(()->{translate.setEnabled(true);if(value!=null&&problem==null){translated[0]=value;result.setText(value);}else result.setText(problem==null?"번역 결과를 받아오지 못했어요.":problem);});
            }).start();
        });
        insert.setOnClickListener(v->{if(!translated[0].isEmpty()){commitDirect(translated[0]);translationMode=false;buildKeyboard();}});
        back.setOnClickListener(v->{translationMode=false;buildKeyboard();});
    }

    private void buildEmojiPanel(){
        LinearLayout cats=new LinearLayout(this);cats.setGravity(Gravity.CENTER);
        String[] categories={"😀 얼굴","🐻 동물","🍔 음식","⚽ 활동","🚗 이동","💡 물건","❤️ 기호","🎌 깃발"};
        String[][] emojis={
            {"😀","😃","😄","😁","😆","😅","😂","🤣","🥲","🥹","😊","😇","🙂","🙃","😉","😍","🥰","😘","😗","😙","😚","😋","😛","😜","🤪","😎","🥳","😭","😢","😡","🤔","🤗","🤭","🫠","😴","🤒","🤧","🤮","😱","🤯","😈","👻","💀","🤖","💩"},
            {"🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼","🐨","🐯","🦁","🐮","🐷","🐸","🐵","🐔","🐧","🐦","🦄","🐝","🦋","🐢","🐬","🐳","🦈","🐙","🦀","🦖","🐣","🐾"},
            {"🍎","🍐","🍊","🍋","🍌","🍉","🍇","🍓","🫐","🍒","🍑","🥭","🍍","🥥","🥝","🍅","🥑","🍆","🥦","🥕","🌽","🍞","🥐","🧀","🍳","🥞","🍔","🍟","🍕","🌭","🍿","🍩","🍪","🎂","🍰","🍫","🍬","🧋","☕"},
            {"⚽","🏀","🏈","⚾","🎾","🏐","🏉","🎱","🏓","🏸","🥊","🥋","🎯","🎮","🕹️","🎲","🎻","🎸","🎹","🎧","🎤","🎨","🎬","🏆","🥇","🎳","🛹","🛼"},
            {"🚗","🚕","🚙","🚌","🚎","🏎️","🚓","🚑","🚒","🚲","🛵","🏍️","✈️","🛫","🚀","🛸","🚁","🚂","🚆","🚇","🚢","⛵","🚤","🛶"},
            {"⌚","📱","💻","⌨️","🖥️","🖨️","📷","📸","🎥","📺","📻","🔋","💡","🔦","🕯️","📚","📖","✏️","🖊️","📝","📌","✂️","🔒","🔑","💎","🎁","🎀","🧸"},
            {"❤️","🧡","💛","💚","💙","💜","🖤","🤍","🤎","💔","💕","💞","💓","💗","💖","💘","💝","💟","❣️","💯","💢","💥","💫","✨","⭐","🌟","🔥","🌈","☀️","🌙","☁️","☔","❄️","🌸","🌷","🌹","🍀","☘️","🌻"},
            {"🏳️","🏴","🏁","🚩","🏳️‍🌈","🏳️‍⚧️"}
        };
        for(int i=0;i<categories.length;i++){final int n=i;Button b=key(categories[i],10);cats.addView(b,new LinearLayout.LayoutParams(0,dp(34),1));b.setOnClickListener(v->showEmojiGrid(emojis[n]));}
        root.addView(cats);
        showEmojiGrid(emojis[0]);
        Button back=key("ABC 키보드로 돌아가기",12);root.addView(back,new LinearLayout.LayoutParams(-1,dp(38)));back.setOnClickListener(v->{emojiMode=false;buildKeyboard();});
    }
    private void showEmojiGrid(String[] list){
        // Keep the category selector and replace the previous emoji grid.
        if(root.getChildCount()>2)root.removeViewAt(2);
        ScrollView scroll=new ScrollView(this);LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);
        for(int i=0;i<list.length;i+=8){LinearLayout r=new LinearLayout(this);for(int j=i;j<Math.min(i+8,list.length);j++){final String e=list[j];Button b=key(e,22);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(43),1);p.setMargins(dp(1),dp(1),dp(1),dp(1));r.addView(b,p);b.setOnClickListener(v->commitEmoji(e));}grid.addView(r);}
        scroll.addView(grid);root.addView(scroll,2,new LinearLayout.LayoutParams(-1,dp(190)));
    }
    private void commitEmoji(String e){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(e,1);playSound();}
    private void row(String[] keys){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);for(String s:keys){Button b=key(s,s.length()>1?12:16);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(43),1);lp.setMargins(dp(2),dp(3),dp(2),dp(3));r.addView(b,lp);b.setOnClickListener(v->handle(s));}root.addView(r);}
    private int find(String[] a,String s){for(int i=0;i<a.length;i++)if(a[i].equals(s))return i;return -1;}
    private String syllable(){if(cho<0)return jung>=0?V[jung]:"";if(jung<0)return L[cho];return String.valueOf((char)(0xAC00+(cho*21+jung)*28+jong));}
    private void showComposition(){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.setComposingText(syllable(),1);}
    private void flush(){if(cho!=-1||jung!=-1){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.finishComposingText();}cho=-1;jung=-1;jong=0;}
    private String shiftedConsonant(String s){if(!shifted)return s;shifted=false;switch(s){case "ㄱ":return "ㄲ";case "ㄷ":return "ㄸ";case "ㅂ":return "ㅃ";case "ㅅ":return "ㅆ";case "ㅈ":return "ㅉ";default:return s;}}
    private int finalFor(String c){return find(T,c);}
    private void typeConsonant(String raw){
        String s=shiftedConsonant(raw);playSound();int l=find(L,s);if(l<0){commitDirect(s);return;}
        if(cho<0){cho=l;showComposition();return;}
        if(jung<0){flush();cho=l;showComposition();return;}
        if(jong==0){int t=finalFor(s);if(t>0){jong=t;showComposition();}else{flush();cho=l;showComposition();}return;}
        String combo=DOUBLE_FINAL.get(T[jong]+s);
        if(combo!=null){int t=find(T,combo);if(t>0){jong=t;showComposition();return;}}
        flush();cho=l;showComposition();
    }
    private void typeVowel(String s){
        playSound();int v=find(V,s);if(v<0){commitDirect(s);return;}
        if(cho<0){cho=11;jung=v;showComposition();return;}
        if(jung<0){jung=v;showComposition();return;}
        if(jong==0){String cv=VOWELS.get(V[jung]+s);if(cv!=null){jung=find(V,cv);showComposition();}else{flush();cho=11;jung=v;showComposition();}return;}
        String oldFinal=T[jong], keep="", move=oldFinal;
        for(Map.Entry<String,String> e:DOUBLE_FINAL.entrySet())if(e.getValue().equals(oldFinal)){keep=e.getKey().substring(0,1);move=e.getKey().substring(1);break;}
        int moved=find(L,move);int kept=keep.isEmpty()?0:find(T,keep);
        if(moved>=0){jong=kept;showComposition();flush();cho=moved;jung=v;showComposition();}
        else{flush();cho=11;jung=v;showComposition();}
    }
    private void handle(String s){
        if(s.equals("⌫")){InputConnection ic=getCurrentInputConnection();if(cho!=-1||jung!=-1){if(jong>0)jong=0;else if(jung>=0)jung=-1;else cho=-1;if(cho<0&&jung<0){if(ic!=null)ic.finishComposingText();}else showComposition();}else if(ic!=null)ic.deleteSurroundingText(1,0);playSound();return;}
        if(s.equals("⇧")){shifted=!shifted;return;}
        if(english||symbols){if(s.equals(" "))commitDirect(" ");else commitDirect(s);return;}
        if(s.length()>1){if(prefs.getString("layout","두벌식").equals("천지인")){commitDirect(s.substring(0,1));}else commitDirect(s);return;}
        if(find(L,s)>=0)typeConsonant(s);else if(find(V,s)>=0)typeVowel(s);else commitDirect(s);
    }
    private void commitDirect(String s){flush();InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(s,1);playSound();}
    private void playSound(){String u=prefs.getString("sound_uri","");if(u.isEmpty())return;try{if(player!=null){player.release();player=null;}player=MediaPlayer.create(this,Uri.parse(u));if(player!=null)player.start();}catch(Exception ignored){}}
    private void pasteClipboard(){try{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null&&cm.hasPrimaryClip()){ClipData c=cm.getPrimaryClip();if(c!=null&&c.getItemCount()>0){CharSequence t=c.getItemAt(0).coerceToText(this);if(t!=null)commitDirect(t.toString());}}}catch(Exception ignored){}}
    @Override public void onDestroy(){if(player!=null){player.release();player=null;}super.onDestroy();}
}