package com.attendance.Fin.controller;




import com.attendance.Fin.model.Employee;
import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.service.EmployeeService;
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
    public String createEmployeeId(@RequestBody Employee employee) {

        return employeeService.createEmployee(employee);
    }

    /// Password
    @PutMapping("/update-registered")
    public String updateEmployeePassword(

            @RequestBody Map<String, String> body) {
        String employeeId = body.get("employeeId");
        String password = body.get("password");
        String newPassword = body.get("newPassword");
        return employeeService.updateEmployee(employeeId, password,newPassword);

    }

    /// Get
    @GetMapping("/{employee}")
    public Employee getEmployeeIdDetails(@PathVariable String employee) {
        return employeeService.getEmployeeDetails(employee);
    }


    /// GetAll
    @GetMapping("/all_employees")
    public List<Employee> getAllEmployeeIds() {
        return employeeService.getAllEmployees();
    }

    /// GetAll fin
    @GetMapping("/all_employees_fin")
    public List<Employee> getFinEmployees() {
        return employeeService.getFinEmployees();
    }

    /// GetAll openarms
    @GetMapping("/all_employees_openarms")
    public List<Employee> getOpenArmsEmployees() {
        return employeeService.getOpenArmsEmployees();
    }





    /// Login
    @PutMapping("/login")
    public String loginEmployee(@RequestBody Map<String, String> body) {
        String employeeId = body.get("employeeId");
        String password = body.get("password");
        return employeeService.loginEmployee(employeeId, password);
    }
    
    
    
}
