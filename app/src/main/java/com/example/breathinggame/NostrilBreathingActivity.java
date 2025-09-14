package com.example.breathinggame;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class NostrilBreathingActivity extends AppCompatActivity {

    private TextView instructionText, timerText;
    private Button startButton, backButton;
    private View breathingCircle;
    private RadioGroup timerSelector;
    private Vibrator vibrator;
    private CountDownTimer sessionTimer;
    private Handler handler = new Handler();
    private DatabaseReference databaseReference;

    private boolean isBreathing = false;
    private int sessionDuration = 30000;
    private int phaseIndex = 0;
    private long sessionStartTime;
    private MediaPlayer beepSound;

    private final int inhaleTime = 4000;
    private final int holdTime = 4000;
    private final int exhaleTime = 4000;
    private final String[] instructions = {
            "Inhale through left nostril", "Hold", "Exhale through right nostril",
            "Inhale through right nostril", "Hold", "Exhale through left nostril"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nostril_breathing);

        instructionText = findViewById(R.id.instructionText);
        timerText = findViewById(R.id.timerText);
        startButton = findViewById(R.id.startButton);
        backButton = findViewById(R.id.backButton);
        breathingCircle = findViewById(R.id.breathingCircle);
        timerSelector = findViewById(R.id.timerSelector);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        beepSound = MediaPlayer.create(this, R.raw.beep);

        databaseReference = FirebaseDatabase.getInstance().getReference("BreathingPatternsSessions");

        timerSelector.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.timer30s) sessionDuration = 30000;
            else if (checkedId == R.id.timer45s) sessionDuration = 45000;
            else if (checkedId == R.id.timer60s) sessionDuration = 60000;
        });

        startButton.setOnClickListener(v -> {
            if (isBreathing) stopBreathingExercise();
            else startBreathingExercise();
        });

        backButton.setOnClickListener(v -> finish());
    }

    private void startBreathingExercise() {
        isBreathing = true;
        startButton.setText("Stop");
        phaseIndex = 0;
        sessionStartTime = System.currentTimeMillis();

        sessionTimer = new CountDownTimer(sessionDuration, 1000) {
            public void onTick(long millisUntilFinished) {
                timerText.setText("Time Left: " + millisUntilFinished / 1000 + "s");
            }
            public void onFinish() {
                stopBreathingExercise();
            }
        }.start();

        cycleBreathing();
    }

    private void cycleBreathing() {
        if (!isBreathing) return;
        instructionText.setText(instructions[phaseIndex]);
        animateBreathing();

        if (phaseIndex % 2 == 0) {
            vibrator.vibrate(500);
            beepSound.start();
        }

        int phaseDuration = (phaseIndex % 3 == 0) ? inhaleTime : (phaseIndex % 3 == 1) ? holdTime : exhaleTime;
        handler.postDelayed(this::cycleBreathing, phaseDuration);
        phaseIndex = (phaseIndex + 1) % 6;
    }

    private void stopBreathingExercise() {
        isBreathing = false;
        startButton.setText("Start");
        if (sessionTimer != null) sessionTimer.cancel();
        handler.removeCallbacksAndMessages(null);
        breathingCircle.clearAnimation();
        saveSessionData();
    }

    private void animateBreathing() {
        float scale = (phaseIndex % 3 == 0) ? 1.5f : 1.0f;
        int startColor, endColor;

        switch (phaseIndex) {
            case 0: startColor = ContextCompat.getColor(this, R.color.teal);
                endColor = ContextCompat.getColor(this, R.color.teal_light);
                break;
            case 1: startColor = ContextCompat.getColor(this, R.color.teal_light);
                endColor = ContextCompat.getColor(this, R.color.white);
                break;
            case 2: startColor = ContextCompat.getColor(this, R.color.white);
                endColor = ContextCompat.getColor(this, R.color.red);
                break;
            case 3: startColor = ContextCompat.getColor(this, R.color.red);
                endColor = ContextCompat.getColor(this, R.color.teal);
                break;
            default: startColor = ContextCompat.getColor(this, R.color.gray);
                endColor = ContextCompat.getColor(this, R.color.gray);
                break;
        }

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(breathingCircle, "scaleX", scale);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(breathingCircle, "scaleY", scale);
        scaleX.setDuration(inhaleTime);
        scaleY.setDuration(inhaleTime);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator colorAnim = ObjectAnimator.ofObject(
                breathingCircle,
                "backgroundColor",
                new ArgbEvaluator(),
                startColor,
                endColor
        );
        colorAnim.setDuration(inhaleTime);

        scaleX.start();
        scaleY.start();
        colorAnim.start();
    }

    private void saveSessionData() {
        String sessionId = databaseReference.push().getKey();
        long sessionEndTime = System.currentTimeMillis();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String endTimeFormatted = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(sessionEndTime));

        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("sessionId", sessionId);
        sessionData.put("timestamp", timestamp);
        sessionData.put("endTime", endTimeFormatted);
        sessionData.put("durationSeconds", sessionDuration / 1000);
        sessionData.put("breathingPattern", "Nadi Shodhana");

        if (sessionId != null) {
            databaseReference.child(sessionId).setValue(sessionData);
        }
    }
}