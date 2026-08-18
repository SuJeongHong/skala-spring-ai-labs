package com.sk.skala.day01.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//OpenAI 에 요청을 할때 사용할 chatclient의 기본 설정을 만들어 springdp 등록하는 파일
//쉽게 말하면서 매번 다음 내용을 반복해서 알려주지 않아도 되도록 미리 설정하는것
// ChatClient를 애플리케이션에서 재사용할 수 있도록 설정하는 Spring 설정 클래스
@Configuration
public class Lab1AiConfig {

    // Spring AI가 자동 생성한 Builder를 주입받아
    // "summaryChatClient"라는 이름의 ChatClient Bean을 등록한다.
    @Bean //controller, service에서 이 객체를 주입받아 사용
    public ChatClient summaryChatClient(ChatClient.Builder builder) {//애플리케이션이 시작되면 다음 객체가 생성됨
        return builder
                // 모든 AI 요청에 기본적으로 적용할 역할과 응답 규칙
                .defaultSystem("""
                        너는 이커머스 주문 상담 도우미다.
                        주어진 주문 정보만 사용해 한국어 한 문장으로 요약한다.
                        추측하지 않는다.
                        정보가 부족하면 "정보가 부족합니다"라고 답한다.
                        """)
                // 개별 요청에서 별도 옵션을 주지 않았을 때 사용할 기본 옵션
                .defaultOptions(
                        ChatOptions.builder()
                                // 무작위성을 최소화해 일관된 답변을 생성한다.
                                .temperature(0.0)
                                // AI가 생성할 응답의 최대 길이를 120토큰으로 제한한다.
                                .maxTokens(120)
                                .build()
                )
                // 위 설정을 적용한 ChatClient 객체를 생성한다.
                .build();
    }
}
