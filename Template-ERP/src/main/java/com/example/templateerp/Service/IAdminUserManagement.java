package com.example.templateerp.Service;

import com.example.templateerp.Dtos.Requests.CreateUserRequest;
import com.example.templateerp.Dtos.Requests.UpdateUserRequest;
import com.example.templateerp.Dtos.UserDto;

import java.util.List;

public interface IAdminUserManagement {
    List<UserDto> getAllUsers();
    UserDto getUserById(Integer id);
    UserDto createUser(CreateUserRequest request);
    UserDto updateUser(Integer id, UpdateUserRequest request);
    void deleteUser(Integer id);
    UserDto toggleUserStatus(Integer id);
    String resetUserPassword(Integer id);
}
