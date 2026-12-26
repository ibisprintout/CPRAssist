package com.rahul.cprassist;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayDeque;

public class MainActivity extends Activity implements SensorEventListener {
  private final Handler handler = new Handler(Looper.getMainLooper());
  private SensorManager sensors; private Sensor linear; private Vibrator vibrator;
  private TextView timer, rate, depth, cycle, notice; private Button toggle;
  private boolean running = false; private long startMs, elapsedMs, lastBeat, lastPeak, lastCycle;
  private int beats; private float smoothed, prior, previousSample;
  private final ArrayDeque<Long> peaks = new ArrayDeque<>();
  // Wrist accelerometry is not a validated measurement of sternal displacement.
  private final Runnable tick = new Runnable() { public void run() {
    if (running) {
      long now=SystemClock.elapsedRealtime(); long total=elapsedMs+now-startMs;
      timer.setText(String.format(java.util.Locale.US,"%02d:%02d",total/60000,(total/1000)%60));
      cycle.setText("Cycle: "+(total/120000+1)+"  |  "+((120-total/1000%120))+"s left");
      if (now-lastBeat>=60000/110) {lastBeat=now; vibrate(20);}
      if (total/120000>lastCycle) {lastCycle=total/120000; vibrate(250);}
    }
    handler.postDelayed(this,40);
  }};
  @Override public void onCreate(Bundle b) {super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    sensors=(SensorManager)getSystemService(SENSOR_SERVICE);
    linear=sensors.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
    vibrator=(Vibrator)getSystemService(Context.VIBRATOR_SERVICE);
    LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setGravity(Gravity.CENTER);
    root.setPadding(14,8,14,8);root.setBackgroundColor(Color.rgb(12,22,31));
    timer=text(root,"00:00",35,Color.WHITE);
    rate=text(root,"Detected: -- /min",16,Color.rgb(105,220,175));
    depth=text(root,"Depth: unavailable",14,Color.rgb(255,189,110));
    cycle=text(root,"Cycle: 1",13,Color.LTGRAY);
    toggle=new Button(this);toggle.setText("START");root.addView(toggle);
    Button reset=new Button(this);reset.setText("RESET");root.addView(reset);
    notice=text(root,"TRAINING PROTOTYPE\nDepth requires validated external sensor",10,Color.rgb(255,180,130));
    setContentView(root);
    toggle.setOnClickListener(v->{if(running)pause();else resume();});
    reset.setOnClickListener(v->{pause();elapsedMs=0;lastCycle=0;peaks.clear();beats=0;timer.setText("00:00");rate.setText("Detected: -- /min");cycle.setText("Cycle: 1");});
    if(linear==null)notice.setText("No linear accelerometer detected\nMetronome still works");
    handler.post(tick);
  }
  private TextView text(LinearLayout l,String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setPadding(0,3,0,3);l.addView(t);return t;}
  private void vibrate(long ms){if(vibrator!=null&&vibrator.hasVibrator())vibrator.vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));}
  private void resume(){running=true;startMs=SystemClock.elapsedRealtime();lastBeat=startMs;toggle.setText("PAUSE");if(linear!=null)sensors.registerListener(this,linear,SensorManager.SENSOR_DELAY_GAME);}
  private void pause(){if(running)elapsedMs+=SystemClock.elapsedRealtime()-startMs;running=false;toggle.setText("START");sensors.unregisterListener(this);}
  @Override public void onSensorChanged(SensorEvent e){if(!running)return;
    float x=e.values[0],y=e.values[1],z=e.values[2];float magnitude=(float)Math.sqrt(x*x+y*y+z*z);
    smoothed=0.25f*magnitude+0.75f*smoothed;
    long now=SystemClock.elapsedRealtime();
    // Heuristic wrist-motion peak counting only; not a medical compression detector.
    if(prior>previousSample&&prior>2.5f&&now-lastPeak>350){lastPeak=now;peaks.addLast(now);while(!peaks.isEmpty()&&now-peaks.peekFirst()>12000)peaks.removeFirst();
      if(peaks.size()>=3){long first=peaks.peekFirst();long last=peaks.peekLast();double bpm=60000.0*(peaks.size()-1)/(last-first);rate.setText(String.format(java.util.Locale.US,"Wrist motion: %.0f/min",bpm));}}
    previousSample=prior;prior=smoothed;
  }
  @Override public void onAccuracyChanged(Sensor sensor,int accuracy){}
  @Override protected void onPause(){super.onPause();pause();}
  @Override protected void onDestroy(){handler.removeCallbacks(tick);sensors.unregisterListener(this);super.onDestroy();}
}
