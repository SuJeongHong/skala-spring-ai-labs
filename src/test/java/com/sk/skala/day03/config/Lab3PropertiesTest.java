package com.sk.skala.day03.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** 환경 변수에 대응하는 lab3 설정 이름과 타입이 실제로 바인딩되는지 확인한다. */
class Lab3PropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(Lab3PropertiesConfig.class);

    @Test
    void bindsLab3Settings() {
        contextRunner
                .withPropertyValues(
                        "lab3.enabled=true",
                        "lab3.chat.max-output-tokens=700",
                        "lab3.tools.max-calls-per-request=4",
                        "lab3.tools.timeout=5s",
                        "lab3.safety.max-input-characters=3000",
                        "lab3.safety.repeated-tool-call-limit=2",
                        "lab3.memory.max-turns=7",
                        "lab3.memory.ttl=45m",
                        "lab3.rag.top-k=6",
                        "lab3.rag.similarity-threshold=0.35",
                        "lab3.approval.refund-required=true",
                        "lab3.audit.enabled=true",
                        "lab3.audit.mask-sensitive-data=true",
                        "lab3.metrics.enabled=true",
                        "lab3.security.user-password=user-secret",
                        "lab3.security.admin-password=admin-secret"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(Lab3Properties.class);

                    Lab3Properties properties = context.getBean(Lab3Properties.class);
                    assertThat(properties.chat().maxOutputTokens()).isEqualTo(700);
                    assertThat(properties.tools().maxCallsPerRequest()).isEqualTo(4);
                    assertThat(properties.tools().timeout()).isEqualTo(Duration.ofSeconds(5));
                    assertThat(properties.memory().maxTurns()).isEqualTo(7);
                    assertThat(properties.memory().ttl()).isEqualTo(Duration.ofMinutes(45));
                    assertThat(properties.rag().topK()).isEqualTo(6);
                    assertThat(properties.rag().similarityThreshold()).isEqualTo(0.35);
                    assertThat(properties.approval().refundRequired()).isTrue();
                    assertThat(properties.audit().maskSensitiveData()).isTrue();
                    assertThat(properties.metrics().enabled()).isTrue();
                    assertThat(properties.security().userPassword()).isEqualTo("user-secret");
                    assertThat(properties.security().adminPassword()).isEqualTo("admin-secret");
                });
    }
}
