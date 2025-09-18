package com.attendance.Fin.repository;

import com.attendance.Fin.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, String> {
    Admin findByCompanyEmail(String email);

    boolean existsByCompanyEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);

    Admin findByEmailVerificationCode(String code);
}
