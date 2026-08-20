package com.sk.skala.day03.advisor;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.metrics.Lab3Metrics;
import com.sk.skala.day03.security.SafetyPolicy;
import com.sk.skala.day03.security.UnsafePromptException;

/** 모델·메모리·RAG보다 먼저 직접 인젝션과 권한 우회를 차단한다. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class SafetyAdvisor implements BaseAdvisor {

    private final SafetyPolicy policy;
    private final AuditLogService audit;
    private final Lab3Metrics metrics;

    public SafetyAdvisor(SafetyPolicy policy, AuditLogService audit, Lab3Metrics metrics) {
        this.policy = policy;
        this.audit = audit;
        this.metrics = metrics;
    }

    @Override
    public int getOrder() { return AdvisorOrders.SAFETY; }

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        policy.violation(request.prompt().getUserMessage().getText()).ifPresent(reason -> {
            String requestId = String.valueOf(request.context().getOrDefault(AdvisorContext.REQUEST_ID, "unknown"));
            String userId = String.valueOf(request.context().getOrDefault(AdvisorContext.USER_ID, "unknown"));
            audit.record(requestId, userId, "SAFETY", "chat", "BLOCKED", reason);
            metrics.recordSafetyBlock(reason);
            throw new UnsafePromptException(reason);
        });
        return request;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        return response;
    }
}
