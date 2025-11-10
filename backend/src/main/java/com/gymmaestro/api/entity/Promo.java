package com.gymmaestro.api.entity;


import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "m_promo")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Promo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "promo_code", nullable = false)
    private String promoCode;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "discount", nullable = false)
    private BigDecimal discount;

    @Column(name = "expired_date")
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    private Date expiredDate;

    @Column(name = "created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
