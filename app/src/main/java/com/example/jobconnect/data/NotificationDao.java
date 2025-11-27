package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.jobconnect.models.NotificationModel;

import java.util.List;
@Dao
public interface NotificationDao {

    @Insert
    long insert(NotificationModel n);

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY time DESC")
    List<NotificationModel> getAll(int userId);

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND seen = 0")
    int countUnread(int userId);

    @Query("UPDATE notifications SET seen = 1 WHERE userId = :userId")
    void markAllSeen(int userId);

    @Delete
    void delete(NotificationModel n);
}
