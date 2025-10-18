package com.campusinternational.campus_international.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.campusinternational.campus_international.Dto.Consultantdto;
import com.campusinternational.campus_international.Service.ConsultantService;

@Controller
@RequestMapping("/consultants")
@RequiredArgsConstructor
public class ConsultantController {

    private final ConsultantService consultantService;

    /**
     * Liste des consultants
     */
    @GetMapping
    public String listConsultants(Model model) {
        model.addAttribute("consultants", consultantService.getAllConsultants());
        model.addAttribute("pageTitle", "Liste des Consultants");
        return "pages/consultants/list";
    }

    /**
     * Formulaire de création
     */
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("consultantDTO", new Consultantdto());
        model.addAttribute("pageTitle", "Nouveau Consultant");
        return "pages/consultants/create";
    }

    /**
     * Créer un consultant
     */
    @PostMapping("/create")
    public String createConsultant(@Valid @ModelAttribute("consultantDTO") Consultantdto consultantDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (result.hasErrors()) {
            return "pages/consultants/create";
        }

        try {
            Consultantdto created = consultantService.creerConsultant(consultantDTO);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Consultant créé avec succès: " + created.getNomComplet());
            return "redirect:/consultants";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "pages/consultants/create";
        }
    }

    /**
     * Détails d'un consultant
     */
    @GetMapping("/{id}")
    public String consultantDetails(@PathVariable Long id, Model model) {
        Consultantdto consultant = consultantService.getConsultantById(id);
        model.addAttribute("consultant", consultant);
        model.addAttribute("pageTitle", consultant.getNomComplet());
        return "pages/consultants/detail";
    }
}
