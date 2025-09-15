package com.attendance.Fin.controller;




import com.attendance.Fin.model.Employee;
import com.attendance.Fin.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public String createEmployeeId(@RequestBody Employee employee) {

        return employeeService.createEmployee(employee);
    }

    /// Password
    @PutMapping("/{employeeId}/update-registered")
    public String updateEmployeePassword(
            @PathVariable String employeeId,
            @RequestBody Map<String, String> body) {
        String password = body.get("password");
        return employeeService.updateEmployee(employeeId, password);

    }

    @GetMapping("/{employee}")
    public Employee getEmployeeIdDetails(@PathVariable String employee) {
        return employeeService.getEmployeeDetails(employee);
    }

    @PutMapping("/login/{employee}")
    public String loginEmployee(@PathVariable String employee,@RequestBody Map<String, String> body) {
        String password = body.get("password");
        return employeeService.loginEmployee(employee, password);
    }
    
    
    
}
