package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import com.example.jobconnect.models.CompanyModel;
import java.util.List;

@Dao
public interface CompanyDao {

    @Query("SELECT * FROM companies")
    List<CompanyModel> getAll();

    @Query("SELECT * FROM companies WHERE name LIKE '%' || :keyword || '%'")
    List<CompanyModel> search(String keyword);

    @Query("SELECT * FROM companies WHERE field LIKE '%' || :field || '%'")
    List<CompanyModel> filterByField(String field);

    @Query("SELECT * FROM companies WHERE id = :id")
    CompanyModel getById(int id);

    @Insert
    long insert(CompanyModel company);

    @Update
    void update(CompanyModel company);

    @Delete
    void delete(CompanyModel company);

    @Query("DELETE FROM companies")
    void deleteAll();
}
