package com.attendance.Fin.controller;

import com.attendance.Fin.model.Employee;
import com.attendance.Fin.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /// Create
    @PostMapping
    public ResponseEntity<String> createEmployee(@RequestBody Employee employee) {
        return employeeService.createEmployee(employee);
    }

    /// Password update
    @PutMapping("/update-registered")
    public ResponseEntity<String> updateEmployeePassword(@RequestBody Map<String, String> body) {
        String employeeId = body.get("employeeId");
        String password = body.get("password");
        String newPassword = body.get("newPassword");
        return employeeService.updateEmployee(employeeId, password, newPassword);
    }

    /// Get employee by ID
    @GetMapping("/{employee}")
    public ResponseEntity<?> getEmployeeDetails(@PathVariable String employee) {
        return employeeService.getEmployeeDetails(employee);
    }

    /// Get all employees
    @GetMapping("/all_employees")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    /// Get all Fin employees
    @GetMapping("/all_employees_fin")
    public ResponseEntity<List<Employee>> getFinEmployees() {
        return employeeService.getFinEmployees();
    }

    /// Get all OpenArms employees
    @GetMapping("/all_employees_openarms")
    public ResponseEntity<List<Employee>> getOpenArmsEmployees() {
        return employeeService.getOpenArmsEmployees();
    }

    /// Login
    @PutMapping("/login")
    public ResponseEntity<String> loginEmployee(@RequestBody Map<String, String> body) {
        String employeeId = body.get("employeeId");
        String password = body.get("password");
        return employeeService.loginEmployee(employeeId, password);
    }
}
