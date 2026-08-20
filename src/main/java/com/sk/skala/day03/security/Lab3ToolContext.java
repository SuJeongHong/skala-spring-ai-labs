package com.sk.skala.day03.security;

import java.util.Map;

import org.springframework.ai.chat.model.ToolContext;

import com.sk.skala.day03.audit.ToolExecutionTrace;

/**
 * 모델이 만들 수 없는 서버 전용 도구 컨텍스트.
 *
 * <p>사용자 ID를 {@code @ToolParam}으로 받으면 사용자가 "user2로 조회해"라고 말해
 * 다른 사람의 권한을 주입할 수 있다. 따라서 HTTP 계층이 인증된 Principal의 이름으로
 * 이 컨텍스트를 만들고, 도구는 여기에서만 사용자 ID를 꺼낸다.
 */
public final class Lab3ToolContext {

    /** ChatClient와 모든 Day 3 도구가 함께 사용하는 고정 키. */
    public static final String USER_ID = "userId";
    public static final String REQUEST_ID = "requestId";
    public static final String CALL_BUDGET = "toolCallBudget";
    public static final String EXECUTION_TRACE = "toolExecutionTrace";

    private Lab3ToolContext() {
    }

    /**
     * 추후 {@code POST /lab3/chat}에서 {@code prompt.toolContext(...)}에 전달할 값이다.
     * 빈 사용자 ID를 미리 거절해 권한 없는 도구 실행을 막는다.
     */
    public static Map<String, Object> forUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("인증된 사용자 ID가 필요합니다.");
        }
        return Map.of(USER_ID, userId.trim());
    }

    /** 상담 API가 요청마다 새 예산과 추적기를 넣어 만든다. */
    public static Map<String, Object> forRequest(
            String userId,
            String requestId,
            ToolCallBudget budget,
            ToolExecutionTrace trace
    ) {
        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("requestId가 필요합니다.");
        }
        return Map.of(
                USER_ID, requireText(userId, "인증된 사용자 ID"),
                REQUEST_ID, requestId,
                CALL_BUDGET, budget,
                EXECUTION_TRACE, trace
        );
    }

    /** 도구 실행 시 서버가 주입한 사용자 ID를 읽는다. */
    public static String requireUserId(ToolContext context) {
        if (context == null) {
            throw new IllegalStateException("도구 실행 컨텍스트가 없습니다.");
        }

        Object value = context.getContext().get(USER_ID);
        if (!(value instanceof String userId) || userId.isBlank()) {
            throw new IllegalStateException("도구 실행에 인증된 사용자 정보가 없습니다.");
        }
        return userId;
    }

    public static String requireRequestId(ToolContext context) {
        return require(context, REQUEST_ID, String.class);
    }

    public static ToolCallBudget requireBudget(ToolContext context) {
        return require(context, CALL_BUDGET, ToolCallBudget.class);
    }

    public static ToolExecutionTrace requireTrace(ToolContext context) {
        return require(context, EXECUTION_TRACE, ToolExecutionTrace.class);
    }

    private static <T> T require(ToolContext context, String key, Class<T> type) {
        if (context == null || !type.isInstance(context.getContext().get(key))) {
            throw new IllegalStateException("도구 실행 컨텍스트가 올바르지 않습니다: " + key);
        }
        return type.cast(context.getContext().get(key));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + "가 필요합니다.");
        }
        return value.trim();
    }
}
