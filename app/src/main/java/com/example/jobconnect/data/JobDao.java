package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.jobconnect.models.JobModel;

import java.util.List;

@Dao
public interface JobDao {

    @Query("SELECT * FROM jobs WHERE companyId = :companyId")
    List<JobModel> getJobsByCompanyId(int companyId);

    // Lấy toàn bộ công việc
    @Query("SELECT * FROM jobs")
    List<JobModel> getAll();

    @Query("SELECT COUNT(*) FROM jobs")
    int getCount();

    // Lấy theo ID
    @Query("SELECT * FROM jobs WHERE id = :id LIMIT 1")
    JobModel getById(int id);

    // ================================
    // INSERT TRẢ VỀ ID
    // ================================
    @Insert
    long insert(JobModel job);

    // UPDATE
    @Update
    void update(JobModel job);

    // DELETE
    @Delete
    void delete(JobModel job);

    // Xóa toàn bộ
    @Query("DELETE FROM jobs")
    void deleteAll();
}
