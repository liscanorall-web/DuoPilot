package com.duopilot;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.SystemClock;
import java.util.ArrayList;
public class ExerciseReader extends AccessibilityService {
 public static volatile long sessionEnd=0;
 public static volatile String visibleText="";
 private volatile boolean busy=false;
 private String lastExercise="";
 private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable refresh=()->capture();
 @Override public void onAccessibilityEvent(AccessibilityEvent event){
 if(SystemClock.elapsedRealtime()>=sessionEnd){visibleText="";return;}
 if(event.getPackageName()==null || !"com.duolingo".contentEquals(event.getPackageName()))return;
 capture();
 handler.removeCallbacks(refresh);
 handler.postDelayed(refresh,350);
 maybeSolve();
 }
 private void capture(){
 if(SystemClock.elapsedRealtime()>=sessionEnd)return;
 AccessibilityNodeInfo root=getRootInActiveWindow();
 if(root==null)return;
 try {if(!"com.duolingo".contentEquals(root.getPackageName()))return;
 ArrayList<String> items=new ArrayList<>(); collect(root,items,0);
 String next=String.join("\n",items);
 if(!next.isEmpty())visibleText=next;}
 finally {root.recycle();}
 }

 private void maybeSolve(){
  if(busy || SystemClock.elapsedRealtime()>=sessionEnd)return;
  String[] lines=visibleText.split("\n");boolean prompt=false;String exercise="";
  for(String line:lines){
   String clean=line.replaceFirst(" \\[clickable=.*$", "").trim();
   String normalized=java.text.Normalizer.normalize(clean,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(java.util.Locale.ROOT);
   if(normalized.contains("traduce esta oracion")||normalized.contains("translate this sentence")||normalized.contains("traduis cette phrase")){prompt=true;continue;}
   if(prompt && clean.length()>1 && !normalized.matches(".*(continuar|comprobar|check answer|energia).*")){exercise=clean;break;}
  }
  if(exercise.isEmpty()||exercise.equals(lastExercise))return;
  busy=true;lastExercise=exercise;final String source=exercise;
  new Thread(()->{
   String translated="";
   try{translated=OfflineTranslator.translate(getApplicationContext(),source);}catch(Exception ignored){}
   final String answer=translated;
   handler.post(()->{busy=false;if(!answer.isEmpty()&&SystemClock.elapsedRealtime()<sessionEnd)selectWords(answer);});
  }).start();
 }
 private void selectWords(String translation){
  AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return;
  try{
   if(!"com.duolingo".contentEquals(root.getPackageName()))return;
   java.util.ArrayList<AccessibilityNodeInfo> buttons=new java.util.ArrayList<>();
   gatherClickable(root,buttons,0);
   String[] words=translation.replaceAll("[!?.,;:]","").trim().split("\\s+");
   java.util.ArrayList<AccessibilityNodeInfo> chosen=new java.util.ArrayList<>();
   for(String word:words){
    AccessibilityNodeInfo match=null;
    for(AccessibilityNodeInfo node:buttons){
     CharSequence t=node.getText();if(t==null)t=node.getContentDescription();
     if(t!=null&&t.toString().trim().equalsIgnoreCase(word)&&!chosen.contains(node)){match=node;break;}
    }
    if(match==null){for(AccessibilityNodeInfo node:buttons)node.recycle();return;}
    chosen.add(match);
   }
   for(int i=0;i<chosen.size();i++){
    final AccessibilityNodeInfo node=chosen.get(i);
    handler.postDelayed(()->{if(SystemClock.elapsedRealtime()<sessionEnd)try{node.performAction(AccessibilityNodeInfo.ACTION_CLICK);}catch(Exception ignored){}},i*450L);
   }
   handler.postDelayed(()->{for(AccessibilityNodeInfo node:buttons)node.recycle();},chosen.size()*450L+500L);
  }finally{root.recycle();}
 }
 private void gatherClickable(AccessibilityNodeInfo node,java.util.ArrayList<AccessibilityNodeInfo> out,int depth){
  if(depth>35)return;
  if(node.isVisibleToUser()&&node.isEnabled()&&node.isClickable())out.add(AccessibilityNodeInfo.obtain(node));
  for(int i=0;i<node.getChildCount();i++){AccessibilityNodeInfo child=node.getChild(i);if(child!=null){try{gatherClickable(child,out,depth+1);}finally{child.recycle();}}}
 }
 private void collect(AccessibilityNodeInfo n,ArrayList<String> out,int depth){
 if(depth>40 || out.size()>200)return;
 if(n.isVisibleToUser()){
 CharSequence text=n.getText(), desc=n.getContentDescription();
 String label=text!=null?text.toString():desc!=null?desc.toString():"";
 if(!label.trim().isEmpty()) {
 android.graphics.Rect bounds=new android.graphics.Rect();n.getBoundsInScreen(bounds);
 out.add(label+" [clickable="+n.isClickable()+", enabled="+n.isEnabled()+", bounds="+bounds.toShortString()+"]");
 }
 }
 for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){try{collect(c,out,depth+1);}finally{c.recycle();}}}
 }
 @Override public void onInterrupt(){handler.removeCallbacks(refresh);sessionEnd=0;visibleText="";}
}
