package com.example.templateerp.dao.Entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "payrolls")
public class Payroll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private EmployeeProfile employee;

    @Column(name = "period_year", nullable = false)
    private Integer periodYear;

    @Column(name = "period_month", nullable = false)
    private Integer periodMonth;

    @Column(name = "base_salary", precision = 10, scale = 2, nullable = false)
    private BigDecimal baseSalary;

    @Column(name = "gross_salary", precision = 10, scale = 2, nullable = false)
    private BigDecimal grossSalary;

    @Column(name = "net_salary", precision = 10, scale = 2, nullable = false)
    private BigDecimal netSalary;

    // Allowances
    @Column(name = "transport_allowance", precision = 10, scale = 2)
    private BigDecimal transportAllowance = BigDecimal.ZERO;

    @Column(name = "meal_allowance", precision = 10, scale = 2)
    private BigDecimal mealAllowance = BigDecimal.ZERO;

    @Column(name = "overtime_amount", precision = 10, scale = 2)
    private BigDecimal overtimeAmount = BigDecimal.ZERO;

    @Column(name = "bonus", precision = 10, scale = 2)
    private BigDecimal bonus = BigDecimal.ZERO;

    // Deductions
    @Column(name = "social_security", precision = 10, scale = 2)
    private BigDecimal socialSecurity = BigDecimal.ZERO;

    @Column(name = "income_tax", precision = 10, scale = 2)
    private BigDecimal incomeTax = BigDecimal.ZERO;

    @Column(name = "unpaid_leave_deduction", precision = 10, scale = 2)
    private BigDecimal unpaidLeaveDeduction = BigDecimal.ZERO;

    @Column(name = "absence_deduction", precision = 10, scale = 2)
    private BigDecimal absenceDeduction = BigDecimal.ZERO;

    @Column(name = "advance_deduction", precision = 10, scale = 2)
    private BigDecimal advanceDeduction = BigDecimal.ZERO;

    @Column(name = "other_deductions", precision = 10, scale = 2)
    private BigDecimal otherDeductions = BigDecimal.ZERO;

    // Attendance data
    @Column(name = "worked_days")
    private Integer workedDays;

    @Column(name = "absence_days")
    private Integer absenceDays;

    @Column(name = "unpaid_leave_days")
    private Integer unpaidLeaveDays;

    @Column(name = "overtime_hours", precision = 5, scale = 2)
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    // Status and metadata
    @Column(name = "is_generated")
    private Boolean isGenerated = false;

    @Column(name = "is_approved")
    private Boolean isApproved = false;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}