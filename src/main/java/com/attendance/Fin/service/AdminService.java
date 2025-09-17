package com.attendance.Fin.service;

import com.attendance.Fin.model.Admin;
import org.springframework.http.ResponseEntity;

public interface AdminService {

    ResponseEntity<String> createAdmin(Admin admin);

    ResponseEntity<String> updateAdmin(String adminId, String password, String newPassword);

    ResponseEntity<Admin> getAdminDetails(String adminId);

    ResponseEntity<String> loginAdmin(String adminId, String password);
}
