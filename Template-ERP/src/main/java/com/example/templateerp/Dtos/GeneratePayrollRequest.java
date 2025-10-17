package com.example.templateerp.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Data
public class GeneratePayrollRequest {
    private Integer year;
    private Integer month;
    private Integer employeeId; // Optional - if null, generate for all employees
}