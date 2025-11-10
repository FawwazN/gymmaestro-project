package com.gymmaestro.api.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "m_role")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String role;
}
