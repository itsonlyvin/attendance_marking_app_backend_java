package com.attendance.Fin.service.impl;

import com.attendance.Fin.model.Attendance;
import com.attendance.Fin.model.Employee;
import com.attendance.Fin.repository.AttendanceRepository;
import com.attendance.Fin.repository.EmployeeRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class AttendanceReportService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceReportService(AttendanceRepository attendanceRepository, EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    public AttendanceReport generateMonthlyReport(String employeeId, int year, int month) {
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        int totalDaysInMonth = yearMonth.lengthOfMonth();

        List<Attendance> attendances = attendanceRepository.findByEmployeeAndDateBetween(emp, startDate, endDate);

        int presentDays = 0;
        int halfDays = 0;
        int absentDays = 0;
        int lateDays = 0;
        double totalHoursWorked = 0.0;

        for (Attendance a : attendances) {
            if (a.isHoliday()) continue;
            if (!a.isPresent()) {
                absentDays++;
            } else {
                if (a.isHalfDay()) halfDays++;
                else presentDays++;

                if (a.isLate() && !a.isHalfDay()) lateDays++;
                if (a.getTotalHours() != null) totalHoursWorked += a.getTotalHours();
            }
        }

        LocalDate today = LocalDate.now();
        int daysLeft = 0;
        if (today.getYear() == year && today.getMonthValue() == month) {
            daysLeft = endDate.getDayOfMonth() - today.getDayOfMonth();
        }

        double dailySalary = emp.getSalary() / totalDaysInMonth;
        double salaryEarned = (dailySalary * presentDays) + (dailySalary * 0.5 * halfDays);
        salaryEarned += emp.getBonus();

        AttendanceReport report = new AttendanceReport();
        report.setEmployeeId(employeeId);
        report.setEmployeeName(emp.getFullName());
        report.setMonth(month);
        report.setYear(year);
        report.setTotalDays(totalDaysInMonth);
        report.setDaysLeft(daysLeft);
        report.setPresentDays(presentDays);
        report.setHalfDays(halfDays);
        report.setAbsentDays(absentDays);
        report.setLateDays(lateDays);
        report.setTotalHoursWorked(totalHoursWorked);
        report.setSalaryEarned(salaryEarned);
        report.setBonusEarned(emp.getBonus());

        return report;
    }

    @Getter
    @Setter
    public static class AttendanceReport {
        private String employeeId;
        private String employeeName; // added full name
        private int month;
        private int year;
        private int totalDays;
        private int daysLeft;
        private int presentDays;
        private int halfDays;
        private int absentDays;
        private int lateDays;
        private double totalHoursWorked;
        private double salaryEarned;
        private double bonusEarned;
    }
}
