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
 Button solve=new Button(this); solve.setText("Analizar ejercicio con IA"); l.addView(solve);
 solve.setOnClickListener(v->{String exercise=ExerciseReader.visibleText;if(exercise.isEmpty()){Toast.makeText(this,"No hay ejercicio detectado",Toast.LENGTH_SHORT).show();return;}
 EditText key=new EditText(this);key.setHint("Clave API");key.setInputType(129);
 new android.app.AlertDialog.Builder(this).setTitle("Enviar texto visible a OpenAI").setMessage("Se enviará el texto detectado para interpretar el ejercicio. La clave no se guardará.").setView(key).setNegativeButton("Cancelar",null).setPositiveButton("Analizar",(d,w)->{String secret=key.getText().toString();key.setText("");new Thread(()->{try{org.json.JSONObject result=AnswerEngine.solve(secret,"gpt-4.1-mini",exercise);runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())new android.app.AlertDialog.Builder(this).setTitle("Resultado IA").setMessage(result.toString()).setPositiveButton("Cerrar",null).show();});}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"No se pudo analizar el ejercicio",Toast.LENGTH_LONG).show());}}).start();}).show();});
 start.setOnClickListener(v->{if(timer!=null)timer.cancel();end=SystemClock.elapsedRealtime()+900000;ExerciseReader.sessionEnd=end;timer=new CountDownTimer(900000,1000){public void onTick(long ms){status.setText(String.format(java.util.Locale.US,"%02d:%02d",ms/60000,(ms/1000)%60));}public void onFinish(){ExerciseReader.sessionEnd=0;ExerciseReader.visibleText="";status.setText("Sesión finalizada");}}.start();android.content.Intent launch=getPackageManager().getLaunchIntentForPackage("com.duolingo");if(launch!=null)startActivity(launch);});
 stop.setOnClickListener(v->{if(timer!=null)timer.cancel();ExerciseReader.sessionEnd=0;ExerciseReader.visibleText="";status.setText("Sesión detenida");}); setContentView(l);
 }
 protected void onDestroy(){ExerciseReader.sessionEnd=0;ExerciseReader.visibleText="";if(timer!=null)timer.cancel();super.onDestroy();}
}
