package com.example.breathinggame;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity2 extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SessionAdapter sessionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Setup Firebase Database reference
        DatabaseReference database = FirebaseDatabase.getInstance().getReference("breathing_sessions");
        FirebaseRecyclerOptions<SessionData> options =
                new FirebaseRecyclerOptions.Builder<SessionData>()
                        .setQuery(database.orderByChild("timestamp"), SessionData.class)
                        .build();

        // Setup Adapter
        sessionAdapter = new SessionAdapter(options);
        recyclerView.setAdapter(sessionAdapter);

    }

    @Override
    protected void onStart() {
        super.onStart();
        sessionAdapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        sessionAdapter.stopListening();
    }
}