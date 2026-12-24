package com.guidasmart;

import android.app.Activity;
import android.os.Bundle;
import android.hardware.*;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.graphics.Color;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;

public class MainActivity extends Activity
        implements SensorEventListener {

    SensorManager manager;
    Sensor sensor;
    TextView display, status, targetText;
    ToneGenerator tone;

    float angle = 0;
    float target = 45;
    long lastTime = 0;
    boolean armed = false;
    boolean sounded = false;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.BLACK);

        TextView title = new TextView(this);
        title.setText("GUIDA SMART");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        layout.addView(title);

        display = new TextView(this);
        display.setText("0°");
        display.setTextSize(90);
        display.setTextColor(Color.WHITE);
        layout.addView(display);

        status = new TextView(this);
        status.setText("Premi AZZERA per iniziare");
        status.setTextColor(Color.WHITE);
        status.setTextSize(20);
        layout.addView(status);

        targetText = new TextView(this);
        targetText.setText("Obiettivo: 45°");
        targetText.setTextSize(24);
        targetText.setTextColor(Color.WHITE);
        layout.addView(targetText);

        SeekBar slider = new SeekBar(this);
        slider.setMax(80);
        slider.setProgress(35);
        layout.addView(slider,
            new LinearLayout.LayoutParams(-1, -2));

        slider.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

            public void onProgressChanged(
                    SeekBar bar, int value, boolean user) {
                target = value + 10;
                targetText.setText(
                    "Obiettivo: " + (int) target + "°");
                armed = false;
                status.setText("Premi AZZERA");
            }

            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });

        Button reset = new Button(this);
        reset.setText("AZZERA / INIZIA");
        reset.setTextSize(24);
        layout.addView(reset);

        tone = new ToneGenerator(
            AudioManager.STREAM_MUSIC, 100);

        manager = (SensorManager)
            getSystemService(SENSOR_SERVICE);

        sensor = manager.getDefaultSensor(
            Sensor.TYPE_GYROSCOPE);

        reset.setOnClickListener(v -> {
            if (sensor == null) {
                status.setText("Giroscopio non disponibile");
                return;
            }

            angle = 0;
            lastTime = 0;
            sounded = false;
            armed = true;

            display.setText("0°");
            display.setTextColor(Color.WHITE);
            status.setText("Misurazione attiva");
        });

        setContentView(layout);

        if (sensor == null) {
            status.setText("Giroscopio non disponibile");
            reset.setEnabled(false);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (!armed) return;

        if (lastTime != 0) {
            float dt =
                (event.timestamp - lastTime) / 1000000000f;

            if (dt > 0 && dt < 0.2f) {
                angle += Math.toDegrees(
                    event.values[2] * dt);
            }
        }

        lastTime = event.timestamp;

        float degrees = Math.abs(angle);

        display.setText(Math.round(degrees) + "°");

        if (degrees >= target) {
            display.setTextColor(Color.GREEN);
            status.setText("ANGOLO RAGGIUNTO");

            if (!sounded) {
                tone.startTone(
                    ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,
                    1000);
                sounded = true;
            }
        } else {
            display.setTextColor(Color.WHITE);
            status.setText("Misurazione attiva");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) {}

    @Override
    protected void onResume() {
        super.onResume();
        if (sensor != null) {
            manager.registerListener(this, sensor,
                SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        manager.unregisterListener(this);
        armed = false;
        lastTime = 0;
        status.setText("Premi AZZERA per ripartire");
    }

    @Override
    protected void onDestroy() {
        tone.release();
        super.onDestroy();
    }
}
