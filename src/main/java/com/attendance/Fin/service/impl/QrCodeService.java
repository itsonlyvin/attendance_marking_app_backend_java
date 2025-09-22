package com.attendance.Fin.service.impl;

import com.attendance.Fin.repository.QrCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
public class QrCodeService {

    @Autowired
    private QrCodeRepository qrCodeRepository;

    public boolean validateQr(String scannedCode, boolean inQr) {
        LocalDateTime now = LocalDateTime.now();
        return qrCodeRepository.findByInQrAndStartTimeBeforeAndEndTimeAfter(inQr, now, now)
                .map(qr -> qr.getCode().equals(scannedCode))
                .orElse(false);
    }
}
