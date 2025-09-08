package com.example.quizapp;


import java.util.List;
import java.util.Map;

public class Question {

     String question;
   String correctAnswer;
     Map<String, String> options;

    // Default constructor required for Firebase
    public Question() {}

    public Question(String question, String correctAnswer, Map<String, String> options) {
        this.question = question;
        this.correctAnswer = correctAnswer;
        this.options = options;
    }

    // Getters and setters
    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public Map<String, String> getOptions() {
        return options;
    }

    public void setOptions(Map<String, String> options) {
        this.options = options;
    }
}

