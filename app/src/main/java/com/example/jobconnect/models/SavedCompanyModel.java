package com.example.jobconnect.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_companies")
public class SavedCompanyModel {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "userId")
    private int userId;

    @ColumnInfo(name = "companyId")
    private int companyId;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "field")
    private String field;

    @ColumnInfo(name = "address")
    private String address;

    @ColumnInfo(name = "logoUri")
    private String logoUri;  // <<< THÊM MỚI

    // ============================
    // CONSTRUCTOR MỚI 6 THAM SỐ
    // ============================
    public SavedCompanyModel(int userId,
                             int companyId,
                             String name,
                             String field,
                             String address,
                             String logoUri) {
        this.userId = userId;
        this.companyId = companyId;
        this.name = name;
        this.field = field;
        this.address = address;
        this.logoUri = logoUri;
    }

    // GETTER + SETTER
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public int getCompanyId() { return companyId; }
    public String getName() { return name; }
    public String getField() { return field; }
    public String getAddress() { return address; }

    public String getLogoUri() { return logoUri; }
    public void setLogoUri(String logoUri) { this.logoUri = logoUri; }
}
