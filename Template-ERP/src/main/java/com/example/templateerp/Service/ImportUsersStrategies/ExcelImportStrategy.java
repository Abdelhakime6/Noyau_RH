package com.example.templateerp.Service.ImportUsersStrategies;

import com.example.templateerp.Dtos.UserDto;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelImportStrategy implements UserImportStrategy {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmployeeProfileRepository employeeProfileRepository;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
    private static final int PASSWORD_LENGTH = 12;
    private final SecureRandom random = new SecureRandom();

    @Override
    public List<UserDto> importUsers(MultipartFile file) {
        List<UserDto> importedUsers = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                try {
                    UserDto userDto = processRow(row, rowIndex + 1, errors);
                    if (userDto != null) {
                        importedUsers.add(userDto);
                    }
                } catch (Exception e) {
                    errors.add("Row " + (rowIndex + 1) + ": Error processing row - " + e.getMessage());
                }
            }

            workbook.close();

        } catch (Exception e) {
            throw new RuntimeException("Error reading Excel file: " + e.getMessage());
        }

        printImportSummary(importedUsers.size(), errors);
        return importedUsers;
    }

    @Override
    public boolean supports(String fileType) {
        return fileType.toLowerCase().endsWith(".xlsx") || fileType.toLowerCase().endsWith(".xls");
    }

    private UserDto processRow(Row row, int rowNumber, List<String> errors) {
        String nom = getCellValueAsString(row.getCell(0));
        String prenom = getCellValueAsString(row.getCell(1));
        String email = getCellValueAsString(row.getCell(2));
        String roleStr = getCellValueAsString(row.getCell(3));

        if (!validateRequiredFields(nom, prenom, email, roleStr, rowNumber, errors)) {
            return null;
        }

        Integer userTypeId = parseRole(roleStr, rowNumber, errors);
        if (userTypeId == null) return null;

        if (userRepository.existsByEmail(email.trim())) {
            errors.add("Row " + rowNumber + ": User with email " + email + " already exists");
            return null;
        }

        return createUser(nom.trim(), prenom.trim(), email.trim().toLowerCase(), userTypeId);
    }

    private boolean validateRequiredFields(String nom, String prenom, String email, String roleStr, int rowNumber, List<String> errors) {
        if (nom == null || nom.trim().isEmpty() ||
                prenom == null || prenom.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                roleStr == null || roleStr.trim().isEmpty()) {
            errors.add("Row " + rowNumber + ": Missing required fields");
            return false;
        }
        return true;
    }

    private Integer parseRole(String roleStr, int rowNumber, List<String> errors) {
        try {
            Integer userTypeId = Integer.parseInt(roleStr.trim());
            if (userTypeId != 2 && userTypeId != 3) {
                errors.add("Row " + rowNumber + ": Role must be 2 or 3, found: " + roleStr);
                return null;
            }
            return userTypeId;
        } catch (NumberFormatException e) {
            errors.add("Row " + rowNumber + ": Invalid role format: " + roleStr);
            return null;
        }
    }

    private UserDto createUser(String nom, String prenom, String email, Integer userTypeId) {
        String generatedPassword = generatePassword();

        User user = new User();
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(generatedPassword));
        user.setUserTypeId(userTypeId);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        if (savedUser.getUserTypeId() == 3) {
            createEmployeeProfile(savedUser);
        }

        printPasswordInfo("USER IMPORTED", savedUser.getEmail(), generatedPassword, savedUser.getId());

        return convertToDto(savedUser);
    }

    private void createEmployeeProfile(User user) {
        try {
            if (employeeProfileRepository.existsByUser_Id(user.getId())) {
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

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;

        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default: return null;
        }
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

    private void printImportSummary(int successCount, List<String> errors) {
        if (!errors.isEmpty()) {
            System.out.println("===========================================");
            System.out.println("IMPORT ERRORS:");
            errors.forEach(System.out::println);
            System.out.println("===========================================");
        }

        System.out.println("===========================================");
        System.out.println("EXCEL IMPORT SUMMARY:");
        System.out.println("Total users imported: " + successCount);
        System.out.println("Total errors: " + errors.size());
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