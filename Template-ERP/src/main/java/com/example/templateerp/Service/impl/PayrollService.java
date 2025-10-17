package com.example.templateerp.Service.impl;

import com.example.templateerp.config.PayrollConfig;
import com.example.templateerp.dao.Entities.*;
import com.example.templateerp.dao.enums.AbsenceType;
import com.example.templateerp.dao.enums.EmployeeStatus;
import com.example.templateerp.dao.repositories.*;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final AbsenceRecordRepository absenceRecordRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final LogService logService;

    @Transactional
    public List<Payroll> generatePayrollForAllEmployees(Integer year, Integer month) {
        List<EmployeeProfile> activeEmployees = employeeProfileRepository.findByStatus(
                EmployeeStatus.ACTIF);

        return activeEmployees.stream()
                .map(employee -> generateOrUpdatePayroll(employee, year, month))
                .toList();
    }

    @Transactional
    public Payroll generateOrUpdatePayroll(EmployeeProfile employee, Integer year, Integer month) {
        Optional<Payroll> existingPayroll = payrollRepository
                .findByEmployeeAndPeriodYearAndPeriodMonth(employee, year, month);

        if (existingPayroll.isPresent() && existingPayroll.get().getIsApproved()) {
            throw new RuntimeException("Cannot modify approved payroll");
        }

        PayrollCalculationData data = calculatePayrollData(employee, year, month);

        Payroll payroll = existingPayroll.orElse(new Payroll());
        updatePayrollFromCalculation(payroll, employee, data, year, month);

        payroll.setIsGenerated(true);
        payroll.setGeneratedAt(LocalDateTime.now());
        logService.log("PAYROLL_GENERATED",
                "Employee: " + employee.getId() +
                        ", Period: " + month + "/" + year +
                        ", Net Salary: " + payroll.getNetSalary() +
                        ", Worked Days: " + payroll.getWorkedDays());
        return payrollRepository.save(payroll);
    }

    private PayrollCalculationData calculatePayrollData(EmployeeProfile employee, Integer year, Integer month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        int actualWorkingDays = calculateWorkingDays(startDate, endDate);

        List<AbsenceRecord> monthlyAbsences = absenceRecordRepository
                .findByEmployeeAndMonthAndYear(employee.getUserId(), month, year);

        long unpaidAbsenceDays = monthlyAbsences.stream()
                .filter(record -> !record.getIsPaid())
                .count();

        long unjustifiedAbsences = monthlyAbsences.stream()
                .filter(record -> record.getAbsenceType() == AbsenceType.UNJUSTIFIED)
                .count();
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        BigDecimal overtimeHours = calculateOvertimeHours(employee, startDateTime, endDateTime);

        int totalAbsenceDays = (int) unpaidAbsenceDays;
        int workedDays = actualWorkingDays - totalAbsenceDays;

        return PayrollCalculationData.builder()
                .workedDays(Math.max(0, workedDays))
                .totalAbsenceDays(totalAbsenceDays)
                .unjustifiedAbsenceDays((int) unjustifiedAbsences)
                .unpaidAbsenceDays((int) unpaidAbsenceDays)
                .actualWorkingDays(actualWorkingDays)
                .overtimeHours(overtimeHours)
                .build();
    }

    private void updatePayrollFromCalculation(Payroll payroll, EmployeeProfile employee,
                                              PayrollCalculationData data, Integer year, Integer month) {
        payroll.setEmployee(employee);
        payroll.setPeriodYear(year);
        payroll.setPeriodMonth(month);
        payroll.setBaseSalary(employee.getSalaireBase());

        // Set attendance data
        payroll.setWorkedDays(data.getWorkedDays());
        payroll.setAbsenceDays(data.getUnjustifiedAbsenceDays());
        payroll.setUnpaidLeaveDays(data.getUnpaidAbsenceDays() - data.getUnjustifiedAbsenceDays());
        payroll.setOvertimeHours(data.getOvertimeHours());

        BigDecimal dailySalary = employee.getSalaireBase().divide(
                new BigDecimal(data.getActualWorkingDays()), 2, RoundingMode.HALF_UP);

        payroll.setTransportAllowance(PayrollConfig.DEFAULT_TRANSPORT_ALLOWANCE);
        payroll.setMealAllowance(PayrollConfig.DEFAULT_MEAL_ALLOWANCE);

        BigDecimal hourlySalary = dailySalary.divide(
                new BigDecimal(PayrollConfig.STANDARD_WORK_HOURS_PER_DAY), 2, RoundingMode.HALF_UP);
        BigDecimal overtimeAmount = data.getOvertimeHours()
                .multiply(hourlySalary)
                .multiply(PayrollConfig.OVERTIME_RATE);
        payroll.setOvertimeAmount(overtimeAmount);

        BigDecimal proportionalSalary = dailySalary.multiply(new BigDecimal(data.getWorkedDays()));

        BigDecimal absenceDeduction = dailySalary.multiply(new BigDecimal(data.getUnjustifiedAbsenceDays()));
        payroll.setAbsenceDeduction(absenceDeduction);

        BigDecimal unpaidLeaveDeduction = dailySalary.multiply(
                new BigDecimal(data.getUnpaidAbsenceDays() - data.getUnjustifiedAbsenceDays()));
        payroll.setUnpaidLeaveDeduction(unpaidLeaveDeduction);

        BigDecimal grossSalary = proportionalSalary
                .add(payroll.getTransportAllowance())
                .add(payroll.getMealAllowance())
                .add(overtimeAmount)
                .add(payroll.getBonus() != null ? payroll.getBonus() : BigDecimal.ZERO);
        payroll.setGrossSalary(grossSalary);

        BigDecimal socialSecurity = grossSalary.multiply(PayrollConfig.SOCIAL_SECURITY_RATE);
        payroll.setSocialSecurity(socialSecurity);

        BigDecimal taxableIncome = grossSalary.subtract(socialSecurity);
        BigDecimal incomeTax = BigDecimal.ZERO;
        if (taxableIncome.compareTo(PayrollConfig.INCOME_TAX_THRESHOLD) > 0) {
            incomeTax = taxableIncome.subtract(PayrollConfig.INCOME_TAX_THRESHOLD)
                    .multiply(PayrollConfig.INCOME_TAX_RATE);
        }
        payroll.setIncomeTax(incomeTax);

        BigDecimal totalDeductions = socialSecurity
                .add(incomeTax)
                .add(payroll.getAdvanceDeduction() != null ? payroll.getAdvanceDeduction() : BigDecimal.ZERO)
                .add(payroll.getOtherDeductions() != null ? payroll.getOtherDeductions() : BigDecimal.ZERO);

        BigDecimal netSalary = grossSalary.subtract(totalDeductions);
        payroll.setNetSalary(netSalary);
    }

    public List<Payroll> getPayrollsByEmployee(Integer employeeId) {
        return payrollRepository.findByEmployeeIdOrderByPeriodDesc(employeeId);
    }

    public List<Payroll> getPayrollsByPeriod(Integer year, Integer month) {
        return payrollRepository.findByPeriodYearAndPeriodMonth(year, month);
    }

    public List<Payroll> getPendingApprovals() {
        return payrollRepository.findByIsApprovedFalse();
    }

    @Transactional
    public Payroll approvePayroll(Integer payrollId, String approvedBy) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        if (payroll.getIsApproved()) {
            throw new RuntimeException("Payroll already approved");
        }

        payroll.setIsApproved(true);
        payroll.setApprovedBy(approvedBy);
        payroll.setApprovedAt(LocalDateTime.now());
        payroll.setPaymentDate(LocalDate.now().plusDays(PayrollConfig.PAYMENT_DAYS_AFTER_APPROVAL));
        logService.log("PAYROLL_APPROVED",
                "Payroll ID: " + payrollId +
                        ", Employee: " + payroll.getEmployee().getId() +
                        ", Period: " + payroll.getPeriodMonth() + "/" + payroll.getPeriodYear() +
                        ", Approved by: " + approvedBy +
                        ", Net Amount: " + payroll.getNetSalary());
        return payrollRepository.save(payroll);
    }

    @Transactional
    public void updatePayrollDeductions(Integer payrollId, BigDecimal advanceDeduction,
                                        BigDecimal otherDeductions, String notes) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        if (payroll.getIsApproved()) {
            throw new RuntimeException("Cannot modify approved payroll");
        }

        payroll.setAdvanceDeduction(advanceDeduction);
        payroll.setOtherDeductions(otherDeductions);
        payroll.setNotes(notes);

        BigDecimal totalDeductions = payroll.getSocialSecurity()
                .add(payroll.getIncomeTax())
                .add(advanceDeduction)
                .add(otherDeductions);

        BigDecimal netSalary = payroll.getGrossSalary().subtract(totalDeductions);
        payroll.setNetSalary(netSalary);
        logService.log("PAYROLL_DEDUCTIONS_UPDATED",
                "Payroll ID: " + payrollId +
                        ", Advance: " + advanceDeduction +
                        ", Other: " + otherDeductions +
                        ", New Net Salary: " + payroll.getNetSalary());
        payrollRepository.save(payroll);
    }

    private BigDecimal calculateOvertimeHours(EmployeeProfile employee, LocalDateTime startDate, LocalDateTime endDate) {
        // Get all time entries for the employee in the period
        List<TimeEntry> timeEntries = timeEntryRepository.findByEmployeeAndCheckInTimeBetween(
                employee.getUser(), startDate, endDate);

        BigDecimal totalOvertimeHours = BigDecimal.ZERO;

        for (TimeEntry entry : timeEntries) {
            if (entry.getCheckInTime() != null && entry.getCheckOutTime() != null) {
                // Calculate worked hours for the day
                long workedMinutes = java.time.Duration.between(
                        entry.getCheckInTime(), entry.getCheckOutTime()).toMinutes();
                BigDecimal workedHours = new BigDecimal(workedMinutes).divide(
                        new BigDecimal(60), 2, RoundingMode.HALF_UP);

                // Calculate overtime (hours beyond standard work day)
                BigDecimal standardHours = new BigDecimal(PayrollConfig.STANDARD_WORK_HOURS_PER_DAY);
                if (workedHours.compareTo(standardHours) > 0) {
                    totalOvertimeHours = totalOvertimeHours.add(workedHours.subtract(standardHours));
                }
            }
        }

        return totalOvertimeHours;
    }

    private int calculateWorkingDays(LocalDate startDate, LocalDate endDate) {
        int workingDays = 0;
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            if (!isWeekend(current)) {
                workingDays++;
            }
            current = current.plusDays(1);
        }

        return workingDays;
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek().getValue() >= 6; // Saturday = 6, Sunday = 7
    }

    @Transactional
    public void updatePayrollSettings(PayrollSettingsRequest request) {
        if (request.getTransportAllowance() != null) {
            PayrollConfig.DEFAULT_TRANSPORT_ALLOWANCE = request.getTransportAllowance();
        }
        if (request.getMealAllowance() != null) {
            PayrollConfig.DEFAULT_MEAL_ALLOWANCE = request.getMealAllowance();
        }
        if (request.getStandardWorkHours() != null) {
            PayrollConfig.STANDARD_WORK_HOURS_PER_DAY = request.getStandardWorkHours();
        }
        if (request.getOvertimeRate() != null) {
            PayrollConfig.OVERTIME_RATE = request.getOvertimeRate();
        }
        if (request.getSocialSecurityRate() != null) {
            PayrollConfig.SOCIAL_SECURITY_RATE = request.getSocialSecurityRate();
        }
        if (request.getIncomeTaxRate() != null) {
            PayrollConfig.INCOME_TAX_RATE = request.getIncomeTaxRate();
        }
        if (request.getIncomeTaxThreshold() != null) {
            PayrollConfig.INCOME_TAX_THRESHOLD = request.getIncomeTaxThreshold();
        }
        if (request.getPaymentDaysAfterApproval() != null) {
            PayrollConfig.PAYMENT_DAYS_AFTER_APPROVAL = request.getPaymentDaysAfterApproval();
        }
    }

    // Get current settings
    public PayrollSettingsResponse getPayrollSettings() {
        return PayrollSettingsResponse.builder()
                .transportAllowance(PayrollConfig.DEFAULT_TRANSPORT_ALLOWANCE)
                .mealAllowance(PayrollConfig.DEFAULT_MEAL_ALLOWANCE)
                .standardWorkHours(PayrollConfig.STANDARD_WORK_HOURS_PER_DAY)
                .overtimeRate(PayrollConfig.OVERTIME_RATE)
                .socialSecurityRate(PayrollConfig.SOCIAL_SECURITY_RATE)
                .incomeTaxRate(PayrollConfig.INCOME_TAX_RATE)
                .incomeTaxThreshold(PayrollConfig.INCOME_TAX_THRESHOLD)
                .paymentDaysAfterApproval(PayrollConfig.PAYMENT_DAYS_AFTER_APPROVAL)
                .build();
    }

    @lombok.Builder
    @lombok.Data
    private static class PayrollCalculationData {
        private Integer workedDays;
        private Integer totalAbsenceDays;
        private Integer unjustifiedAbsenceDays;
        private Integer unpaidAbsenceDays;
        private Integer actualWorkingDays;
        private BigDecimal overtimeHours;
    }

    @Data
    @Builder
    public static class PayrollSettingsRequest {
        private BigDecimal transportAllowance;
        private BigDecimal mealAllowance;
        private Integer standardWorkHours;
        private BigDecimal overtimeRate;
        private BigDecimal socialSecurityRate;
        private BigDecimal incomeTaxRate;
        private BigDecimal incomeTaxThreshold;
        private Integer paymentDaysAfterApproval;
    }

    @Data
    @Builder
    public static class PayrollSettingsResponse {
        private BigDecimal transportAllowance;
        private BigDecimal mealAllowance;
        private Integer standardWorkHours;
        private BigDecimal overtimeRate;
        private BigDecimal socialSecurityRate;
        private BigDecimal incomeTaxRate;
        private BigDecimal incomeTaxThreshold;
        private Integer paymentDaysAfterApproval;
    }

}