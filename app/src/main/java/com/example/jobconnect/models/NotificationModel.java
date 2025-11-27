package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class NotificationModel {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String title;
    private String message;
    private long time;
    private boolean seen;

    public NotificationModel(int userId, String title, String message, long time, boolean seen) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.time = time;
        this.seen = seen;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public long getTime() { return time; }
    public boolean isSeen() { return seen; }

    public void setId(int id) { this.id = id; }
    public void setSeen(boolean seen) { this.seen = seen; }
}
