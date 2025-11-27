package com.example.jobconnect;

public class ChatMessage {

    public String sender;       // user / admin
    public String senderId;     // userId hoặc "ADMIN"
    public String senderName;   // tên user hoặc "Admin"
    public String message;
    public long timestamp;

    public ChatMessage() {}

    public ChatMessage(String sender, String senderId, String senderName, String message, long timestamp) {
        this.sender = sender;
        this.senderId = senderId;
        this.senderName = senderName;
        this.message = message;
        this.timestamp = timestamp;
    }
}

