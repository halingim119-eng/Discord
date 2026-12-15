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
   if(!verification) android.widget.Toast.makeText(this,"로봇 확인을 직접 완료해 주세요.",android.widget.Toast.LENGTH_LONG).show();
   verification=true; return;
  }
  if(verification){ verification=false; inAd=false; last=System.currentTimeMillis(); return; }
  long now=System.currentTimeMillis(); if(now-last<3000)return;
  AccessibilityNodeInfo reward=find(all,"보상 받기","보상받기","claim reward","claim rewards","get reward");
  if(reward!=null && click(reward)){last=now;inAd=false;return;}
  boolean list=has(text,"퀘스트","quests") && (findWatch(all)!=null || has(text,"orbs"));
  if(inAd && !list)return;
  if(list)inAd=false;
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
 private AccessibilityNodeInfo findWatch(List<AccessibilityNodeInfo> a){for(AccessibilityNodeInfo n:a){String s=val(n).replaceAll("\\s+","");if(n.isVisibleToUser()&&n.isEnabled()&&(s.matches(".*[0-9]+(분|초)(시청|이어하기).*")||s.matches(".*[0-9]+(min|minute|sec|second).*(watch|continue).*")||s.equals("광고보기")||s.equals("watchvideo")||s.equals("이어하기")||s.equals("continue")))return n;}return null;}
 private boolean click(AccessibilityNodeInfo n){for(AccessibilityNodeInfo c=n;c!=null;c=c.getParent())if(c.isClickable()&&c.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true; Rect r=new Rect();n.getBoundsInScreen(r);if(r.isEmpty())return false;Path p=new Path();p.moveTo(r.centerX(),r.centerY());return dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,100)).build(),null,null);}
}
