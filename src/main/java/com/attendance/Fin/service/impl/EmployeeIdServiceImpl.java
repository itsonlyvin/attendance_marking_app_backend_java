package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.repository.EmployeeIdRepository;
import com.attendance.Fin.responseWrapperClasses.EmployeeIdResponse;
import com.attendance.Fin.service.EmployeeIdService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class EmployeeIdServiceImpl implements EmployeeIdService {

    EmployeeIdRepository employeeIdRepository;

    public EmployeeIdServiceImpl(EmployeeIdRepository employeeIdRepository) {
        this.employeeIdRepository = employeeIdRepository;
    }


    @Override
    public String createEmployeeId(EmployeeId employeeId) {
        if (!employeeIdRepository.existsById(employeeId.getEmployeeId())) {
            employeeIdRepository.save(employeeId);
            return "success";
        } else {
            return  "id already exist";
        }



    }

    @Override
    public String updateRegisteredStatus(String employeeId, boolean status) {
        if (!employeeIdRepository.existsById(employeeId)) {
            return "Employee ID not found";
        }

        EmployeeId employee = employeeIdRepository.findById(employeeId).orElse(null);
        if (employee != null) {
            employee.setRegistered(status); // set to passed value
            employeeIdRepository.save(employee);
            return "Updated registered status to " + status;
        } else {
            return "Failed to update";
        }
    }


    @Override
    public String deleteEmployeeId(String employeeId) {
        if (employeeIdRepository.existsById(employeeId)) {
            employeeIdRepository.deleteById(employeeId);
            return "success";
        }else{
            return "Employee ID not found";
        }

    }

    @Override
    public EmployeeIdResponse getEmployeeIdDetails(String employeeId) {
        if (employeeIdRepository.existsById(employeeId)) {
            EmployeeId found = employeeIdRepository.findById(employeeId).orElse(null);
            return new EmployeeIdResponse("Employee ID found.", found);
        } else {
            return new EmployeeIdResponse("Employee ID not found.", null);
        }
    }


    @Override
    public List<EmployeeId> getAllEmployeeIds() {
        return employeeIdRepository.findAll();
    }
}
