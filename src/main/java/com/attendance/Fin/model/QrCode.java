package com.attendance.Fin.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class QrCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;                 // QR random code
    private LocalDateTime startTime;     // when QR becomes active
    private LocalDateTime endTime;       // when QR expires

    private boolean inQr;



}
