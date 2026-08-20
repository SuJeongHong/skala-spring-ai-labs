package com.sk.skala.day03.advisor;

import java.time.Duration;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.metrics.Lab3Metrics;

/** 모델 구간의 토큰과 지연시간을 마지막 Advisor에서 측정한다. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class TokenMeterAdvisor implements BaseAdvisor {

    private final Lab3Metrics metrics;

    public TokenMeterAdvisor(Lab3Metrics metrics) {
        this.metrics = metrics;
    }

    @Override
    public int getOrder() { return AdvisorOrders.TOKEN_METER; }

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        return request.mutate().context(AdvisorContext.MODEL_STARTED_NANOS, System.nanoTime()).build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        Object startedValue = response.context().get(AdvisorContext.MODEL_STARTED_NANOS);
        long started = startedValue instanceof Number number ? number.longValue() : System.nanoTime();
        Usage usage = response.chatResponse() == null ? null : response.chatResponse().getMetadata().getUsage();
        metrics.recordModel(Duration.ofNanos(System.nanoTime() - started), usage);
        return response;
    }
}
