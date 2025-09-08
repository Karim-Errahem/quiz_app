package com.example.quizapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class InvitationsAdapter extends RecyclerView.Adapter<InvitationsAdapter.InvitationViewHolder> {

    private List<Invitation> invitationList;

    public InvitationsAdapter(List<Invitation> invitationList) {
        this.invitationList = invitationList;
    }

    @NonNull
    @Override
    public InvitationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.invitation, parent, false);
        return new InvitationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvitationViewHolder holder, int position) {
        Invitation invitation = invitationList.get(position);
        holder.senderTextView.setText(invitation.getSender() + " invited you to play!");

        holder.acceptButton.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Accepted invitation from " + invitation.getSender(), Toast.LENGTH_SHORT).show();
        });

        holder.refuseButton.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Refused invitation from " + invitation.getSender(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return invitationList.size();
    }

    public static class InvitationViewHolder extends RecyclerView.ViewHolder {
        TextView senderTextView;
        Button acceptButton;
        Button refuseButton;

        public InvitationViewHolder(@NonNull View itemView) {
            super(itemView);
            senderTextView = itemView.findViewById(R.id.utilisateur_qui_invite);
            acceptButton = itemView.findViewById(R.id.acceptButton);
            refuseButton = itemView.findViewById(R.id.refusButton);
        }
    }
}

