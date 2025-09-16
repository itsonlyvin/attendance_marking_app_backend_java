package com.attendance.Fin.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.converter.json.GsonBuilderUtils;

@Entity
@Table(name = "employees")
@Data
@Getter
@Setter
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
    private boolean isFinOrOpenArms;


    public Employee(String employeeId, String fullName, String phoneNumber, String companyEmail, String password, boolean isFinOrOpenArms) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.companyEmail = companyEmail;
        this.password = password;
        this.isFinOrOpenArms = isFinOrOpenArms;
    }


    public Employee() {
    }
}

