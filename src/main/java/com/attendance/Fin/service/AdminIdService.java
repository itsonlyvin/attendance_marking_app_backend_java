package com.attendance.Fin.service;

import com.attendance.Fin.model.AdminId;
import com.attendance.Fin.responseWrapperClasses.AdminIdResponse;

import java.util.List;

public interface AdminIdService {

    public  String  createAdminId(AdminId adminId);
    public  String deleteAdminId(String adminId);

    String updateRegisteredStatus(String adminId, boolean status);

    public AdminIdResponse getAdminIdDetails(String adminId);
    public List<AdminId> getAllAdminIds();

}
