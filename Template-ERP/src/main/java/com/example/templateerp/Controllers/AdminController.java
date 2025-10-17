package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.PermissionDto;
import com.example.templateerp.Dtos.Requests.CreateUserRequest;
import com.example.templateerp.Dtos.Requests.UpdateUserPermissionsRequest;
import com.example.templateerp.Dtos.Requests.UpdateUserRequest;
import com.example.templateerp.Dtos.UserDto;
import com.example.templateerp.Dtos.UserPermissionsDto;
import com.example.templateerp.Service.impl.UserImportService;
import com.example.templateerp.Service.impl.AdminUsersManagementService;
import com.example.templateerp.Service.impl.UserPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminUsersManagementService usersManagementService;

    @Autowired
    private UserImportService userImportService;

    @Autowired
    private UserPermissionService userPermissionService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = usersManagementService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Integer id) {
        UserDto user = usersManagementService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/users")
    public ResponseEntity<UserDto> addUser(@RequestBody CreateUserRequest request) {
        UserDto createdUser = usersManagementService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Integer id, @RequestBody UpdateUserRequest request) {
        UserDto updatedUser = usersManagementService.updateUser(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        usersManagementService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserDto> toggleUserStatus(@PathVariable Integer id) {
        UserDto updatedUser = usersManagementService.toggleUserStatus(id);
        return ResponseEntity.ok(updatedUser);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<Map<String, String>> resetUserPassword(@PathVariable Integer id) {
        String newPassword = usersManagementService.resetUserPassword(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset successfully. Check server console for new password.");
        response.put("userId", id.toString());
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/users/import")
    public ResponseEntity<Map<String, Object>> importUsers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please select a file to upload"));
        }

        try {
            List<UserDto> importedUsers = userImportService.importUsers(file);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Users imported successfully");
            response.put("importedCount", importedUsers.size());
            response.put("importedUsers", importedUsers);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error importing users: " + e.getMessage()));
        }
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/users/import/supported-types")
    public ResponseEntity<List<String>> getSupportedImportTypes() {
        return ResponseEntity.ok(userImportService.getSupportedFileTypes());
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/users/{id}/permissions")
    public ResponseEntity<UserPermissionsDto> getUserPermissions(@PathVariable Integer id) {
        UserPermissionsDto permissions = userPermissionService.getUserPermissions(id);
        return ResponseEntity.ok(permissions);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/users/{id}/permissions")
    public ResponseEntity<UserPermissionsDto> updateUserPermissions(
            @PathVariable Integer id,
            @RequestBody UpdateUserPermissionsRequest request) {
        UserPermissionsDto updatedPermissions = userPermissionService.updateUserAdditionalPermissions(id, request);
        return ResponseEntity.ok(updatedPermissions);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/permissions")
    public ResponseEntity<List<PermissionDto>> getAllPermissions() {
        List<PermissionDto> permissions = userPermissionService.getAllPermissions();
        return ResponseEntity.ok(permissions);
    }
}

