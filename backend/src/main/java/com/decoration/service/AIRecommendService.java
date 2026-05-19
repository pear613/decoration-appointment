package com.decoration.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.decoration.config.AiConfig;
import com.decoration.dto.CategoryDTO;
import com.decoration.dto.MerchantDTO;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import java.util.concurrent.TimeUnit;

@Service
public class AIRecommendService {

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private CategoryService categoryService;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build();

    public Map<String, Object> getAIRecommendations(Double budgetMin, Double budgetMax, Long categoryId) {
        List<MerchantDTO> allMerchants = merchantService.getAllActiveMerchants();
        List<CategoryDTO> allCategories = categoryService.getAllCategories();

        if (allMerchants.isEmpty()) {
            return buildEmptyResult();
        }

        String prompt = buildPrompt(budgetMin, budgetMax, allMerchants, allCategories, categoryId);
        
        String aiResponse = callERNIE(prompt);
        
        Map<String, Object> analysisResult = parseAIResponse(aiResponse, allMerchants);
        
        return analysisResult;
    }

    private String buildPrompt(Double budgetMin, Double budgetMax, List<MerchantDTO> merchants, 
                               List<CategoryDTO> categories, Long categoryId) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一个装修顾问专家。请根据用户的需求，从以下商家列表中推荐最合适的商家。\n\n");
        
        sb.append("用户需求：\n");
        sb.append("- 预算范围：").append(budgetMin).append("万 - ").append(budgetMax).append("万\n");
        
        if (categoryId != null) {
            Optional<CategoryDTO> cat = categories.stream().filter(c -> c.getId().equals(categoryId)).findFirst();
            if (cat.isPresent()) {
                sb.append("- 装修方式：").append(cat.get().getCategoryName()).append("\n");
            }
        }
        
        sb.append("\n商家列表：\n");
        for (int i = 0; i < merchants.size(); i++) {
            MerchantDTO m = merchants.get(i);
            sb.append(i + 1).append(". ").append(m.getMerchantName())
              .append("，评分：").append(m.getRating() != null ? m.getRating() : "暂无")
              .append("，平均接单价：").append(m.getAvgPrice() != null ? m.getAvgPrice() : "暂无").append("元")
              .append("，服务年限：").append(m.getYears() != null ? m.getYears() : 0).append("年")
              .append("，订单数：").append(m.getOrderCount() != null ? m.getOrderCount() : 0)
              .append("，简介：").append(m.getDescription() != null ? m.getDescription() : "暂无")
              .append("\n");
        }
        
        sb.append("\n请按以下JSON格式返回推荐结果（只返回JSON，不要其他内容）：\n");
        sb.append("{\n");
        sb.append("  \"recommended\": [{\"merchantIndex\": 商家序号, \"reason\": \"推荐理由\"}],\n");
        sb.append("  \"alternative\": [{\"merchantIndex\": 商家序号, \"reason\": \"备选理由\"}],\n");
        sb.append("  \"analysis\": \"简短分析用户需求和推荐原因\"\n");
        sb.append("}\n");
        
        return sb.toString();
    }

    private String callERNIE(String prompt) {
        try {
            System.out.println("API Key: " + aiConfig.getSiliconflowApiKey());
            System.out.println("Model: " + aiConfig.getModel());
            String url = aiConfig.getBaseUrl() + "/chat/completions";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", aiConfig.getModel());
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个专业的装修顾问，擅长根据用户需求推荐合适的装修服务商。请只返回JSON格式的推荐结果。");
            messages.add(systemMsg);
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("max_tokens", 1024);
            requestBody.put("temperature", 0.7);
            
            String jsonBody = JSON.toJSONString(requestBody);
            System.out.println("Request body: " + jsonBody);
            
            RequestBody body = RequestBody.create(
                jsonBody,
                MediaType.parse("application/json")
            );
            
            Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + aiConfig.getSiliconflowApiKey())
                .post(body)
                .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String respBody = response.body().string();
                    System.out.println("AI Response: " + respBody);
                    Map<String, Object> respMap = JSON.parseObject(respBody);
                    if (respMap.containsKey("choices")) {
                        List<Map<String, Object>> choices = (List<Map<String, Object>>) respMap.get("choices");
                        if (!choices.isEmpty()) {
                            Map<String, Object> choice = choices.get(0);
                            Map<String, Object> message = (Map<String, Object>) choice.get("message");
                            if (message != null && message.containsKey("content")) {
                                return (String) message.get("content");
                            }
                        }
                    }
                    if (respMap.containsKey("error")) {
                        System.out.println("AI Error: " + respMap.get("error"));
                    }
                } else {
                    System.out.println("AI Response failed: " + response);
                    if (response.body() != null) {
                        System.out.println("Error body: " + response.body().string());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return fallbackRecommend();
    }

    private String fallbackRecommend() {
        return "{\"recommended\": [], \"alternative\": [], \"analysis\": \"AI服务暂不可用，使用默认推荐\"}";
    }

    private Map<String, Object> parseAIResponse(String aiResponse, List<MerchantDTO> merchants) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            int start = aiResponse.indexOf("{");
            int end = aiResponse.lastIndexOf("}");
            if (start >= 0 && end >= 0) {
                String jsonStr = aiResponse.substring(start, end + 1);
                JSONObject json = JSON.parseObject(jsonStr);
                
                List<MerchantDTO> recommended = new ArrayList<>();
                List<MerchantDTO> alternative = new ArrayList<>();
                
                if (json.containsKey("recommended")) {
                    JSONArray recArr = json.getJSONArray("recommended");
                    for (int i = 0; i < recArr.size(); i++) {
                        JSONObject item = recArr.getJSONObject(i);
                        int idx = item.getIntValue("merchantIndex") - 1;
                        if (idx >= 0 && idx < merchants.size()) {
                            merchants.get(idx).setMatchScore((double)(100 - i * 10));
                            recommended.add(merchants.get(idx));
                        }
                    }
                }
                
                if (json.containsKey("alternative")) {
                    JSONArray altArr = json.getJSONArray("alternative");
                    for (int i = 0; i < altArr.size(); i++) {
                        JSONObject item = altArr.getJSONObject(i);
                        int idx = item.getIntValue("merchantIndex") - 1;
                        if (idx >= 0 && idx < merchants.size()) {
                            merchants.get(idx).setMatchScore((double)(80 - i * 10));
                            alternative.add(merchants.get(idx));
                        }
                    }
                }
                
                result.put("recommended", recommended);
                result.put("alternative", alternative);
                result.put("analysis", json.containsKey("analysis") ? json.getString("analysis") : "");
                
                if (recommended.isEmpty() && alternative.isEmpty()) {
                    return fallbackToRuleBased(merchants);
                }
                
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return fallbackToRuleBased(merchants);
    }

    private Map<String, Object> fallbackToRuleBased(List<MerchantDTO> merchants) {
        List<MerchantDTO> sorted = merchants.stream()
            .map(m -> {
                double score = 60;
                if (m.getRating() != null) score += m.getRating() * 8;
                if (m.getOrderCount() != null) score += Math.min(20, m.getOrderCount() / 2);
                if (m.getYears() != null) score += Math.min(10, m.getYears() * 2);
                m.setMatchScore(Math.min(100, score));
                return m;
            })
            .sorted((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()))
            .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("recommended", sorted.stream().limit(3).collect(Collectors.toList()));
        result.put("alternative", sorted.stream().skip(3).limit(5).collect(Collectors.toList()));
        result.put("analysis", "基于商家评分、订单量和服务年限的综合推荐");
        
        return result;
    }

    private Map<String, Object> buildEmptyResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("recommended", new ArrayList<>());
        result.put("alternative", new ArrayList<>());
        result.put("analysis", "暂无商家数据");
        return result;
    }
}