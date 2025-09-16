package com.attendance.Fin.repository;


import com.attendance.Fin.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    // Fin employees → finOrOpenArms = false
    List<Employee> findByFinOpenArmsTrue();

    // Open Arms employees → finOrOpenArms = true
    List<Employee> findByFinOpenArmsFalse();

//    // (Optional: general method if you want to pass value)
//    List<Employee> findByFinOrOpenArms(boolean status);

}
