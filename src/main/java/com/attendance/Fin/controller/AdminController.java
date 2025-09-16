package com.attendance.Fin.controller;


import com.attendance.Fin.model.Admin;

import com.attendance.Fin.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController( AdminService adminService) {
        this.adminService = adminService;

    }

    /// Create
    @PostMapping
    public String createAdminId(@RequestBody Admin admin) {
        return adminService.createAdmin(admin);
    }

    /// Password
    @PutMapping("/update-registered")
    public String updateAdminPassword(

            @RequestBody Map<String, String> body) {
        String password = body.get("password");
        String newPassword = body.get("newPassword");
        String adminId = body.get("adminId");
        return adminService.updateAdmin(adminId, password,newPassword);

    }

    /// Get
    @GetMapping("/{admin}")
    public Admin getAdminIdDetails(@PathVariable String admin) {
        return adminService.getAdminDetails(admin);
    }

    /// Login
    @PutMapping("/login")
    public String loginAdmin(@RequestBody Map<String, String> body) {
        String admin = body.get("admin");
        String password = body.get("password");
        return adminService.loginAdmin(admin, password);
    }

}
