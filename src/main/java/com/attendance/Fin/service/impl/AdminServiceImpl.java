package com.attendance.Fin.service.impl;
import com.attendance.Fin.model.Employee;
import org.springframework.mail.SimpleMailMessage;
import com.attendance.Fin.model.Admin;
import com.attendance.Fin.model.AdminId;
import com.attendance.Fin.repository.AdminIdRepository;
import com.attendance.Fin.repository.AdminRepository;
import com.attendance.Fin.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final AdminIdRepository adminIdRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender; // <-- inject mail sender

    public AdminServiceImpl(AdminRepository adminRepository,
                            AdminIdRepository adminIdRepository,
                            BCryptPasswordEncoder passwordEncoder,
                            JavaMailSender mailSender) {
        this.adminRepository = adminRepository;
        this.adminIdRepository = adminIdRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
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


        // 2️⃣ Duplicate checks
        if (adminRepository.existsByCompanyEmail(admin.getCompanyEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered.");
        }

        if (adminRepository.existsByPhoneNumber(admin.getPhoneNumber())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Phone number already registered.");
        }
        try {
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));

            // Generate verification code
            int code = 1000 + new Random().nextInt(9000);
            admin.setEmailVerificationCode(String.valueOf(code));
            admin.setEmailVerificationExpiry(LocalDateTime.now().plusMinutes(10));
            admin.setEmailVerified(false);

            adminRepository.save(admin);

            // send email
            sendVerificationEmail(admin.getCompanyEmail(), String.valueOf(code));

            status.setRegistered(true);
            adminIdRepository.save(status);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error while saving admin.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Admin registered successfully. Verification email sent.");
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

        if (!data.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Please verify your email first.");
        }

        if (passwordEncoder.matches(password, data.getPassword())) {
            return ResponseEntity.ok("Login successful");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    /// 🔹 Verify Email
    @Override
    public ResponseEntity<String> verifyEmail(String email, String code) {
        Admin admin = adminRepository.findByCompanyEmail(email);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
        }

        if (admin.isEmailVerified()) {
            return ResponseEntity.ok("Email already verified");
        }

        if (admin.getEmailVerificationCode() != null &&
                admin.getEmailVerificationCode().equals(code) &&
                admin.getEmailVerificationExpiry().isAfter(LocalDateTime.now())) {

            admin.setEmailVerified(true);
            admin.setEmailVerificationCode(null);
            admin.setEmailVerificationExpiry(null);
            adminRepository.save(admin);
            return ResponseEntity.ok("Email verified successfully");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired code");
    }

    /// 🔹 Resend Verification Email
    @Override
    public ResponseEntity<String> resendVerificationCode(String email) {
        Admin admin = adminRepository.findByCompanyEmail(email);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
        }

        if (admin.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already verified");
        }

        int code = 1000 + new Random().nextInt(9000);
        admin.setEmailVerificationCode(String.valueOf(code));
        admin.setEmailVerificationExpiry(LocalDateTime.now().plusMinutes(10));

        adminRepository.save(admin);

        sendVerificationEmail(admin.getCompanyEmail(), String.valueOf(code));
        return ResponseEntity.ok("New verification code sent to email.");
    }

    @Override
    public ResponseEntity<String> forgetPassword(String adminId) {
        // Find admin by ID
        Admin admin = adminRepository.findById(adminId).orElse(null);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Admin ID not found.");
        }

        // Generate 4-digit reset code
        int code = 1000 + new Random().nextInt(9000);
        admin.setEmailVerificationCode(String.valueOf(code));
        admin.setEmailVerificationExpiry(LocalDateTime.now().plusMinutes(10)); // 10 min expiry
        adminRepository.save(admin);

        // Send email
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(admin.getCompanyEmail());
            message.setSubject("Password Reset Verification");
            message.setText("Your password reset code is: " + code + "\nIt expires in 10 minutes.");
            mailSender.send(message);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send email: " + e.getMessage());
        }

        return ResponseEntity.ok("Password reset code sent to your email.");
    }




    @Override
    public ResponseEntity<String> addNewPassword(String newPassword, String code) {
        Admin admin = adminRepository.findByEmailVerificationCode(code);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid reset code.");
        }

        if (admin.getEmailVerificationExpiry() == null || admin.getEmailVerificationExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Reset code expired.");
        }

        // Update password
        admin.setPassword(passwordEncoder.encode(newPassword));
        admin.setEmailVerificationCode(null);
        admin.setEmailVerificationExpiry(null);
        adminRepository.save(admin);

        return ResponseEntity.ok("Password updated successfully.");
    }

    private void sendVerificationEmail(String to, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Admin Email Verification");
            message.setText("Your verification code is: " + code + "\nIt expires in 10 minutes.");
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }




}
