package com.attendance.Fin.service;

import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.responseWrapperClasses.EmployeeIdResponse;

import java.util.List;

public interface EmployeeIdService {

    public  String  createEmployeeId(EmployeeId employeeId);
   public String updateRegisteredStatus(  String employeeId, boolean status);



    public  String deleteEmployeeId(String employeeId);
    public EmployeeIdResponse getEmployeeIdDetails(String employeeId);
    public List<EmployeeId> getAllEmployeeIds();


}
