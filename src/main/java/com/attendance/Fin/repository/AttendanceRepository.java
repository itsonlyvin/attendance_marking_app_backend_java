package com.attendance.Fin.repository;

import com.attendance.Fin.model.Attendance;
import com.attendance.Fin.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {





    List<Attendance> findAllByEmployeeAndDateBetween(Employee employee, LocalDate start, LocalDate end);

    List<Attendance> findAllByDate(LocalDate date);


    Optional<Attendance> findByEmployeeAndDate(Employee employee, LocalDate date);

    List<Attendance> findByEmployeeAndDateBetween(Employee employee, LocalDate startDate, LocalDate endDate);
}
