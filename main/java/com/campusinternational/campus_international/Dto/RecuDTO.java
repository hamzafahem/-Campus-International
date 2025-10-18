package com.campusinternational.campus_international.Dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

import com.campusinternational.campus_international.Enums.MethodePaiement;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.TypeFrais;
import com.campusinternational.campus_international.Enums.TypeRecu;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecuDTO {

    private Long id;

    private String reference;

    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    private String clientNom;
    private String clientCin;

    @NotNull(message = "Le pays est obligatoire")
    private Pays pays;

    @NotNull(message = "Le type de frais est obligatoire")
    private TypeFrais typeFrais;

    private String description;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être positif")
    @DecimalMin(value = "0.01", message = "Le montant minimum est 0.01 DH")
    private Double montant;

    @PositiveOrZero(message = "Le reste doit être positif ou zéro")
    private Double reste;

    @NotNull(message = "La méthode de paiement est obligatoire")
    private MethodePaiement methodePaiement;

    // @NotNull(message = "Le type de reçu est obligatoire")
    private TypeRecu typeRecu;

    private Long consultantId;
    private String consultantNom;

    private LocalDate dateRecu;

    private String notes;

    private String pdfPath;

    private Boolean estRembourse = false;

}
