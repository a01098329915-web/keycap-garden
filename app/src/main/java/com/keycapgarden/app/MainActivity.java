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
  LinearLayout page=new LinearLayout(this); page.setOrientation(1); page.setPadding(24,28,24,24); page.setBackgroundColor(0xFFF3F5EE);
  TextView title=new TextView(this); title.setText("🌱 My Key Garden"); title.setTextSize(27); title.setTypeface(null,Typeface.BOLD); title.setTextColor(0xFF40543E); page.addView(title);
  TextView desc=new TextView(this); desc.setText("나만의 사진 키보드와 타건음을 만들어 보세요."); desc.setTextSize(14); desc.setPadding(0,8,0,20); page.addView(desc);
  status=new TextView(this); status.setText("먼저 키보드를 활성화한 다음 기본 키보드로 선택하세요."); status.setTextSize(14); status.setPadding(0,12,0,12); page.addView(status);
  addButton(page,"1. 키보드 사용 설정",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  addButton(page,"2. 기본 키보드 선택",()->{ InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE); if(imm!=null) imm.showInputMethodPicker(); });
  addButton(page,"키보드 종류 선택: "+prefs.getString("layout","두벌식"),()->new AlertDialog.Builder(this).setTitle("키보드 종류").setSingleChoiceItems(new String[]{"두벌식","천지인","단모음"},-1,(d,w)->{prefs.edit().putString("layout",new String[]{"두벌식","천지인","단모음"}[w]).apply(); d.dismiss(); status.setText("설정을 저장했어요. 키보드를 다시 열어 적용하세요.");}).setNegativeButton("닫기",null).show());
  addButton(page,"배경 사진 선택 및 자르기",()->pick(PICK_BG,"image/*"));
  addButton(page,"타건음 파일 선택",()->pick(PICK_SOUND,"audio/*"));
  addButton(page,"이모지 기능 안내",()->info("키보드 위쪽 😊 버튼에서 이모지를 입력할 수 있어요."));
  addButton(page,"번역 기능 안내",()->info("키보드 위쪽 번역 버튼에서 여러 언어로 번역할 수 있어요. 인터넷 연결이 필요합니다."));
  ScrollView scroll=new ScrollView(this); scroll.addView(page); setContentView(scroll);
 }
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