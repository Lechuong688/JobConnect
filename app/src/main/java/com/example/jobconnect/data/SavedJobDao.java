package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.SavedJobModel;

import java.util.List;

@Dao
public interface SavedJobDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SavedJobModel model);

    @Query("DELETE FROM saved_jobs WHERE userId = :uid AND jobId = :jobId")
    void delete(int uid, int jobId);

    @Query("SELECT COUNT(*) FROM saved_jobs WHERE userId = :uid AND jobId = :jobId")
    int isSaved(int uid, int jobId);

    @Query("DELETE FROM saved_jobs WHERE userId = :uid AND jobId = :jobId")
    void unsave(int uid, int jobId);

    @Query("""
        SELECT jobs.*
        FROM jobs
        INNER JOIN saved_jobs ON jobs.id = saved_jobs.jobId
        WHERE saved_jobs.userId = :uid
    """)
    List<JobModel> getSavedJobDetails(int uid);
}


