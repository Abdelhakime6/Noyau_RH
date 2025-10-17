package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.Requests.EmployeeProfileDto;
import com.example.templateerp.Service.impl.EmployeeProfileService;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasAuthority('EMPLOYEE_PROFILES_ACCESS')")
@RequestMapping("/api/employee-profile")
public class EmployeeProfileController {

    @Autowired
    private EmployeeProfileService employeeProfileService;

    @GetMapping("/all")
    public ResponseEntity<List<EmployeeProfile>> getAllProfiles() {
        try {
            List<EmployeeProfile> profiles = employeeProfileService.getAllProfiles();
            return ResponseEntity.ok(profiles);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<EmployeeProfile> getProfile(@RequestParam String email) {
        try {
            EmployeeProfile profile = employeeProfileService.GetProfile(email);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/profile/{id}")
    public ResponseEntity<EmployeeProfile> getProfileById(@PathVariable Integer id) {
        try {
            EmployeeProfile profile = employeeProfileService.getProfileById(id);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/complete/hr/{userId}")
    public ResponseEntity<EmployeeProfile> completeProfileByHR(
            @PathVariable Integer userId,
            @RequestBody EmployeeProfileDto dto) {
        try {
            dto.setUserId(userId);
            EmployeeProfile profile = employeeProfileService.CompleterProfileRH(userId, dto);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/complete/employee/{userId}")
    public ResponseEntity<EmployeeProfile> completeProfileByEmployee(
            @PathVariable Integer userId,
            @RequestBody EmployeeProfileDto dto) {
        try {
            dto.setUserId(userId);
            EmployeeProfile profile = employeeProfileService.CompleterProfileEMP(userId, dto);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/update/hr/{userId}")
    public ResponseEntity<EmployeeProfile> updateProfileByHR(
            @PathVariable Integer userId,
            @RequestBody EmployeeProfileDto dto) {
        try {
            dto.setUserId(userId);
            EmployeeProfile updated = employeeProfileService.UpdateProfileRH(userId, dto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/update/employee")
    public ResponseEntity<EmployeeProfile> updateProfileByEmployee(
            @RequestParam String email,
            @RequestBody EmployeeProfileDto dto) {
        try {
            EmployeeProfile updated = employeeProfileService.UpdateProfileEMP(email, dto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/managers")
    public ResponseEntity<List<EmployeeProfile>> getAllManagers() {
        try {
            List<EmployeeProfile> managers = employeeProfileService.getAllManagers();
            return ResponseEntity.ok(managers);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}