package com.example.quizapp;

public class Room {
    private String idRoom;
    private String nomUtilisateurInviter;
    private String category;
    private String nomUtilisateurInviteur;
    private int scoreUtilisateurInviteur;
    private int scoreUtilisateurInviter;

    public Room() {
        // Constructeur par défaut requis pour Firebase
    }

    public Room(String idRoom, String nomUtilisateurInviter, String category, String nomUtilisateurInviteur, int scoreUtilisateurInviteur, int scoreUtilisateurInviter) {
        this.idRoom = idRoom;
        this.nomUtilisateurInviter = nomUtilisateurInviter;
        this.category = category;
        this.nomUtilisateurInviteur = nomUtilisateurInviteur;
        this.scoreUtilisateurInviteur = scoreUtilisateurInviteur;
        this.scoreUtilisateurInviter = scoreUtilisateurInviter;
    }

    public Room(String idRoom, String nomUtilisateurInviter, String nomUtilisateurInviteur, int scoreUtilisateurInviteur, int scoreUtilisateurInviter) {
        this.idRoom = idRoom;
        this.nomUtilisateurInviter = nomUtilisateurInviter;
        this.nomUtilisateurInviteur = nomUtilisateurInviteur;
        this.scoreUtilisateurInviteur = scoreUtilisateurInviteur;
        this.scoreUtilisateurInviter = scoreUtilisateurInviter;
    }

    public String getCategory() {
        return category;
    }

    // Getters et Setters
    public String getIdRoom() {
        return idRoom;
    }

    public void setIdRoom(String idRoom) {
        this.idRoom = idRoom;
    }

    public String getNomUtilisateurInviter() {
        return nomUtilisateurInviter;
    }

    public void setNomUtilisateurInviter(String nomUtilisateurInviter) {
        this.nomUtilisateurInviter = nomUtilisateurInviter;
    }

    public String getNomUtilisateurInviteur() {
        return nomUtilisateurInviteur;
    }

    public void setNomUtilisateurInviteur(String nomUtilisateurInviteur) {
        this.nomUtilisateurInviteur = nomUtilisateurInviteur;
    }

    public int getScoreUtilisateurInviteur() {
        return scoreUtilisateurInviteur;
    }

    public void setScoreUtilisateurInviteur(int scoreUtilisateurInviteur) {
        this.scoreUtilisateurInviteur = scoreUtilisateurInviteur;
    }

    public int getScoreUtilisateurInviter() {
        return scoreUtilisateurInviter;
    }

    public void setScoreUtilisateurInviter(int scoreUtilisateurInviter) {
        this.scoreUtilisateurInviter = scoreUtilisateurInviter;
    }
}
