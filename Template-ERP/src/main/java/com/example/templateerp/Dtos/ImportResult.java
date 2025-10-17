package com.example.templateerp.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ImportResult {
    private List<UserDto> importedUsers;
    private List<String> errors;
    private int successCount;
    private int errorCount;

    public ImportResult(List<UserDto> importedUsers, List<String> errors) {
        this.importedUsers = importedUsers;
        this.errors = errors;
        this.successCount = importedUsers.size();
        this.errorCount = errors.size();
    }

}