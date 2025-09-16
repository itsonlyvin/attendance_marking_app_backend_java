package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.Employee;
import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.repository.EmployeeIdRepository;
import com.attendance.Fin.repository.EmployeeRepository;
import com.attendance.Fin.service.EmployeeService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {



    private final EmployeeRepository employeeRepository;
    private final EmployeeIdRepository employeeIdRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // ✅ Single constructor to inject both dependencies
    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               EmployeeIdRepository employeeIdRepository,
                               BCryptPasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.employeeIdRepository = employeeIdRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String createEmployee(Employee employee) {

        EmployeeId status = employeeIdRepository.findById(employee.getEmployeeId()).orElse(null);
        if (status == null) {
            return "Invalid Employee ID. Not found in employee_ids table.";
        }

        if (status.isRegistered()) {
            return "Employee already registered.";
        }else {



            try {
                employee.setPassword(passwordEncoder.encode(employee.getPassword()));
                employeeRepository.save(employee);
            } catch (Exception e) {
                return "Invalid";
            }



            status.setRegistered(true);
            employeeIdRepository.save(status);


            return "success";

        }

    }



    /// Password
    @Override
    public String updateEmployee(String employee, String password, String newPassword) {
        Employee data = employeeRepository.findById(employee).orElse(null);
        if (data == null) {
            return "Employee ID not found";
        }

        if (!passwordEncoder.matches(password, data.getPassword())) {
            return "Invalid credentials";
        }

        if (passwordEncoder.matches(newPassword, data.getPassword())) {
            return "Password is already the same";
        }

        data.setPassword(passwordEncoder.encode(newPassword)); //  Encode new password
        employeeRepository.save(data);
        return "Password updated successfully";
    }

    @Override
    public Employee getEmployeeDetails(String employee) {
        if (employeeRepository.existsById(employee)) {

         return employeeRepository.findById(employee).orElse(null);

        } else {
           return null;
        }
    }

    @Override
    public String loginEmployee(String employeeId, String password) {
        Employee data = employeeRepository.findById(employeeId).orElse(null);
        if (data == null) {
            return "Employee ID  not found";
        }


        if (passwordEncoder.matches(password, data.getPassword())) {
            return "Login successful";
        } else {
            return "Invalid credentials";
        }
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public List<Employee> getFinEmployees() {
        return employeeRepository.findByFinOpenArmsTrue();
    }

    @Override
    public List<Employee> getOpenArmsEmployees() {
        return employeeRepository.findByFinOpenArmsFalse();
    }





}
