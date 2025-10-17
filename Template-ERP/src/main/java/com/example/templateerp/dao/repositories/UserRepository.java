package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    boolean existsByEmail(String email);
    List<User> findByIsActiveTrue();
    Optional<User> findByEmail(String email);
    @Query("SELECT u FROM User u " +
            "LEFT JOIN FETCH u.profileType pt " +
            "LEFT JOIN FETCH pt.profilePermissions pp " +
            "LEFT JOIN FETCH pp.permission " +
            "LEFT JOIN FETCH u.additionalPermissions uap " +
            "LEFT JOIN FETCH uap.permission " +
            "WHERE u.email = :email")
    Optional<User> findByEmailWithPermissions(@Param("email") String email);

    @Query("SELECT u FROM User u " +
            "LEFT JOIN FETCH u.profileType pt " +
            "LEFT JOIN FETCH pt.profilePermissions pp " +
            "LEFT JOIN FETCH pp.permission " +
            "LEFT JOIN FETCH u.additionalPermissions uap " +
            "LEFT JOIN FETCH uap.permission " +
            "WHERE u.id = :id")
    Optional<User> findByIdWithPermissions(@Param("id") Integer id);
}
