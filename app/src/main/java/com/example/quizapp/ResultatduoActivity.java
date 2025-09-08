package com.example.quizapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class ResultatduoActivity extends AppCompatActivity {
    androidx.appcompat.widget.AppCompatButton backtomain;
    TextView nom_utilisateur1, nom_utilisateur2, score_utilisateur_1, score_utilisateur_2;
    String category;
    String username;
    String idsession;
    String winner;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_resultatduo);

        // Set padding for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize TextViews
        nom_utilisateur1 = findViewById(R.id.user1_name);
        nom_utilisateur2 = findViewById(R.id.user2_name);
        score_utilisateur_1 = findViewById(R.id.user_1_score);
        score_utilisateur_2 = findViewById(R.id.user_2_score);

        // Retrieve session data from intent
        idsession = getIntent().getStringExtra("duoId");
        category = getIntent().getStringExtra("category");
        username = getIntent().getStringExtra("username");

        // Initialize Firebase reference
        databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("duo_sessions");

        // Fetch the session data based on the session ID
        databaseReference.child(idsession).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Retrieve user data from the session
                    String user1 = dataSnapshot.child("user1").getValue(String.class);
                    String user2 = dataSnapshot.child("user2").getValue(String.class);
                    int score1 = dataSnapshot.child("score_user1").getValue(Integer.class);
                    int score2 = dataSnapshot.child("score_user2").getValue(Integer.class);

                    // Determine the winner
                    if (score1 > score2) {
                        winner = user1;
                    } else if (score1 < score2) {
                        winner = user2;
                    }

                    // Update the UI with the names and scores
                    nom_utilisateur1.setText(user1);
                    nom_utilisateur2.setText(user2);
                    score_utilisateur_1.setText(String.valueOf(score1));
                    score_utilisateur_2.setText(String.valueOf(score2));

                    // Update profile for the winner
                    update_profile_winner(category, winner, Math.max(score1, score2));
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle potential errors
            }
        });

        backtomain = findViewById(R.id.baccktoMainactivity);
        backtomain.setOnClickListener(v -> {
            Intent intent1 = new Intent(ResultatduoActivity.this, MainActivity.class);
            intent1.putExtra("userName", username);
            startActivity(intent1);
            finish();
        });
    }

    void update_profile_winner(String category, String userName, int score) {
        // Reference to Firebase to retrieve user data
        DatabaseReference userRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("users")
                .child(userName);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Retrieve current values with default if null
                    int parteGanierArt = getIntValue(dataSnapshot, "parte_ganier_duo_art");
                    int partieGanierHistory = getIntValue(dataSnapshot, "partie_ganier_duo_history");
                    int partieGanierScience = getIntValue(dataSnapshot, "partie_ganier_duo_science");
                    int parteGanierSport = getIntValue(dataSnapshot, "parte_ganier_duo_sport");

                    int partiePerduArt = getIntValue(dataSnapshot, "partie_perdu_duo_art");
                    int partiePerduHistory = getIntValue(dataSnapshot, "partie_perdu_duo_history");
                    int partiePerduScience = getIntValue(dataSnapshot, "partie_perdu_duo_science");
                    int partePerduSport = getIntValue(dataSnapshot, "parte_perdu_duo_sport");

                    int userScore = getIntValue(dataSnapshot, "score");

                    // Update values based on the result
                    if (winner.equals(userName)) {
                        switch (category) {
                            case "art":
                                userRef.child("parte_ganier_duo_art").setValue(parteGanierArt + 1);
                                break;
                            case "history":
                                userRef.child("partie_ganier_duo_history").setValue(partieGanierHistory + 1);
                                break;
                            case "science":
                                userRef.child("partie_ganier_duo_science").setValue(partieGanierScience + 1);
                                break;
                            case "sport":
                                userRef.child("parte_ganier_duo_sport").setValue(parteGanierSport + 1);
                                break;
                        }
                    } else {
                        switch (category) {
                            case "art":
                                userRef.child("partie_perdu_duo_art").setValue(partiePerduArt + 1);
                                break;
                            case "history":
                                userRef.child("partie_perdu_duo_history").setValue(partiePerduHistory + 1);
                                break;
                            case "science":
                                userRef.child("partie_perdu_duo_science").setValue(partiePerduScience + 1);
                                break;
                            case "sport":
                                userRef.child("parte_perdu_duo_sport").setValue(partePerduSport + 1);
                                break;
                        }
                    }

                    // Add the total score
                    userRef.child("score").setValue(userScore + score);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors
            }
        });
    }

    int getIntValue(DataSnapshot snapshot, String key) {
        Integer value = snapshot.child(key).getValue(Integer.class);
        return value != null ? value : 0;
    }
}
