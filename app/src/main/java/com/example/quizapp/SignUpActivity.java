package com.example.quizapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {
    private EditText usernameEditText, emailEditText, passwordEditText;
    private Button signUpButton;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    String selectedAvatar = "person1.png";
    // Avatar par défaut

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Initialisation des composants
        usernameEditText = findViewById(R.id.user_name);
        emailEditText = findViewById(R.id.signup_email);
        passwordEditText = findViewById(R.id.signup_password);
        signUpButton = findViewById(R.id.signup_button);
        auth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("users");

        // Sélection de l'avatar


        findViewById(R.id.imageViewProfile1).setOnClickListener(v -> selectedAvatar = "person1");
        findViewById(R.id.imageViewProfile2).setOnClickListener(v -> selectedAvatar = "person2");
        findViewById(R.id.imageViewProfile3).setOnClickListener(v -> selectedAvatar = "person3");
        findViewById(R.id.imageViewProfile4).setOnClickListener(v -> selectedAvatar = "person4");


        // Bouton d'inscription
        signUpButton.setOnClickListener(v -> signUpUser());
    }

    private void signUpUser() {
        String username = usernameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Tous les champs sont obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        // Vérification de l'unicité du nom d'utilisateur
        databaseReference.child(username).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Toast.makeText(this, "Le nom d'utilisateur est déjà pris", Toast.LENGTH_SHORT).show();
                    } else {
                        registerUser(username, email, password);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur de vérification", Toast.LENGTH_SHORT).show());
    }

    private void registerUser(String username, String email, String password) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            saveUserToDatabase(user.getUid(), username, email,password);
                        }
                    } else {
                        Toast.makeText(this, "Erreur : " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserToDatabase(String uid, String username, String email,String password) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", username);
        userMap.put("email", email);
        userMap.put("password",password);
        userMap.put("avatar",selectedAvatar);
        userMap.put("score", 0);
        userMap.put("parte_ganier_single_sport", 0);
        userMap.put("partie_perdu_single_sport", 0);
        userMap.put("partie_perdu_duo_sport", 0);
        userMap.put("parte_ganier_duo_sport", 0);
        userMap.put("partie_ganier_single_history", 0);
        userMap.put("partie_perdu_single_history", 0);
        userMap.put("partie_ganier_duo_history", 0);
        userMap.put("partie_perdue_duo_history", 0);
        userMap.put("parte_ganier_single_art", 0);
        userMap.put("partie_perdu_single_art", 0);
        userMap.put("partie_perdu_duo_art", 0);
        userMap.put("parte_ganier_duo_art", 0);
        userMap.put("partie_ganier_single_science", 0);
        userMap.put("partie_perdu_single_science", 0);
        userMap.put("partie_ganier_duo_science", 0);
        userMap.put("partie_perdue_duo_science", 0);

        // Ajoutez vos autres champs ici
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Connexion en cours...");
        progressDialog.show();
        databaseReference.child(username)
                .setValue(userMap)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Inscription réussie", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
