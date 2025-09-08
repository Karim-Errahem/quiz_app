package com.example.quizapp;



import static android.content.ContentValues.TAG;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Adapteur extends RecyclerView.Adapter<Adapteur.ViewHolder> {
 String name;
 String recp;
         Lancer_duoActivity activity; ;
    private final List<Users> userList;
    String id;
    public Adapteur(List<Users> userList,String name, Lancer_duoActivity activity) {
        this.userList = userList;
        this.name = name;
        this.activity = activity;

    }



    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.user_item, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Users user = userList.get(position);
        holder.name.setText(user.getName());
        holder.score.setText(String.valueOf(user.getScore()));
        holder.inviteButton.setOnClickListener(view -> sendInvitation(user.getName()));
    }

    private void sendInvitation(String recipientName) {
         String category = activity.selectedCategory;
        if (category == null){

            return;
        }
        DatabaseReference invitationRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("invitations")
                .push();
id = invitationRef.getKey();
        Map<String, Object> invitationData = new HashMap<>();
invitationData.put("String",id);
        invitationData.put("category", category);
        invitationData.put("receiver", recipientName);
        invitationData.put("sender", name);
        invitationData.put("status", "pending");
        invitationData.put("timestamp", Instant.now().toString());
recp = recipientName;
        invitationRef.setValue(invitationData)
                .addOnSuccessListener(aVoid -> Log.d("Invitation", "Invitation envoyée avec succès"))
                .addOnFailureListener(e -> Log.e("Invitation", "Échec de l'envoi : " + e.getMessage()));
    }


    @Override
    public int getItemCount() {
        return userList.size();
    }



    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, score;
        Button inviteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textView11);
            score = itemView.findViewById(R.id.score);
            inviteButton = itemView.findViewById(R.id.invite_button);
        }
    }
}
