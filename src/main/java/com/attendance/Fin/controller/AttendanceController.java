package com.attendance.Fin.controller;


import com.attendance.Fin.service.impl.AttendanceReportService;
import com.attendance.Fin.service.impl.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final AttendanceReportService reportService;

    public AttendanceController(AttendanceService attendanceService,
                                AttendanceReportService reportService) {
        this.attendanceService = attendanceService;
        this.reportService = reportService;
    }

    @PostMapping("/in/{employeeId}")
    public ResponseEntity<?> markIn(@PathVariable String employeeId,
                                    @RequestParam double latitude,
                                    @RequestParam double longitude,
                                    @RequestParam String qrCode) {

        return ResponseEntity.ok(
                attendanceService.markIn(employeeId, LocalDateTime.now(), latitude, longitude, qrCode)
        );
    }

    @PostMapping("/out/{employeeId}")
    public ResponseEntity<?> markOut(@PathVariable String employeeId,
                                     @RequestParam double latitude,
                                     @RequestParam double longitude,
                                     @RequestParam String qrCode) {

        return ResponseEntity.ok(
                attendanceService.markOut(employeeId, LocalDateTime.now(), latitude, longitude, qrCode)
        );
    }

    @PostMapping("/admin/override/{attendanceId}")
    public ResponseEntity<?> adminOverride(@PathVariable Long attendanceId,
                                           @RequestParam boolean allowOvertime,
                                           @RequestParam boolean isPresent,
                                           @RequestParam(required = false) String remarks) {

        return ResponseEntity.ok(
                attendanceService.adminOverride(attendanceId, allowOvertime, isPresent, remarks)
        );
    }

    @GetMapping("/report/{employeeId}")
    public ResponseEntity<?> getMonthlyReport(@PathVariable String employeeId,
                                              @RequestParam int year,
                                              @RequestParam int month) {

        var report = reportService.generateMonthlyReport(employeeId, year, month);
        return ResponseEntity.ok(report);
    }
}
