package com.example.templateerp.Dtos.Responses;

import com.example.templateerp.dao.Entities.Payroll;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PayrollResponse {
    private Integer id;
    private String employeeName;
    private String employeeMatricule;
    private Integer periodYear;
    private Integer periodMonth;
    private String periodDisplay;

    private BigDecimal baseSalary;
    private BigDecimal grossSalary;
    private BigDecimal netSalary;

    // Allowances
    private BigDecimal transportAllowance;
    private BigDecimal mealAllowance;
    private BigDecimal overtimeAmount;
    private BigDecimal bonus;

    // Deductions
    private BigDecimal socialSecurity;
    private BigDecimal incomeTax;
    private BigDecimal unpaidLeaveDeduction;
    private BigDecimal absenceDeduction;
    private BigDecimal advanceDeduction;
    private BigDecimal otherDeductions;
    private BigDecimal totalDeductions;

    // Attendance
    private Integer workedDays;
    private Integer absenceDays;
    private Integer unpaidLeaveDays;
    private BigDecimal overtimeHours;

    // Status
    private Boolean isGenerated;
    private Boolean isApproved;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private LocalDate paymentDate;
    private String notes;

    private LocalDateTime generatedAt;

    public static PayrollResponse fromEntity(Payroll payroll) {
        PayrollResponse response = new PayrollResponse();
        response.setId(payroll.getId());
        response.setEmployeeName(payroll.getEmployee().getNom() + " " + payroll.getEmployee().getPrenom());
        response.setEmployeeMatricule(payroll.getEmployee().getMatricule());
        response.setPeriodYear(payroll.getPeriodYear());
        response.setPeriodMonth(payroll.getPeriodMonth());
        response.setPeriodDisplay(getMonthName(payroll.getPeriodMonth()) + " " + payroll.getPeriodYear());

        response.setBaseSalary(payroll.getBaseSalary());
        response.setGrossSalary(payroll.getGrossSalary());
        response.setNetSalary(payroll.getNetSalary());

        response.setTransportAllowance(payroll.getTransportAllowance());
        response.setMealAllowance(payroll.getMealAllowance());
        response.setOvertimeAmount(payroll.getOvertimeAmount());
        response.setBonus(payroll.getBonus());

        response.setSocialSecurity(payroll.getSocialSecurity());
        response.setIncomeTax(payroll.getIncomeTax());
        response.setUnpaidLeaveDeduction(payroll.getUnpaidLeaveDeduction());
        response.setAbsenceDeduction(payroll.getAbsenceDeduction());
        response.setAdvanceDeduction(payroll.getAdvanceDeduction());
        response.setOtherDeductions(payroll.getOtherDeductions());

        BigDecimal totalDeductions = payroll.getSocialSecurity()
                .add(payroll.getIncomeTax())
                .add(payroll.getUnpaidLeaveDeduction())
                .add(payroll.getAbsenceDeduction())
                .add(payroll.getAdvanceDeduction())
                .add(payroll.getOtherDeductions());
        response.setTotalDeductions(totalDeductions);

        response.setWorkedDays(payroll.getWorkedDays());
        response.setAbsenceDays(payroll.getAbsenceDays());
        response.setUnpaidLeaveDays(payroll.getUnpaidLeaveDays());
        response.setOvertimeHours(payroll.getOvertimeHours());

        response.setIsGenerated(payroll.getIsGenerated());
        response.setIsApproved(payroll.getIsApproved());
        response.setApprovedBy(payroll.getApprovedBy());
        response.setApprovedAt(payroll.getApprovedAt());
        response.setPaymentDate(payroll.getPaymentDate());
        response.setNotes(payroll.getNotes());
        response.setGeneratedAt(payroll.getGeneratedAt());

        return response;
    }

    private static String getMonthName(Integer month) {
        String[] months = {"", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        return months[month];
    }
}