//package com.example.templateerp.Controllers;
//
//import com.example.templateerp.Service.impl.AbsenceRecordService;
//import com.example.templateerp.dao.Entities.AbsenceRecord;
//import lombok.RequiredArgsConstructor;
//import org.springframework.format.annotation.DateTimeFormat;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDate;
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/absences")
//@RequiredArgsConstructor
//public class AbsenceRecordController {
//
//    private final AbsenceRecordService absenceRecordService;
//
//    @PostMapping("/process-date")
//    public ResponseEntity<String> processAbsencesForDate(
//            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
//        absenceRecordService.processAbsencesFromTimeTracking(date);
//        return ResponseEntity.ok("Absences processed for date: " + date);
//    }
//
//    @PostMapping("/create")
//    public ResponseEntity<AbsenceRecord> createAbsenceRecord(
//            @RequestParam Integer employeeId,
//            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
//            @RequestParam(defaultValue = "false") boolean systemGenerated) {
//
//        // Find employee (this should be done in service, but keeping it simple)
//        AbsenceRecord record = absenceRecordService.createAbsenceRecord(
//                new com.example.templateerp.dao.Entities.User() {{ setId(employeeId); }},
//                date,
//                systemGenerated
//        );
//        return new ResponseEntity<>(record, HttpStatus.CREATED);
//    }
//
//    @DeleteMapping("/{recordId}")
//    public ResponseEntity<String> deleteAbsenceRecord(@PathVariable Integer recordId) {
//        absenceRecordService.deleteAbsenceRecord(recordId);
//        return ResponseEntity.ok("Absence record deleted");
//    }
//
//    @GetMapping("/employee/{employeeId}")
//    public ResponseEntity<List<AbsenceRecord>> getAbsencesByEmployee(@PathVariable Integer employeeId) {
//        List<AbsenceRecord> absences = absenceRecordService.getAbsencesByEmployee(employeeId);
//        return ResponseEntity.ok(absences);
//    }
//
//    @GetMapping("/employee/{employeeId}/unjustified")
//    public ResponseEntity<List<AbsenceRecord>> getUnjustifiedAbsencesByEmployee(@PathVariable Integer employeeId) {
//        List<AbsenceRecord> absences = absenceRecordService.getUnjustifiedAbsencesByEmployee(employeeId);
//        return ResponseEntity.ok(absences);
//    }
//
//    @GetMapping("/system-generated")
//    public ResponseEntity<List<AbsenceRecord>> getSystemGeneratedAbsences() {
//        List<AbsenceRecord> absences = absenceRecordService.getSystemGeneratedAbsences();
//        return ResponseEntity.ok(absences);
//    }
//
//    @GetMapping("/employee/{employeeId}/count")
//    public ResponseEntity<Long> countUnjustifiedAbsences(
//            @PathVariable Integer employeeId,
//            @RequestParam Integer month,
//            @RequestParam Integer year) {
//        Long count = absenceRecordService.countUnjustifiedAbsences(employeeId, month, year);
//        return ResponseEntity.ok(count);
//    }
//}

package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.AbsenceRecordDto;
import com.example.templateerp.Service.impl.AbsenceRecordService;
import com.example.templateerp.dao.Entities.AbsenceRecord;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.UserRepository;
import com.example.templateerp.config.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@PreAuthorize("hasAuthority('ABSENCES_ACCESS')")
@RequestMapping("/api/absences")
@RequiredArgsConstructor
public class AbsenceRecordController {

    private final AbsenceRecordService absenceRecordService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @PreAuthorize("hasAuthority('HR' and hasAuthority('ABSENCE_CREATE'))")
    @PostMapping("/hr/process-date")
    public ResponseEntity<?> processAbsencesForDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {
        try {
            absenceRecordService.processAbsencesFromTimeTracking(date);
            return ResponseEntity.ok(Map.of("message", "Absences processed for date: " + date));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR' and hasAuthority('ABSENCE_CREATE'))")
    @PostMapping("/hr/create")
    public ResponseEntity<?> createAbsenceRecord(
            @RequestParam Integer employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "false") boolean systemGenerated,
            @RequestParam(required = false) String comments,
            HttpServletRequest request)
    {
        try {
            User employee = userRepository.findById(employeeId)
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            AbsenceRecord record = absenceRecordService.createAbsenceRecord(employee, date, systemGenerated, comments);
            AbsenceRecordDto dto = absenceRecordService.toDto(record);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR' and hasAuthority('ABSENCE_DELETE'))")
    @DeleteMapping("/hr/{recordId}")
    public ResponseEntity<?> deleteAbsenceRecord(@PathVariable Integer recordId,
                                                 HttpServletRequest request) {
        try {
            absenceRecordService.deleteAbsenceRecord(recordId);
            return ResponseEntity.ok(Map.of("message", "Absence record deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR' and hasAuthority('ABSENCE_READ'))")
    @GetMapping("/hr/system-generated")
    public ResponseEntity<?> getSystemGeneratedAbsences(HttpServletRequest request) {
        try {
            List<AbsenceRecord> absences = absenceRecordService.getSystemGeneratedAbsences();
            return ResponseEntity.ok(absences);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR' and hasAuthority('ABSENCE_READ'))")
    @GetMapping("/hr/employee/{employeeId}")
    public ResponseEntity<?> getAbsencesByEmployee(@PathVariable Integer employeeId,
                                                   HttpServletRequest request) {
        try {
            List<AbsenceRecord> absences = absenceRecordService.getAbsencesByEmployee(employeeId);
            return ResponseEntity.ok(absences);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR' and hasAuthority('ABSENCE_READ'))")
    @GetMapping("/hr/employee/{employeeId}/count")
    public ResponseEntity<?> countUnjustifiedAbsences(
            @PathVariable Integer employeeId,
            @RequestParam Integer month,
            @RequestParam Integer year,
            HttpServletRequest request) {
        try {
            Long count = absenceRecordService.countUnjustifiedAbsences(employeeId, month, year);
            Long unpaidCount = absenceRecordService.countUnpaidAbsences(employeeId, month, year);

            return ResponseEntity.ok(Map.of(
                    "unjustifiedCount", count,
                    "unpaidCount", unpaidCount
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('EMPLOYEE' and hasAuthority('ABSENCE_READ'))")
    @GetMapping("/employee/my-absences")
    public ResponseEntity<?> getMyAbsences(Authentication authentication) {
        try {
            User currentUser = getCurrentUserFromAuth(authentication);
            List<AbsenceRecord> absences = absenceRecordService.getAbsencesByEmployee(currentUser.getId());
            return ResponseEntity.ok(absences);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('EMPLOYEE' and hasAuthority('ABSENCE_READ'))")
    @GetMapping("/employee/my-unjustified")
    public ResponseEntity<?> getMyUnjustifiedAbsences(Authentication authentication) {
        try {
            User currentUser = getCurrentUserFromAuth(authentication);
            List<AbsenceRecord> absences = absenceRecordService.getUnjustifiedAbsencesByEmployee(currentUser.getId());
            return ResponseEntity.ok(absences);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('EMPLOYEE' and hasAuthority('ABSENCE_READ'))")
    @GetMapping("/employee/my-statistics")
    public ResponseEntity<?> getMyAbsenceStatistics(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Authentication authentication) {
        try {
            User currentUser = getCurrentUserFromAuth(authentication);

            // Default to current month/year if not provided
            LocalDate now = LocalDate.now();
            int targetMonth = month != null ? month : now.getMonthValue();
            int targetYear = year != null ? year : now.getYear();

            Long unjustifiedCount = absenceRecordService.countUnjustifiedAbsences(currentUser.getId(), targetMonth, targetYear);
            Long unpaidCount = absenceRecordService.countUnpaidAbsences(currentUser.getId(), targetMonth, targetYear);

            return ResponseEntity.ok(Map.of(
                    "month", targetMonth,
                    "year", targetYear,
                    "unjustifiedAbsences", unjustifiedCount,
                    "unpaidAbsences", unpaidCount
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Utility methods
    private User getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private User getCurrentUserFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }


}