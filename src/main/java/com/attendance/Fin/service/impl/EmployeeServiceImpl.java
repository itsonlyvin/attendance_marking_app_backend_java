package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.Employee;
import com.attendance.Fin.model.EmployeeId;
import com.attendance.Fin.repository.EmployeeIdRepository;
import com.attendance.Fin.repository.EmployeeRepository;
import com.attendance.Fin.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeIdRepository employeeIdRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               EmployeeIdRepository employeeIdRepository,
                               BCryptPasswordEncoder passwordEncoder,
                               JavaMailSender mailSender) {
        this.employeeRepository = employeeRepository;
        this.employeeIdRepository = employeeIdRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Override
    public ResponseEntity<String> createEmployee(Employee employee) {
        // 1️⃣ Check Employee ID
        EmployeeId status = employeeIdRepository.findById(employee.getEmployeeId()).orElse(null);
        if (status == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Employee ID. Not found in employee_ids table.");
        }

        if (status.isRegistered()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Employee already registered.");
        }

        // 2️⃣ Duplicate checks
        if (employeeRepository.existsByCompanyEmail(employee.getCompanyEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered.");
        }

        if (employeeRepository.existsByPhoneNumber(employee.getPhoneNumber())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Phone number already registered.");
        }

        try {
            // Encode password
            employee.setPassword(passwordEncoder.encode(employee.getPassword()));

            // Generate 4-digit verification code
            int code = 1000 + new Random().nextInt(9000);
            employee.setEmailVerificationCode(String.valueOf(code));
            employee.setEmailVerified(false);

            // Set expiry time (example: 10 minutes from now)
            employee.setEmailVerificationExpiry(LocalDateTime.now().plusMinutes(1));


            // Save employee
            employeeRepository.save(employee);

            // Send verification email
            sendVerificationEmail(employee.getCompanyEmail(), String.valueOf(code));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving employee: " + e.getMessage());
        }

        // Mark employee ID as registered
        status.setRegistered(true);
        employeeIdRepository.save(status);

        return ResponseEntity.status(HttpStatus.CREATED).body("Employee registered successfully. Verification email sent.");
    }

    private void sendVerificationEmail(String email, String code) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(email);
        mailMessage.setSubject("Verify Your Email");
        mailMessage.setText("Your verification code is: " + code);
        mailSender.send(mailMessage);
    }

    @Override
    public ResponseEntity<String> verifyEmail(String email, String code) {
        Employee employee = employeeRepository.findByCompanyEmail(email);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Employee not found.");
        }

        if (employee.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already verified.");
        }

        // Check if code expired
        if (employee.getEmailVerificationExpiry() == null ||
                employee.getEmailVerificationExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Verification code expired.");
        }

        // Check if code matches
        if (!employee.getEmailVerificationCode().equals(code)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid verification code.");
        }

        // Success → verify email
        employee.setEmailVerified(true);
        employee.setEmailVerificationCode(null);
        employee.setEmailVerificationExpiry(null);
        employeeRepository.save(employee);

        return ResponseEntity.ok("Email verified successfully.");
    }

    @Override
    public ResponseEntity<String> forgetPassword(String employeeId) {
        // Find employee by ID
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee ID not found.");
        }

        // Generate 4-digit reset code
        int code = 1000 + new Random().nextInt(9000);
        employee.setEmailVerificationCode(String.valueOf(code));
        employee.setEmailVerificationExpiry(LocalDateTime.now().plusMinutes(10)); // 10 min expiry
        employeeRepository.save(employee);

        // Send email
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(employee.getCompanyEmail());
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
    public ResponseEntity<String> addNewPassword(String code, String newPassword) {
        Employee employee = employeeRepository.findByEmailVerificationCode(code);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid reset code.");
        }

        if (employee.getEmailVerificationExpiry() == null || employee.getEmailVerificationExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Reset code expired.");
        }

        // Update password
        employee.setPassword(passwordEncoder.encode(newPassword));
        employee.setEmailVerificationCode(null);
        employee.setEmailVerificationExpiry(null);
        employeeRepository.save(employee);

        return ResponseEntity.ok("Password updated successfully.");
    }



    @Override
    public ResponseEntity<String> resendVerificationCode(String email) {
        Employee employee = employeeRepository.findByCompanyEmail(email);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee not found.");
        }

        if (employee.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email is already verified.");
        }

        // Generate new 4-digit code
        int code = 1000 + new Random().nextInt(9000);
        employee.setEmailVerificationCode(String.valueOf(code));

        // Set new expiry time (10 minutes from now)
        employee.setEmailVerificationExpiry(LocalDateTime.now().plusMinutes(10));

        // Save employee with new code + expiry
        employeeRepository.save(employee);

        // Send mail
        sendVerificationEmail(employee.getCompanyEmail(), String.valueOf(code));

        return ResponseEntity.ok("A new verification code has been sent to your email.");
    }


    @Override
    public ResponseEntity<String> updateEmployee(String employeeId, String password, String newPassword) {
        Employee data = employeeRepository.findById(employeeId).orElse(null);
        if (data == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee ID not found");

        if (!passwordEncoder.matches(password, data.getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");

        if (passwordEncoder.matches(newPassword, data.getPassword()))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Password is already the same");

        data.setPassword(passwordEncoder.encode(newPassword));
        employeeRepository.save(data);

        return ResponseEntity.ok("Password updated successfully");
    }

    @Override
    public ResponseEntity<?> getEmployeeDetails(String employeeId) {
        return employeeRepository.findById(employeeId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee not found"));
    }

    @Override
    public ResponseEntity<String> loginEmployee(String employeeId, String password) {
        Employee data = employeeRepository.findById(employeeId).orElse(null);
        if (data == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee ID not found");

        if (!data.isEmailVerified())
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email not verified. Please check your inbox.");

        if (passwordEncoder.matches(password, data.getPassword())) {
            return ResponseEntity.ok("Login successful");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }

    @Override
    public ResponseEntity<List<Employee>> getFinEmployees() {
        return ResponseEntity.ok(employeeRepository.findByFinOpenArmsTrue());
    }

    @Override
    public ResponseEntity<List<Employee>> getOpenArmsEmployees() {
        return ResponseEntity.ok(employeeRepository.findByFinOpenArmsFalse());
    }



    @Override
    public ResponseEntity<String> setSalary(String employeeId, double salary) {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (employeeOpt.isPresent()) {
            Employee employee = employeeOpt.get();
            employee.setSalary(salary);  // directly set the double value
            employeeRepository.save(employee);
            return ResponseEntity.ok("Salary updated successfully.");
        } else {
            return ResponseEntity.status(404).body("Employee not found.");
        }
    }

    @Override
    public ResponseEntity<String> setBonus(String employeeId, double bonus) {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (employeeOpt.isPresent()) {
            Employee employee = employeeOpt.get();
            employee.setBonus(bonus);  // directly set the double value
            employeeRepository.save(employee);
            return ResponseEntity.ok("Bonus updated successfully.");
        } else {
            return ResponseEntity.status(404).body("Employee not found.");
        }
    }

}
