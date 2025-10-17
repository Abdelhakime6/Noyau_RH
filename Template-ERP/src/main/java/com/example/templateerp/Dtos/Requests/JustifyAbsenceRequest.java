package com.example.templateerp.Dtos.Requests;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;

@Data
public class JustifyAbsenceRequest {
    private LocalDate absenceDate;
    private String reason;
    private MultipartFile document;
}