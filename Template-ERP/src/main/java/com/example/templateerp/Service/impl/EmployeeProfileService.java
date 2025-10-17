package com.example.templateerp.Service.impl;

import com.example.templateerp.Dtos.Requests.EmployeeProfileDto;
import com.example.templateerp.Service.IEmployeeProfile;
import com.example.templateerp.dao.Entities.Department;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.Entities.Position;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeProfileService implements IEmployeeProfile {

    @Autowired
    private EmployeeProfileRepository employeeProfileRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DepartementService departementService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private LogService logService;

    public EmployeeProfile CompleterProfileRH(Integer userId, EmployeeProfileDto employeeProfileDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        EmployeeProfile profile = employeeProfileRepository.findByUserId(userId)
                .orElse(new EmployeeProfile());

        profile.setUser(user);
        profile.setTel(employeeProfileDto.getTel());
        profile.setAddress(employeeProfileDto.getAddress());
        profile.setBirthDate(employeeProfileDto.getBirthDate());
        profile.setNationalId(employeeProfileDto.getNationalId());
        profile.setIsManager(employeeProfileDto.getIsManager());
        profile.setEmergencyContactPhone(employeeProfileDto.getEmergencyContactPhone());
        profile.setDateRec(employeeProfileDto.getDateRec());
        Department department = departementService.getDepartmentByName(employeeProfileDto.getDepartment());
        profile.setDepartment(department);
        if (employeeProfileDto.getPosition() != null) {
            Position position = positionService.getPositionByTitre(employeeProfileDto.getPosition());
            profile.setPosition(position);
        }
        profile.setDateEmbauche(employeeProfileDto.getDateEmbauche());
        profile.setManager(employeeProfileDto.getManager());
        profile.setSalaireBase(employeeProfileDto.getSalaireBase());
        profile.setStatus(employeeProfileDto.getStatus());
        profile.setCompetences(employeeProfileDto.getCompetences());
        profile.setCreatedAt(profile.getCreatedAt() == null ? LocalDateTime.now() : profile.getCreatedAt());
        profile.setSituationFamiliale(employeeProfileDto.getSituationFamiliale());
        profile.setNombrePersonnesCharge(employeeProfileDto.getNombrePersonnesCharge());
        profile.setNumeroSecuriteSociale(employeeProfileDto.getNumeroSecuriteSociale());
        profile.setUpdatedAt(LocalDateTime.now());

        if (profile.getMatricule() == null || profile.getMatricule().isEmpty()) {
            profile.setMatricule(generateMatricule(userId));
        }
        logService.log("EMPLOYEE_PROFILE_COMPLETED_BY_HR",
                "User ID: " + userId +
                        ", Employee: " + profile.getId() +
                        ", Department: " + (profile.getDepartment() != null ? profile.getDepartment().getNom() : "N/A") +
                        ", Position: " + (profile.getPosition() != null ? profile.getPosition().getTitre() : "N/A"));
        return employeeProfileRepository.save(profile);
    }

    @Override
    public EmployeeProfile CompleterProfileEMP(Integer userId, EmployeeProfileDto employeeProfileDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        EmployeeProfile profile = employeeProfileRepository.findByUserId(userId)
                .orElse(new EmployeeProfile());

        if (profile.getUser() == null) {
            profile.setUser(user);
        }

        profile.setTel(employeeProfileDto.getTel());
        profile.setAddress(employeeProfileDto.getAddress());
        profile.setBirthDate(employeeProfileDto.getBirthDate());
        profile.setNationalId(employeeProfileDto.getNationalId());
        profile.setEmergencyContactPhone(employeeProfileDto.getEmergencyContactPhone());
        profile.setUpdatedAt(LocalDateTime.now());
        profile.setSituationFamiliale(employeeProfileDto.getSituationFamiliale());
        profile.setNombrePersonnesCharge(employeeProfileDto.getNombrePersonnesCharge());
        profile.setNumeroSecuriteSociale(employeeProfileDto.getNumeroSecuriteSociale());

        if (profile.getMatricule() == null || profile.getMatricule().isEmpty()) {
            profile.setMatricule(generateMatricule(userId));
        }
        logService.log("EMPLOYEE_PROFILE_COMPLETED_BY_EMPLOYEE",
                "User ID: " + userId + ", Profile ID: " + profile.getId());
        return employeeProfileRepository.save(profile);
    }

    public EmployeeProfile UpdateProfileRH(Integer userId, EmployeeProfileDto employeeProfileDto) {
        EmployeeProfile profile = employeeProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        profile.setTel(employeeProfileDto.getTel());
        profile.setAddress(employeeProfileDto.getAddress());
        profile.setBirthDate(employeeProfileDto.getBirthDate());
        profile.setNationalId(employeeProfileDto.getNationalId());
        profile.setIsManager(employeeProfileDto.getIsManager());
        profile.setEmergencyContactPhone(employeeProfileDto.getEmergencyContactPhone());
        profile.setDateRec(employeeProfileDto.getDateRec());
        Department department = departementService.getDepartmentByName(employeeProfileDto.getDepartment());
        profile.setDepartment(department);
        if (employeeProfileDto.getPosition() != null) {
            Position position = positionService.getPositionByTitre(employeeProfileDto.getPosition());
            profile.setPosition(position);
        }
        profile.setManager(employeeProfileDto.getManager());
        profile.setDateEmbauche(employeeProfileDto.getDateEmbauche());

        if (employeeProfileDto.getMatricule() != null && !employeeProfileDto.getMatricule().isEmpty()) {
            profile.setMatricule(employeeProfileDto.getMatricule());
        } else if (profile.getMatricule() == null || profile.getMatricule().isEmpty()) {
            profile.setMatricule(generateMatricule(userId));
        }

        profile.setSalaireBase(employeeProfileDto.getSalaireBase());
        profile.setStatus(employeeProfileDto.getStatus());
        profile.setCompetences(employeeProfileDto.getCompetences());
        profile.setCreatedAt(profile.getCreatedAt() == null ? LocalDateTime.now() : profile.getCreatedAt());
        profile.setSituationFamiliale(employeeProfileDto.getSituationFamiliale());
        profile.setNombrePersonnesCharge(employeeProfileDto.getNombrePersonnesCharge());
        profile.setNumeroSecuriteSociale(employeeProfileDto.getNumeroSecuriteSociale());
        profile.setUpdatedAt(LocalDateTime.now());
        logService.log("EMPLOYEE_PROFILE_UPDATED_BY_HR",
                "User ID: " + userId +
                        ", Profile ID: " + profile.getId() +
                        ", Department: " + (profile.getDepartment() != null ? profile.getDepartment().getNom() : "N/A"));
        return employeeProfileRepository.save(profile);
    }

    public EmployeeProfile UpdateProfileEMP(String email, EmployeeProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        EmployeeProfile profile = employeeProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        profile.setTel(dto.getTel());
        profile.setAddress(dto.getAddress());
        profile.setEmergencyContactPhone(dto.getEmergencyContactPhone());
        profile.setSituationFamiliale(dto.getSituationFamiliale());
        profile.setNombrePersonnesCharge(dto.getNombrePersonnesCharge());
        profile.setNumeroSecuriteSociale(dto.getNumeroSecuriteSociale());
        profile.setUpdatedAt(LocalDateTime.now());

        // Employees cannot modify matricule, but ensure it exists
        if (profile.getMatricule() == null || profile.getMatricule().isEmpty()) {
            profile.setMatricule(generateMatricule(user.getId()));
        }

        return employeeProfileRepository.save(profile);
    }

    @Override
    public EmployeeProfile GetProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur Introuvable"));

        return employeeProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Profile introuvable"));
    }

    public List<EmployeeProfile> getAllManagers() {
        return employeeProfileRepository.findByIsManagerTrue();
    }

    @Override
    public List<EmployeeProfile> getAllProfiles() {
        return employeeProfileRepository.findAll();
    }

    public EmployeeProfile getProfileById(Integer id) {
        return employeeProfileRepository.findById(id).orElseThrow(
                ()-> new RuntimeException("profile introuvable")
        );
    }

    private String generateMatricule(Integer userId) {
        return "EMP-" + LocalDate.now().getYear() + "-" + String.format("%04d", userId);
    }
}