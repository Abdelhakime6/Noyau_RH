package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.enums.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, Integer> {

    Optional<EmployeeProfile> findByUser(User user);

    @Query("SELECT ep FROM EmployeeProfile ep WHERE ep.user.id = :userId")
    Optional<EmployeeProfile> findByUserId(@Param("userId") Integer userId);

    @Query("SELECT CASE WHEN COUNT(ep) > 0 " +
            "THEN true " +
            "ELSE false " +
            "END FROM EmployeeProfile ep " +
            "WHERE ep.position.id = :id")
    Boolean existsByPositionId(@Param("id") Integer id);

    Optional<EmployeeProfile> findByUserEmail(String email);
    Optional<EmployeeProfile> findByEmail(String email);
    boolean existsByUser_Id(Integer id);
    List<EmployeeProfile> findByStatus(String status);


    List<EmployeeProfile> findByStatusNot(EmployeeStatus status);

    List<EmployeeProfile> findByStatus(EmployeeStatus status);

    Optional<EmployeeProfile> findByMatricule(String matricule);

    List<EmployeeProfile> findByDepartmentId(Integer departmentId);

    List<EmployeeProfile> findByPositionId(Integer positionId);

    List<EmployeeProfile> findByIsManagerTrue();
}