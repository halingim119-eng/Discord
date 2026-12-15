package com.questhelper.app;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.*;
public class QuestService extends AccessibilityService {
 public static volatile boolean enabled=false;
 private final Handler h=new Handler(Looper.getMainLooper());
 private long last=0, adStarted=0;
 private boolean inAd=false, verification=false;
 private final Runnable tick=new Runnable(){public void run(){try{step();}catch(Exception ignored){} h.postDelayed(this,2000);}};
 @Override protected void onServiceConnected(){h.removeCallbacks(tick);h.post(tick);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){enabled=false;}
 @Override public void onDestroy(){h.removeCallbacks(tick);super.onDestroy();}
 private void step(){
  if(!enabled)return;
  AccessibilityNodeInfo root=getRootInActiveWindow(); if(root==null)return;
  CharSequence p=root.getPackageName(); if(p==null||!p.toString().equals("com.discord"))return;
  List<AccessibilityNodeInfo> all=new ArrayList<>(); collect(root,all);
  String text=joined(all);
  if(has(text,"로봇 아니고","로봇이 아니라","사람 맞죠","verify you are human","captcha","human verification")){
   enabled=false; verification=true;
   android.widget.Toast.makeText(this,"로봇 확인이 필요해 자동 동작을 멈췄어요.",android.widget.Toast.LENGTH_LONG).show(); return;
  }
  long now=System.currentTimeMillis(); if(now-last<3000)return;
  if(inAd){
   if(has(text,"보상이 준비","보상 이용 가능","reward is ready","reward available") || now-adStarted>=75000){
    AccessibilityNodeInfo close=findClose(all);
    if(close!=null && click(close)){last=now;inAd=false;} 
   }
   return;
  }
  AccessibilityNodeInfo reward=find(all,"보상 받기","보상받기","claim reward","claim rewards","get reward");
  if(reward!=null&&click(reward)){last=now;return;}
  AccessibilityNodeInfo watch=findWatch(all);
  if(watch!=null&&click(watch)){last=now;adStarted=now;inAd=true;return;}
  boolean quest=has(text,"퀘스트","quests");
  if(!quest)return;
  for(AccessibilityNodeInfo n:all)if(n.isScrollable()&&n.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)){last=now;return;}
 }
 private void collect(AccessibilityNodeInfo n,List<AccessibilityNodeInfo> a){if(n==null||a.size()>1500)return; a.add(n); for(int i=0;i<n.getChildCount();i++)collect(n.getChild(i),a);}
 private String val(AccessibilityNodeInfo n){return ((n.getText()==null?"":n.getText().toString())+" "+(n.getContentDescription()==null?"":n.getContentDescription().toString())).trim().toLowerCase(Locale.ROOT);}
 private String joined(List<AccessibilityNodeInfo> a){StringBuilder b=new StringBuilder();for(AccessibilityNodeInfo n:a)b.append(val(n)).append(" ");return b.toString();}
 private boolean has(String t,String... keys){for(String k:keys)if(t.contains(k))return true;return false;}
 private AccessibilityNodeInfo find(List<AccessibilityNodeInfo> a,String... keys){for(AccessibilityNodeInfo n:a){String s=val(n);if(n.isVisibleToUser()&&n.isEnabled())for(String k:keys)if(s.equals(k))return n;}return null;}
 private AccessibilityNodeInfo findWatch(List<AccessibilityNodeInfo> a){for(AccessibilityNodeInfo n:a){String s=val(n);if(n.isVisibleToUser()&&n.isEnabled()&&(s.matches(".*[0-9]+\\s*분\\s*시청.*")||s.matches(".*[0-9]+\\s*(min|minute).*watch.*")||s.equals("광고 보기")||s.equals("watch video")))return n;}return null;}
 private AccessibilityNodeInfo findClose(List<AccessibilityNodeInfo> a){for(AccessibilityNodeInfo n:a){String s=val(n);if(n.isVisibleToUser()&&(s.equals("닫기")||s.equals("close")||s.equals("close ad")||s.equals("광고 닫기")))return n;}return null;}
 private boolean click(AccessibilityNodeInfo n){for(AccessibilityNodeInfo c=n;c!=null;c=c.getParent())if(c.isClickable()&&c.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;return false;}
}
