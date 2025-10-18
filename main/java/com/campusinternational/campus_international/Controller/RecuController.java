package com.campusinternational.campus_international.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.campusinternational.campus_international.Dto.RecuDTO;
import com.campusinternational.campus_international.Enums.MethodePaiement;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.TypeFrais;
import com.campusinternational.campus_international.Service.ClientService;
import com.campusinternational.campus_international.Service.ConsultantService;
import com.campusinternational.campus_international.Service.PdfGeneratorService;
import com.campusinternational.campus_international.Service.RecuService;

import java.io.File;

@Controller
@RequestMapping("/recus")
@RequiredArgsConstructor
@Slf4j
public class RecuController {

    private final RecuService recuService;
    private final ClientService clientService;
    private final ConsultantService consultantService;
    private final PdfGeneratorService pdfGeneratorService;

    /**
     * Liste des reçus
     */
    @GetMapping
    public String listRecus(Model model) {
        model.addAttribute("recus", recuService.getAllRecus());
        model.addAttribute("pageTitle", "Liste des Reçus");
        return "pages/recus/list";
    }

    /**
     * Formulaire de création
     */
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("recuDTO", new RecuDTO());
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
        model.addAttribute("paysList", Pays.values());
        model.addAttribute("typeFraisList", TypeFrais.values());
        model.addAttribute("methodePaiementList", MethodePaiement.values());
        model.addAttribute("pageTitle", "Nouveau Reçu");
        return "pages/recus/create";
    }

    /**
     * Créer un reçu
     */
    @PostMapping("/create")
    public String createRecu(@Valid @ModelAttribute("recuDTO") RecuDTO recuDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        // LOG 1: Voir les données reçues
        log.info("=== DONNÉES REÇUES ===");
        log.info("Client ID: {}", recuDTO.getClientId());
        log.info("Pays: {}", recuDTO.getPays());
        log.info("Type Frais: {}", recuDTO.getTypeFrais());
        log.info("Montant: {}", recuDTO.getMontant());
        log.info("Reste: {}", recuDTO.getReste());
        log.info("Méthode Paiement: {}", recuDTO.getMethodePaiement());
        log.info("Consultant ID: {}", recuDTO.getConsultantId());

        // LOG 2: Voir les erreurs
        if (result.hasErrors()) {
            log.error("=== ERREURS DE VALIDATION ===");
            result.getAllErrors().forEach(error -> {
                log.error("Erreur: {}", error.getDefaultMessage());
            });

            model.addAttribute("errorMessage", "Veuillez corriger les erreurs dans le formulaire");
            model.addAttribute("clients", clientService.getAllClients());
            model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
            model.addAttribute("paysList", Pays.values());
            model.addAttribute("typeFraisList", TypeFrais.values());
            model.addAttribute("methodePaiementList", MethodePaiement.values());
            return "pages/recus/create";
        }

        try {
            log.info("=== TENTATIVE DE CRÉATION DU REÇU ===");
            RecuDTO created = recuService.creerRecu(recuDTO);
            log.info("=== SUCCÈS! Reçu créé avec référence: {} ===", created.getReference());

            redirectAttributes.addFlashAttribute("successMessage",
                    "Reçu créé avec succès: " + created.getReference());
            return "redirect:/recus/" + created.getId() + "/preview";
        } catch (Exception e) {
            log.error("=== ERREUR LORS DE LA CRÉATION DU REÇU ===", e);

            model.addAttribute("errorMessage", "Erreur lors de la création du reçu: " + e.getMessage());
            model.addAttribute("clients", clientService.getAllClients());
            model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
            model.addAttribute("paysList", Pays.values());
            model.addAttribute("typeFraisList", TypeFrais.values());
            model.addAttribute("methodePaiementList", MethodePaiement.values());
            return "pages/recus/create";
        }
    }

    /**
     * Preview d'un reçu
     */
    @GetMapping("/{id}/preview")
    public String previewRecu(@PathVariable Long id, Model model) {
        try {
            RecuDTO recu = recuService.getRecuById(id);
            model.addAttribute("recu", recu);
            model.addAttribute("pageTitle", "Reçu " + recu.getReference());
            return "pages/recus/preview";
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du reçu", e);
            model.addAttribute("errorMessage", "Reçu non trouvé");
            return "redirect:/recus";
        }
    }

    /**
     * Télécharger le PDF d'un reçu
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<FileSystemResource> downloadPdf(@PathVariable Long id) {
        try {
            RecuDTO recu = recuService.getRecuById(id);
            File pdfFile = pdfGeneratorService.getPdfFile(recu.getPdfPath());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("inline", "recu_" + recu.getReference().replace("/", "_") + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(new FileSystemResource(pdfFile));
        } catch (Exception e) {
            log.error("Erreur lors du téléchargement du PDF", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reçus avec reste à payer
     */
    @GetMapping("/avec-reste")
    public String recusAvecReste(Model model) {
        model.addAttribute("recus", recuService.getRecusAvecReste());
        model.addAttribute("pageTitle", "Reçus avec Reste à Payer");
        return "pages/recus/list";
    }

    /**
     * Marquer comme remboursé
     */
    @PostMapping("/{id}/rembourser")
    public String marquerRembourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            recuService.marquerCommeRembourse(id);
            redirectAttributes.addFlashAttribute("successMessage", "Reçu marqué comme remboursé");
        } catch (Exception e) {
            log.error("Erreur lors du marquage du reçu comme remboursé", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
        }
        return "redirect:/recus/" + id + "/preview";
    }
}