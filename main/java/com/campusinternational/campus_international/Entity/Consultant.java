package com.campusinternational.campus_international.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

import com.campusinternational.campus_international.Enums.StatutConsultant;

@Entity
@Table(name = "consultants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consultant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    // @Column(unique = true)
    private String email;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = false)
    private String matricule; // CONS001, CONS002, etc.

    @Enumerated(EnumType.STRING)
    private StatutConsultant statut = StatutConsultant.ACTIF;

    @OneToMany(mappedBy = "consultant", fetch = FetchType.LAZY)
    private List<Client> clients = new ArrayList<>();

    @OneToMany(mappedBy = "consultant", fetch = FetchType.LAZY)
    private List<Recu> recus = new ArrayList<>();

    // Helper
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Integer getNombreClients() {
        return clients.size();
    }

    public Double getTotalRecus() {
        return recus.stream()
                .mapToDouble(Recu::getMontant)
                .sum();
    }
}
