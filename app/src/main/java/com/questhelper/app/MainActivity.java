package com.questhelper.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b) { super.onCreate(b);
 LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(40,70,40,40); box.setGravity(Gravity.CENTER_HORIZONTAL);
 TextView t=new TextView(this); t.setText("퀘스트 도우미\n\n1. 접근성 설정에서 이 앱을 켜세요.\n2. 자동 시작을 누른 뒤 Discord 퀘스트 화면을 여세요.\n3. 로봇 확인이 나오면 직접 확인하세요.\n\nDiscord 화면에서만 작동합니다."); t.setTextSize(18); box.addView(t);
 Button settings=new Button(this); settings.setText("접근성 설정"); settings.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); box.addView(settings);
 Button toggle=new Button(this); toggle.setText(QuestService.enabled?"자동 중지":"자동 시작"); toggle.setOnClickListener(v->{QuestService.enabled=!QuestService.enabled; toggle.setText(QuestService.enabled?"자동 중지":"자동 시작");}); box.addView(toggle); setContentView(box);
 }
}
