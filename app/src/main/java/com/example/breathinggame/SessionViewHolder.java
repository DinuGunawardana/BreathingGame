package com.example.breathinggame;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.Date;

public class SessionViewHolder extends RecyclerView.ViewHolder {
    private TextView durationTextView, levelTextView, timestampTextView;

    public SessionViewHolder(View itemView) {
        super(itemView);
        durationTextView = itemView.findViewById(R.id.durationTextView);
        levelTextView = itemView.findViewById(R.id.levelTextView);
        timestampTextView = itemView.findViewById(R.id.timestampTextView);
    }

    public void bind(SessionData sessionData) {
        durationTextView.setText("Duration: " + sessionData.getDuration() + "s");
        levelTextView.setText("Level: " + sessionData.getLevel());
        timestampTextView.setText("Timestamp: " + new Date(sessionData.getTimestamp()).toString());
    }
}

