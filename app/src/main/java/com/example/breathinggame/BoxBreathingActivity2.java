package com.example.breathinggame;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Color;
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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class BoxBreathingActivity2 extends AppCompatActivity {

    private TextView instructionText, timerText;
    private Button startButton;
    private View breathingCircle;
    private RadioGroup timerSelector;
    private Vibrator vibrator;
    private MediaPlayer beepSound;
    private Handler handler = new Handler();
    private CountDownTimer sessionTimer;
    private boolean isBreathing = false;
    private int sessionDuration = 30000; // Default 30s
    private int inhaleTime = 4000, holdTime = 4000, exhaleTime = 4000; // Equal Time Breathing
    private int phaseIndex = 0;
    private String[] instructions = {"Inhale", "Hold", "Exhale", "Hold"};

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_box_breathing);

        // Firebase Reference
        databaseReference = FirebaseDatabase.getInstance().getReference("BreathingSessions");

        // UI Elements
        instructionText = findViewById(R.id.instructionText);
        timerText = findViewById(R.id.timerText);
        startButton = findViewById(R.id.startButton);
        breathingCircle = findViewById(R.id.breathingCircle);
        timerSelector = findViewById(R.id.timerSelector);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

        // Beep Sound
        beepSound = MediaPlayer.create(this, R.raw.beep); // Ensure "beep.wav" is in res/raw/

        // Timer Selection
        timerSelector.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.timer30s) sessionDuration = 30000;
            else if (checkedId == R.id.timer45s) sessionDuration = 45000;
            else if (checkedId == R.id.timer60s) sessionDuration = 60000;
        });

        // Start Button Click Listener
        startButton.setOnClickListener(v -> {
            if (isBreathing) stopBreathingExercise();
            else startBreathingExercise();
        });
    }

    private void startBreathingExercise() {
        isBreathing = true;
        startButton.setText("Stop");
        phaseIndex = 0;
        updateInstructionText();
        startTimer();
        cycleBreathing();
    }

    private void stopBreathingExercise() {
        isBreathing = false;
        startButton.setText("Start");
        if (sessionTimer != null) sessionTimer.cancel();
        handler.removeCallbacksAndMessages(null);
        breathingCircle.clearAnimation();
        saveSessionData();
    }

    private void startTimer() {
        sessionTimer = new CountDownTimer(sessionDuration, 1000) {
            public void onTick(long millisUntilFinished) {
                timerText.setText("Time Left: " + millisUntilFinished / 1000 + "s");
            }

            public void onFinish() {
                stopBreathingExercise();
            }
        }.start();
    }

    private void cycleBreathing() {
        if (!isBreathing) return;

        updateInstructionText();
        playBeep();
        animateBreathing();

        int phaseTime = (phaseIndex == 0 || phaseIndex == 2) ? inhaleTime : holdTime; // Inhale & Exhale are longer

        handler.postDelayed(this::cycleBreathing, phaseTime);
        phaseIndex = (phaseIndex + 1) % 4;
    }

    private void updateInstructionText() {
        instructionText.setText(instructions[phaseIndex] + "...");
    }

    private void animateBreathing() {
        float scale = (phaseIndex == 0 || phaseIndex == 2) ? 1.5f : 1.0f;

        int startColor, endColor;
        switch (phaseIndex) {
            case 0: // Inhale
                startColor = Color.parseColor("#008080"); // Teal
                endColor = Color.parseColor("#00CCCC");   // Light Teal
                break;
            case 1: // Hold after inhale
                startColor = Color.parseColor("#00CCCC");
                endColor = Color.parseColor("#FFFFFF");   // White
                break;
            case 2: // Exhale
                startColor = Color.parseColor("#FFFFFF");
                endColor = Color.parseColor("#FF6347");   // Red (Exhale)
                break;
            case 3: // Hold after exhale
                startColor = Color.parseColor("#FF6347");
                endColor = Color.parseColor("#008080");   // Back to Teal
                break;
            default:
                startColor = Color.GRAY;
                endColor = Color.GRAY;
                break;
        }

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(breathingCircle, "scaleX", scale);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(breathingCircle, "scaleY", scale);
        scaleX.setDuration(inhaleTime);
        scaleY.setDuration(inhaleTime);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator colorAnim = ObjectAnimator.ofArgb(breathingCircle, "backgroundColor", startColor, endColor);
        colorAnim.setDuration(inhaleTime);

        scaleX.start();
        scaleY.start();
        colorAnim.start();
    }

    private void playBeep() {
        if (beepSound != null) {
            beepSound.start();
        } else if (vibrator.hasVibrator()) {
            vibrator.vibrate(300);
        }
    }

    private void saveSessionData() {
        String sessionId = databaseReference.push().getKey();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        databaseReference.child(sessionId).setValue(new BreathingSession(sessionDuration / 1000, "Box Breathing", timestamp));
    }
}
