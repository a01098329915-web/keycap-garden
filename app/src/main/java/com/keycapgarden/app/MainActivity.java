package com.keycapgarden.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {
 private static final int PICK_BG=10, PICK_SOUND=11;
 private android.content.SharedPreferences prefs;
 private TextView status;
 @Override protected void onCreate(Bundle b) {
  super.onCreate(b); prefs=getSharedPreferences("my_key_garden",MODE_PRIVATE);
  LinearLayout page=new LinearLayout(this); page.setOrientation(1); page.setPadding(24,28,24,24); page.setBackgroundColor(0xFFF3F5EE);
  TextView title=new TextView(this); title.setText("🌱 My Key Garden"); title.setTextSize(27); title.setTypeface(null,Typeface.BOLD); title.setTextColor(0xFF40543E); page.addView(title);
  TextView desc=new TextView(this); desc.setText("나만의 사진 키보드와 타건음을 만들어 보세요."); desc.setTextSize(14); desc.setPadding(0,8,0,20); page.addView(desc);
  status=new TextView(this); status.setText("먼저 키보드를 활성화한 다음 기본 키보드로 선택하세요."); status.setTextSize(14); status.setPadding(0,12,0,12); page.addView(status);
  addButton(page,"1. 키보드 사용 설정",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  addButton(page,"2. 기본 키보드 선택",()->{ InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE); if(imm!=null) imm.showInputMethodPicker(); });
  addButton(page,"키보드 종류 선택: "+prefs.getString("layout","두벌식"),()->new AlertDialog.Builder(this).setTitle("키보드 종류").setSingleChoiceItems(new String[]{"두벌식","천지인","단모음"},-1,(d,w)->{prefs.edit().putString("layout",new String[]{"두벌식","천지인","단모음"}[w]).apply(); d.dismiss(); status.setText("설정을 저장했어요. 키보드를 다시 열어 적용하세요.");}).setNegativeButton("닫기",null).show());
  addButton(page,"배경 사진 선택",()->pick(PICK_BG,"image/*"));
  addButton(page,"타건음 파일 선택",()->pick(PICK_SOUND,"audio/*"));
  addButton(page,"이모지 기능 안내",()->info("키보드 위쪽 😊 버튼에서 이모지를 입력할 수 있어요."));
  addButton(page,"번역 기능 안내",()->info("키보드 위쪽 번역 버튼에서 한국어, 영어, 일본어, 중국어 번역을 사용할 수 있어요. 인터넷 연결이 필요합니다."));
  ScrollView scroll=new ScrollView(this); scroll.addView(page); setContentView(scroll);
 }
 private void addButton(LinearLayout page,String label,Runnable action) { Button b=new Button(this); b.setText(label); b.setAllCaps(false); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=10; page.addView(b,lp); b.setOnClickListener(v->action.run()); }
 private void pick(int req,String type) { Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType(type); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,req); }
 @Override protected void onActivityResult(int req,int result,Intent data) { super.onActivityResult(req,result,data); if(result==RESULT_OK && data!=null && data.getData()!=null) { Uri uri=data.getData(); try { getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored) {} if(req==PICK_BG) { prefs.edit().putString("background_uri",uri.toString()).apply(); status.setText("배경 사진을 저장했어요."); } if(req==PICK_SOUND) { prefs.edit().putString("sound_uri",uri.toString()).apply(); status.setText("타건음을 저장했어요."); } } }
 private void info(String s) { new AlertDialog.Builder(this).setMessage(s).setPositiveButton("확인",null).show(); }
}
