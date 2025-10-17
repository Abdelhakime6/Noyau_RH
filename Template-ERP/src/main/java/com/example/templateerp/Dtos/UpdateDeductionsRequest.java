package com.example.templateerp.Dtos;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class UpdateDeductionsRequest {
    private BigDecimal advanceDeduction;
    private BigDecimal otherDeductions;
    private String notes;
}