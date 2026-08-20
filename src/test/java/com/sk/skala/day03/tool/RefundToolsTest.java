package com.sk.skala.day03.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;

import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.audit.ToolExecutionTrace;
import com.sk.skala.day03.dto.RefundTicketView;
import com.sk.skala.day03.dto.RefundTicketView.Status;
import com.sk.skala.day03.metrics.Lab3Metrics;
import com.sk.skala.day03.security.Lab3ToolContext;
import com.sk.skala.day03.security.ToolCallBudget;
import com.sk.skala.day03.service.RefundService;

/** 환불 도구가 인증 userId로 PENDING 접수만 수행하는지 확인한다. */
@ExtendWith(MockitoExtension.class)
class RefundToolsTest {

    @Mock RefundService refunds;
    @Mock AuditLogService audit;
    @Mock Lab3Metrics metrics;

    private RefundTools tools;

    @BeforeEach
    void setUp() {
        tools = new RefundTools(refunds, new ToolExecutionRecorder(audit, metrics));
    }

    @Test
    void requestsPendingTicketWithContextUser() {
        when(refunds.request("12345", "단순 변심", "user1"))
                .thenReturn(new RefundTicketView("RF-0001", "12345", Status.PENDING, "승인 대기"));

        RefundTicketView result = tools.requestRefund("12345", "단순 변심", contextFor("user1"));

        assertThat(result.status()).isEqualTo(Status.PENDING);
        verify(refunds).request("12345", "단순 변심", "user1");
    }

    @Test
    void toolSchemaNeverLetsModelSupplyUserOrApprovalStatus() {
        ToolCallback callback = MethodToolCallbackProvider.builder()
                .toolObjects(tools).build().getToolCallbacks()[0];

        assertThat(callback.getToolDefinition().name()).isEqualTo("requestRefund");
        assertThat(callback.getToolDefinition().inputSchema())
                .contains("orderId", "reason")
                .doesNotContain("userId")
                .doesNotContain("status")
                .doesNotContain("approve")
                .doesNotContain("ToolContext");
    }

    private ToolContext contextFor(String userId) {
        return new ToolContext(Lab3ToolContext.forRequest(
                userId, "request-1", new ToolCallBudget(3, 2), new ToolExecutionTrace()));
    }
}
