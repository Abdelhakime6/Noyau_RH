package com.example.templateerp.Dtos;

import com.example.templateerp.dao.enums.JustificationStatus;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AbsenceJustificationDto {
    private Integer id;
    private Integer employeeId;
    private String employeeName;
    private LocalDate dateAbsence;
    private String reason;
    private String documentPath;
    private JustificationStatus status;
    private String hrComments;
    private LocalDateTime submittedAt;
    private LocalDateTime processedAt;
    private String processedBy;
}