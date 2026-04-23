package com.decoration.controller;

import com.decoration.common.Result;
import com.decoration.dto.MerchantDTO;
import com.decoration.dto.CategoryDTO;
import com.decoration.service.MerchantService;
import com.decoration.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/merchants")
    public Result<Map<String, Object>> recommendMerchants(
            @RequestParam(required = false) Double budgetMin,
            @RequestParam(required = false) Double budgetMax,
            @RequestParam(required = false) Long categoryId) {
        
        List<MerchantDTO> allMerchants = merchantService.getAllActiveMerchants();
        
        List<MerchantDTO> recommended = new ArrayList<>();
        List<MerchantDTO> alternative = new ArrayList<>();
        
        for (MerchantDTO merchant : allMerchants) {
            double score = calculateMatchScore(merchant, budgetMin, budgetMax, categoryId);
            merchant.setMatchScore(score);
            
            if (score >= 80) {
                recommended.add(merchant);
            } else if (score >= 50) {
                alternative.add(merchant);
            }
        }
        
        recommended.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        alternative.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        
        Map<String, Object> result = new HashMap<>();
        result.put("recommended", recommended);
        result.put("alternative", alternative);
        
        Map<String, Object> budgetMap = new HashMap<>();
        budgetMap.put("min", budgetMin);
        budgetMap.put("max", budgetMax);
        result.put("budget", budgetMap);
        
        return Result.success(result);
    }

    @GetMapping("/categories")
    public Result<List<CategoryDTO>> recommendCategories(
            @RequestParam(required = false) Double budgetMin,
            @RequestParam(required = false) Double budgetMax) {
        
        List<CategoryDTO> categories = categoryService.getAllCategories();
        List<CategoryDTO> recommended = new ArrayList<>();
        
        for (CategoryDTO category : categories) {
            int score = calculateCategoryScore(category, budgetMin, budgetMax);
            category.setMatchScore(score);
            if (score > 0) {
                recommended.add(category);
            }
        }
        
        recommended.sort((a, b) -> Integer.compare(b.getMatchScore(), a.getMatchScore()));
        
        return Result.success(recommended);
    }

    @GetMapping("/combinations")
    public Result<List<Map<String, Object>>> recommendCombinations(
            @RequestParam Double budgetMin,
            @RequestParam Double budgetMax) {
        
        List<MerchantDTO> merchants = merchantService.getAllActiveMerchants();
        List<CategoryDTO> categories = categoryService.getAllCategories();
        
        List<Map<String, Object>> combinations = new ArrayList<>();
        
        for (MerchantDTO merchant : merchants) {
            for (CategoryDTO category : categories) {
                double estimatedPrice = estimatePrice(category, merchant);
                
                if (estimatedPrice >= budgetMin * 0.7 && estimatedPrice <= budgetMax * 1.3) {
                    Map<String, Object> combo = new HashMap<>();
                    combo.put("merchant", merchant);
                    combo.put("category", category);
                    combo.put("estimatedPrice", estimatedPrice);
                    combo.put("matchScore", calculateComboScore(estimatedPrice, budgetMin, budgetMax, merchant));
                    combinations.add(combo);
                }
            }
        }
        
        combinations.sort((a, b) -> Double.compare((Double) b.get("matchScore"), (Double) a.get("matchScore")));
        
        int maxResults = Math.min(10, combinations.size());
        return Result.success(combinations.subList(0, maxResults));
    }

    private double calculateMatchScore(MerchantDTO merchant, Double budgetMin, Double budgetMax, Long categoryId) {
        double score = 60;
        
        if (merchant.getRating() != null) {
            score += merchant.getRating() * 8;
        }
        
        if (merchant.getOrderCount() != null && merchant.getOrderCount() > 0) {
            score += Math.min(20, merchant.getOrderCount() / 2);
        }
        
        if (merchant.getYears() != null && merchant.getYears() > 0) {
            score += Math.min(10, merchant.getYears() * 2);
        }
        
        return Math.min(100, score);
    }

    private int calculateCategoryScore(CategoryDTO category, Double budgetMin, Double budgetMax) {
        if (budgetMin == null || budgetMax == null) {
            return 50;
        }
        
        int score = 50;
        
        if (category.getCategoryType() == 1) {
            if (budgetMax > 20) {
                score += 30;
            } else if (budgetMax > 10) {
                score += 20;
            }
        }
        
        return score;
    }

    private double estimatePrice(CategoryDTO category, MerchantDTO merchant) {
        if (merchant.getAvgPrice() != null && merchant.getAvgPrice() > 0) {
            return merchant.getAvgPrice();
        }
        
        double basePrice = 500;
        
        if (category.getCategoryType() == 1) {
            String name = category.getCategoryName();
            if ("全包".equals(name)) {
                basePrice = 1500;
            } else if ("半包".equals(name)) {
                basePrice = 1000;
            } else if ("清包".equals(name)) {
                basePrice = 600;
            } else {
                basePrice = 800;
            }
        }
        
        if (merchant.getYears() != null && merchant.getYears() > 5) {
            basePrice *= 1.2;
        }
        
        return basePrice;
    }

    private double calculateComboScore(double estimatedPrice, Double budgetMin, Double budgetMax, MerchantDTO merchant) {
        double priceScore = 100 - Math.abs(estimatedPrice - (budgetMin + budgetMax) / 2) / ((budgetMax - budgetMin) / 2 + 1) * 100;
        priceScore = Math.max(0, priceScore);
        
        double merchantScore = 0;
        if (merchant.getRating() != null) {
            merchantScore = merchant.getRating() * 20;
        }
        
        return priceScore * 0.6 + merchantScore * 0.4;
    }
}
