package com.attendance.Fin.controller;



import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.responseWrapperClasses.EmployeeIdResponse;
import com.attendance.Fin.service.EmployeeIdService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/employee-ids")
public class EmployeeIdController {

    private final EmployeeIdService employeeIdService;

    public EmployeeIdController(EmployeeIdService employeeIdService) {
        this.employeeIdService = employeeIdService;
    }

    @GetMapping("/{employeeId}")
    public EmployeeIdResponse getEmployeeIdDetails(@PathVariable String employeeId) {
        return employeeIdService.getEmployeeIdDetails(employeeId);
    }

    @GetMapping("/all_employees")
    public List<EmployeeId> getAllEmployeeIds() {
        return employeeIdService.getAllEmployeeIds();
    }

    @PostMapping
    public String createEmployeeId(@RequestBody EmployeeId employeeId) {

        return employeeIdService.createEmployeeId(employeeId);
    }

    @PutMapping("/{employeeId}/update-registered")
    public String updateRegisteredStatus(@PathVariable String employeeId, @RequestParam boolean status) {
        return employeeIdService.updateRegisteredStatus(employeeId, status);
    }


    @DeleteMapping("/{employeeId}")
    public String deleteEmployeeId(@PathVariable String employeeId) {
        return employeeIdService.deleteEmployeeId(employeeId);
    }
}