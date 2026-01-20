package com.unipi.demoapp;

public class Message {
    public String sender;
    public String text;
    public long timestamp;

    // Empty constructor
    public Message() {}

    // Constructor
    public Message(String sender, String text){
        this.sender = sender;
        this.text = text;
        this.timestamp = System.currentTimeMillis();
    }
}
