package com.example.templateerp.Dtos.Requests;

import lombok.Data;
import java.util.List;

@Data
public class UpdateUserPermissionsRequest {
    private List<Integer> additionalPermissionIds;
}

