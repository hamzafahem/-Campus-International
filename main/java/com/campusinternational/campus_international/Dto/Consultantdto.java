//package com.campusinternational.campus_international.Dto;
package com.campusinternational.campus_international.Dto;

import com.campusinternational.campus_international.Enums.StatutConsultant;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consultantdto {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @Email(message = "Email invalide")
    private String email;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^(\\+212|0)[567]\\d{8}$")
    private String telephone;

    private String matricule;

    private StatutConsultant statut;

    // Stats
    private Integer nombreClients;
    private Double totalRecus;

    // Champ nomComplet calculé automatiquement
    public String getNomComplet() {
        return nom + " " + prenom;
    }
}
