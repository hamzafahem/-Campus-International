package com.campusinternational.campus_international.Controller;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.campusinternational.campus_international.Dto.DashboardStatsDTO;
import com.campusinternational.campus_international.Service.DashboardService;
import com.campusinternational.campus_international.Service.RecuService;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final RecuService recuService;

    /**
     * Page d'accueil - Dashboard
     */
    @GetMapping
    public String dashboard(Model model) {
        DashboardStatsDTO stats = dashboardService.getStats();

        model.addAttribute("totalClients", stats.getTotalClients());
        model.addAttribute("recusToday", stats.getRecusToday());
        model.addAttribute("totalMontant", stats.getTotalMontantMoisCourant());
        model.addAttribute("totalReste", stats.getTotalReste());
        model.addAttribute("recentRecus", recuService.getRecentRecus());
        model.addAttribute("pageTitle", "Dashboard");

        return "pages/dashboard";
    }
}
