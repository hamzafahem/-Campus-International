package com.campusinternational.campus_international.Dto;

import com.campusinternational.campus_international.Enums.Pays;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDTO {

    private Long id;

    @NotBlank(message = "Le nom complet est obligatoire")
    @Size(min = 3, max = 100, message = "Le nom doit contenir entre 3 et 100 caractères")
    private String nomComplet;

    @NotBlank(message = "Le CIN est obligatoire")
    @Pattern(regexp = "^[A-Z]{1,2}\\d{5,6}$", message = "Format CIN invalide (ex: BJ485499)")
    private String cin;

    private String passport;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^(\\+212|0)[567]\\d{8}$", message = "Numéro de téléphone marocain invalide")
    private String telephone;

    @Email(message = "Email invalide")
    private String email;

    private String adresse;

    @NotBlank(message = "La ville est obligatoire")
    private String ville;

    @NotNull(message = "Le pays de destination est obligatoire")
    private Pays paysDestination;

    private Long consultantId;

    // Calculated fields
    private Double totalPaye;
    private Double totalReste;
    private Integer nombreRecus;
}
