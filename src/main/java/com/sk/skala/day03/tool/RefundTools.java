package com.sk.skala.day03.tool;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.dto.RefundTicketView;
import com.sk.skala.day03.security.Lab3ToolContext;
import com.sk.skala.day03.service.RefundService;

/** 모델은 환불을 완료하지 않고 승인 대기 티켓만 접수한다. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class RefundTools {

    private final RefundService refunds;
    private final ToolExecutionRecorder recorder;

    public RefundTools(RefundService refunds, ToolExecutionRecorder recorder) {
        this.refunds = refunds;
        this.recorder = recorder;
    }

    @Tool(
            name = "requestRefund",
            description = """
                    로그인한 사용자의 특정 주문에 대해 환불을 접수한다.
                    이 도구는 실제 환불을 실행하지 않고 PENDING 승인 티켓만 만든다.
                    주문번호와 환불 사유가 모두 확인된 경우에만 호출한다.
                    여러 주문을 한 번에 처리하지 말고 주문별로 사용자 확인을 받는다.
                    결과를 안내할 때 '환불 완료'가 아니라 '승인 대기 접수'라고 말한다.
                    """
    )
    public RefundTicketView requestRefund(
            @ToolParam(description = "환불을 접수할 주문번호. 예: 12345") String orderId,
            @ToolParam(description = "사용자가 말한 환불 사유. 예: 단순 변심") String reason,
            ToolContext context
    ) {
        String normalizedOrderId = requireText(orderId, "주문번호");
        String normalizedReason = requireText(reason, "환불 사유");
        String userId = Lab3ToolContext.requireUserId(context);

        return recorder.execute(
                "requestRefund",
                normalizedOrderId,
                "환불 요청을 승인 대기로 접수했습니다.",
                context,
                () -> refunds.request(normalizedOrderId, normalizedReason, userId));
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + "가 필요합니다.");
        }
        return value.trim();
    }
}
