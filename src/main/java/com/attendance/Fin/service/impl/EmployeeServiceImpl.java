package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.Employee;
import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.repository.EmployeeIdRepository;
import com.attendance.Fin.repository.EmployeeRepository;
import com.attendance.Fin.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeIdRepository employeeIdRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               EmployeeIdRepository employeeIdRepository,
                               BCryptPasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.employeeIdRepository = employeeIdRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ResponseEntity<String> createEmployee(Employee employee) {
        // 1️⃣ Check if Employee ID exists in employee_ids table
        EmployeeId status = employeeIdRepository.findById(employee.getEmployeeId()).orElse(null);
        if (status == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Employee ID. Not found in employee_ids table.");
        }

        // 2️⃣ Check if Employee ID is already registered
        if (status.isRegistered()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Employee already registered.");
        }

        // 3️⃣ Check for duplicate email
        if (employeeRepository.existsByCompanyEmail(employee.getCompanyEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already registered.");
        }

        // 4️⃣ Check for duplicate phone number
        if (employeeRepository.existsByPhoneNumber(employee.getPhoneNumber())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Phone number already registered.");
        }

        // 5️⃣ Encode password and save employee
        try {
            employee.setPassword(passwordEncoder.encode(employee.getPassword()));
            employeeRepository.save(employee);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error while saving employee: " + e.getMessage());
        }

        // 6️⃣ Mark Employee ID as registered
        status.setRegistered(true);
        employeeIdRepository.save(status);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Employee registered successfully.");
    }


    @Override
    public ResponseEntity<String> updateEmployee(String employee, String password, String newPassword) {
        Employee data = employeeRepository.findById(employee).orElse(null);
        if (data == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee ID not found");
        }

        if (!passwordEncoder.matches(password, data.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        if (passwordEncoder.matches(newPassword, data.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Password is already the same");
        }

        data.setPassword(passwordEncoder.encode(newPassword));
        employeeRepository.save(data);
        return ResponseEntity.ok("Password updated successfully");
    }

    @Override
    public ResponseEntity<?> getEmployeeDetails(String employee) {
        return employeeRepository.findById(employee)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Employee not found"));
    }

    @Override
    public ResponseEntity<String> loginEmployee(String employeeId, String password) {
        Employee data = employeeRepository.findById(employeeId).orElse(null);
        if (data == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee ID not found");
        }

        if (passwordEncoder.matches(password, data.getPassword())) {
            return ResponseEntity.ok("Login successful");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return (ResponseEntity<List<Employee>>) ResponseEntity.ok(employeeRepository.findAll()).getBody();
    }

    @Override
    public ResponseEntity<List<Employee>> getFinEmployees() {
        return (ResponseEntity<List<Employee>>) ResponseEntity.ok(employeeRepository.findByFinOpenArmsTrue()).getBody();
    }

    @Override
    public ResponseEntity<List<Employee>> getOpenArmsEmployees() {
        return (ResponseEntity<List<Employee>>) ResponseEntity.ok(employeeRepository.findByFinOpenArmsFalse()).getBody();
    }
}
