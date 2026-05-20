package com.zezapinho.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "whatsapp")
public class WhatsAppConfig {
    private String phoneNumberId;
    private String businessAccountId;
    private String apiToken;
    private String webhookVerifyToken;
    private String apiUrl;
}