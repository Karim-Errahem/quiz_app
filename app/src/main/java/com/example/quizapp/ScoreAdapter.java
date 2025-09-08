package com.example.quizapp;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.auth.User;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ViewHolder> {
    List<Users> userList;
    List<Users> originalUserList;

    public ScoreAdapter(List<Users> userList) {
        this.userList = new ArrayList<>(userList);
        this.originalUserList = new ArrayList<>(userList);
    }
    public void updateList(String query) {
        List<Users> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(originalUserList); // Restaurer la liste originale
        } else {
            for (Users user : originalUserList) {
                if (user.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(user);
                }
            }
        }
        this.userList.clear();
        this.userList.addAll(filteredList);
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.scoreitem, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Users user = userList.get(position);
        holder.classement.setText(String.valueOf(position + 1));
        holder.name.setText(user.getName());
        holder.score.setText(String.valueOf(user.getScore()));
        // Load avatar using a library like Glide or Picasso
        // Charger l'avatar en utilisant une ressource drawable
        int avatarResourceId = holder.avatar.getContext().getResources()
                .getIdentifier(user.getAvatar(), "drawable", holder.avatar.getContext().getPackageName());

        if (avatarResourceId != 0) {
            holder.avatar.setImageResource(avatarResourceId);
        } else {
            holder.avatar.setImageResource(R.drawable.person4); // Valeur par défaut si l'avatar est introuvable
        }

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView classement, name, score;
        CircleImageView avatar;

        public ViewHolder(View itemView) {
            super(itemView);
            classement = itemView.findViewById(R.id.classement);
            name = itemView.findViewById(R.id.textView11);
            score = itemView.findViewById(R.id.score);
            avatar = itemView.findViewById(R.id.avatar);
        }
    }

}