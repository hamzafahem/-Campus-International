package com.campusinternational.campus_international.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.StatutClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(nullable = false)
    private String nomComplet;

    // @Column(nullable = false, unique = true)
    private String cin;

    private String passport;

    // @Column(nullable = false)
    private String telephone;

    private String email;

    private String adresse;

    // @Column(nullable = false)
    private String ville;

    @Enumerated(EnumType.STRING)
    // @Column(nullable = false)
    private Pays paysDestination;

    @Enumerated(EnumType.STRING)
    // @Column(nullable = false)
    private StatutClient statut = StatutClient.ACTIF;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Recu> recus = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultant_id")
    private Consultant consultant;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Custom Methods
    public Double getTotalPaye() {
        return recus.stream()
                .mapToDouble(Recu::getMontant)
                .sum();
    }

    public Double getTotalReste() {
        return recus.stream()
                .mapToDouble(Recu::getReste)
                .sum();
    }
}
