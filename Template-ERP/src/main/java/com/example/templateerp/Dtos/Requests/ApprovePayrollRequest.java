package com.example.templateerp.Dtos.Requests;

import lombok.Data;

@Data
public class ApprovePayrollRequest {
    private String approvedBy;
    private String notes;
}
