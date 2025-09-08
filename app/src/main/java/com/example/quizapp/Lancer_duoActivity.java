package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.*;

public class Lancer_duoActivity extends AppCompatActivity {

    private static final String TAG = "Lancer_duoActivity"; // Tag pour logs
    private RecyclerView recyclerView;
    private Adapteur noteAdapter;
    private DatabaseReference databaseReference;
    private LinearLayout sc, art, sport, history;
    private String userName;
     public String selectedCategory = null;
public String id;
    public String getSelectedCategory() {
        return selectedCategory;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started"); // Log pour début de l'activité

        setContentView(R.layout.activity_lancer_duo); // Charger le bon fichier XML
        userName = getIntent().getStringExtra("username");
        Log.d(TAG, "Received userName: " + userName);

        // Initialisation des vues
        sc = findViewById(R.id.science);
        art = findViewById(R.id.art);
        sport = findViewById(R.id.sport);
        history = findViewById(R.id.history);
        recyclerView = findViewById(R.id.recyclervierwrecherche);

        // Vérification des vues
        if (sc == null || art == null || sport == null || history == null || recyclerView == null) {
            Log.e(TAG, "Some views are null. Check your XML file IDs.");
        } else {
            Log.d(TAG, "All views are initialized successfully.");


            // Définir les gestionnaires de clics pour chaque catégorie
            sc.setOnClickListener(v -> {
                selectedCategory = "science";
                Log.d(TAG, "Category selected: " + "science");
                Toast.makeText(this, "Catégorie sélectionnée : " + "science", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Science category clicked");
                if (noteAdapter != null) {

                    noteAdapter.notifyDataSetChanged(); // Met à jour l'affichage si nécessaire
                }
            });
            art.setOnClickListener(v -> {

                selectedCategory = "art";
                Log.d(TAG, "Category selected: " + "art");
                Toast.makeText(this, "Catégorie sélectionnée : " + "art", Toast.LENGTH_SHORT).show();
                if (noteAdapter != null) {

                    noteAdapter.notifyDataSetChanged(); // Met à jour l'affichage si nécessaire
                }
            });
            sport.setOnClickListener(v -> {
                selectedCategory = "sport";
                Log.d(TAG, "Category selected: " + "sport");
                Toast.makeText(this, "Catégorie sélectionnée : " + "sport", Toast.LENGTH_SHORT).show();
                if (noteAdapter != null) {

                    noteAdapter.notifyDataSetChanged(); // Met à jour l'affichage si nécessaire
                }
            });
            history.setOnClickListener(v -> {

                selectedCategory = "sport";
                Log.d(TAG, "Category selected: " + "history");
                Toast.makeText(this, "Catégorie sélectionnée : " + "history", Toast.LENGTH_SHORT).show();
                if (noteAdapter != null) {

                    noteAdapter.notifyDataSetChanged(); // Met à jour l'affichage si nécessaire
                }
            });

            setupRecyclerView();
            listenForInvitationStatus();

        }

        Log.d(TAG, "onCreate finished");
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        Log.d(TAG, "Category selected: " + category);
        Toast.makeText(this, "Catégorie sélectionnée : " + category, Toast.LENGTH_SHORT).show();


    }

    private void setupRecyclerView() {
        databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("users");

        // Requête Firebase pour récupérer les utilisateurs triés par score (croissant)
        Query query = databaseReference.orderByChild("score");

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Users> userList = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Users user = data.getValue(Users.class);
                    if (user != null && user.getName() != userName) {
                        userList.add(user);
                    }
                }

                // Inverser la liste pour obtenir l'ordre décroissant
                Collections.reverse(userList);

                // Configurer le RecyclerView avec l'adaptateur
                noteAdapter = new Adapteur(userList,userName,Lancer_duoActivity.this);
                recyclerView.setLayoutManager(new LinearLayoutManager(Lancer_duoActivity.this));
                recyclerView.setAdapter(noteAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Erreur lors de la récupération des données : " + error.getMessage());
            }
        });
    }


    private void listenForInvitationStatus() {
        Log.d(TAG, "Listening for invitation status updates");

        DatabaseReference invitationRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("invitations");

        invitationRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Log.d(TAG, "Invitation status changed: " + snapshot);
                Map<String, Object> invitation = (Map<String, Object>) snapshot.getValue();
                if (invitation != null) {
                    String status = (String) invitation.get("status");
                    String sender = (String) invitation.get("sender");
                    String receiver = (String) invitation.get("receiver");
                    String category = (String) invitation.get("category");
                    createDuoSession(receiver,category);
                    if ("accepted".equals(status) && userName.equals(sender)) {
                        Log.d(TAG, "Your invitation was accepted by: " + receiver);

                        Toast.makeText(Lancer_duoActivity.this,
                                "Votre invitation a été acceptée par " + receiver,
                                Toast.LENGTH_LONG).show();
                    }
                } else {
                    Log.w(TAG, "Null invitation data on status change");
                }
            }

            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {}

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error listening for invitation status updates: " + error.getMessage());
            }
        });
    }



    private void listenForInvitations() {
        Log.d(TAG, "Listening for invitations");
        DatabaseReference invitationRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("invitations");
        invitationRef.orderByChild("recipient").equalTo(userName).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                Log.d(TAG, "New invitation added: " + snapshot);
                Map<String, Object> invitation = (Map<String, Object>) snapshot.getValue();
                if (invitation != null) {
                    String sender = (String) invitation.get("sender");
                    Log.d(TAG, "Invitation sender: " + sender);
                    displayInvitation(sender);
                } else {
                    Log.w(TAG, "Null invitation data");
                }
            }

            @Override
            public void onChildChanged(DataSnapshot snapshot, String previousChildName) {}

            @Override
            public void onChildRemoved(DataSnapshot snapshot) {}

            @Override
            public void onChildMoved(DataSnapshot snapshot, String previousChildName) {}

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Error listening for invitations: " + error.getMessage());
            }
        });
    }

    public void displayInvitation(String sender) {

        Log.d(TAG, "Displaying invitation from: " + sender);
String invitationId = noteAdapter.id;
        // Créer un dialogue pour afficher l'invitation
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Invitation to Play");
        builder.setMessage(sender + " vous a invité à jouer !");

        // Bouton pour accepter l'invitation
        builder.setPositiveButton("Accepter", (dialog, which) -> {
            DatabaseReference invitationRef = FirebaseDatabase.getInstance().getReference("invitations")
                    .child(userName);


            invitationRef.child("status").setValue("accepted")
                    .addOnSuccessListener(aVoid -> {


                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to update invitation status: " + e.getMessage());
                    });
        });

        // Bouton pour refuser l'invitation
        builder.setNegativeButton("Refuser", (dialog, which) -> {
            dialog.dismiss(); // Fermer le dialogue
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    String idRoom;
    private void createDuoSession(String sender,String cat) {
        Log.d(TAG, "Creating duo session for users: " + userName + " and " + sender);

        DatabaseReference duoRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("duo_sessions").push();

        if (selectedCategory == null || userName == null || sender == null) {
            Log.e(TAG, "Invalid data: selectedCategory, userName or sender is null");
            return;
        }

        String duoSessionId = duoRef.getKey();
        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("sessionId", duoSessionId);
        sessionData.put("user1", userName);
        sessionData.put("user2", sender);
        sessionData.put("category", cat);
        sessionData.put("status", "active");
        sessionData.put("score_user1", 0);
        sessionData.put("score_user2", 0);

        duoRef.setValue(sessionData).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Duo session created successfully with ID: " + duoSessionId);
            Intent intent = new Intent(Lancer_duoActivity.this, questionduoActivity.class);
            intent.putExtra("username", userName);
            intent.putExtra("duoId", duoSessionId);
            intent.putExtra("category", cat);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to create duo session: " + e.getMessage());
        });
    }



}

