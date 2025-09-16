package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.AdminId;
import com.attendance.Fin.repository.AdminIdRepository;
import com.attendance.Fin.responseWrapperClasses.AdminIdResponse;
import com.attendance.Fin.service.AdminIdService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminIdServiceImpl implements AdminIdService {

    AdminIdRepository adminIdRepository;

    public AdminIdServiceImpl(AdminIdRepository adminIdRepository) {
        this.adminIdRepository = adminIdRepository;
    }




    @Override
    public String createAdminId(AdminId adminId) {
        if (!adminIdRepository.existsById(adminId.getAdminId())) {
            adminIdRepository.save(adminId);
            return "success";
        } else {
            return  "id already exist";
        }



    }

    @Override
    public String deleteAdminId(String adminId) {
        if (adminIdRepository.existsById(adminId)) {
            adminIdRepository.deleteById(adminId);
            return "success";
        }else{
            return "Employee ID not found";
        }

    }



    @Override
    public String updateRegisteredStatus(String adminId, boolean status) {
        if (!adminIdRepository.existsById(adminId)) {
            return "Employee ID not found";
        }

        AdminId admin = adminIdRepository.findById(adminId).orElse(null);
        if (admin != null) {
            admin.setRegistered(status); // set to passed value
            adminIdRepository.save(admin);
            return "Updated registered status to " + status;
        } else {
            return "Failed to update";
        }
    }


    @Override
    public AdminIdResponse getAdminIdDetails(String adminId) {
        if (adminIdRepository.existsById(adminId)) {
            AdminId found = adminIdRepository.findById(adminId).orElse(null);
            return new AdminIdResponse("Employee ID found.", found);
        } else {
            return new AdminIdResponse("Employee ID not found.", null);
        }
    }


    @Override
    public List<AdminId> getAllAdminIds() {
        return adminIdRepository.findAll();
    }
}
