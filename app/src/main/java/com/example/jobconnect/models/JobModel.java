package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "jobs")
public class JobModel implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int companyId;
    private String title;
    private String companyName;
    private String salary;
    private String location;
    private String jobType;
    private String description;
    private String requirements;
    private String benefits;
    private String hrPhone;

    private long postedDate;
    private String tags;


    // ==================================================
    //  CONSTRUCTOR CHÍNH (ROOM SỬ DỤNG)
    // ==================================================
    public JobModel(
            int companyId,
            String title,
            String companyName,
            String salary,
            String location,
            String jobType,
            String description,
            String requirements,
            String benefits,
            String hrPhone,
            long postedDate,
            String tags
    ) {
        this.companyId = companyId;
        this.title = title;
        this.companyName = companyName;
        this.salary = salary;
        this.location = location;
        this.jobType = jobType;
        this.description = description;
        this.requirements = requirements;
        this.benefits = benefits;
        this.hrPhone = hrPhone;
        this.postedDate = postedDate;
        this.tags = tags;
    }

    public JobModel() {
    }

    // ==================================================
    //  CONSTRUCTOR RÚT GỌN — PHẢI IGNORE
    // ==================================================
    @Ignore
    public JobModel(
            int companyId,
            String title,
            String companyName,
            String salary,
            String location,
            String jobType,
            String description,
            String requirements,
            String benefits,
            String hrPhone
    ) {
        this(
                companyId,
                title,
                companyName,
                salary,
                location,
                jobType,
                description,
                requirements,
                benefits,
                hrPhone,
                System.currentTimeMillis(),
                ""
        );
    }


    // ==================================================
    // GETTERS & SETTERS
    // ==================================================

    public int getId() { return id; }
    public int getCompanyId() { return companyId; }
    public String getTitle() { return title; }
    public String getCompanyName() { return companyName; }
    public String getSalary() { return salary; }
    public String getLocation() { return location; }
    public String getJobType() { return jobType; }
    public String getDescription() { return description; }
    public String getRequirements() { return requirements; }
    public String getBenefits() { return benefits; }
    public String getHrPhone() { return hrPhone; }
    public long getPostedDate() { return postedDate; }
    public String getTags() { return tags; }

    public void setId(int id) { this.id = id; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }
    public void setTitle(String title) { this.title = title; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public void setSalary(String salary) { this.salary = salary; }
    public void setLocation(String location) { this.location = location; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public void setDescription(String description) { this.description = description; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public void setBenefits(String benefits) { this.benefits = benefits; }
    public void setHrPhone(String hrPhone) { this.hrPhone = hrPhone; }
    public void setPostedDate(long postedDate) { this.postedDate = postedDate; }
    public void setTags(String tags) { this.tags = tags; }
}
