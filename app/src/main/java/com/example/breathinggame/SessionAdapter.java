package com.example.breathinggame;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;

public class SessionAdapter extends FirebaseRecyclerAdapter<SessionData, SessionViewHolder> {
    public SessionAdapter(@NonNull FirebaseRecyclerOptions<SessionData> options) {
        super(options);
    }

    @Override
    protected void onBindViewHolder(@NonNull SessionViewHolder holder, int position, @NonNull SessionData model) {
        holder.bind(model);
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.session_item, parent, false);
        return new SessionViewHolder(view);
    }
}
