package com.decoration.controller;

import com.decoration.common.Result;
import com.decoration.dto.StatsItemDTO;
import com.decoration.dto.StatsOverviewDTO;
import com.decoration.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/overview")
    public Result<StatsOverviewDTO> getOverview() {
        StatsOverviewDTO stats = statsService.getOverview();
        return Result.success(stats);
    }

    @GetMapping("/order")
    public Result<List<StatsItemDTO>> getOrderStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        List<StatsItemDTO> stats = statsService.getOrderStatsByDate(startDate, endDate);
        return Result.success(stats);
    }

    @GetMapping("/order/merchant")
    public Result<List<StatsItemDTO>> getOrderStatsByMerchant() {
        List<StatsItemDTO> stats = statsService.getOrderStatsByMerchant();
        return Result.success(stats);
    }

    @GetMapping("/order/category")
    public Result<List<StatsItemDTO>> getOrderStatsByCategory() {
        List<StatsItemDTO> stats = statsService.getOrderStatsByCategory();
        return Result.success(stats);
    }

    @GetMapping("/user")
    public Result<Map<String, Long>> getUserStats() {
        Map<String, Long> stats = statsService.getUserStats();
        return Result.success(stats);
    }

    @GetMapping("/merchant")
    public Result<Map<String, Long>> getMerchantStats() {
        Map<String, Long> stats = statsService.getMerchantStats();
        return Result.success(stats);
    }
}
