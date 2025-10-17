package com.example.templateerp.dao.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "profile_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String type;

    @OneToMany(mappedBy = "profileType", fetch = FetchType.EAGER)
    private List<ProfilePermission> profilePermissions;
}
