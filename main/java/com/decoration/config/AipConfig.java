package com.decoration.config;

import com.baidu.aip.nlp.AipNlp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AipConfig {

    @Value("${baidu.aip.appId:your-app-id}")
    private String appId;

    @Value("${baidu.aip.apiKey:your-api-key}")
    private String apiKey;

    @Value("${baidu.aip.secretKey:your-secret-key}")
    private String secretKey;

    @Bean
    public AipNlp aipNlp() {
        return new AipNlp(appId, apiKey, secretKey);
    }
}