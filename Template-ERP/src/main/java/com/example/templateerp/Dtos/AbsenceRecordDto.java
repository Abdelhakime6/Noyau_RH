package com.example.templateerp.Dtos;

import com.example.templateerp.dao.enums.AbsenceType;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AbsenceRecordDto {
    private Integer id;
    private Integer employeeId;
    private String employeeName;
    private LocalDate absenceDate;
    private AbsenceType absenceType;
    private Boolean isPaid;
    private Boolean createdBySystem;
    private LocalDateTime createdAt;
    private String comments;
}