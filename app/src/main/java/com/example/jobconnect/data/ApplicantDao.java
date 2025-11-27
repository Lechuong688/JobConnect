package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.jobconnect.models.ApplicantModel;

import java.util.List;

@Dao
public interface ApplicantDao {

    @Query("SELECT * FROM applicant ORDER BY id DESC")
    List<ApplicantModel> getAll();

    @Query("SELECT * FROM applicant WHERE id = :id LIMIT 1")
    ApplicantModel getApplicantById(int id);

    @Insert
    void insert(ApplicantModel applicant);

    @Delete
    void delete(ApplicantModel applicant);
}

