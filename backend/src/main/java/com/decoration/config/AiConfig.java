package com.decoration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Value("${ai.provider:siliconflow}")
    private String provider;

    @Value("${ai.siliconflow.api-key:your-api-key}")
    private String siliconflowApiKey;

    @Value("${ai.siliconflow.base-url:https://api.siliconflow.cn/v1}")
    private String baseUrl;

    @Value("${ai.siliconflow.model:deepseek-ai/DeepSeek-V3}")
    private String model;

    public String getProvider() {
        return provider;
    }

    public String getSiliconflowApiKey() {
        return siliconflowApiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getModel() {
        return model;
    }
}