package com.example.jobconnect.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "companies")
public class CompanyModel implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String field;
    private String taxCode;
    private String address;
    private String phone;
    private String email;
    private String description;
    private String products;

    private String logoUri;   // 🔥 Ảnh đại diện công ty (URI)

    public CompanyModel(String name, String field, String taxCode,
                        String address, String phone, String email,
                        String description, String products,
                        String logoUri) {

        this.name = name;
        this.field = field;
        this.taxCode = taxCode;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.description = description;
        this.products = products;
        this.logoUri = logoUri;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public String getField() { return field; }
    public String getTaxCode() { return taxCode; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getDescription() { return description; }
    public String getProducts() { return products; }
    public String getLogoUri() { return logoUri; }

    public void setName(String name) { this.name = name; }
    public void setField(String field) { this.field = field; }
    public void setTaxCode(String taxCode) { this.taxCode = taxCode; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setDescription(String description) { this.description = description; }
    public void setProducts(String products) { this.products = products; }
    public void setLogoUri(String logoUri) { this.logoUri = logoUri; }

}
