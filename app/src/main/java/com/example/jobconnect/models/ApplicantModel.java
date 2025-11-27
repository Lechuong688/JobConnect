package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "applicant")
public class ApplicantModel {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String email;
    private String phone;
    private String positionApplied;
    private String experience;
    private String cvUrl;

    public ApplicantModel(String name, String email, String phone,
                          String positionApplied, String experience, String cvUrl) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.positionApplied = positionApplied;
        this.experience = experience;
        this.cvUrl = cvUrl;
    }

    // GETTERS – SETTERS
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPositionApplied() { return positionApplied; }
    public String getExperience() { return experience; }
    public String getCvUrl() { return cvUrl; }
}
