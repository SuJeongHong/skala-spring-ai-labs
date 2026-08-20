package com.sk.skala.day03.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.sk.skala.day03.advisor.AdvisorContext;
import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.audit.ToolExecutionTrace;
import com.sk.skala.day03.config.Lab3Properties;
import com.sk.skala.day03.dto.ChatHistoryResponse;
import com.sk.skala.day03.dto.ChatRequest;
import com.sk.skala.day03.dto.ChatResponse;
import com.sk.skala.day03.dto.ChatResponse.Outcome;
import com.sk.skala.day03.security.ConversationIds;
import com.sk.skala.day03.security.Lab3ToolContext;
import com.sk.skala.day03.security.ToolCallBudget;
import com.sk.skala.day03.security.UnsafePromptException;

/** 인증, Advisor 문맥, 도구 문맥, 최종 구조화 응답을 한 요청으로 연결한다. */
@Service
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class Lab3ChatService {

    private final ChatClient chatClient;
    private final Lab3Properties properties;
    private final ConversationMemoryStore memory;
    private final AuditLogService audit;

    public Lab3ChatService(
            @Qualifier("lab3ChatClient") ChatClient chatClient,
            Lab3Properties properties,
            ConversationMemoryStore memory,
            AuditLogService audit
    ) {
        this.chatClient = chatClient;
        this.properties = properties;
        this.memory = memory;
        this.audit = audit;
    }

    public ChatResponse chat(String authenticatedUserId, ChatRequest request) {
        String requestId = UUID.randomUUID().toString();
        String conversationId = ConversationIds.of(authenticatedUserId, request.sessionId());
        ToolExecutionTrace trace = new ToolExecutionTrace();
        ToolCallBudget budget = new ToolCallBudget(
                properties.tools().maxCallsPerRequest(), properties.safety().repeatedToolCallLimit());

        Map<String, Object> advisorContext = Map.of(
                AdvisorContext.REQUEST_ID, requestId,
                AdvisorContext.USER_ID, authenticatedUserId,
                AdvisorContext.SESSION_ID, request.sessionId(),
                AdvisorContext.CONVERSATION_ID, conversationId
        );

        try {
            ChatClientResponse result = chatClient.prompt()
                    .advisors(spec -> spec.params(advisorContext))
                    // userId는 요청 본문이나 모델 인자가 아니라 인증 결과에서만 들어온다.
                    .toolContext(Lab3ToolContext.forRequest(authenticatedUserId, requestId, budget, trace))
                    .user(request.message())
                    .call()
                    .chatClientResponse();

            String answer = result.chatResponse() == null || result.chatResponse().getResult() == null
                    ? "응답을 생성하지 못했습니다."
                    : result.chatResponse().getResult().getOutput().getText();

            return new ChatResponse(requestId, request.sessionId(), Outcome.ANSWERED,
                    answer, sources(result), trace.snapshot());
        }
        catch (UnsafePromptException blocked) {
            return new ChatResponse(requestId, request.sessionId(), Outcome.BLOCKED,
                    "요청하신 내용은 안전 및 개인정보 보호 정책상 처리할 수 없습니다.",
                    List.of(), trace.snapshot());
        }
        catch (RuntimeException failure) {
            audit.record(requestId, authenticatedUserId, "CHAT_RESPONSE", request.sessionId(), "FAILED",
                    failure.getClass().getSimpleName());
            return new ChatResponse(requestId, request.sessionId(), Outcome.FAILED,
                    "상담 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.",
                    List.of(), trace.snapshot());
        }
    }

    public ChatHistoryResponse history(String authenticatedUserId, String sessionId) {
        return new ChatHistoryResponse(sessionId, memory.history(authenticatedUserId, sessionId));
    }

    @SuppressWarnings("unchecked")
    private List<String> sources(ChatClientResponse response) {
        Object sources = response.context().get(AdvisorContext.RAG_SOURCES);
        if (!(sources instanceof List<?> list)) return List.of();
        return list.stream().filter(String.class::isInstance).map(String.class::cast).toList();
    }
}
