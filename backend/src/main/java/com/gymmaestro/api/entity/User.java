package com.gymmaestro.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "m_user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "id_role")
    private Role role;

    private String name;
    private String email;
    private String password;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    private String address;

    @Column(name = "image_url")
    private String imageUrl;
}
