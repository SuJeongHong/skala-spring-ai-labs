package com.sk.skala.day03.metrics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.metadata.Usage;

import com.sk.skala.day03.config.Lab3Properties;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

/** Actuator가 노출할 토큰·지연·도구 지표가 실제 MeterRegistry에 쌓이는지 확인한다. */
class Lab3MetricsTest {

    @Test
    void recordsToolTokenLatencyAndSafetyMetrics() {
        Lab3Properties properties = mock(Lab3Properties.class);
        Lab3Properties.Metrics metricsProperties = mock(Lab3Properties.Metrics.class);
        when(properties.metrics()).thenReturn(metricsProperties);
        when(metricsProperties.enabled()).thenReturn(true);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        Lab3Metrics metrics = new Lab3Metrics(registry, properties);

        Usage usage = mock(Usage.class);
        when(usage.getPromptTokens()).thenReturn(120);
        when(usage.getCompletionTokens()).thenReturn(30);

        metrics.recordToolCall("getOrder", "ok", Duration.ofMillis(20));
        metrics.recordSafetyBlock("prompt_injection");
        metrics.recordModel(Duration.ofMillis(100), usage);

        assertThat(registry.get("ai.tool.calls").tag("tool", "getOrder").counter().count()).isEqualTo(1);
        assertThat(registry.get("ai.safety.blocked").counter().count()).isEqualTo(1);
        assertThat(registry.get("ai.tokens").tag("type", "prompt").counter().count()).isEqualTo(120);
        assertThat(registry.get("ai.latency").tag("phase", "model").timer().count()).isEqualTo(1);
    }
}
