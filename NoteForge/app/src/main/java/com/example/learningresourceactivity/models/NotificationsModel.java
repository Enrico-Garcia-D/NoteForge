package com.example.learningresourceactivity.models;

public class NotificationsModel {

    private String title;
    private String message;
    private long timestamp;

    public NotificationsModel() { }

    public NotificationsModel(String title, String message, long timestamp) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }

    public void setTitle(String title) { this.title = title; }
    public void setMessage(String message) { this.message = message; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
