package com.example.templateerp.config;

import com.example.templateerp.dao.Entities.*;
import com.example.templateerp.dao.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProfileTypeRepository profileTypeRepository;
    private final PermissionRepository permissionRepository;
    private final ProfilePermissionRepository profilePermissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializePermissions();
        initializeProfileTypes();
        initializeAdminUser();
        initializeHrUser();
    }

    private void initializePermissions() {
        List<String> permissions = Arrays.asList(

                "ADMIN",
                "HR",
                "EMPLOYEE",


                "CHATBOT_ACCESS",
                "CONTRACTS_ACCESS",
                "CONVERSATIONS_ACCESS",
                "DEPARTMENTS_ACCESS",
                "PAYROLL_ACCESS",
                "POINTAGE_ACCESS",
                "ABSENCES_ACCESS",
                "LEAVE_ACCESS",
                "EMPLOYEE_PROFILES_ACCESS",
                "AUDIT_ACCESS",
                "SETTINGS_ACCESS",
                "ABSENCE_READ",
                "ABSENCE_DELETE",
                "ABSENCE_JUSTIFICATION_READ",
                "ABSENCE_JUSTIFICATION_UPDATE",
                "ABSENCE_JUSTIFICATION_DELETE"
        );

        for (String permissionName : permissions) {
            if (!permissionRepository.existsByAction(permissionName)) {
                Permission permission = new Permission();
                permission.setAction(permissionName);
                permissionRepository.save(permission);
            }
        }
    }

    private void initializeProfileTypes() {

        if (!profileTypeRepository.existsByType("ADMIN")) {
            ProfileType adminProfile = new ProfileType();
            adminProfile.setType("ADMIN");
            adminProfile = profileTypeRepository.save(adminProfile);

            List<Permission> allPermissions = permissionRepository.findAll();
            for (Permission permission : allPermissions) {
                ProfilePermission pp = new ProfilePermission();
                pp.setProfileType(adminProfile);
                pp.setPermission(permission);
                profilePermissionRepository.save(pp);
            }
        }


        if (!profileTypeRepository.existsByType("HR")) {
            ProfileType hrProfile = new ProfileType();
            hrProfile.setType("HR");
            hrProfile = profileTypeRepository.save(hrProfile);

            List<String> hrPermissions = Arrays.asList(
                    "HR",
                    "DEPARTMENTS_ACCESS",
                    "PAYROLL_ACCESS",
                    "ABSENCES_ACCESS",
                    "LEAVE_ACCESS",
                    "EMPLOYEE_PROFILES_ACCESS",
                    "ABSENCE_READ",
                    "ABSENCE_DELETE",
                    "ABSENCE_JUSTIFICATION_READ",
                    "ABSENCE_JUSTIFICATION_UPDATE",
                    "ABSENCE_JUSTIFICATION_DELETE"

                    );

            for (String permName : hrPermissions) {
                Permission permission = permissionRepository.findByAction(permName);
                if (permission != null) {
                    ProfilePermission pp = new ProfilePermission();
                    pp.setProfileType(hrProfile);
                    pp.setPermission(permission);
                    profilePermissionRepository.save(pp);
                }
            }
        }

        if (!profileTypeRepository.existsByType("EMPLOYEE")) {
            ProfileType employeeProfile = new ProfileType();
            employeeProfile.setType("EMPLOYEE");
            employeeProfile = profileTypeRepository.save(employeeProfile);

            List<String> employeePermissions = Arrays.asList(
                    "EMPLOYEE",
                    "PAYROLL_ACCESS",
                    "ABSENCES_ACCESS",
                    "LEAVE_ACCESS",
                    "EMPLOYEE_PROFILES_ACCESS",
                    "ABSENCE_READ",
                    "ABSENCE_JUSTIFICATION_READ",
                    "ABSENCE_JUSTIFICATION_CREATE",
                    "ABSENCE_JUSTIFICATION_UPDATE");

            for (String permName : employeePermissions) {
                Permission permission = permissionRepository.findByAction(permName);
                if (permission != null) {
                    ProfilePermission pp = new ProfilePermission();
                    pp.setProfileType(employeeProfile);
                    pp.setPermission(permission);
                    profilePermissionRepository.save(pp);
                }
            }
        }
    }

    private void initializeAdminUser() {
        String adminEmail = "admin@company.com";
        String adminPassword = "Admin123";

        if (!userRepository.existsByEmail(adminEmail)) {
            ProfileType adminProfile = profileTypeRepository.findByType("ADMIN");

            User admin = new User();
            admin.setNom("Admin");
            admin.setPrenom("System");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setUserTypeId(adminProfile.getId());
            admin.setIsActive(true);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());

            userRepository.save(admin);

            System.out.println("Admin user created:");
            System.out.println("Email: " + adminEmail);
            System.out.println("Password: " + adminPassword);
        }
    }

    private void initializeHrUser() {
        String hrEmail = "hr@company.com";
        String hrPassword = "hr12345";

        if (!userRepository.existsByEmail(hrEmail)) {
            ProfileType hrProfile = profileTypeRepository.findByType("HR");

            User hrUser = new User();
            hrUser.setNom("HR");
            hrUser.setPrenom("System");
            hrUser.setEmail(hrEmail);
            hrUser.setPasswordHash(passwordEncoder.encode(hrPassword));
            hrUser.setUserTypeId(hrProfile.getId());
            hrUser.setIsActive(true);
            hrUser.setCreatedAt(LocalDateTime.now());
            hrUser.setUpdatedAt(LocalDateTime.now());

            userRepository.save(hrUser);

            System.out.println("HR user created:");
            System.out.println("Email: " + hrEmail);
            System.out.println("Password: " + hrPassword);
        }
    }


}