package com.example.templateerp.Service;

import com.example.templateerp.Dtos.Requests.EmployeeProfileDto;
import com.example.templateerp.dao.Entities.EmployeeProfile;

import java.util.List;

public interface IEmployeeProfile {
    EmployeeProfile CompleterProfileRH(Integer UserId, EmployeeProfileDto employeeProfileDto);
    EmployeeProfile CompleterProfileEMP(Integer UserId, EmployeeProfileDto employeeProfileDto);
    EmployeeProfile UpdateProfileEMP(String email, EmployeeProfileDto employeeProfileDto);
    EmployeeProfile UpdateProfileRH(Integer UserId, EmployeeProfileDto employeeProfileDto);
    EmployeeProfile GetProfile(String email);
    List<EmployeeProfile> getAllProfiles();
}
