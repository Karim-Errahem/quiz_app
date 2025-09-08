package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    com.ismaeldivita.chipnavigation.ChipNavigationBar bottomNavigationView;

    private Bundle userDataBundle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Récupérer le nom d'utilisateur depuis l'Intent
        String userName = getIntent().getStringExtra("userName");
        if (userName == null || userName.isEmpty()) {
            Log.e(TAG, "Nom de l'utilisateur non fourni.");

            finish();
            return;
        }
        listenForInvitations(userName);
        Log.d(TAG, "Nom d'utilisateur reçu : " + userName);

        // Charger les données utilisateur
        fetchUserData(userName);

        // Configurer la barre de navigation
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(id -> {
            Fragment selectedFragment;
            if (id == R.id.home) {
                selectedFragment = new mainFragment();
                selectedFragment.setArguments(userDataBundle);
            } else if (id == R.id.board) {
                selectedFragment = new classementFragment();
                selectedFragment.setArguments(userDataBundle);
            } else if (id == R.id.profile) {
                selectedFragment = new ProfileFragment();
                selectedFragment.setArguments(userDataBundle);
            } else {
                selectedFragment = new mainFragment();
                selectedFragment.setArguments(userDataBundle);
            }

            // Attacher les données utilisateur au fragment sélectionné
            if (userDataBundle != null) {
                selectedFragment.setArguments(userDataBundle);
            }
            loadFragment(selectedFragment);
        });

        // Charger le fragment initial (Home)
        bottomNavigationView.setItemSelected(R.id.home, true);
    }

    private void fetchUserData(String userName) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("users");

        databaseReference.child(userName).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Récupérer les données utilisateur
                    String email = dataSnapshot.child("email").getValue(String.class);
                    Integer score = dataSnapshot.child("score").getValue(Integer.class);
                    String avatar = dataSnapshot.child("avatar").getValue(String.class);

                    Integer partie_perdu_single_art =dataSnapshot.child("partie_perdu_single_art").getValue(Integer.class);
                    Integer parte_ganier_single_art =dataSnapshot.child("parte_ganier_single_art").getValue(Integer.class);
                    Integer parte_ganier_duo_art =dataSnapshot.child("parte_ganier_duo_art").getValue(Integer.class);
                    Integer partie_perdu_duo_art =dataSnapshot.child("partie_perdu_duo_art").getValue(Integer.class);

                    Integer partie_perdu_duo_sport =dataSnapshot.child("partie_perdu_duo_sport").getValue(Integer.class);
                    Integer parte_ganier_duo_sport =dataSnapshot.child("parte_ganier_duo_sport").getValue(Integer.class);
                    Integer partie_perdu_single_sport =dataSnapshot.child("partie_perdu_single_sport").getValue(Integer.class);
                    Integer parte_ganier_single_sport =dataSnapshot.child("parte_ganier_single_sport").getValue(Integer.class);

                    Integer partie_ganier_duo_history =dataSnapshot.child("partie_ganier_duo_history").getValue(Integer.class);
                    Integer partie_perdue_duo_history =dataSnapshot.child("partie_perdue_duo_history").getValue(Integer.class);
                    Integer partie_ganier_single_history =dataSnapshot.child("partie_ganier_single_history").getValue(Integer.class);
                    Integer partie_perdu_single_history =dataSnapshot.child("partie_perdu_single_history").getValue(Integer.class);

                    Integer partie_perdu_single_science =dataSnapshot.child("partie_perdu_single_science").getValue(Integer.class);
                    Integer partie_ganier_single_science =dataSnapshot.child("partie_ganier_single_science").getValue(Integer.class);
                    Integer partie_perdue_duo_science =dataSnapshot.child("partie_perdue_duo_science").getValue(Integer.class);
                    Integer partie_ganier_duo_science =dataSnapshot.child("partie_ganier_duo_science").getValue(Integer.class);
                    // Créer un bundle pour transmettre les données
                    userDataBundle = new Bundle();
                    userDataBundle.putString("username", userName);
                    userDataBundle.putString("avatar", avatar);
                    userDataBundle.putInt("score", score != null ? score : 0);
                    userDataBundle.putInt("partie_perdu_single_science", partie_perdu_single_science != null ? partie_perdu_single_science : 0 );
                    userDataBundle.putInt("partie_ganier_single_science", partie_ganier_single_science != null ? partie_ganier_single_science : 0);
                    userDataBundle.putInt("partie_perdue_duo_science", partie_perdue_duo_science != null ? partie_perdue_duo_science : 0);
                    userDataBundle.putInt("partie_ganier_duo_science", partie_ganier_duo_science != null ? partie_ganier_duo_science : 0);

                    userDataBundle.putInt("partie_perdu_single_history", partie_perdu_single_history != null ? partie_perdu_single_history : 0);
                    userDataBundle.putInt("partie_ganier_single_history", partie_ganier_single_history != null ? partie_ganier_single_history : 0);
                    userDataBundle.putInt("partie_perdu_duo_history", partie_perdue_duo_history != null ? partie_perdue_duo_history : 0);
                    userDataBundle.putInt("partie_ganier_duo_history", partie_ganier_duo_history != null ? partie_ganier_duo_history : 0);

                    userDataBundle.putInt("partie_perdu_single_sport", partie_perdu_single_sport != null ? partie_perdu_single_sport : 0);
                    userDataBundle.putInt("partie_ganier_single_sport", parte_ganier_single_sport != null ? parte_ganier_single_sport : 0);
                    userDataBundle.putInt("partie_perdu_duo_sport", partie_perdu_duo_sport != null ? partie_perdu_duo_sport : 0);
                    userDataBundle.putInt("partie_ganier_duo_sport", parte_ganier_duo_sport  != null ? parte_ganier_duo_sport : 0);

                    userDataBundle.putInt("partie_perdu_single_art", partie_perdu_single_art != null ? partie_perdu_single_art : 0);
                    userDataBundle.putInt("partie_ganier_single_art", parte_ganier_single_art != null ? parte_ganier_single_art : 0);
                    userDataBundle.putInt("partie_perdu_duo_art", partie_perdu_duo_art != null ? partie_perdu_duo_art : 0);
                    userDataBundle.putInt("partie_ganier_duo_art", parte_ganier_duo_art != null ? parte_ganier_duo_art : 0);



                    // Charger le fragment initial avec les données
                    mainFragment fragment = new mainFragment();
                    fragment.setArguments(userDataBundle);
                    loadFragment(fragment);

                    Log.d(TAG, "Utilisateur chargé : " + userName);
                } else {
                    Log.w(TAG, "Nom d'utilisateur introuvable : " + userName);
                    Toast.makeText(MainActivity.this, "Nom d'utilisateur introuvable", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Erreur lors de la récupération des données utilisateur : " + databaseError.getMessage());
                Toast.makeText(MainActivity.this, "Erreur : " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void listenForInvitations(String userName) {
        DatabaseReference invitationRef = FirebaseDatabase.getInstance()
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

    private void displayInvitationDialog(String sender, String category, String invitationId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Invitation de Jeu");
        builder.setMessage(sender + " vous invite à jouer dans la catégorie : " + category);

        builder.setPositiveButton("Accepter", (dialog, which) -> {
            DatabaseReference invitationRef = FirebaseDatabase.getInstance()
                    .getReference("invitations")
                    .child(invitationId);

            invitationRef.child("status").setValue("accepted").addOnSuccessListener(aVoid -> {
                Intent intent = new Intent(this, questionduoActivity.class);
                intent.putExtra("sender", sender);
                intent.putExtra("category", category);
                startActivity(intent);
            });
        });

        builder.setNegativeButton("Refuser", (dialog, which) -> {
            DatabaseReference invitationRef = FirebaseDatabase.getInstance()
                    .getReference("invitations")
                    .child(invitationId);
            invitationRef.child("status").setValue("declined");
            dialog.dismiss();
        });

        builder.create().show();
    }


    private void loadFragment(Fragment fragment) {
        Log.d(TAG, "Chargement du fragment : " + fragment.getClass().getSimpleName());
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        fragmentTransaction.replace(R.id.main_content, fragment);
        fragmentTransaction.commit();
    }
}
