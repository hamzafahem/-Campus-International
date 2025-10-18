package com.campusinternational.campus_international.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import com.campusinternational.campus_international.Enums.MethodePaiement;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.TypeFrais;
import com.campusinternational.campus_international.Enums.TypeRecu;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "recus")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference; // ES0832/2025, F148/2025, etc.

    @Column(nullable = false)
    private LocalDate dateRecu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pays pays;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeFrais typeFrais;

    @Column(nullable = false)
    private String description; // "Frais de pré-inscription au Centre de langue..."

    @Column(nullable = false)
    private Double montant;

    @Column(nullable = false)
    private Double reste;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MethodePaiement methodePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeRecu typeRecu; // SUR_PLACE, A_DISTANCE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultant_id")
    private Consultant consultant;

    private String pdfPath; // Chemin du PDF généré

    @Column(columnDefinition = "TEXT")
    private String notes;

    private Boolean estRembourse = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Helper method
    public String getFormattedMontant() {
        return String.format("%.2f DH", montant);
    }

    public String getFormattedReste() {
        return String.format("%.2f DH", reste);
    }
}
