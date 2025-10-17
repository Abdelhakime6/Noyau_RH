package com.example.templateerp.Dtos;

import lombok.Data;

@Data
public class PermissionDto {
    private Integer id;
    private String action;
    private String description;
}