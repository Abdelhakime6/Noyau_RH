package com.example.templateerp.Service.impl;

import com.example.templateerp.Dtos.Requests.CreateUserRequest;
import com.example.templateerp.Dtos.UserDto;
import com.example.templateerp.Service.IAdminUserManagement;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.templateerp.Dtos.Requests.UpdateUserRequest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminUsersManagementService implements IAdminUserManagement {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EmployeeProfileRepository employeeProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LogService logService;



    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
    private static final int PASSWORD_LENGTH = 12;
    private final SecureRandom random = new SecureRandom();

    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        System.out.println("Service: Found " + users.size() + " users in database");
        return users.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UserDto getUserById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return convertToDto(user);
    }

    public UserDto createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User with email " + request.getEmail() + " already exists");
        }

        String generatedPassword = generatePassword();

        User user = new User();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(generatedPassword));
        user.setUserTypeId(request.getUserTypeId());
        user.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        if (savedUser.getUserTypeId() == 3) {
            createEmployeeProfile(savedUser);
        }

        printPasswordInfo("NEW USER CREATED", savedUser.getEmail(), generatedPassword, savedUser.getId());
        logService.log("USER_CREATED",
                "User created: " + savedUser.getEmail() + " (ID=" + savedUser.getId() + ")");

        return convertToDto(savedUser);
    }

    public UserDto updateUser(Integer id, UpdateUserRequest request) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (!existingUser.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User with email " + request.getEmail() + " already exists");
        }

        existingUser.setNom(request.getNom());
        existingUser.setPrenom(request.getPrenom());
        existingUser.setEmail(request.getEmail());

        Integer oldUserTypeId = existingUser.getUserTypeId();
        existingUser.setUserTypeId(request.getUserTypeId());

        if (request.getIsActive() != null) {
            existingUser.setIsActive(request.getIsActive());
        }
        existingUser.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(existingUser);

        handleEmployeeProfileForRoleChange(savedUser, oldUserTypeId, savedUser.getUserTypeId());


        logService.log("USER_UPDATED",
                "User " + savedUser.getEmail() + " updated (ID=" + savedUser.getId() + ")");


        return convertToDto(savedUser);
    }

    public void deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (isLastAdminUser(user)) {
            throw new RuntimeException("Cannot delete the last admin user");
        }

        Optional<EmployeeProfile> employeeProfile = employeeProfileRepository.findByUserId(user.getId());
        if (employeeProfile.isPresent()) {
            employeeProfileRepository.delete(employeeProfile.get());
            System.out.println("Deleted EmployeeProfile for user: " + user.getEmail());
        }

        userRepository.delete(user);

        System.out.println("===========================================");
        System.out.println("USER DELETED:");
        System.out.println("Email: " + user.getEmail());
        System.out.println("User ID: " + user.getId());
        System.out.println("===========================================");

        logService.log("USER_DELETED",
                "User " + user.getEmail() + " updated (ID=" + user.getId() + ")");


    }

    public UserDto toggleUserStatus(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setIsActive(!user.getIsActive());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        System.out.println("===========================================");
        System.out.println("USER STATUS TOGGLED:");
        System.out.println("Email: " + savedUser.getEmail());
        System.out.println("New Status: " + (savedUser.getIsActive() ? "ACTIVE" : "INACTIVE"));
        System.out.println("User ID: " + savedUser.getId());
        System.out.println("===========================================");

        logService.log("USER_STATUS_CHANGED",
                "User " + savedUser.getEmail() + " status set to "
                        + (savedUser.getIsActive() ? "ACTIVE" : "INACTIVE"));


        return convertToDto(savedUser);
    }

    public String resetUserPassword(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        String newPassword = generatePassword();

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        printPasswordInfo("PASSWORD RESET", user.getEmail(), newPassword, user.getId());
        logService.log("PASSWORD_RESET",
                "Password reset for user: " + user.getEmail() + " (ID=" + user.getId() + ")");

        return newPassword;
    }

    private void createEmployeeProfile(User user) {
        try {
            Optional<EmployeeProfile> existingProfile = employeeProfileRepository.findByUserId(user.getId());
            if (existingProfile.isPresent()) {
                System.out.println("EmployeeProfile already exists for user: " + user.getEmail());
                return;
            }

            EmployeeProfile profile = new EmployeeProfile();
            profile.setNom(user.getNom());
            profile.setPrenom(user.getPrenom());
            profile.setEmail(user.getEmail());
            profile.setUser(user);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());

            EmployeeProfile savedProfile = employeeProfileRepository.save(profile);
            System.out.println("EmployeeProfile created successfully for user: " + user.getEmail() +
                    " with profile ID: " + savedProfile.getId());
        } catch (Exception e) {
            System.err.println("Error creating EmployeeProfile for user " + user.getEmail() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleEmployeeProfileForRoleChange(User user, Integer oldUserTypeId, Integer newUserTypeId) {
        if (!oldUserTypeId.equals(3) && newUserTypeId.equals(3)) {
            createEmployeeProfile(user);
        }
        else if (oldUserTypeId.equals(3) && !newUserTypeId.equals(3)) {
            Optional<EmployeeProfile> existingProfile = employeeProfileRepository.findByUserId(user.getId());
            if (existingProfile.isPresent()) {
                employeeProfileRepository.delete(existingProfile.get());
                System.out.println("Deleted EmployeeProfile for user: " + user.getEmail() + " due to role change");
            }
        }
        else if (newUserTypeId.equals(3)) {
            Optional<EmployeeProfile> existingProfile = employeeProfileRepository.findByUserId(user.getId());
            if (existingProfile.isPresent()) {
                EmployeeProfile profile = existingProfile.get();
                profile.setNom(user.getNom());
                profile.setPrenom(user.getPrenom());
                profile.setEmail(user.getEmail());
                profile.setUpdatedAt(LocalDateTime.now());
                employeeProfileRepository.save(profile);
                System.out.println("Updated EmployeeProfile for user: " + user.getEmail());
            } else {
                createEmployeeProfile(user);
            }
        }
    }

    private boolean isLastAdminUser(User user) {
        List<User> adminUsers = userRepository.findAll().stream()
                .filter(u -> u.getUserTypeId().equals(1))
                .collect(Collectors.toList());

        return adminUsers.size() == 1 && adminUsers.get(0).getId().equals(user.getId());
    }

    private String generatePassword() {
        StringBuilder password = new StringBuilder(PASSWORD_LENGTH);
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            password.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return password.toString();
    }

    private void printPasswordInfo(String action, String email, String password, Integer userId) {
        System.out.println("===========================================");
        System.out.println(action + ":");
        System.out.println("Email: " + email);
        System.out.println("Generated Password: " + password);
        System.out.println("User ID: " + userId);
        System.out.println("===========================================");
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setEmail(user.getEmail());
        dto.setUserTypeId(user.getUserTypeId());
        dto.setIsActive(user.getIsActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}