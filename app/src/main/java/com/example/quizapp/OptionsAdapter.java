package com.example.quizapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class OptionsAdapter extends RecyclerView.Adapter<OptionsAdapter.OptionViewHolder> {

    private final Context context;
    private Map<String, String> optionsList;
    private final OnAnswerSelectedListener answerSelectedListener;
    private int selectedPosition = -1;

    public OptionsAdapter(Context context, Map<String, String> optionsList, OnAnswerSelectedListener listener) {
        this.context = context;
        this.optionsList = optionsList;
        this.answerSelectedListener = listener;
    }

    @NonNull
    @Override
    public OptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.reponce_holder, parent, false);
        return new OptionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OptionViewHolder holder, int position) {
        // Extraire l'élément du Map à partir de l'index
        String key = (String) optionsList.keySet().toArray()[position];
        String option = optionsList.get(key);
        holder.answerText.setText(option);

        holder.answerText.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();

            if (adapterPosition != RecyclerView.NO_POSITION) {
                selectedPosition = adapterPosition;
                notifyDataSetChanged();
                if (answerSelectedListener != null) {
                    answerSelectedListener.onAnswerSelected(option);
                }
            }
        });

        // Appliquer la couleur de sélection à l'option
        if (position == selectedPosition) {
            holder.answerText.setBackgroundResource(R.drawable.answer_selected);
        } else {
            holder.answerText.setBackgroundResource(R.drawable.answer_white);
        }
    }

    @Override
    public int getItemCount() {
        return optionsList.size();
    }

    public void updateOptions(Map<String, String> options) {
        optionsList = options;
        notifyDataSetChanged();
    }

    public void resetSelection() {
        selectedPosition = -1;
        notifyDataSetChanged();
    }

    public interface OnAnswerSelectedListener {
        void onAnswerSelected(String selectedAnswer);
    }

    static class OptionViewHolder extends RecyclerView.ViewHolder {
        TextView answerText;

        OptionViewHolder(@NonNull View itemView) {
            super(itemView);
            answerText = itemView.findViewById(R.id.answerTxt);
        }
    }
}
