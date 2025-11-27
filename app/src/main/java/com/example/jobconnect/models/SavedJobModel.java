package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_jobs")
public class SavedJobModel {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private int jobId;
    private String jobTitle;
    private String companyName;
    private String salary;
    private String location;

    public SavedJobModel(int userId, int jobId, String jobTitle, String companyName, String salary, String location) {
        this.userId = userId;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.salary = salary;
        this.location = location;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public int getJobId() { return jobId; }
    public String getJobTitle() { return jobTitle; }
    public String getCompanyName() { return companyName; }
    public String getSalary() { return salary; }
    public String getLocation() { return location; }
}
