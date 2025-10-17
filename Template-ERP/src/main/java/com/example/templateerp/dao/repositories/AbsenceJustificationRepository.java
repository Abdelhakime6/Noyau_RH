package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.AbsenceJustification;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.enums.JustificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AbsenceJustificationRepository extends JpaRepository<AbsenceJustification, Integer> {

    List<AbsenceJustification> findByEmployeeOrderBySubmittedAtDesc(User employee);

    List<AbsenceJustification> findByStatusOrderBySubmittedAtDesc(JustificationStatus status);

    Optional<AbsenceJustification> findByEmployeeAndDateAbsence(User employee, LocalDate dateAbsence);

    @Query("SELECT aj FROM AbsenceJustification aj WHERE YEAR(aj.dateAbsence) = :year AND MONTH(aj.dateAbsence) = :month")
    List<AbsenceJustification> findByMonthAndYear(@Param("month") Integer month, @Param("year") Integer year);

    @Query("SELECT aj FROM AbsenceJustification aj WHERE aj.employee.id = :employeeId AND YEAR(aj.dateAbsence) = :year AND MONTH(aj.dateAbsence) = :month")
    List<AbsenceJustification> findByEmployeeAndMonthAndYear(@Param("employeeId") Integer employeeId, @Param("month") Integer month, @Param("year") Integer year);
}

