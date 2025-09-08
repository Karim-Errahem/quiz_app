package com.example.quizapp;



import java.util.Objects;

public class Users {
    private String name;
    private String avatar;
    private int score;

    // Default constructor required for Firebase
    public Users() {}

    // Constructor to initialize the user
    public Users(String name, String avatar, int score) {
        this.name = name;
        this.avatar = avatar;
        this.score = score;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        } else {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar; // Assuming avatar can be null or empty
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        if (score >= 0) {
            this.score = score;
        } else {
            throw new IllegalArgumentException("Score cannot be negative");
        }
    }

    @Override
    public String toString() {
        return "Users{" +
                "name='" + name + '\'' +
                ", avatar='" + avatar + '\'' +
                ", score=" + score +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Users)) return false;
        Users users = (Users) o;
        return score == users.score &&
                Objects.equals(name, users.name) &&
                Objects.equals(avatar, users.avatar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, avatar, score);
    }
}