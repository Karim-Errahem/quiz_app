package com.example.quizapp;

import java.time.Instant;

public class Invitation {
    private String sender;
    private String receiver;
    private String status;
    private String categorie;
    Instant timestamp ;



    public Invitation(String sender, String receiver, String status, long timestamp) {
        this.sender = sender;
        this.receiver = receiver;
        this.status = status;
        this.timestamp = Instant.now();
    }

    public String getCategorie() {
        return categorie;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getTimestamp() {
        return timestamp;
    }


}
