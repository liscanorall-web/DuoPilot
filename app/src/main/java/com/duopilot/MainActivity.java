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
 start.setOnClickListener(v->{if(timer!=null)timer.cancel();end=SystemClock.elapsedRealtime()+900000;timer=new CountDownTimer(900000,1000){public void onTick(long ms){status.setText(String.format(java.util.Locale.US,"%02d:%02d",ms/60000,(ms/1000)%60));}public void onFinish(){status.setText("Sesión finalizada");}}.start();});
 stop.setOnClickListener(v->{if(timer!=null)timer.cancel();status.setText("Sesión detenida");}); setContentView(l);
 }
 protected void onDestroy(){if(timer!=null)timer.cancel();super.onDestroy();}
}
