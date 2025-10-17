package com.example.templateerp.Service.impl;


import com.example.templateerp.Dtos.UserDto;
import com.example.templateerp.Service.ImportUsersStrategies.UserImportStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class UserImportService {

    private final List<UserImportStrategy> importStrategies;

    @Autowired
    public UserImportService(List<UserImportStrategy> importStrategies) {
        this.importStrategies = importStrategies;
    }

    public List<UserDto> importUsers(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new RuntimeException("File name is required");
        }

        UserImportStrategy strategy = importStrategies.stream()
                .filter(s -> s.supports(fileName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Unsupported file type: " + fileName));

        return strategy.importUsers(file);
    }

    public List<String> getSupportedFileTypes() {
        return List.of(".xlsx", ".xls");
    }
}