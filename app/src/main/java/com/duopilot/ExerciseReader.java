package com.duopilot;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.SystemClock;
import java.util.LinkedHashSet;
public class ExerciseReader extends AccessibilityService {
 public static volatile long sessionEnd=0;
 public static volatile String visibleText="";
 @Override public void onAccessibilityEvent(AccessibilityEvent event){
 if(SystemClock.elapsedRealtime()>=sessionEnd){visibleText="";return;}
 if(event.getPackageName()==null || !"com.duolingo".contentEquals(event.getPackageName()))return;
 AccessibilityNodeInfo root=getRootInActiveWindow();
 if(root==null)return;
 try {if(!"com.duolingo".contentEquals(root.getPackageName()))return;
 LinkedHashSet<String> items=new LinkedHashSet<>(); collect(root,items,0);visibleText=String.join("\n",items);}
 finally {root.recycle();}
 }
 private void collect(AccessibilityNodeInfo n,LinkedHashSet<String> out,int depth){
 if(depth>40 || out.size()>200)return;
 if(n.isVisibleToUser()){if(n.getText()!=null)out.add(n.getText().toString());if(n.getContentDescription()!=null)out.add(n.getContentDescription().toString());}
 for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){try{collect(c,out,depth+1);}finally{c.recycle();}}}
 }
 @Override public void onInterrupt(){sessionEnd=0;visibleText="";}
}
