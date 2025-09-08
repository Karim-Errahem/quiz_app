package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ResulltatActivity extends AppCompatActivity {
    androidx.appcompat.widget.AppCompatButton backtomain;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resulltat);

        // Récupérer les données passées depuis questionActivity
        Intent intent = getIntent();
        String userName = intent.getStringExtra("username");
        String category = intent.getStringExtra("category");
        int score = intent.getIntExtra("score", 0);
        int vrai = intent.getIntExtra("questionstrue", 0); // Le nombre de bonnes réponses
        String verifganier;

        // Vérifier si l'utilisateur a gagné ou perdu
        verifganier = (vrai >= 5) ? "Gagné!" : "Perdu!";

        // Afficher le score
        TextView scoreTextView = findViewById(R.id.score);
        scoreTextView.setText(vrai + "/10");

        // Référence à Firebase pour récupérer les données de l'utilisateur
        DatabaseReference userRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("users")
                .child(userName);

        // Récupérer les données actuelles de l'utilisateur
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Récupérer les valeurs actuelles avec des valeurs par défaut si null
                    int parteGanierArt = getIntValue(dataSnapshot, "parte_ganier_single_art");
                    int partieGanierHistory = getIntValue(dataSnapshot, "partie_ganier_single_history");
                    int partieGanierScience = getIntValue(dataSnapshot, "partie_ganier_single_science");
                    int parteGanierSport = getIntValue(dataSnapshot, "parte_ganier_single_sport");

                    int partiePerduArt = getIntValue(dataSnapshot, "partie_perdu_single_art");
                    int partiePerduHistory = getIntValue(dataSnapshot, "partie_perdu_single_history");
                    int partiePerduScience = getIntValue(dataSnapshot, "partie_perdu_single_science");
                    int partePerduSport = getIntValue(dataSnapshot, "parte_perdu_single_sport");

                    int userScore = getIntValue(dataSnapshot, "score");

                    // Mettre à jour les valeurs en fonction du résultat
                    if (verifganier.equals("Gagné!")) {
                        switch (category) {
                            case "art":
                                userRef.child("parte_ganier_single_art").setValue(parteGanierArt + 1);
                                break;
                            case "history":
                                userRef.child("partie_ganier_single_history").setValue(partieGanierHistory + 1);
                                break;
                            case "science":
                                userRef.child("partie_ganier_single_science").setValue(partieGanierScience + 1);
                                break;
                            case "sport":
                                userRef.child("parte_ganier_single_sport").setValue(parteGanierSport + 1);
                                break;
                        }
                    } else {
                        switch (category) {
                            case "art":
                                userRef.child("partie_perdu_single_art").setValue(partiePerduArt + 1);
                                break;
                            case "history":
                                userRef.child("partie_perdu_single_history").setValue(partiePerduHistory + 1);
                                break;
                            case "science":
                                userRef.child("partie_perdu_single_science").setValue(partiePerduScience + 1);
                                break;
                            case "sport":
                                userRef.child("parte_perdu_single_sport").setValue(partePerduSport + 1);
                                break;
                        }
                    }

                    // Ajouter le score total
                    userRef.child("score").setValue(userScore + score);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Log l'erreur
                Log.e("FirebaseError", "Erreur lors de l'accès aux données utilisateur: " + databaseError.getMessage());
            }
        });
        backtomain = findViewById(R.id.baccktoMainactivity);
        backtomain.setOnClickListener(v -> {
            Intent intent1 = new Intent(ResulltatActivity.this, MainActivity.class);
            intent1.putExtra("userName", userName);
            startActivity(intent1);
            finish();
        });
    }

    /**
     * Méthode pour récupérer une valeur entière d'un snapshot avec une valeur par défaut si null.
     *
     * @param snapshot Snapshot de données Firebase
     * @param key      Clé pour récupérer la valeur
     * @return Valeur entière ou 0 si elle est absente
     */
    private int getIntValue(DataSnapshot snapshot, String key) {
        Integer value = snapshot.child(key).getValue(Integer.class);
        return value != null ? value : 0; // Retourner 0 si null
    }
}

