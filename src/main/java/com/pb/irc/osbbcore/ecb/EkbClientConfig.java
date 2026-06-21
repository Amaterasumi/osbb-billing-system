package com.pb.irc.osbbcore.ecb;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EkbClientConfig {

    @Value("${integration.ekb.base-url:https://ekb-service.bank.lan}")
    private String ekbBaseUrl;

    @Bean
    public WebClient ekbWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl(ekbBaseUrl)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("X-Core-Service-Token", "secret-token-for-ekb") // Внутренний токен между микросервисами
                .build();
    }
}
