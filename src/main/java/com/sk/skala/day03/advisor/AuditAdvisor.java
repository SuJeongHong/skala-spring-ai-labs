package com.sk.skala.day03.advisor;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.audit.AuditLogService;

/** 요청 시작과 정상 종료를 가장 바깥에서 기록한다. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class AuditAdvisor implements BaseAdvisor {

    private final AuditLogService audit;

    public AuditAdvisor(AuditLogService audit) {
        this.audit = audit;
    }

    @Override
    public int getOrder() { return AdvisorOrders.AUDIT; }

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        audit.record(value(request, AdvisorContext.REQUEST_ID), value(request, AdvisorContext.USER_ID),
                "CHAT_REQUEST", value(request, AdvisorContext.SESSION_ID), "RECEIVED",
                request.prompt().getUserMessage().getText());
        return request;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        audit.record(value(response, AdvisorContext.REQUEST_ID), value(response, AdvisorContext.USER_ID),
                "CHAT_RESPONSE", value(response, AdvisorContext.SESSION_ID), "COMPLETED", "응답 생성 완료");
        return response;
    }

    private String value(ChatClientRequest request, String key) {
        return String.valueOf(request.context().getOrDefault(key, "unknown"));
    }

    private String value(ChatClientResponse response, String key) {
        return String.valueOf(response.context().getOrDefault(key, "unknown"));
    }
}
