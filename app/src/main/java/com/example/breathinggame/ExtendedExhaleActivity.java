package com.example.breathinggame;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.content.Context;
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

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ExtendedExhaleActivity extends AppCompatActivity {

    private TextView instructionText, timerText;
    private Button startButton, backButton;
    private View breathingCircle;
    private RadioGroup timerSelector;
    private Vibrator vibrator;
    private CountDownTimer sessionTimer;
    private Handler handler = new Handler();
    private DatabaseReference databaseReference;

    private boolean isBreathing = false;
    private int sessionDuration = 30000; // Default 30 seconds
    private int inhaleTime = 4000; // 4 seconds inhale
    private int exhaleTime = 8000; // 8 seconds exhale
    private String[] instructions = {"Inhale", "Exhale"};
    private int phaseIndex = 0;
    private long sessionStartTime;
    private MediaPlayer beepSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_extended_exhale);

        instructionText = findViewById(R.id.instructionText);
        timerText = findViewById(R.id.timerText);
        startButton = findViewById(R.id.startButton);
        backButton = findViewById(R.id.backButton);
        breathingCircle = findViewById(R.id.breathingCircle);
        timerSelector = findViewById(R.id.timerSelector);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        beepSound = MediaPlayer.create(this, R.raw.beep); // Ensure beep sound exists in res/raw/

        // Firebase reference
        databaseReference = FirebaseDatabase.getInstance().getReference("BreathingPatternsSessions");

        // Set Timer Duration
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

        vibrator.vibrate(500);
        beepSound.start();

        int phaseDuration = (phaseIndex == 0) ? inhaleTime : exhaleTime;
        handler.postDelayed(this::cycleBreathing, phaseDuration);
        phaseIndex = (phaseIndex + 1) % 2; // Cycle between Inhale and Exhale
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
        float scale = (phaseIndex == 0) ? 1.5f : 1.0f;

        int startColor = ContextCompat.getColor(this, (phaseIndex == 0) ? R.color.teal : R.color.white);
        int endColor = ContextCompat.getColor(this, (phaseIndex == 0) ? R.color.teal_light : R.color.red);

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(breathingCircle, "scaleX", scale);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(breathingCircle, "scaleY", scale);
        scaleX.setDuration(phaseIndex == 0 ? inhaleTime : exhaleTime);
        scaleY.setDuration(phaseIndex == 0 ? inhaleTime : exhaleTime);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator colorAnim = ObjectAnimator.ofObject(
                breathingCircle,
                "backgroundColor",
                new ArgbEvaluator(),
                startColor,
                endColor
        );
        colorAnim.setDuration(phaseIndex == 0 ? inhaleTime : exhaleTime);

        scaleX.start();
        scaleY.start();
        colorAnim.start();
    }

    private void saveSessionData() {
        String sessionId = databaseReference.push().getKey();
        long sessionEndTime = System.currentTimeMillis();
        String startTimeFormatted = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(sessionStartTime));
        String endTimeFormatted = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(sessionEndTime));

        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("sessionId", sessionId);
        sessionData.put("startTime", startTimeFormatted);
        sessionData.put("endTime", endTimeFormatted);
        sessionData.put("durationSeconds", sessionDuration / 1000);
        sessionData.put("breathingPattern", "1:2 Extended Exhale");

        if (sessionId != null) {
            databaseReference.child(sessionId).setValue(sessionData);
        }
    }
}