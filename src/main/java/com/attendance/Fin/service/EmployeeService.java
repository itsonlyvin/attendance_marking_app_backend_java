package com.attendance.Fin.service;


import com.attendance.Fin.model.Employee;
import com.attendance.Fin.model.EmployeeId;

import java.util.List;

public interface EmployeeService {

    public  String  createEmployee(Employee employee);
    public  String updateEmployee(String employee, String password, String newPassword);
    public  Employee getEmployeeDetails(String employee);
    public  String loginEmployee(String employeeId,  String password);
    public List<Employee> getAllEmployees();


    List<Employee> getFinEmployees();
    List<Employee> getOpenArmsEmployees();




}

