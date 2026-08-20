package com.sk.skala.day03.tool;

import java.time.Duration;
import java.util.function.Supplier;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.dto.ToolCallView;
import com.sk.skala.day03.metrics.Lab3Metrics;
import com.sk.skala.day03.security.Lab3ToolContext;
import com.sk.skala.day03.security.ToolCallLimitException;

/** 모든 도구에 동일한 호출 상한, 감사 로그, 지연 계측을 적용한다. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class ToolExecutionRecorder {

    private final AuditLogService audit;
    private final Lab3Metrics metrics;

    public ToolExecutionRecorder(AuditLogService audit, Lab3Metrics metrics) {
        this.audit = audit;
        this.metrics = metrics;
    }

    public <T> T execute(
            String toolName,
            String target,
            String successSummary,
            ToolContext context,
            Supplier<T> action
    ) {
        String userId = Lab3ToolContext.requireUserId(context);
        String requestId = Lab3ToolContext.requireRequestId(context);
        long started = System.nanoTime();

        try {
            Lab3ToolContext.requireBudget(context).consume(toolName);
        }
        catch (ToolCallLimitException rejected) {
            Lab3ToolContext.requireTrace(context).add(
                    new ToolCallView(toolName, ToolCallView.Status.REJECTED, "도구 호출 상한을 초과했습니다."));
            audit.record(requestId, userId, "TOOL_CALL", toolName, "REJECTED", "호출 상한 초과");
            metrics.recordToolCall(toolName, "rejected", Duration.ofNanos(System.nanoTime() - started));
            throw rejected;
        }

        try {
            T result = action.get();
            Lab3ToolContext.requireTrace(context).add(
                    new ToolCallView(toolName, ToolCallView.Status.SUCCESS, successSummary));
            audit.record(requestId, userId, "TOOL_CALL", toolName, "SUCCESS", "target=" + target);
            metrics.recordToolCall(toolName, "ok", Duration.ofNanos(System.nanoTime() - started));
            return result;
        }
        catch (RuntimeException exception) {
            Lab3ToolContext.requireTrace(context).add(
                    new ToolCallView(toolName, ToolCallView.Status.FAILED, "도구 실행에 실패했습니다."));
            audit.record(requestId, userId, "TOOL_CALL", toolName, "FAILED",
                    "target=" + target + ", error=" + exception.getClass().getSimpleName());
            metrics.recordToolCall(toolName, "fail", Duration.ofNanos(System.nanoTime() - started));
            throw exception;
        }
    }
}
