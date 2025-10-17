package com.example.templateerp.dao.Entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conversation")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        private boolean isGroup;

        private String nom;

        @ManyToMany(fetch = FetchType.LAZY)
        @JoinTable(
                name = "conversation_participants",
                joinColumns = @JoinColumn(name = "conversation_id"),
                inverseJoinColumns = @JoinColumn(name = "user_id")
        )
        @JsonIgnore
        private List<User> participants = new ArrayList<>();
}