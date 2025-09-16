package com.attendance.Fin.controller;



import com.attendance.Fin.model.AdminId;
import com.attendance.Fin.responseWrapperClasses.AdminIdResponse;
import com.attendance.Fin.service.AdminIdService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin-ids")
public class AdminIdController {

    private final AdminIdService adminIdService;

    public AdminIdController(AdminIdService adminIdService) {
        this.adminIdService = adminIdService;
    }

    /// Create
    @PostMapping
    public String createAdminId(@RequestBody AdminId adminId) {

        return adminIdService.createAdminId(adminId);
    }

    /// Get
    @GetMapping("/{adminId}")
    public AdminIdResponse getAdminIdDetails(@PathVariable String adminId) {
        return adminIdService.getAdminIdDetails(adminId);
    }

    /// GetAll
    @GetMapping("/all_admin")
    public List<AdminId> getAllAdminIds() {
        return adminIdService.getAllAdminIds();
    }

    /// UpdateRegisterdStatus
    @PutMapping("/{adminId}/update-registered")
    public String updateRegisteredStatus(@PathVariable String adminId, @RequestParam boolean status) {
        return adminIdService.updateRegisteredStatus(adminId, status);
    }


    /// DeleteAdminId
    @DeleteMapping("/{adminId}")
    public String deleteAdminId(@PathVariable String adminId) {
        return adminIdService.deleteAdminId(adminId);
    }
}