package com.example.templateerp.Service.ImportUsersStrategies;

import com.example.templateerp.Dtos.UserDto;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface UserImportStrategy {
    List<UserDto> importUsers(MultipartFile file);
    boolean supports(String fileType);
}