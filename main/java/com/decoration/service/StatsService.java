package com.decoration.service;

import com.decoration.dto.StatsOverviewDTO;
import com.decoration.dto.StatsItemDTO;
import java.util.List;
import java.util.Map;

public interface StatsService {
    StatsOverviewDTO getOverview();
    List<StatsItemDTO> getOrderStatsByDate(String startDate, String endDate);
    List<StatsItemDTO> getOrderStatsByMerchant();
    List<StatsItemDTO> getOrderStatsByCategory();
    Map<String, Long> getUserStats();
    Map<String, Long> getMerchantStats();
}
