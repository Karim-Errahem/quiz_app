package com.example.quizapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class questionduoActivity extends AppCompatActivity {
    String userName, selectedCategory;
    TextView questionText, timerTextView, questionNumberText;
    RecyclerView optionsRecyclerView;
    ImageView nextButton, backButton;

    DatabaseReference databaseReference;
    List<Question> questionList = new ArrayList<>();
    int currentQuestionIndex = 0;
    int score=10;
    int vrai=0;
    int cal;
    String stringscore;
    int questionsAnswered = 0;
    CountDownTimer countDownTimer;
    long globalTimeLeft = 30000;
    String sessionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question);

        // Initialisation des vues
        sessionId = getIntent().getStringExtra("duoId");
        userName = getIntent().getStringExtra("username");
        selectedCategory = getIntent().getStringExtra("category");
        questionText = findViewById(R.id.question);
        timerTextView = findViewById(R.id.timer);
        questionNumberText = findViewById(R.id.numerodequestion);
        optionsRecyclerView = findViewById(R.id.liste_des_reponce);
        nextButton = findViewById(R.id.btn_avance);
        backButton = findViewById(R.id.btn_retour);

        // Configuration de RecyclerView
        optionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Démarrer le timer global de 30 secondes
        startGlobalTimer();

        // Récupération des questions depuis Firebase
        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("categories")
                .child(selectedCategory)
                .child("questions");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d("QuestionActivity", "Snapshot: " + snapshot.toString());
                if (snapshot.exists()) {
                    for (DataSnapshot questionSnapshot : snapshot.getChildren()) {
                        Question question = questionSnapshot.getValue(Question.class);
                        if (question != null) {
                            questionList.add(question);
                        }
                    }
                    displayQuestion(); // Afficher la première question
                } else {
                    Log.d("QuestionActivity", "No questions found in the database.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("QuestionActivity", "Failed to load questions: " + error.getMessage());
            }
        });

        // Gestion du bouton "Suivant"
        nextButton.setOnClickListener(v -> {
            Log.d("QuestionActivity", "Next question button clicked");
            nextQuestion();
        });

        // Gestion du bouton "Retour"
        backButton.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                displayQuestion();
            }
        });
    }

    private void displayQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            Question currentQuestion = questionList.get(currentQuestionIndex);
            questionText.setText(currentQuestion.getQuestion());
            questionNumberText.setText("Question " + (currentQuestionIndex + 1) + "/" + questionList.size());

            Log.d("QuestionActivity", "Displaying question: " + currentQuestion.getQuestion());

            // Mettre à jour les options
            Map<String, String> options = currentQuestion.getOptions();
            OptionsAdapter adapter = new OptionsAdapter(this, options, this::onAnswerSelected);
            optionsRecyclerView.setAdapter(adapter);
        } else {
            updateScore(sessionId, userName, score);

            goToResult(); // Si toutes les questions sont affichées, aller aux résultats
        }
    }

    private void startGlobalTimer() {
        // Timer global de 30 secondes pour 10 questions
        countDownTimer = new CountDownTimer(globalTimeLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                Log.d("QuestionActivity", "Global timer tick: " + millisUntilFinished / 1000);
                timerTextView.setText("00:" + (millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                Log.d("QuestionActivity", "Global timer expired.");
                // Si le temps expire, on marque toutes les questions non répondues comme incorrectes
                markRemainingQuestionsAsIncorrect();
                updateScore(sessionId, userName, score);

                goToResult(); // Aller aux résultats après expiration du timer
            }
        }.start();
    }

    private void nextQuestion() {
        Log.d("QuestionActivity", "Moving to next question: " + (currentQuestionIndex + 1));
        questionsAnswered++;
        currentQuestionIndex++;
        displayQuestion();
    }

    private void onAnswerSelected(String selectedAnswer) {
        Question currentQuestion = questionList.get(currentQuestionIndex);
        Log.d("QuestionActivity", "Selected answer: " + selectedAnswer);

        if (currentQuestion.getCorrectAnswer().equals(selectedAnswer)) {
            score += 2;
            vrai++;// Ajoute 2 points si la réponse est correcte
            Toast.makeText(this, "Correct! score " + score, Toast.LENGTH_SHORT).show();
            Log.d("QuestionActivity", "Correct answer! Score: " + score);
        }


        nextQuestion();
    }

    private void markRemainingQuestionsAsIncorrect() {
        // Marquer toutes les questions restantes comme incorrectes si le timer est épuisé
        while (currentQuestionIndex < questionList.size()) {
            // Déduire des points pour les questions non répondues
            score-=4;
            currentQuestionIndex++;
        }
    }

    public void updateScore(String idsession, String username, int score) {
        // Référence à la session spécifique
        DatabaseReference  duoRef = FirebaseDatabase.getInstance("https://quizapp-ad811-default-rtdb.europe-west1.firebasedatabase.app").getReference("duo_sessions");
        DatabaseReference sessionRef = duoRef.child(idsession);

        sessionRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                if (dataSnapshot.exists()) {

                    String user1 = dataSnapshot.child("user1").getValue(String.class);
                    String user2 = dataSnapshot.child("user2").getValue(String.class);


                    if (username.equals(user1)) {
                        sessionRef.child("status").setValue("terminer");
                        sessionRef.child("score_user1").setValue(score);
                        System.out.println("Score de " + user1 + " mis à jour à " + score);

                    } else if (username.equals(user2)) {
                        sessionRef.child("score_user2").setValue(score);
                        System.out.println("Score de " + user2 + " mis à jour à " + score);
                    } else {
                        System.out.println("L'utilisateur n'est pas dans cette session.");
                    }
                } else {
                    System.out.println("Session non trouvée.");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Gérer les erreurs
                System.err.println("Erreur lors de la récupération des données: " + databaseError.getMessage());
            }
        });
    }
  void goToResult(){
      Log.d("ScoreDebug", "nom utilisateur: " + userName);
      Log.d("ScoreDebug", "Initial score: " + stringscore);
      Log.d("ScoreDebug", "Number of questions: " + questionList.size());
      Log.d("ScoreDebug", "Correct answers: " + vrai);

      System.out.println("Finished, questions completed " + score);

      Intent intent = new Intent(this, ResultatduoActivity.class);
      intent.putExtra("duoId", sessionId);
      intent.putExtra("username", userName);
      intent.putExtra("score", score);
      intent.putExtra("category", selectedCategory);
      startActivity(intent);
      finish();


  }

    }


