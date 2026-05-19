package com.decoration.controller;

import com.decoration.common.Result;
import com.decoration.service.AIRecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai-recommend")
public class AIRecommendController {

    @Autowired
    private AIRecommendService aiRecommendService;

    @GetMapping("/merchants")
    public Result<Map<String, Object>> getAIMerchantRecommendations(
            @RequestParam(required = false) Double budgetMin,
            @RequestParam(required = false) Double budgetMax,
            @RequestParam(required = false) Long categoryId) {
        
        if (budgetMin == null || budgetMax == null) {
            return Result.error("请输入预算范围");
        }
        
        Map<String, Object> result = aiRecommendService.getAIRecommendations(budgetMin, budgetMax, categoryId);
        return Result.success(result);
    }
}