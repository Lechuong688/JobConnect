package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.jobconnect.models.AppliedJobModel;

import java.util.List;

@Dao
public interface AppliedJobDao {

    @Insert
    void insert(AppliedJobModel applied);

    @Query("SELECT * FROM applied_jobs WHERE userId = :userId ORDER BY id DESC")
    List<AppliedJobModel> getByUser(int userId);

    @Query("SELECT * FROM applied_jobs WHERE jobId = :jobId ORDER BY id DESC")
    List<AppliedJobModel> getByJob(int jobId);

    @Query("SELECT COUNT(*) FROM applied_jobs WHERE userId = :userId AND jobId = :jobId")
    int isApplied(int userId, int jobId);
    @Query("SELECT * FROM applied_jobs WHERE id = :id LIMIT 1")
    AppliedJobModel getById(int id);

    // ============================
    // DELETE — thêm để xử lý Accept/Reject
    // ============================
    @Query("DELETE FROM applied_jobs WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM applied_jobs WHERE userId = :userId AND jobId = :jobId")
    void delete(int userId, int jobId);
}
