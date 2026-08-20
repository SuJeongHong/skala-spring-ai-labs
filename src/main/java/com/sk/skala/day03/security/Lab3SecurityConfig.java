package com.sk.skala.day03.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import com.sk.skala.day03.config.Lab3Properties;

/**
 * 실습용 인증과 관리자 승인 경계.
 *
 * <p>상담 API는 로그인 사용자만, 승인·감사 API는 ADMIN만 접근한다. 기존 Day 1·2
 * 실습 경로는 그대로 열어 두어 이전 실습을 깨지 않는다. 운영에서는 이 메모리 계정을
 * 사내 OIDC/OAuth2 로그인으로 교체하되 Principal 기반 ToolContext 규칙은 유지한다.
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class Lab3SecurityConfig {

    @Bean
    SecurityFilterChain lab3SecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                // JSON API 실습이므로 브라우저 폼용 CSRF 토큰은 사용하지 않는다.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/lab3/admin/**").hasRole("ADMIN")
                        .requestMatchers("/lab3/**").authenticated()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/actuator/metrics/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder lab3PasswordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    UserDetailsService lab3Users(Lab3Properties properties, PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("user1")
                        .password(encoder.encode(properties.security().userPassword()))
                        .roles("USER")
                        .build(),
                User.withUsername("user2")
                        .password(encoder.encode(properties.security().userPassword()))
                        .roles("USER")
                        .build(),
                User.withUsername("admin")
                        .password(encoder.encode(properties.security().adminPassword()))
                        .roles("ADMIN")
                        .build()
        );
    }
}
