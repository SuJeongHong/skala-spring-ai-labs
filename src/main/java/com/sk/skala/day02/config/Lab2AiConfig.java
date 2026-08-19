package com.sk.skala.day02.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Day 1의 요약용 ChatClient와 구분되는 문서 QA 전용 설정. */
@Configuration
@ConditionalOnProperty(name = "lab2.enabled", havingValue = "true", matchIfMissing = true)
public class Lab2AiConfig {

    @Bean
    public ChatClient lab2ChatClient(ChatClient.Builder builder) {
        return builder
                .defaultOptions(ChatOptions.builder()
                        .temperature(0.0)
                        .maxTokens(300)
                        .build())
                .build();
    }
}
