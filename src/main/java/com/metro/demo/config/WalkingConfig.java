package com.metro.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WalkingConfig {

    @Bean
    public WebClient walkingClient() {
        return WebClient.builder()
                .baseUrl("https://routing.openstreetmap.de")
                .defaultHeader(HttpHeaders.USER_AGENT, "tatu-do-metro/0.1 (matheusbiz070207@gmail.com)")
                .build();
    }
}
