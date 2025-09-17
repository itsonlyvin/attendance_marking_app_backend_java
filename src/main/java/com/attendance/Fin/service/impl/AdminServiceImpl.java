package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.Admin;
import com.attendance.Fin.model.AdminId;
import com.attendance.Fin.repository.AdminRepository;
import com.attendance.Fin.repository.AdminIdRepository;
import com.attendance.Fin.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final AdminIdRepository adminIdRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminServiceImpl(AdminRepository adminRepository,
                            AdminIdRepository adminIdRepository,
                            BCryptPasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.adminIdRepository = adminIdRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ResponseEntity<String> createAdmin(Admin admin) {
        AdminId status = adminIdRepository.findById(admin.getAdminId()).orElse(null);
        if (status == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Admin ID. Not found in admin_ids table.");
        }

        if (status.isRegistered()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Admin already registered.");
        }

        try {
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
            adminRepository.save(admin);
            status.setRegistered(true);
            adminIdRepository.save(status);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error while saving admin.");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body("Admin registered successfully.");
    }

    @Override
    public ResponseEntity<String> updateAdmin(String adminId, String password, String newPassword) {
        Admin data = adminRepository.findById(adminId).orElse(null);
        if (data == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin ID not found");
        }

        if (!passwordEncoder.matches(password, data.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        if (passwordEncoder.matches(newPassword, data.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Password is already the same");
        }

        data.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(data);
        return ResponseEntity.ok("Password updated successfully");
    }

    @Override
    public ResponseEntity<Admin> getAdminDetails(String adminId) {
        return adminRepository.findById(adminId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
    }

    @Override
    public ResponseEntity<String> loginAdmin(String adminId, String password) {
        Admin data = adminRepository.findById(adminId).orElse(null);
        if (data == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin ID not found");
        }

        if (passwordEncoder.matches(password, data.getPassword())) {
            return ResponseEntity.ok("Login successful");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }
}
