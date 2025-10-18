package com.campusinternational.campus_international.Service;

import org.springframework.stereotype.Service;

import com.campusinternational.campus_international.Dto.*;
import com.campusinternational.campus_international.Repository.ClientRepository;
import com.campusinternational.campus_international.Repository.PaiementRepository;
import com.campusinternational.campus_international.Repository.RecuRepository;

import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ClientRepository clientRepository;
    private final RecuRepository recuRepository;
    private final PaiementRepository paiementRepository;

    /**
     * Récupérer les statistiques du dashboard
     */
    public DashboardStatsDTO getStats() {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);

        return DashboardStatsDTO.builder()
                .totalClients(clientRepository.count())
                .recusToday(recuRepository.findByToday(today).size())
                .totalMontantMoisCourant(recuRepository.sumMontantBetweenDates(startOfMonth, today))
                .totalReste(recuRepository.sumTotalReste())
                .montantAujourdHui(paiementRepository.sumMontantToday())
                .build();
    }
}
