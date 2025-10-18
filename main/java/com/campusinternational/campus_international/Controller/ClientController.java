package com.campusinternational.campus_international.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.campusinternational.campus_international.Dto.ClientDTO;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Service.ClientService;
import com.campusinternational.campus_international.Service.ConsultantService;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final ConsultantService consultantService;

    /**
     * Liste des clients
     */
    @GetMapping
    public String listClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("pageTitle", "Liste des Clients");
        return "pages/clients/list";
    }

    /**
     * Formulaire de création
     */
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("clientDTO", new ClientDTO());
        model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
        model.addAttribute("paysList", Pays.values());
        model.addAttribute("pageTitle", "Nouveau Client");
        return "pages/clients/create";
    }

    /**
     * Créer un client
     */
    @PostMapping("/create")
    public String createClient(@Valid @ModelAttribute("clientDTO") ClientDTO clientDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
            model.addAttribute("paysList", Pays.values());
            return "pages/clients/create";
        }

        try {
            ClientDTO created = clientService.creerClient(clientDTO);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Client créé avec succès: " + created.getNomComplet());
            return "redirect:/clients/" + created.getId();
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Erreur: " + e.getMessage());
            model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
            model.addAttribute("paysList", Pays.values());
            return "pages/clients/create";
        }
    }

    /**
     * Détails d'un client
     */
    @GetMapping("/{id}")
    public String clientDetails(@PathVariable Long id, Model model) {
        ClientDTO client = clientService.getClientById(id);
        model.addAttribute("client", client);
        model.addAttribute("pageTitle", client.getNomComplet());
        return "pages/clients/detail";
    }

    /**
     * Recherche de clients
     */
    @GetMapping("/search")
    public String searchClients(@RequestParam String keyword, Model model) {
        model.addAttribute("clients", clientService.searchClients(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Résultats de recherche");
        return "pages/clients/list";
    }

    /**
     * Formulaire de modification
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ClientDTO client = clientService.getClientById(id);
        model.addAttribute("clientDTO", client);
        model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
        model.addAttribute("paysList", Pays.values());
        model.addAttribute("pageTitle", "Modifier " + client.getNomComplet());
        return "pages/clients/edit";
    }

    /**
     * Mettre à jour un client
     */
    @PostMapping("/{id}/edit")
    public String updateClient(@PathVariable Long id,
            @Valid @ModelAttribute("clientDTO") ClientDTO clientDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("consultants", consultantService.getAllConsultantsActifs());
            model.addAttribute("paysList", Pays.values());
            return "pages/clients/edit";
        }

        try {
            clientService.updateClient(id, clientDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Client mis à jour avec succès");
            return "redirect:/clients/" + id;
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "pages/clients/edit";
        }
    }

    /**
     * Supprimer un client
     */
    @PostMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.deleteClient(id);
            redirectAttributes.addFlashAttribute("successMessage", "Client supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
        }
        return "redirect:/clients";
    }
}
