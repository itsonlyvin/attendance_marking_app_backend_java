package com.attendance.Fin.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Data
public class Employee {

    @Id
    private String employeeId;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true,nullable = false)
    private String phoneNumber;

    @Column(unique = true, nullable = false)
    private String companyEmail;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean finOpenArms = false;   // false = FIN, true = Open Arms


    public Employee(String employeeId, String fullName, String phoneNumber, String companyEmail, String password, boolean finOpenArms) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.companyEmail = companyEmail;
        this.password = password;
        this.finOpenArms = finOpenArms;
    }

    public Employee() {
    }
}

