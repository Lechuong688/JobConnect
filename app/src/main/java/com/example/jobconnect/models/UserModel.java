package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "users")
public class UserModel implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String email;
    private String password;
    private String phone;

    private String role;     // "user", "employer", "admin"
    private String gender;
    private String address;

    // ⭐ Employer mới có giá trị này, user = null
    private Integer companyId;

    public UserModel(String name,
                     String email,
                     String password,
                     String phone,
                     String role,
                     String gender,
                     String address,
                     Integer companyId) {

        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
        this.gender = gender;
        this.address = address;
        this.companyId = companyId;
    }

    // ================================
    //          GETTERS
    // ================================
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    public String getGender() {
        return gender;
    }

    public String getAddress() {
        return address;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    // ================================
    //          SETTERS
    // ================================
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }
}
