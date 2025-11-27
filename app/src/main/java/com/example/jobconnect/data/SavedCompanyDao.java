package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.jobconnect.models.SavedCompanyModel;

import java.util.List;

@Dao
public interface SavedCompanyDao {

    @Insert
    long insert(SavedCompanyModel savedCompany);

    @Query("DELETE FROM saved_companies WHERE userId = :userId AND companyId = :companyId")
    void delete(int userId, int companyId);

    @Query("SELECT COUNT(*) FROM saved_companies WHERE userId = :userId AND companyId = :companyId")
    int isSaved(int userId, int companyId);

    @Query("DELETE FROM saved_companies WHERE userId = :uid AND companyId = :cid")
    void unsave(int uid, int cid);

    @Query("SELECT * FROM saved_companies WHERE userId = :userId")
    List<SavedCompanyModel> getSavedCompanies(int userId);
}


