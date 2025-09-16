package com.attendance.Fin.service;


import com.attendance.Fin.model.Admin;
import org.springframework.stereotype.Service;

public interface AdminService {

    public  String  createAdmin(Admin admin);
    public  String updateAdmin(String admin, String password, String newPassword);
    public Admin getAdminDetails(String admin);
    public  String loginAdmin(String AdminId,  String password);

}

