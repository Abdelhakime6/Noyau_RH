package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.Entities.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Integer> {

    Optional<Payroll> findByEmployeeAndPeriodYearAndPeriodMonth(
            EmployeeProfile employee, Integer year, Integer month);

    List<Payroll> findByEmployeeOrderByPeriodYearDescPeriodMonthDesc(EmployeeProfile employee);

    List<Payroll> findByPeriodYearAndPeriodMonth(Integer year, Integer month);

    List<Payroll> findByIsApprovedFalse();

    List<Payroll> findByIsGeneratedTrue();

    @Query("SELECT p FROM Payroll p WHERE p.employee.id = :employeeId " +
            "ORDER BY p.periodYear DESC, p.periodMonth DESC")
    List<Payroll> findByEmployeeIdOrderByPeriodDesc(@Param("employeeId") Integer employeeId);

    @Query("SELECT p FROM Payroll p WHERE p.periodYear = :year " +
            "ORDER BY p.employee.nom, p.employee.prenom")
    List<Payroll> findByPeriodYearOrderByEmployeeName(@Param("year") Integer year);

    @Query("SELECT COUNT(p) FROM Payroll p WHERE p.periodYear = :year AND p.periodMonth = :month")
    Long countByPeriod(@Param("year") Integer year, @Param("month") Integer month);

    List<Payroll> findByPeriodYear(Integer year);
    List<Payroll> findByIsApprovedTrue();

    @Query("SELECT SUM(p.netSalary) FROM Payroll p WHERE p.periodYear = :year AND p.periodMonth = :month AND p.isApproved = true")
    Optional<java.math.BigDecimal> getTotalPayrollAmount(@Param("year") Integer year, @Param("month") Integer month);
}