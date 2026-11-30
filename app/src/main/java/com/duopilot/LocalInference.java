package com.duopilot;
import android.content.Context;
public final class LocalInference implements AutoCloseable {
 private static final boolean loaded;
 static {boolean ok=false;try{System.loadLibrary("duopilot_inference");ok=true;}catch(UnsatisfiedLinkError e){ok=false;}loaded=ok;}
 private long handle;
 public static boolean isAvailable(){return loaded;}
 public synchronized void open(Context context){
 if(!loaded)throw new IllegalStateException("Native inference library not installed");
 if(!LocalModel.available(context))throw new IllegalStateException("Import GGUF first");
 close();handle=nativeOpen(LocalModel.file(context).getAbsolutePath());
 if(handle==0)throw new IllegalStateException("Model could not be loaded");
 }
 public synchronized String generate(String exercise){
 if(handle==0)throw new IllegalStateException("Model not loaded");
 if(exercise==null||exercise.trim().isEmpty())throw new IllegalArgumentException("Empty exercise");
 return nativeGenerate(handle,exercise,128);
 }
 public synchronized void close(){if(handle!=0){nativeClose(handle);handle=0;}}
 private static native long nativeOpen(String path);
 private static native String nativeGenerate(long handle,String exercise,int maxTokens);
 private static native void nativeClose(long handle);
}
