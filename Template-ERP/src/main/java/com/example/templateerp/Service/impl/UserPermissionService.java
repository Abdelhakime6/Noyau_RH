package com.example.templateerp.Service.impl;

import com.example.templateerp.Dtos.*;
import com.example.templateerp.Dtos.Requests.UpdateUserPermissionsRequest;
import com.example.templateerp.dao.Entities.*;
import com.example.templateerp.dao.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserPermissionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private ProfileTypeRepository profileTypeRepository;

    @Autowired
    private UserAdditionalPermissionRepository userAdditionalPermissionRepository;
    @Autowired
    private LogService logService;

    public UserPermissionsDto getUserPermissions(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProfileType profileType = profileTypeRepository.findById(user.getUserTypeId())
                .orElseThrow(() -> new RuntimeException("Profile type not found"));

        List<PermissionDto> profilePermissions = profileType.getProfilePermissions().stream()
                .map(pp -> convertToPermissionDto(pp.getPermission()))
                .collect(Collectors.toList());

        List<PermissionDto> additionalPermissions = userAdditionalPermissionRepository
                .findByUserId(userId).stream()
                .map(uap -> convertToPermissionDto(uap.getPermission()))
                .collect(Collectors.toList());

        List<Integer> existingPermissionIds = profilePermissions.stream()
                .map(PermissionDto::getId)
                .collect(Collectors.toList());
        existingPermissionIds.addAll(additionalPermissions.stream()
                .map(PermissionDto::getId)
                .collect(Collectors.toList()));

        List<PermissionDto> availablePermissions = permissionRepository.findAll().stream()
                .filter(p -> !existingPermissionIds.contains(p.getId()))
                .map(this::convertToPermissionDto)
                .collect(Collectors.toList());

        UserPermissionsDto dto = new UserPermissionsDto();
        dto.setUserId(user.getId());
        dto.setUserEmail(user.getEmail());
        dto.setUserName(user.getPrenom() + " " + user.getNom());
        dto.setUserTypeId(user.getUserTypeId());
        dto.setProfileTypeName(profileType.getType());
        dto.setProfilePermissions(profilePermissions);
        dto.setAdditionalPermissions(additionalPermissions);
        dto.setAvailablePermissions(availablePermissions);

        return dto;
    }

    @Transactional
    public UserPermissionsDto updateUserAdditionalPermissions(Integer userId, UpdateUserPermissionsRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userAdditionalPermissionRepository.deleteByUserId(userId);

        if (request.getAdditionalPermissionIds() != null) {
            for (Integer permissionId : request.getAdditionalPermissionIds()) {
                Permission permission = permissionRepository.findById(permissionId)
                        .orElseThrow(() -> new RuntimeException("Permission not found: " + permissionId));

                UserAdditionalPermission uap = new UserAdditionalPermission();
                uap.setUser(user);
                uap.setPermission(permission);
                userAdditionalPermissionRepository.save(uap);
            }
        }
        logService.log("USER_PERMISSIONS_UPDATED",
                "User ID: " + userId +
                        ", Additional permissions count: " +
                        (request.getAdditionalPermissionIds() != null ? request.getAdditionalPermissionIds().size() : 0));
        return getUserPermissions(userId);
    }

    public List<PermissionDto> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(this::convertToPermissionDto)
                .collect(Collectors.toList());
    }

    private PermissionDto convertToPermissionDto(Permission permission) {
        PermissionDto dto = new PermissionDto();
        dto.setId(permission.getId());
        dto.setAction(permission.getAction());
        return dto;
    }


}