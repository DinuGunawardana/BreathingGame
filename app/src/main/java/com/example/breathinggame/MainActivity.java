package com.example.breathinggame;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView breathingText, timerText, levelIndicator, instructionsText;
    private Button startButton, breathingPatterns;
//    private ProgressBar progressBar;
    private View breathingCircle;
    private RadioGroup levelSelector, timerSelector;
    private Vibrator vibrator;
    private Handler handler = new Handler();
    private CountDownTimer sessionTimer;
    private boolean isBreathing = false;
    private int sessionDuration = 30000; // Default 30 seconds
    private int breathingSpeed = 4000; // Default slow speed
    private String selectedLevel = "Slow"; // Default level

    // Firebase reference
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseReference = FirebaseDatabase.getInstance().getReference("BreathingSessions");

        breathingText = findViewById(R.id.breathingText);
        timerText = findViewById(R.id.timerText);
        levelIndicator = findViewById(R.id.levelIndicator);
        instructionsText = findViewById(R.id.instructionsText);
        startButton = findViewById(R.id.startButton);
        breathingPatterns = findViewById(R.id.breathingPatterns);
//        progressBar = findViewById(R.id.progressBar);
        breathingCircle = findViewById(R.id.breathingCircle);
        levelSelector = findViewById(R.id.levelSelector);
        timerSelector = findViewById(R.id.timerSelector);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

        levelSelector.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.slowLevel) {
                breathingSpeed = 4000;
                selectedLevel = "Slow";
                levelIndicator.setText("Level: Slow");
            } else if (checkedId == R.id.moderateLevel) {
                breathingSpeed = 3000;
                selectedLevel = "Moderate";
                levelIndicator.setText("Level: Moderate");
            } else if (checkedId == R.id.fastLevel) {
                breathingSpeed = 2000;
                selectedLevel = "Fast";
                levelIndicator.setText("Level: Fast");
            }
        });

        timerSelector.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.timer30s) sessionDuration = 30000;
            else if (checkedId == R.id.timer45s) sessionDuration = 45000;
            else if (checkedId == R.id.timer60s) sessionDuration = 60000;
        });

        startButton.setOnClickListener(v -> {
            if (isBreathing) stopBreathingExercise();
            else startBreathingExercise();
        });

        breathingPatterns.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, BreathingPatternsActivity.class);
                startActivity(intent);
            }
        });

        Button firebaseUiButton = findViewById(R.id.firebaseUiButton);
        firebaseUiButton.setOnClickListener(v -> {
            // Intent to open the Firebase UI Activity for past sessions
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            startActivity(intent);
        });
    }

    private void startBreathingExercise() {
        isBreathing = true;
        startButton.setText("Stop");
        instructionsText.setText("Inhale slowly...");
        breathingText.setText("Inhale");
        startTimer();
        animateBreathing();
    }

    private void stopBreathingExercise() {
        isBreathing = false;
        startButton.setText("Start");
        instructionsText.setText("Breathing exercise finished!");
        breathingText.setText("Done!");
        if (sessionTimer != null) sessionTimer.cancel();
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

    private void animateBreathing() {
        if (!isBreathing) return;

        // Inhale Animation (expanding)
        ObjectAnimator scaleXInhale = ObjectAnimator.ofFloat(breathingCircle, "scaleX", 1.5f);
        ObjectAnimator scaleYInhale = ObjectAnimator.ofFloat(breathingCircle, "scaleY", 1.5f);
        scaleXInhale.setDuration(breathingSpeed);
        scaleYInhale.setDuration(breathingSpeed);
        scaleXInhale.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleYInhale.setInterpolator(new AccelerateDecelerateInterpolator());

        // Exhale Animation (contracting)
        ObjectAnimator scaleXExhale = ObjectAnimator.ofFloat(breathingCircle, "scaleX", 1f);
        ObjectAnimator scaleYExhale = ObjectAnimator.ofFloat(breathingCircle, "scaleY", 1f);
        scaleXExhale.setDuration(breathingSpeed);
        scaleYExhale.setDuration(breathingSpeed);
        scaleXExhale.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleYExhale.setInterpolator(new AccelerateDecelerateInterpolator());

        // Start inhale animation immediately
        scaleXInhale.start();
        scaleYInhale.start();

        // Update text to "Inhale" on the first cycle
        breathingText.setText("Inhale");
        instructionsText.setText("Inhale slowly...");

        // After inhale finishes, start exhale animation
        scaleXInhale.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // Toggle text to "Exhale" after inhale is complete
                toggleBreathingText();

                // Start exhale animation
                scaleXExhale.start();
                scaleYExhale.start();
            }
        });

        // After exhale finishes, repeat the inhale-exhale cycle
        scaleXExhale.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // After exhale, restart the breathing cycle
                handler.postDelayed(MainActivity.this::animateBreathing, breathingSpeed);
            }
        });
    }

    // Method to toggle the breathing instructions
    private void toggleBreathingText() {
        if (breathingText.getText().toString().equals("Inhale")) {
            breathingText.setText("Exhale");
            instructionsText.setText("Exhale slowly...");
        } else {
            breathingText.setText("Inhale");
            instructionsText.setText("Inhale slowly...");
        }
    }


    private void saveSessionData() {
        String sessionId = databaseReference.push().getKey();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        databaseReference.child(sessionId).setValue(new BreathingSession(sessionDuration / 1000, selectedLevel, timestamp));
    }
}
