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
 String[] lines=exercise.split("\\r?\\n");
 java.util.ArrayList<String> clean=new java.util.ArrayList<>();
 for(String line:lines){line=line.trim();if(line.isEmpty()||line.matches("\\d+")||line.startsWith("Te quedan")||line.equalsIgnoreCase("COMPROBAR"))continue;clean.add(line);}
 if(clean.size()>=2 && clean.get(0).equalsIgnoreCase("Traduce esta oración")){
 String sentence=clean.get(1);
 String options=String.join(" | ",clean.subList(2,clean.size()));
 String answer=nativeGenerate(handle,"Translate the entire sentence into Spanish. Use the word bank if provided. Do not choose just one word. Output only the complete Spanish translation.\nSentence: "+sentence+"\nWord bank: "+options,64);
 if(answer==null||answer.trim().isEmpty())return "Sin respuesta del modelo";
 if(clean.size()>2 && !answer.equals("Tiempo de procesamiento excedido") && !answer.equals("Error de inferencia")){
 java.util.ArrayList<String> bank=new java.util.ArrayList<>();
 for(int i=2;i<clean.size();i++)for(String w:normalize(clean.get(i)).split(" "))if(!w.isEmpty())bank.add(w);
 String normalized=normalize(answer);
 for(String w:normalized.split(" "))if(!bank.remove(w))return "Respuesta no validada: "+answer;
 if(normalized.split(" ").length<2 && sentence.trim().split("\\s+").length>2)return "Respuesta incompleta: "+answer;
 }
 return answer;
 }
 return nativeGenerate(handle,String.join("\n",clean),64);
 }
 public synchronized void close(){if(handle!=0){nativeClose(handle);handle=0;}}
 private static String normalize(String s){return s.toLowerCase(java.util.Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 private static native long nativeOpen(String path);
 private static native String nativeGenerate(long handle,String exercise,int maxTokens);
 private static native void nativeClose(long handle);
}
