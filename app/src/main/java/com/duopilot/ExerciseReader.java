package com.duopilot;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.SystemClock;
import java.util.ArrayList;
public class ExerciseReader extends AccessibilityService {
 public static volatile long sessionEnd=0;
 public static volatile String visibleText="";
 private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable refresh=()->capture();
 @Override public void onAccessibilityEvent(AccessibilityEvent event){
 if(SystemClock.elapsedRealtime()>=sessionEnd){visibleText="";return;}
 if(event.getPackageName()==null || !"com.duolingo".contentEquals(event.getPackageName()))return;
 capture();
 handler.removeCallbacks(refresh);
 handler.postDelayed(refresh,350);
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
