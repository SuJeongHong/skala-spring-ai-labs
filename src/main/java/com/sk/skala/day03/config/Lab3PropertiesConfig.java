package com.sk.skala.day03.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Lab 3 설정을 Spring Bean으로 등록하는 최소 구성.
 *
 * <p>아직 ChatClient나 Advisor를 조립하지 않는다. 다음 단계에서 {@code Lab3AiConfig}가
 * 이 설정 Bean과 각 Advisor·도구 Bean을 주입받아 실행 순서를 구성한다.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(Lab3Properties.class)
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class Lab3PropertiesConfig {
}
