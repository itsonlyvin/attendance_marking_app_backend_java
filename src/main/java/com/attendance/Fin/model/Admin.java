package com.attendance.Fin.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "admin")
@Data
@Getter
@Setter
public class Admin {

    @Id
    private String AdminId;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true,nullable = false)
    private String phoneNumber;

    @Column(unique = true, nullable = false)
    private String companyEmail;

    @Column(nullable = false)
    private String password;


    public Admin(String adminId, String fullName, String phoneNumber, String companyEmail, String password) {
        AdminId = adminId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.companyEmail = companyEmail;
        this.password = password;
    }

    public Admin() {
    }



}
