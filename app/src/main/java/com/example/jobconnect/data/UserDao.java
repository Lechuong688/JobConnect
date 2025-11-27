package com.example.jobconnect.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.jobconnect.models.UserModel;

import java.util.List;

@Dao
public interface UserDao {

    // 🧾 Lấy toàn bộ người dùng
    @Query("SELECT * FROM users ORDER BY id DESC")
    List<UserModel> getAll();
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserModel getUserById(int id);


    // 🔍 Tìm người dùng theo ID
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserModel getById(int id);

    // 🔍 Tìm theo email (dùng khi đăng ký để kiểm tra trùng)
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserModel getUserByEmail(String email);

    // 🔑 Đăng nhập (email + password)
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    UserModel login(String email, String password);

    // 🔍 Lọc theo vai trò (user / employer / admin)
    @Query("SELECT * FROM users WHERE role = :role ORDER BY id DESC")
    List<UserModel> getByRole(String role);

    // ➕ Thêm người dùng mới
    @Insert
    long insert(UserModel user);

    // ✏️ Cập nhật thông tin người dùng
    @Update
    void update(UserModel user);

    // ❌ Xóa người dùng
    @Delete
    void delete(UserModel user);

    // ⚠️ Xóa toàn bộ người dùng (chỉ nên dùng cho reset dữ liệu demo)
    @Query("DELETE FROM users")
    void deleteAll();
}
