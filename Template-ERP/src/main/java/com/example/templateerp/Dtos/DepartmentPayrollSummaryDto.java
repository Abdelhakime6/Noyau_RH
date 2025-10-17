package com.example.templateerp.Dtos;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DepartmentPayrollSummaryDto {
    private String departmentName;
    private Integer employeeCount;
    private BigDecimal totalSalaireBrut;
    private BigDecimal totalSalaireNet;
}

