package com.gymmaestro.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "t_transaction_detail")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_transaksi")
    private Transaction transaction;

    @ManyToOne
    @JoinColumn(name = "id_session")
    private Session session;

    @Column(name = "description")
    private String description;

    @Column(name = "sub_total")
    private BigDecimal subTotal;

    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
}

