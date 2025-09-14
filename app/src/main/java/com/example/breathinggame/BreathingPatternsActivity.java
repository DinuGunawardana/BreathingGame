package com.example.breathinggame;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.GridLayout;

public class BreathingPatternsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing_patterns);

        setupButton(R.id.deepOceanButton, DeepOceanActivity.class);
        setupButton(R.id.nostrilBreathingButton, NostrilBreathingActivity.class);
        setupButton(R.id.wimHofButton, WimHofActivity.class);
        setupButton(R.id.extendedExhaleButton, ExtendedExhaleActivity.class);
        setupButton(R.id.coherentBreathingButton, CoherentBreathingActivity.class);
        setupButton(R.id.breathing478Button, Breathing478Activity.class);
        setupButton(R.id.squareBreathingButton, SquareBreathingActivity.class);
        setupButton(R.id.tacticalBreathingButton, TacticalBreathingActivity.class);
        setupButton(R.id.breathing424Button, Breathing424Activity.class);
        setupButton(R.id.breathing528Button, Breathing528Activity.class);
        setupButton(R.id.boxBreathingButton, BoxBreathingActivity.class);

        // Back Button
        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
    }

    private void setupButton(int buttonId, Class<?> activityClass) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(BreathingPatternsActivity.this, activityClass);
            startActivity(intent);
        });
    }
}
