package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class questionActivity extends AppCompatActivity {
    String userName, selectedCategory;
    TextView questionText, timerTextView, questionNumberText;
    RecyclerView optionsRecyclerView;
    ImageView nextButton, backButton;

    DatabaseReference databaseReference;
    List<Question> questionList = new ArrayList<>();
    int currentQuestionIndex = 0;
    int score=0;
    int vrai=0;
    int questionsAnswered = 0;
    CountDownTimer countDownTimer;
    long globalTimeLeft = 30000; // Temps global pour 30 secondes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question);

        // Initialisation des vues
        userName = getIntent().getStringExtra("username");
        selectedCategory = getIntent().getStringExtra("category");

        Log.d("QuestionActivity", "User: " + userName + ", Category: " + selectedCategory);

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
                    score=0;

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
                score =score - (questionList.size() - currentQuestionIndex);


                goToResult(); // Aller aux résultats après expiration du timer
            }
        }.start();
    }

    private void nextQuestion() {
        Log.d("ScoreDebug", "score actuel: " + score);
        Log.d("QuestionActivity", "Moving to next question: " + (currentQuestionIndex + 1));
        questionsAnswered++;
        currentQuestionIndex++;
        displayQuestion();
    }

    private void onAnswerSelected(String selectedAnswer) {
        Question currentQuestion = questionList.get(currentQuestionIndex);
        Log.d("ton reponce", "Selected answer: " + selectedAnswer);
Log.d("reponce vrai", currentQuestion.getCorrectAnswer());
        if (currentQuestion.getCorrectAnswer().equals(selectedAnswer)) {
            score = score +1;
            vrai = vrai + 1;

            Toast.makeText(this, "Correct! score " + score, Toast.LENGTH_SHORT).show();
            Log.d("QuestionActivity", "Correct answer! Score: " + score);
        } else {

        }


        nextQuestion();
    }
    private void markRemainingQuestionsAsIncorrect() {
        while (currentQuestionIndex < questionList.size()) {

            vrai= vrai -1 ;// Assurez-vous que cela est intentionnel
            currentQuestionIndex++;
        }
        Log.d("QuestionActivity", "Final score after marking unanswered questions: " + score);
    }


    private void goToResult() {

        Log.d("QuestionActivity", "Passing score to ResultActivity: " + score);
int valide = score/2;

        Log.d("ScoreDebug", "Number of questions: " + questionList.size());
        Log.d("ScoreDebug", "Correct answers: " + vrai);
        Log.d("QuestionActivity", "Going to ResultActivity with username: " + userName + ", category: " + selectedCategory + ", score: " + score);

        // Create and start the intent to go to the ResultActivity
        Intent resultIntent = new Intent(this, ResulltatActivity.class);
        resultIntent.putExtra("username", userName);
        resultIntent.putExtra("category", selectedCategory);
        resultIntent.putExtra("score", score);
        resultIntent.putExtra("questionstrue", score);
        startActivity(resultIntent);
        finish();
    }

}
