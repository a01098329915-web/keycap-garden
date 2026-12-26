package com.keycapgarden.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
 private static final int PICK_BG=10, PICK_SOUND=11;
 private android.content.SharedPreferences prefs;
 private TextView status;
 private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 @Override protected void onCreate(Bundle b) {
  super.onCreate(b); prefs=getSharedPreferences("my_key_garden",MODE_PRIVATE);
  LinearLayout page=new LinearLayout(this); page.setOrientation(1); page.setPadding(dp(18),dp(22),dp(18),dp(24)); page.setBackgroundColor(0xFFFFFAF5);
  TextView title=heading("톡톡 키보드",28); page.addView(title);
  page.addView(label("나만의 캐릭터와 소리로 꾸미는 키보드"));
  addSectionTitle(page,"캐릭터 선택");
  String[] chars={"치이카와","우사기","하치와레","모몽가","랏코","카니","쿠리만쥬","시사"};
  String[] faces={"🐻","🐰","🐱","🐿️","🦦","🐹","🌰","🦁"};
  for(int i=0;i<2;i++){LinearLayout r=new LinearLayout(this);for(int j=i*4;j<i*4+4;j++){final String name=chars[j];LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setGravity(Gravity.CENTER);card.setPadding(dp(3),dp(8),dp(3),dp(8));boolean chosen=prefs.getString("character","하치와레").equals(name);card.setBackground(round(chosen?0xFFD8F2FC:0xFFFFFFFF,chosen?0xFF176A87:0xFFE5DDE0,dp(18)));card.addView(heading(faces[j],25));TextView nm=label(name);nm.setGravity(Gravity.CENTER);card.addView(nm);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(92),1);cp.setMargins(dp(3),dp(3),dp(3),dp(3));r.addView(card,cp);card.setOnClickListener(v->{prefs.edit().putString("character",name).apply();status.setText(name+" 캐릭터를 선택했어요. 키보드를 다시 열어 적용하세요.");recreate();});}page.addView(r);}
  addSectionTitle(page,"터치음");
  LinearLayout modes=new LinearLayout(this);
  for(String mode:new String[]{"기본음","목소리","혼합"}){Button modeButton=softButton(mode);modes.addView(modeButton,new LinearLayout.LayoutParams(0,dp(48),1));modeButton.setOnClickListener(v->{prefs.edit().putString("sound_mode",mode).apply();status.setText(mode+" 모드로 설정했어요.");});}
  page.addView(modes);
  page.addView(label(prefs.getString("sound_uri","").isEmpty()?"기본 소리를 사용 중이에요.":"내 소리를 적용했어요."));
  addButton(page,"▶ 선택한 소리 미리 듣기",()->previewSound());
  addButton(page,"내 소리 변경 (오디오 파일 선택)",()->pick(PICK_SOUND,"audio/*"));
  addButton(page,"기본 소리 복원",()->{prefs.edit().remove("sound_uri").putString("sound_mode","기본음").apply();status.setText("기본 소리로 복원했어요.");});
  addSectionTitle(page,"한글 자판");
  RadioGroup layouts=new RadioGroup(this);layouts.setOrientation(RadioGroup.HORIZONTAL);
  for(String l:new String[]{"두벌식","천지인"}){RadioButton rb=new RadioButton(this);rb.setText(l);rb.setTextSize(17);rb.setTextColor(0xFF44343D);rb.setChecked(prefs.getString("layout","두벌식").equals(l));rb.setOnClickListener(v->{prefs.edit().putString("layout",l).apply();status.setText(l+" 자판을 저장했어요.");});layouts.addView(rb,new RadioGroup.LayoutParams(0,-2,1));}
  LinearLayout layoutCard=cardContainer();layoutCard.addView(layouts);page.addView(layoutCard);
  addSectionTitle(page,"소리와 진동");
  LinearLayout soundCard=cardContainer();
  addSwitch(soundCard,"키 누를 때 진동","vibration_enabled",true);
  addSlider(soundCard,"진동 세기","vibration_strength",6,0,100,"%");
  addSwitch(soundCard,"키 누를 때 소리","sound_enabled",true);
  addSlider(soundCard,"소리 크기","sound_volume",17,0,100,"%");
  page.addView(soundCard);
  addSectionTitle(page,"키보드 높이");
  LinearLayout heightCard=cardContainer();TextView heightValue=label("키보드 높이  "+prefs.getInt("keyboard_height",250)+" dp");heightCard.addView(heightValue);
  SeekBar height=new SeekBar(this);height.setMax(190);height.setProgress(Math.max(0,Math.min(190,prefs.getInt("keyboard_height",250)-190)));heightCard.addView(height);
  height.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int p,boolean user){int h=190+p;prefs.edit().putInt("keyboard_height",h).apply();heightValue.setText("키보드 높이  "+h+" dp");}});page.addView(heightCard);
  addSectionTitle(page,"키보드 연결");
  status=label("키보드 사용을 허용한 뒤 기본 키보드로 톡톡 키보드를 선택해 주세요.");page.addView(status);
  addButton(page,"1. 키보드 사용 허용",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  addButton(page,"2. 기본 키보드 선택",()->{InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(imm!=null)imm.showInputMethodPicker();});
  addSectionTitle(page,"배경 사진");
  addButton(page,"키보드 배경 사진 선택 및 자르기",()->pick(PICK_BG,"image/*"));
  ScrollView scroll=new ScrollView(this);scroll.addView(page);setContentView(scroll);
 }
 private TextView heading(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTypeface(null,Typeface.BOLD);t.setTextColor(0xFF30252C);return t;}
 private TextView label(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(15);t.setTextColor(0xFF6A5962);t.setPadding(0,dp(7),0,dp(7));return t;}
 private void addSectionTitle(LinearLayout p,String s){TextView t=heading(s,21);t.setPadding(0,dp(20),0,dp(8));p.addView(t);}
 private GradientDrawable round(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);d.setStroke(dp(1),stroke);return d;}
 private LinearLayout cardContainer(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(12),dp(12),dp(12),dp(12));c.setBackground(round(0xFFFFFFFF,0xFFE5DDE0,dp(22)));return c;}
 private Button softButton(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(0xFF176A87);b.setBackground(round(0xFFD8F2FC,0xFFB7DDEB,dp(16)));return b;}
 private void addSwitch(LinearLayout p,String title,String key,boolean def){Switch sw=new Switch(this);sw.setText(title);sw.setTextSize(16);sw.setTextColor(0xFF55434C);sw.setChecked(prefs.getBoolean(key,def));sw.setPadding(0,dp(8),0,dp(8));sw.setOnCheckedChangeListener((b,on)->prefs.edit().putBoolean(key,on).apply());p.addView(sw);}
 private void addSlider(LinearLayout p,String title,String key,int def,int min,int max,String suffix){TextView v=label(title+"  "+prefs.getInt(key,def)+suffix);p.addView(v);SeekBar bar=new SeekBar(this);bar.setMax(max-min);bar.setProgress(Math.max(0,Math.min(max-min,prefs.getInt(key,def)-min)));bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int x,boolean user){int n=x+min;v.setText(title+"  "+n+suffix);prefs.edit().putInt(key,n).apply();}});p.addView(bar);}
 private void previewSound(){String uri=prefs.getString("sound_uri","");if(uri.isEmpty()){info("먼저 ‘내 소리 변경’에서 오디오 파일을 선택해 주세요.");return;}try{android.media.MediaPlayer mp=new android.media.MediaPlayer();mp.setDataSource(this,Uri.parse(uri));mp.setOnCompletionListener(m->m.release());mp.setOnErrorListener((m,w,e)->{m.release();info("이 오디오 파일은 재생할 수 없어요.");return true;});mp.setOnPreparedListener(m->m.start());mp.prepareAsync();}catch(Exception e){info("소리를 미리 듣지 못했어요.");}}
 private void addButton(LinearLayout page,String label,Runnable action) { Button b=new Button(this); b.setText(label); b.setAllCaps(false); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=10; page.addView(b,lp); b.setOnClickListener(v->action.run()); }
 private void pick(int req,String type) { Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType(type); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,req); }
 @Override protected void onActivityResult(int req,int result,Intent data) {
  super.onActivityResult(req,result,data);
  if(result!=RESULT_OK || data==null || data.getData()==null)return;
  Uri uri=data.getData();
  try { getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored) {}
  if(req==PICK_BG) showCropPreview(uri);
  if(req==PICK_SOUND) {prefs.edit().putString("sound_uri",uri.toString()).apply();status.setText("타건음을 저장했어요.");}
 }
 private void showCropPreview(Uri uri){
  try(InputStream in=getContentResolver().openInputStream(uri)){
   Bitmap source=BitmapFactory.decodeStream(in);
   if(source==null)throw new Exception("이미지를 읽을 수 없어요.");
   int targetW=getResources().getDisplayMetrics().widthPixels;
   int targetH=dp(prefs.getInt("keyboard_height",250));
   CropImageView preview=new CropImageView(source);
   float ratio=(float)targetH/targetW;
   LinearLayout holder=new LinearLayout(this);holder.setOrientation(1);holder.setPadding(dp(12),dp(8),dp(12),dp(8));
   TextView hint=new TextView(this);hint.setText("한 손가락으로 사진 위치를 옮기고 두 손가락으로 확대·축소해 주세요. 미리보기 비율은 실제 키보드와 같아요.");hint.setTextSize(13);holder.addView(hint);
   int previewH=Math.max(dp(120),Math.round(getResources().getDisplayMetrics().widthPixels*ratio)-dp(48));
   holder.addView(preview,new LinearLayout.LayoutParams(-1,previewH));
   AlertDialog dialog=new AlertDialog.Builder(this).setTitle("키보드 배경 위치 조정")
    .setView(holder).setPositiveButton("이 위치로 적용",null).setNegativeButton("취소",(d,w)->source.recycle()).create();
   dialog.setOnShowListener(x->{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
    try{Bitmap cropped=preview.createCroppedBitmap(targetW,targetH);File file=new File(getFilesDir(),"keyboard_background.png");try(FileOutputStream out=new FileOutputStream(file)){cropped.compress(Bitmap.CompressFormat.PNG,100,out);}cropped.recycle();prefs.edit().putString("background_file",file.getAbsolutePath()).remove("background_uri").apply();status.setText("선택한 위치로 사진을 잘라 키보드에 적용했어요.");source.recycle();dialog.dismiss();}
    catch(Exception e){status.setText("사진을 저장하지 못했어요.");}
   });});
   dialog.setOnCancelListener(d->source.recycle());dialog.show();
  }catch(Exception e){status.setText("사진을 열 수 없어요. 다른 사진을 선택해 주세요.");}
 }
 private class CropImageView extends android.view.View {
  private final Bitmap image; private final android.graphics.Paint paint=new android.graphics.Paint(3);
  private float scale,baseScale,offsetX,offsetY,lastX,lastY,lastDistance; private boolean ready=false;
  CropImageView(Bitmap bitmap){super(MainActivity.this);image=bitmap;setBackgroundColor(0xFFE2E8DD);}
  private void setup(){if(ready||getWidth()==0||getHeight()==0)return;scale=Math.max((float)getWidth()/image.getWidth(),(float)getHeight()/image.getHeight());baseScale=scale;ready=true;clamp();}
  private void clamp(){float minX=getWidth()-image.getWidth()*scale,minY=getHeight()-image.getHeight()*scale;offsetX=Math.min(0,Math.max(minX,offsetX));offsetY=Math.min(0,Math.max(minY,offsetY));}
  @Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);setup();if(!ready)return;canvas.save();canvas.clipRect(0,0,getWidth(),getHeight());android.graphics.RectF dst=new android.graphics.RectF(offsetX,offsetY,offsetX+image.getWidth()*scale,offsetY+image.getHeight()*scale);canvas.drawBitmap(image,null,dst,paint);canvas.restore();}
  private float distance(android.view.MotionEvent e){if(e.getPointerCount()<2)return 0;float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1);return (float)Math.sqrt(dx*dx+dy*dy);}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){
   setup();int action=e.getActionMasked();
   if(action==android.view.MotionEvent.ACTION_DOWN){lastX=e.getX();lastY=e.getY();lastDistance=0;return true;}
   if(action==android.view.MotionEvent.ACTION_POINTER_DOWN){lastDistance=distance(e);return true;}
   if(action==android.view.MotionEvent.ACTION_MOVE){
    if(e.getPointerCount()>=2){float d=distance(e);if(lastDistance>0&&d>0){float factor=d/lastDistance;float old=scale;scale=Math.max(baseScale,Math.min(baseScale*4f,scale*factor));float cx=(e.getX(0)+e.getX(1))/2f,cy=(e.getY(0)+e.getY(1))/2f;float ratio=scale/old;offsetX=cx-(cx-offsetX)*ratio;offsetY=cy-(cy-offsetY)*ratio;clamp();invalidate();}lastDistance=d;return true;}
    offsetX+=e.getX()-lastX;offsetY+=e.getY()-lastY;lastX=e.getX();lastY=e.getY();clamp();invalidate();return true;
   }
   if(action==android.view.MotionEvent.ACTION_POINTER_UP){lastDistance=0;lastX=e.getX(0);lastY=e.getY(0);return true;}
   return action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL;
  }
  Bitmap createCroppedBitmap(int outW,int outH){setup();int left=Math.max(0,Math.min(image.getWidth()-1,Math.round(-offsetX/scale)));int top=Math.max(0,Math.min(image.getHeight()-1,Math.round(-offsetY/scale)));int cw=Math.max(1,Math.min(image.getWidth()-left,Math.round(getWidth()/scale)));int ch=Math.max(1,Math.min(image.getHeight()-top,Math.round(getHeight()/scale)));Bitmap piece=Bitmap.createBitmap(image,left,top,cw,ch);Bitmap result=Bitmap.createScaledBitmap(piece,outW,outH,true);if(piece!=image)piece.recycle();return result;}
 }
 private void info(String s) { new AlertDialog.Builder(this).setMessage(s).setPositiveButton("확인",null).show(); }
}