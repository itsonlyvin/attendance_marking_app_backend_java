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



    public Employee(String employeeId, String fullName, String companyEmail, String password) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.companyEmail = companyEmail;
        this.password = password;
    }

    public Employee() {
    }
}

