package com.attendance.Fin.repository;

import com.attendance.Fin.model.QrCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public interface QrCodeRepository extends JpaRepository<QrCode, Long> {
    Optional<QrCode> findByInQrAndStartTimeBeforeAndEndTimeAfter(
            boolean inQr, LocalDateTime start, LocalDateTime end);
}
