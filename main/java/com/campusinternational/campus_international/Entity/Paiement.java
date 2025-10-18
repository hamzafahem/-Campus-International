package com.campusinternational.campus_international.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import com.campusinternational.campus_international.Enums.MethodePaiement;

import java.time.LocalDateTime;

@Entity
@Table(name = "paiements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recu_id", nullable = false)
    private Recu recu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false)
    private Double montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MethodePaiement methodePaiement;

    private String numeroCheque;
    private String numeroVirement;

    @Column(columnDefinition = "TEXT")
    private String remarques;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime datePaiement;
}
