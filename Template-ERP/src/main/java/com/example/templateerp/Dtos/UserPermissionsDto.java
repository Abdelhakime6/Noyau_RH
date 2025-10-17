package com.example.templateerp.Dtos;

import lombok.Data;
import java.util.List;

@Data
public class UserPermissionsDto {
    private Integer userId;
    private String userEmail;
    private String userName;
    private Integer userTypeId;
    private String profileTypeName;
    private List<PermissionDto> profilePermissions;
    private List<PermissionDto> additionalPermissions;
    private List<PermissionDto> availablePermissions;
}

