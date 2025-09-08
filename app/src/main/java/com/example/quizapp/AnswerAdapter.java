package com.example.quizapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AnswerAdapter extends RecyclerView.Adapter<AnswerAdapter.AnswerViewHolder> {
    private List<String> options;
    private OnOptionClickListener listener;

    public AnswerAdapter(List<String> options, OnOptionClickListener listener) {
        this.options = options;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AnswerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.reponce_holder, parent, false);
        return new AnswerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnswerViewHolder holder, int position) {
        String option = options.get(position);
        holder.answerTxt.setText(option);
        holder.itemView.setOnClickListener(v -> listener.onOptionClick(position));
    }

    @Override
    public int getItemCount() {
        return options.size();
    }

    public interface OnOptionClickListener {
        void onOptionClick(int position);
    }

    public static class AnswerViewHolder extends RecyclerView.ViewHolder {
        TextView answerTxt;

        public AnswerViewHolder(@NonNull View itemView) {
            super(itemView);
            answerTxt = itemView.findViewById(R.id.answerTxt);
        }
    }
}
