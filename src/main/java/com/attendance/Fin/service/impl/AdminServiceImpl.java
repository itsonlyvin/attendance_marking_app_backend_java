package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.Admin;
import com.attendance.Fin.model.Admin;
import com.attendance.Fin.model.AdminId;
import com.attendance.Fin.repository.AdminRepository;
import com.attendance.Fin.repository.AdminIdRepository;
import com.attendance.Fin.repository.AdminRepository;
import com.attendance.Fin.service.AdminService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AdminServiceImpl implements AdminService {


    public AdminServiceImpl(AdminRepository adminRepository, AdminIdRepository adminIdRepository, BCryptPasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.adminIdRepository = adminIdRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private final AdminRepository adminRepository;
    private final AdminIdRepository adminIdRepository;
    private final BCryptPasswordEncoder passwordEncoder;



    @Override
    public String createAdmin(Admin admin) {

        AdminId status = adminIdRepository.findById(admin.getAdminId()).orElse(null);
        if (status == null) {
            return "Invalid Admin ID. Not found in admin_ids table.";
        }

        if (status.isRegistered()) {
            return "Admin already registered.";
        }

        status.setRegistered(true);
        adminIdRepository.save(status);


        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        adminRepository.save(admin);

        return "success";
    }



    /// Password
    @Override
    public String updateAdmin(String admin, String password, String newPassword) {
        Admin data = adminRepository.findById(admin).orElse(null);
        if (data == null) {
            return "Admin ID not found";
        }

        if (!passwordEncoder.matches(password, data.getPassword())) {
            return "Invalid credentials";
        }

        if (passwordEncoder.matches(newPassword, data.getPassword())) {
            return "Password is already the same";
        }

        data.setPassword(passwordEncoder.encode(newPassword)); //  Encode new password
        adminRepository.save(data);
        return "Password updated successfully";
    }

    @Override
    public Admin getAdminDetails(String admin) {
        if (adminRepository.existsById(admin)) {

            return adminRepository.findById(admin).orElse(null);

        } else {
            return null;
        }
    }

    @Override
    public String loginAdmin(String adminId, String password) {
        Admin data = adminRepository.findById(adminId).orElse(null);
        if (data == null) {
            return "Admin ID  not found";
        }


        if (passwordEncoder.matches(password, data.getPassword())) {
            return "Login successful";
        } else {
            return "Invalid credentials";
        }
    }

}

