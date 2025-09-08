package com.example.quizapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UpdateActivity extends AppCompatActivity {
    EditText user;
    EditText password;
    Button update, home;
    DatabaseReference databaseReference;
    String username;
    String newusername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        username = getIntent().getStringExtra("username");
newusername = username;
        user = findViewById(R.id.upuser_name);
        password = findViewById(R.id.uppassword);
        update = findViewById(R.id.updatebutton);
        home = findViewById(R.id.returntomain);

        // Référence Firebase
        databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("users").child(username);

        // Récupérer les données actuelles
        fetchUserData();

        // Bouton de mise à jour
        update.setOnClickListener(v -> updateUserData());

        // Retour à l'accueil
        home.setOnClickListener(v -> {
            Intent intent = new Intent(UpdateActivity.this, MainActivity.class);
            intent.putExtra("username", newusername);
            startActivity(intent);
            finish();
        });
    }

    private void fetchUserData() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String currentName = snapshot.child("name").getValue(String.class);
                    String currentPassword = snapshot.child("password").getValue(String.class);

                    user.setText(currentName);
                    password.setText(currentPassword);
                } else {
                    Toast.makeText(UpdateActivity.this, "Utilisateur introuvable", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(UpdateActivity.this, "Erreur de chargement des données", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUserData() {
        String newName = user.getText().toString();
        String newPassword = password.getText().toString();

        if (newName.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }
newusername = newName;
        databaseReference.child("name").setValue(newName);
        databaseReference.child("password").setValue(newPassword).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(UpdateActivity.this, "Mise à jour réussie", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(UpdateActivity.this, MainActivity.class);
                intent.putExtra("username", newusername);
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(UpdateActivity.this, "Erreur de mise à jour", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
