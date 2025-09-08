package com.example.quizapp;

import static android.content.ContentValues.TAG;

import android.app.Dialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;




import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class mainFragment extends Fragment {
    private static final String TAG = "mainFragment";
    private LinearLayout single, duo;
    private String username, avatarName;
    private int score;
    DatabaseReference invitationRef;
boolean Isaccept = false;
    private TextView usernameTextView, scoreTextView;
    private com.google.android.material.imageview.ShapeableImageView avatarImageView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        // Initialisation des éléments de l'UI
        usernameTextView = view.findViewById(R.id.username);
        scoreTextView = view.findViewById(R.id.score);
        avatarImageView = view.findViewById(R.id.avatar);
        single = view.findViewById(R.id.playsingle);
        duo = view.findViewById(R.id.playduo);

        // Récupération des arguments passés
        if (getArguments() != null) {
            username = getArguments().getString("username", "Utilisateur inconnu");
            avatarName = getArguments().getString("avatar", "person3");
            score = getArguments().getInt("score", 0);
        }

        listenForInvitations(username);


        single.setOnClickListener(this::playSingle);
        duo.setOnClickListener(this::playDuo);
        updateUI();

        return view;
    }
    private void fetchAndNavigateIfConditionMet(String userName) {
        Log.d(TAG, "Fetching data from duo_sessions");

        DatabaseReference duoSessionsRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("duo_sessions");

        duoSessionsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "Duo sessions data fetched");
                for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                    Map<String, Object> sessionData = (Map<String, Object>) sessionSnapshot.getValue();

                    if (sessionData != null) {
                        String status = (String) sessionData.get("status");
                        String user2 = (String) sessionData.get("user2");
                        String sessionId = (String) sessionData.get("sessionId");
                        String category = (String) sessionData.get("category");

                        // Vérifiez les conditions
                        if ("active".equals(status) && userName.equals(user2)) {
                            Log.d(TAG, "Condition met. Navigating to questionduoActivity");

                            Intent intent = new Intent(getActivity(), questionduoActivity.class);
                            intent.putExtra("username", userName);
                            intent.putExtra("duoId", sessionId);
                            intent.putExtra("category", category);
                            startActivity(intent);
                            requireActivity().finish();
                            return; // Sortir de la boucle après la navigation
                        }
                    }else {
                        return;
                    }
                }

                Log.d(TAG, "No active sessions found for user: " + userName);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching duo_sessions: " + error.getMessage());
            }
        });
    }

    private void displayInvitationDialog(String sender, String category, String invitationId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Invitation de Jeu");
        builder.setMessage(sender + " vous invite à jouer dans la catégorie : " + category);

        builder.setPositiveButton("Accepter", (dialog, which) -> {
            DatabaseReference invitationRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("invitations").child(invitationId);
            invitationRef.child("status").setValue("accepted").addOnSuccessListener(aVoid -> {
                ProgressDialog progressDialog = new ProgressDialog(getContext());


// Simulate a connection process (replace with your actual logic)
                try {
                    progressDialog.setMessage("Connexion en cours...");
                    progressDialog.show(); // Show the dialog immediately
                    Thread.sleep(2000); // Wait for 10 seconds
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                progressDialog.dismiss();
                fetchAndNavigateIfConditionMet(username);

            });
        });

        builder.setNegativeButton("Refuser", (dialog, which) -> {
            DatabaseReference invitationRef = FirebaseDatabase.getInstance().getReference("invitations").child(invitationId);
            invitationRef.child("status").setValue("declined");
            dialog.dismiss();
        });

        builder.create().show();
    }


    public void fetchDuoSessions(String sender) {
        DatabaseReference duoRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("duo_sessions").push();
        duoRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Vérifier si des données existent
                if (dataSnapshot.exists()) {
                    for (DataSnapshot sessionSnapshot : dataSnapshot.getChildren()) {
                        // Récupérer les données de chaque session
                        String sessionId = sessionSnapshot.child("sessionId").getValue(String.class);
                        String user1 = sessionSnapshot.child("user1").getValue(String.class);
                        String user2 = sessionSnapshot.child("user2").getValue(String.class);
                        String category = sessionSnapshot.child("category").getValue(String.class);
                        String status = sessionSnapshot.child("status").getValue(String.class);

                      if (user2.equals(username) && user1.equals(sender) ) {
                          Intent intent = new Intent(getActivity(), questionduoActivity.class);
                          intent.putExtra("username", username);
                          intent.putExtra("duoId", sessionId);
                          intent.putExtra("category", category);
                          startActivity(intent);
                          requireActivity().finish();
                      }
                    }
                } else {
                    System.out.println("Aucune session trouvée.");
                }
            }
            private void fetchAndNavigateIfConditionMet(String userName) {
                Log.d(TAG, "Fetching data from duo_sessions");

                DatabaseReference duoSessionsRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                        .getReference("duo_sessions");

                duoSessionsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "Duo sessions data fetched");
                        for (DataSnapshot sessionSnapshot : snapshot.getChildren()) {
                            Map<String, Object> sessionData = (Map<String, Object>) sessionSnapshot.getValue();

                            if (sessionData != null) {
                                String status = (String) sessionData.get("status");
                                String user2 = (String) sessionData.get("user2");
                                String sessionId = (String) sessionData.get("sessionId");
                                String category = (String) sessionData.get("category");

                                // Vérifiez les conditions
                                if ("active".equals(status) && userName.equals(user2)) {
                                    Log.d(TAG, "Condition met. Navigating to questionduoActivity");

                                    Intent intent = new Intent(getActivity(), questionduoActivity.class);
                                    intent.putExtra("username", userName);
                                    intent.putExtra("duoId", sessionId);
                                    intent.putExtra("category", category);
                                    startActivity(intent);
                                    requireActivity().finish();
                                    return; // Sortir de la boucle après la navigation
                                }
                            }
                        }

                        Log.d(TAG, "No active sessions found for user: " + userName);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error fetching duo_sessions: " + error.getMessage());
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Gérer les erreurs
                Log.e(TAG, "Erreur lors de la récupération des données: " + databaseError.getMessage());
            }
        });
    }



    private void createRoom(String inviter, String invitee, String category, int scoreInviter, int scoreInvitee) {
        DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("rooms").push();
        String roomId = roomRef.getKey();

        Room room = new Room(roomId, invitee, inviter, category, scoreInviter, scoreInvitee);
        roomRef.setValue(room).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Room created successfully with ID: " + roomId);
            // Démarrer l'activité questionduoActivity pour les deux utilisateurs
            Intent intent = new Intent(getActivity(), questionduoActivity.class);
            intent.putExtra("session_id", roomId);
            intent.putExtra("user_name", username); // Passer le nom de l'utilisateur
            startActivity(intent);
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to create room: " + e.getMessage());
        });
    }

    private void listenForInvitations(String userName) {
        DatabaseReference invitationRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("invitations");

        invitationRef.orderByChild("receiver").equalTo(userName)
                .addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                        Map<String, Object> invitation = (Map<String, Object>) snapshot.getValue();
                        if (invitation != null && "pending".equals(invitation.get("status"))) {
                            String sender = (String) invitation.get("sender");
                            String category = (String) invitation.get("category");
                            displayInvitationDialog(sender, category, snapshot.getKey());

                        }
                    }

                    @Override
                    public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {}

                    @Override
                    public void onChildRemoved(@NonNull DataSnapshot snapshot) {}

                    @Override
                    public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Error listening for invitations: " + error.getMessage());
                    }
                });
    }

    private void updateUI() {
        usernameTextView.setText(username);
        scoreTextView.setText(String.valueOf(score));
        loadAvatar(avatarName);
    }

    private void loadAvatar(String avatarName) {
        try {
            int avatarResourceId = getResources().getIdentifier(avatarName, "drawable", requireContext().getPackageName());
            if (avatarResourceId != 0) {
                avatarImageView.setImageResource(avatarResourceId);
            } else {
                Log.w(TAG, "Avatar introuvable, chargement de l'avatar par défaut");
                avatarImageView.setImageResource(R.drawable.person3);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors du chargement de l'avatar : " + e.getMessage());
            avatarImageView.setImageResource(R.drawable.person3);
        }
    }

    private void playSingle(View view) {
        Intent intent = new Intent(getActivity(), Lancer_singleActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
    }

    private void playDuo(View view) {
        Intent intent = new Intent(getActivity(), Lancer_duoActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (invitationRef != null) {
            invitationRef.removeEventListener((ChildEventListener) this);
        }
    }
}



