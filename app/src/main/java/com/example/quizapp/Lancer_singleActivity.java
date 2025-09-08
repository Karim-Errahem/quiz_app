package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Lancer_singleActivity extends AppCompatActivity {
    ImageView retour;
    String userName;
    Button play;
    LinearLayout sc, art, sport, history;
    String selectedCategory = null; // Variable pour enregistrer la catégorie sélectionnée

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userName = getIntent().getStringExtra("username");
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lancer_single);

        // Écouter les fenêtres système pour le padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialiser les éléments de l'interface
        sc = findViewById(R.id.science);
        art = findViewById(R.id.art);
        sport = findViewById(R.id.sport);
        history = findViewById(R.id.history);
        play = findViewById(R.id.playButton);  // Assurez-vous que vous avez un bouton 'Play' dans votre layout

        // Mettre le bouton Play invisible au départ
        play.setVisibility(View.GONE);

        // Définir les gestionnaires de clics pour chaque catégorie
        sc.setOnClickListener(v -> selectCategory("science"));
        art.setOnClickListener(v -> selectCategory("art"));
        sport.setOnClickListener(v -> selectCategory("sport"));
        history.setOnClickListener(v -> selectCategory("history"));

        // Ajouter un écouteur pour le bouton retour
        retour = findViewById(R.id.retour_au_page_principale);
        retour.setOnClickListener(this::retournerClick);

        // Ajouter un écouteur pour le bouton Play
        play.setOnClickListener(v -> startQuestionActivity());
    }

    // Méthode pour enregistrer la catégorie sélectionnée et afficher le bouton Play
    private void selectCategory(String category) {
        selectedCategory = category;  // Enregistrer la catégorie sélectionnée
        Toast.makeText(this, "Catégorie sélectionnée : " + category, Toast.LENGTH_SHORT).show();
        play.setVisibility(View.VISIBLE);  // Afficher le bouton Play
    }

    // Lancer QuestionActivity en envoyant le nom d'utilisateur et la catégorie sélectionnée
    private void startQuestionActivity() {
        if (selectedCategory != null) {
            Intent intent = new Intent(Lancer_singleActivity.this, questionActivity.class);
            intent.putExtra("username", userName);  // Passer le nom d'utilisateur
            intent.putExtra("category", selectedCategory);  // Passer la catégorie sélectionnée
            startActivity(intent);  // Démarrer l'activité QuestionActivity
            finish();  // Fermer Lancer_singleActivity
        } else {
            Toast.makeText(this, "Veuillez sélectionner une catégorie.", Toast.LENGTH_SHORT).show();
        }
    }

    // Retourner à la page principale
    public void retournerClick(View view) {
        Intent intent = new Intent(Lancer_singleActivity.this, MainActivity.class);
        intent.putExtra("userName", userName);  // Transmettre le nom d'utilisateur
        startActivity(intent);  // Lancer MainActivity
        finish();  // Fermer Lancer_singleActivity
    }
}

