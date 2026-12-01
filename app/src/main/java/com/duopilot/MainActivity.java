package com.duopilot;
import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.widget.*;
import android.view.Gravity;
public class MainActivity extends Activity {
 private CountDownTimer timer;
 private TextView status;
 private long end;
 public void onCreate(Bundle b) { super.onCreate(b);
 LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setGravity(Gravity.CENTER); l.setPadding(32,32,32,32);
 TextView title=new TextView(this); title.setText("DuoPilot AI"); title.setTextSize(32); l.addView(title);
 status=new TextView(this); status.setText("15:00 — Prototipo"); status.setTextSize(24); l.addView(status);
 Button start=new Button(this); start.setText("Iniciar sesión"); l.addView(start);
 Button stop=new Button(this); stop.setText("Detener"); l.addView(stop);
 Button permissions=new Button(this); permissions.setText("Activar accesibilidad"); l.addView(permissions); permissions.setOnClickListener(v->startActivity(new android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 Button read=new Button(this); read.setText("Ver texto detectado"); l.addView(read); read.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setMessage(ExerciseReader.visibleText.isEmpty()?"Sin texto detectado":ExerciseReader.visibleText).setPositiveButton("Cerrar",null).show());
 Button importModel=new Button(this); importModel.setText("Importar modelo GGUF"); l.addView(importModel); importModel.setOnClickListener(v->{android.content.Intent pick=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);pick.setType("*/*");pick.addCategory(android.content.Intent.CATEGORY_OPENABLE);startActivityForResult(pick,42);});
 Button translate=new Button(this); translate.setText("Traducir ejercicio (ES ↔ FR)"); l.addView(translate);
 translate.setOnClickListener(v->{String raw=extractExercise(ExerciseReader.visibleText);
 if(raw.isEmpty()){Toast.makeText(this,"Primero captura un ejercicio",Toast.LENGTH_SHORT).show();return;}
 translate.setEnabled(false);translate.setText("Descargando idioma o traduciendo…");
 final boolean spanishToFrench=OfflineTranslator.isSpanish(raw);
 new Thread(()->{String result;try{result=OfflineTranslator.translate(getApplicationContext(),raw,spanishToFrench);}catch(Exception e){result="Error de traducción: "+e.getMessage();}
 final String output=result;runOnUiThread(()->{translate.setEnabled(true);translate.setText("Traducir ejercicio (ES ↔ FR)");
 if(!isDestroyed())new android.app.AlertDialog.Builder(this).setTitle(spanishToFrench?"Español → Francés":"Francés → Español").setMessage(output).setPositiveButton("Cerrar",null).show();});}).start();
 });
 Button solve=new Button(this); solve.setText("Estado del motor local"); l.addView(solve);
 solve.setText("Probar IA local");
 solve.setOnClickListener(v->{String exercise=ExerciseReader.visibleText.replaceAll(" \\[clickable=[^\\n]*", "");if(exercise.isEmpty()){Toast.makeText(this,"Primero captura un ejercicio",Toast.LENGTH_SHORT).show();return;}solve.setEnabled(false);solve.setText("Cargando modelo…");new Thread(()->{String result;try(LocalInference engine=new LocalInference()){engine.open(getApplicationContext());runOnUiThread(()->solve.setText("Generando respuesta…"));result=engine.generate(exercise);}catch(Exception|LinkageError e){result="Error: "+e.getMessage();}final String answer=result;runOnUiThread(()->{solve.setEnabled(true);solve.setText("Probar IA local");if(!isDestroyed())new android.app.AlertDialog.Builder(this).setTitle("Respuesta local").setMessage(answer).setPositiveButton("Cerrar",null).show();});}).start();});
 start.setOnClickListener(v->{if(timer!=null)timer.cancel();end=SystemClock.elapsedRealtime()+900000;ExerciseReader.sessionEnd=end;timer=new CountDownTimer(900000,1000){public void onTick(long ms){status.setText(String.format(java.util.Locale.US,"%02d:%02d",ms/60000,(ms/1000)%60));}public void onFinish(){ExerciseReader.sessionEnd=0;ExerciseReader.visibleText="";status.setText("Sesión finalizada");}}.start();android.content.Intent launch=getPackageManager().getLaunchIntentForPackage("com.duolingo");if(launch!=null)startActivity(launch);});
 stop.setOnClickListener(v->{if(timer!=null)timer.cancel();ExerciseReader.sessionEnd=0;ExerciseReader.visibleText="";status.setText("Sesión detenida");}); setContentView(l);
 }

 private static String extractExercise(String captured) {
  if(captured==null || captured.trim().isEmpty())return "";
  String[] lines=captured.split("\\n");
  boolean afterPrompt=false;
  for(String line:lines){
   String clean=line.replaceFirst(" \\[clickable=.*$", "").trim();
   if(clean.isEmpty())continue;
   String normalized=java.text.Normalizer.normalize(clean,java.text.Normalizer.Form.NFD)
      .replaceAll("\\p{M}","").toLowerCase(java.util.Locale.ROOT);
   if(normalized.contains("traduce esta oracion") || normalized.contains("translate this sentence")
      || normalized.contains("traduis cette phrase")){afterPrompt=true;continue;}
   if(afterPrompt){
    if(normalized.matches(".*(energia|energy|continuar|continue|comprobar|check answer).*"))continue;
    if(clean.length()>1 && !clean.matches("[0-9]+"))return clean;
   }
  }
  return "";
 }
 @Override protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request!=42||result!=RESULT_OK||data==null||data.getData()==null)return;android.net.Uri uri=data.getData();new Thread(()->{try{LocalModel.importModel(getApplicationContext(),uri);runOnUiThread(()->Toast.makeText(this,"Modelo importado",Toast.LENGTH_LONG).show());}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"No se pudo importar el modelo",Toast.LENGTH_LONG).show());}}).start();}
 protected void onDestroy(){ExerciseReader.sessionEnd=0;ExerciseReader.visibleText="";if(timer!=null)timer.cancel();super.onDestroy();}
}
