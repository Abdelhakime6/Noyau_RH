package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.Requests.ApprovePayrollRequest;
import com.example.templateerp.Dtos.GeneratePayrollRequest;
import com.example.templateerp.Dtos.UpdateDeductionsRequest;
import com.example.templateerp.Dtos.Responses.PayrollResponse;
import com.example.templateerp.Dtos.Responses.PayrollSummaryResponse;
import com.example.templateerp.Service.impl.PayrollService;
import com.example.templateerp.config.security.JwtUtil;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.Entities.Payroll;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import com.example.templateerp.dao.repositories.PayrollRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.Map;

@RestController
@PreAuthorize("hasAuthority('PAYROLL_ACCESS')")
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;
    private final PayrollRepository payrollRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @PostMapping("/hr/generate")
    public ResponseEntity<?> generatePayroll(@RequestBody GeneratePayrollRequest request,
                                             HttpServletRequest httpRequest) {
        try {
            validateHRAccess(httpRequest);

            List<Payroll> payrolls;
            if (request.getEmployeeId() != null) {
                EmployeeProfile employee = employeeProfileRepository.findById(request.getEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Employee not found"));
                payrolls = List.of(payrollService.generateOrUpdatePayroll(employee, request.getYear(), request.getMonth()));
            } else {
                payrolls = payrollService.generatePayrollForAllEmployees(request.getYear(), request.getMonth());
            }

            List<PayrollResponse> responses = payrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error generating payroll: " + e.getMessage());
        }
    }

    @GetMapping("/hr/all")
    public ResponseEntity<?> getAllPayrolls(HttpServletRequest request) {
        try {
            validateHRAccess(request);

            List<Payroll> payrolls = payrollRepository.findAll();
            List<PayrollResponse> responses = payrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/hr/period/{year}/{month}")
    public ResponseEntity<?> getPayrollsByPeriod(@PathVariable Integer year,
                                                 @PathVariable Integer month,
                                                 HttpServletRequest request) {
        try {
            validateHRAccess(request);

            List<Payroll> payrolls = payrollService.getPayrollsByPeriod(year, month);
            List<PayrollResponse> responses = payrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/hr/pending")
    public ResponseEntity<?> getPendingApprovals(HttpServletRequest request) {
        try {
            validateHRAccess(request);

            List<Payroll> payrolls = payrollService.getPendingApprovals();
            List<PayrollResponse> responses = payrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/hr/{payrollId}/approve")
    public ResponseEntity<?> approvePayroll(@PathVariable Integer payrollId,
                                            @RequestBody ApprovePayrollRequest request,
                                            HttpServletRequest httpRequest) {
        try {
            validateHRAccess(httpRequest);

            Payroll payroll = payrollService.approvePayroll(payrollId, request.getApprovedBy());
            return ResponseEntity.ok(PayrollResponse.fromEntity(payroll));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error approving payroll: " + e.getMessage());
        }
    }

    @PutMapping("/hr/{payrollId}/deductions")
    public ResponseEntity<?> updateDeductions(@PathVariable Integer payrollId,
                                              @RequestBody UpdateDeductionsRequest request,
                                              HttpServletRequest httpRequest) {
        try {
            validateHRAccess(httpRequest);

            payrollService.updatePayrollDeductions(
                    payrollId,
                    request.getAdvanceDeduction(),
                    request.getOtherDeductions(),
                    request.getNotes()
            );

            Payroll updatedPayroll = payrollRepository.findById(payrollId)
                    .orElseThrow(() -> new RuntimeException("Payroll not found"));

            return ResponseEntity.ok(PayrollResponse.fromEntity(updatedPayroll));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating deductions: " + e.getMessage());
        }
    }

    @GetMapping("/hr/summary/{year}/{month}")
    public ResponseEntity<?> getPayrollSummary(@PathVariable Integer year,
                                               @PathVariable Integer month,
                                               HttpServletRequest request) {
        try {
            validateHRAccess(request);

            List<Payroll> payrolls = payrollService.getPayrollsByPeriod(year, month);

            PayrollSummaryResponse summary = new PayrollSummaryResponse();
            summary.setPeriod(getMonthName(month) + " " + year);
            summary.setTotalEmployees((int) employeeProfileRepository.count());
            summary.setGeneratedPayrolls((int) payrolls.stream().filter(Payroll::getIsGenerated).count());
            summary.setApprovedPayrolls((int) payrolls.stream().filter(Payroll::getIsApproved).count());

            BigDecimal totalAmount = payrolls.stream()
                    .filter(Payroll::getIsApproved)
                    .map(Payroll::getNetSalary)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            summary.setTotalPayrollAmount(totalAmount);

            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/hr/employee/{employeeId}")
    public ResponseEntity<?> getEmployeePayrolls(@PathVariable Integer employeeId,
                                                 HttpServletRequest request) {
        try {
            validateHRAccess(request);

            List<Payroll> payrolls = payrollService.getPayrollsByEmployee(employeeId);
            List<PayrollResponse> responses = payrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // EMPLOYEE ENDPOINTS

    @GetMapping("/employee/my-payrolls")
    public ResponseEntity<?> getMyPayrolls(HttpServletRequest request) {
        try {
            User currentUser = getCurrentUser(request);
            EmployeeProfile employee = currentUser.getEmployeeProfile();

            if (employee == null) {
                return ResponseEntity.badRequest().body("Employee profile not found");
            }

            List<Payroll> payrolls = payrollService.getPayrollsByEmployee(employee.getId());
            List<PayrollResponse> responses = payrolls.stream()
                    .filter(Payroll::getIsApproved) // Employees can only see approved payrolls
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/employee/payroll/{payrollId}")
    public ResponseEntity<?> getMyPayrollDetails(@PathVariable Integer payrollId,
                                                 HttpServletRequest request) {
        try {
            User currentUser = getCurrentUser(request);
            EmployeeProfile employee = currentUser.getEmployeeProfile();

            Payroll payroll = payrollRepository.findById(payrollId)
                    .orElseThrow(() -> new RuntimeException("Payroll not found"));

            // Ensure employee can only access their own payroll
            if (!payroll.getEmployee().getId().equals(employee.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }
            if (!payroll.getIsApproved()) {
                return ResponseEntity.badRequest().body("Payroll not yet approved");
            }

            return ResponseEntity.ok(PayrollResponse.fromEntity(payroll));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }



    @GetMapping("/settings")
    public ResponseEntity<PayrollService.PayrollSettingsResponse> getPayrollSettings() {
        return ResponseEntity.ok(payrollService.getPayrollSettings());
    }

    @PutMapping("/settings")
    public ResponseEntity<Map<String, String>> updatePayrollSettings(@RequestBody PayrollService.PayrollSettingsRequest request) {
        payrollService.updatePayrollSettings(request);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Payroll settings upated successfully");
        return ResponseEntity.ok(response);
    }

    // UTILITY METHODS

    private User getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void validateHRAccess(HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser.getUserTypeId() != 2) {
            throw new RuntimeException("Access denied: HR role required");
        }
    }





    private String getMonthName(Integer month) {
        String[] months = {"", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        return months[month];
    }

    @PostMapping("/hr/bulk-approve")
    public ResponseEntity<?> bulkApprovePayrolls(@RequestBody BulkApproveRequest request,
                                                 HttpServletRequest httpRequest) {
        try {
            validateHRAccess(httpRequest);

            List<Payroll> approvedPayrolls = new ArrayList<>();
            for (Integer payrollId : request.getPayrollIds()) {
                Payroll payroll = payrollService.approvePayroll(payrollId, request.getApprovedBy());
                approvedPayrolls.add(payroll);
            }

            List<PayrollResponse> responses = approvedPayrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error during bulk approval: " + e.getMessage());
        }
    }

    // Delete payroll (only if not approved)
    @DeleteMapping("/hr/{payrollId}")
    public ResponseEntity<?> deletePayroll(@PathVariable Integer payrollId,
                                           HttpServletRequest request) {
        try {
            validateHRAccess(request);

            Payroll payroll = payrollRepository.findById(payrollId)
                    .orElseThrow(() -> new RuntimeException("Payroll not found"));

            if (payroll.getIsApproved()) {
                return ResponseEntity.badRequest().body("Cannot delete approved payroll");
            }

            payrollRepository.delete(payroll);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting payroll: " + e.getMessage());
        }
    }

    @GetMapping("/hr/statistics/{year}")
    public ResponseEntity<?> getPayrollStatistics(@PathVariable Integer year,
                                                  HttpServletRequest request) {
        try {
            validateHRAccess(request);

            Map<String, Object> statistics = new HashMap<>();

            // Monthly statistics
            List<Map<String, Object>> monthlyStats = new ArrayList<>();
            for (int month = 1; month <= 12; month++) {
                List<Payroll> monthlyPayrolls = payrollService.getPayrollsByPeriod(year, month);

                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", month);
                monthData.put("monthName", getMonthName(month));
                monthData.put("totalPayrolls", monthlyPayrolls.size());
                monthData.put("approvedPayrolls",
                        monthlyPayrolls.stream().filter(Payroll::getIsApproved).count());

                BigDecimal monthlyAmount = monthlyPayrolls.stream()
                        .filter(Payroll::getIsApproved)
                        .map(Payroll::getNetSalary)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                monthData.put("totalAmount", monthlyAmount);

                monthlyStats.add(monthData);
            }

            statistics.put("year", year);
            statistics.put("monthlyStats", monthlyStats);

            // Year totals
            List<Payroll> yearlyPayrolls = payrollRepository.findByPeriodYear(year);
            BigDecimal yearlyTotal = yearlyPayrolls.stream()
                    .filter(Payroll::getIsApproved)
                    .map(Payroll::getNetSalary)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            statistics.put("yearlyTotal", yearlyTotal);
            statistics.put("totalPayrollsGenerated", yearlyPayrolls.size());
            statistics.put("totalPayrollsApproved",
                    yearlyPayrolls.stream().filter(Payroll::getIsApproved).count());

            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error getting statistics: " + e.getMessage());
        }
    }

    // Get payrolls by status
    @GetMapping("/hr/status/{status}")
    public ResponseEntity<?> getPayrollsByStatus(@PathVariable String status,
                                                 HttpServletRequest request) {
        try {
            validateHRAccess(request);

            List<Payroll> payrolls;
            switch (status.toLowerCase()) {
                case "pending":
                    payrolls = payrollService.getPendingApprovals();
                    break;
                case "approved":
                    payrolls = payrollRepository.findByIsApprovedTrue();
                    break;
                case "generated":
                    payrolls = payrollRepository.findByIsGeneratedTrue();
                    break;
                default:
                    return ResponseEntity.badRequest().body("Invalid status: " + status);
            }

            List<PayrollResponse> responses = payrolls.stream()
                    .map(PayrollResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // Update payroll bonus (before approval)
    @PutMapping("/hr/{payrollId}/bonus")
    public ResponseEntity<?> updatePayrollBonus(@PathVariable Integer payrollId,
                                                @RequestBody UpdateBonusRequest request,
                                                HttpServletRequest httpRequest) {
        try {
            validateHRAccess(httpRequest);

            Payroll payroll = payrollRepository.findById(payrollId)
                    .orElseThrow(() -> new RuntimeException("Payroll not found"));

            if (payroll.getIsApproved()) {
                return ResponseEntity.badRequest().body("Cannot modify approved payroll");
            }

            payroll.setBonus(request.getBonus());

            // Recalculate gross and net salary
            BigDecimal grossSalary = payroll.getBaseSalary()
                    .add(payroll.getTransportAllowance())
                    .add(payroll.getMealAllowance())
                    .add(payroll.getOvertimeAmount())
                    .add(payroll.getBonus());
            payroll.setGrossSalary(grossSalary);

            BigDecimal totalDeductions = payroll.getSocialSecurity()
                    .add(payroll.getIncomeTax())
                    .add(payroll.getAdvanceDeduction())
                    .add(payroll.getOtherDeductions());

            BigDecimal netSalary = grossSalary.subtract(totalDeductions);
            payroll.setNetSalary(netSalary);

            payrollRepository.save(payroll);

            return ResponseEntity.ok(PayrollResponse.fromEntity(payroll));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating bonus: " + e.getMessage());
        }
    }
    public static class BulkApproveRequest {
        private List<Integer> payrollIds;
        private String approvedBy;

        // Getters and setters
        public List<Integer> getPayrollIds() { return payrollIds; }
        public void setPayrollIds(List<Integer> payrollIds) { this.payrollIds = payrollIds; }
        public String getApprovedBy() { return approvedBy; }
        public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    }
    public static class UpdateBonusRequest {
        private BigDecimal bonus;

        // Getters and setters
        public BigDecimal getBonus() { return bonus; }
        public void setBonus(BigDecimal bonus) { this.bonus = bonus; }
    }
}

