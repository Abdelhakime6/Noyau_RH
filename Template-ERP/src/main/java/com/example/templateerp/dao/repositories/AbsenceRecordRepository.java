package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.AbsenceRecord;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.enums.AbsenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AbsenceRecordRepository extends JpaRepository<AbsenceRecord, Integer> {

    List<AbsenceRecord> findByEmployeeOrderByAbsenceDateDesc(User employee);

    List<AbsenceRecord> findByEmployeeAndAbsenceType(User employee, AbsenceType absenceType);

    Optional<AbsenceRecord> findByEmployeeAndAbsenceDate(User employee, LocalDate absenceDate);

    @Query("SELECT ar FROM AbsenceRecord ar WHERE ar.employee.id = :employeeId AND YEAR(ar.absenceDate) = :year AND MONTH(ar.absenceDate) = :month")
    List<AbsenceRecord> findByEmployeeAndMonthAndYear(@Param("employeeId") Integer employeeId, @Param("month") Integer month, @Param("year") Integer year);

    @Query("SELECT COUNT(ar) FROM AbsenceRecord ar WHERE ar.employee.id = :employeeId AND ar.absenceType = :type AND YEAR(ar.absenceDate) = :year AND MONTH(ar.absenceDate) = :month")
    Long countByEmployeeAndTypeAndMonthAndYear(@Param("employeeId") Integer employeeId, @Param("type") AbsenceType type, @Param("month") Integer month, @Param("year") Integer year);

    List<AbsenceRecord> findByCreatedBySystemTrue();
}