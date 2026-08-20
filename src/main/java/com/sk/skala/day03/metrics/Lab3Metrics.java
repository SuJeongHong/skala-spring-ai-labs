package com.sk.skala.day03.metrics;

import java.time.Duration;

import org.springframework.ai.chat.metadata.Usage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.config.Lab3Properties;

import io.micrometer.core.instrument.MeterRegistry;

/** Actuator에서 확인할 수 있는 Day 3 저카디널리티 지표 모음. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class Lab3Metrics {

    private final MeterRegistry registry;
    private final Lab3Properties properties;

    public Lab3Metrics(MeterRegistry registry, Lab3Properties properties) {
        this.registry = registry;
        this.properties = properties;
    }

    public void recordToolCall(String tool, String result, Duration duration) {
        if (!properties.metrics().enabled()) return;
        registry.counter("ai.tool.calls", "tool", tool, "result", result).increment();
        registry.timer("ai.latency", "phase", "tool", "tool", tool).record(duration);
    }

    public void recordSafetyBlock(String reason) {
        if (!properties.metrics().enabled()) return;
        registry.counter("ai.safety.blocked", "reason", reason).increment();
    }

    public void recordModel(Duration duration, Usage usage) {
        if (!properties.metrics().enabled()) return;
        registry.timer("ai.latency", "phase", "model").record(duration);
        if (usage != null) {
            incrementTokens("prompt", usage.getPromptTokens());
            incrementTokens("completion", usage.getCompletionTokens());
        }
    }

    private void incrementTokens(String type, Integer amount) {
        if (amount != null && amount > 0) {
            registry.counter("ai.tokens", "type", type, "feature", "chat").increment(amount);
        }
    }
}
