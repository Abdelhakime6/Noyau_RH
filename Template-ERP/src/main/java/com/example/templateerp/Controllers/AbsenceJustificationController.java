//package com.example.templateerp.Controllers;
//
//import com.example.templateerp.Service.impl.AbsenceJustificationService;
//import com.example.templateerp.dao.Entities.AbsenceJustification;
//import lombok.RequiredArgsConstructor;
//import org.springframework.format.annotation.DateTimeFormat;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.security.Principal;
//import java.time.LocalDate;
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/absence-justifications")
//@RequiredArgsConstructor
//public class AbsenceJustificationController {
//
//    private final AbsenceJustificationService justificationService;
//
//    @PostMapping("/submit")
//    public ResponseEntity<AbsenceJustification> submitJustification(
//            @RequestParam Integer employeeId,
//            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate absenceDate,
//            @RequestParam String reason,
//            @RequestParam(required = false) MultipartFile document) throws IOException {
//
//        AbsenceJustification justification = justificationService.submitJustification(
//                employeeId, absenceDate, reason, document);
//        return new ResponseEntity<>(justification, HttpStatus.CREATED);
//    }
//
//    @GetMapping("/employee/{employeeId}")
//    public ResponseEntity<List<AbsenceJustification>> getJustificationsByEmployee(
//            @PathVariable Integer employeeId) {
//        List<AbsenceJustification> justifications = justificationService.getJustificationsByEmployee(employeeId);
//        return ResponseEntity.ok(justifications);
//    }
//
//    @GetMapping("/pending")
//    public ResponseEntity<List<AbsenceJustification>> getPendingJustifications() {
//        List<AbsenceJustification> justifications = justificationService.getPendingJustifications();
//        return ResponseEntity.ok(justifications);
//    }
//
//    @PutMapping("/{justificationId}/approve")
//    public ResponseEntity<AbsenceJustification> approveJustification(
//            @PathVariable Integer justificationId,
//            @RequestParam(required = false, defaultValue = "") String hrComments,
//            Principal principal) {
//
//        String processedBy = principal != null ? principal.getName() : "System";
//        AbsenceJustification justification = justificationService.approveJustification(
//                justificationId, processedBy, hrComments);
//        return ResponseEntity.ok(justification);
//    }
//
//    @PutMapping("/{justificationId}/reject")
//    public ResponseEntity<AbsenceJustification> rejectJustification(
//            @PathVariable Integer justificationId,
//            @RequestParam(required = false, defaultValue = "") String hrComments,
//            Principal principal) {
//
//        String processedBy = principal != null ? principal.getName() : "System";
//        AbsenceJustification justification = justificationService.rejectJustification(
//                justificationId, processedBy, hrComments);
//        return ResponseEntity.ok(justification);
//    }
//}
package com.example.templateerp.Controllers;

import com.example.templateerp.Service.impl.AbsenceJustificationService;
import com.example.templateerp.dao.Entities.AbsenceJustification;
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
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/absence-justifications")
@RequiredArgsConstructor
public class AbsenceJustificationController {

    private final AbsenceJustificationService justificationService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @PreAuthorize("hasAuthority('EMPLOYEE') and hasAuthority('ABSENCES_ACCESS') and hasAuthority('ABSENCE_JUSTIFICATION_CREATE')")
    @PostMapping("/employee/submit")
    public ResponseEntity<?> submitJustification(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate absenceDate,
            @RequestParam String reason,
            @RequestParam(required = false) MultipartFile document,
            Authentication authentication) {
        try {
            User currentUser = getCurrentUserFromAuth(authentication);

            AbsenceJustification justification = justificationService.submitJustification(
                    currentUser.getId(), absenceDate, reason, document);
            return ResponseEntity.status(HttpStatus.CREATED).body(justification);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "File upload error: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('EMPLOYEE') and hasAuthority('ABSENCES_ACCESS') and hasAuthority('ABSENCE_JUSTIFICATION_READ')")
    @GetMapping("/employee/my-justifications")
    public ResponseEntity<?> getMyJustifications(Authentication authentication) {
        try {
            User currentUser = getCurrentUserFromAuth(authentication);
            List<AbsenceJustification> justifications = justificationService.getJustificationsByEmployee(currentUser.getId());
            return ResponseEntity.ok(justifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR') and hasAuthority('ABSENCES_ACCESS') and hasAuthority('ABSENCE_JUSTIFICATION_READ')")
    @GetMapping("/hr/pending")
    public ResponseEntity<?> getPendingJustifications(HttpServletRequest request) {
        try {
            List<AbsenceJustification> justifications = justificationService.getPendingJustifications();
            return ResponseEntity.ok(justifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR') and hasAuthority('ABSENCES_ACCESS') and hasAuthority('ABSENCE_JUSTIFICATION_READ')")
    @GetMapping("/hr/employee/{employeeId}")
    public ResponseEntity<?> getJustificationsByEmployee(@PathVariable Integer employeeId,
                                                         HttpServletRequest request) {
        try {
            List<AbsenceJustification> justifications = justificationService.getJustificationsByEmployee(employeeId);
            return ResponseEntity.ok(justifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR') and hasAuthority('ABSENCES_ACCESS') and  hasAuthority('ABSENCE_JUSTIFICATION_UPDATE')")
    @PutMapping("/hr/{justificationId}/approve")
    public ResponseEntity<?> approveJustification(
            @PathVariable Integer justificationId,
            @RequestParam(required = false, defaultValue = "") String hrComments,
            HttpServletRequest request) {
        try {
            User currentUser = getCurrentUser(request);

            AbsenceJustification justification = justificationService.approveJustification(
                    justificationId, currentUser.getEmail(), hrComments);
            return ResponseEntity.ok(justification);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('HR') and hasAuthority('ABSENCES_ACCESS') and hasAuthority('ABSENCE_JUSTIFICATION_UPDATE')")
    @PutMapping("/hr/{justificationId}/reject")
    public ResponseEntity<?> rejectJustification(
            @PathVariable Integer justificationId,
            @RequestParam(required = false, defaultValue = "") String hrComments,
            HttpServletRequest request) {
        try {
            User currentUser = getCurrentUser(request);

            AbsenceJustification justification = justificationService.rejectJustification(
                    justificationId, currentUser.getEmail(), hrComments);
            return ResponseEntity.ok(justification);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }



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