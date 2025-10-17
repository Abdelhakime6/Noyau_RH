package com.example.templateerp.Dtos.Responses;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayrollSummaryResponse {
    private Integer totalEmployees;
    private Integer generatedPayrolls;
    private Integer approvedPayrolls;
    private BigDecimal totalPayrollAmount;
    private String period;
}
