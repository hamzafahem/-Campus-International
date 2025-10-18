package com.campusinternational.campus_international.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {
    private Long totalClients;
    private Integer recusToday;
    private Double totalMontantMoisCourant;
    private Double totalReste;
    private Double montantAujourdHui;
}