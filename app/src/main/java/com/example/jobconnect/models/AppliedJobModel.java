package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "applied_jobs")
public class AppliedJobModel {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private int jobId;
    private String jobTitle;
    private String companyName;
    private String applyDate;

    @Ignore
    public AppliedJobModel() {}

    public AppliedJobModel(int userId, int jobId, String jobTitle, String companyName, String applyDate) {
        this.userId = userId;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.applyDate = applyDate;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getJobId() { return jobId; }
    public String getJobTitle() { return jobTitle; }
    public String getCompanyName() { return companyName; }
    public String getApplyDate() { return applyDate; }

    public void setId(int id) { this.id = id; }
}
