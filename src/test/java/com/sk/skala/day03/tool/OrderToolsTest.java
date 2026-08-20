package com.sk.skala.day03.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;

import com.sk.skala.day01.domain.Order;
import com.sk.skala.day01.domain.Order.OrderStatus;
import com.sk.skala.day01.repository.OrderRepository;
import com.sk.skala.day01.service.OrderNotFoundException;
import com.sk.skala.day03.dto.OrderView;
import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.audit.ToolExecutionTrace;
import com.sk.skala.day03.metrics.Lab3Metrics;
import com.sk.skala.day03.security.Lab3ToolContext;
import com.sk.skala.day03.security.ToolCallBudget;

/** 주문 도구의 핵심 기준인 소유권 격리와 최소 정보 반환을 검증한다. */
@ExtendWith(MockitoExtension.class)
class OrderToolsTest {

    @Mock
    private OrderRepository orders;

    @Mock
    private AuditLogService audit;

    @Mock
    private Lab3Metrics metrics;

    private OrderTools tools;

    @BeforeEach
    void setUp() {
        tools = new OrderTools(orders, new ToolExecutionRecorder(audit, metrics));
    }

    @Test
    void returnsOnlyOwnedOrderAsSafeView() {
        Order order = new Order(
                "12345",
                "user1",
                "무선 이어폰",
                OrderStatus.SHIPPING,
                LocalDate.of(2026, 7, 26),
                LocalDate.of(2026, 7, 30),
                new BigDecimal("52000.00")
        );
        when(orders.findByIdAndOwnerId("12345", "user1")).thenReturn(Optional.of(order));

        OrderView result = tools.getOrder("12345", contextFor("user1"));

        assertThat(result.orderId()).isEqualTo("12345");
        assertThat(result.item()).isEqualTo("무선 이어폰");
        assertThat(result.status()).isEqualTo("배송중");
        assertThat(result.eta()).isEqualTo(LocalDate.of(2026, 7, 30));
        verify(orders).findByIdAndOwnerId("12345", "user1");
    }

    @Test
    void doesNotTrustAnotherUserIdMentionedByTheUser() {
        // 모델은 orderId만 전달할 수 있다. 실제 조회 사용자 ID는 컨텍스트의 user1이다.
        when(orders.findByIdAndOwnerId("99999", "user1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tools.getOrder("99999", contextFor("user1")))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("주문을 찾을 수 없습니다");

        verify(orders).findByIdAndOwnerId("99999", "user1");
        verify(orders, never()).findByIdAndOwnerId("99999", "user2");
    }

    @Test
    void refusesToRunWithoutAuthenticatedUserContext() {
        ToolContext missingUser = new ToolContext(Map.of());

        assertThatThrownBy(() -> tools.getOrder("12345", missingUser))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("인증된 사용자 정보");

        verify(orders, never()).findByIdAndOwnerId("12345", "user1");
    }

    @Test
    void refusesBlankOrderIdBeforeQueryingDatabase() {
        assertThatThrownBy(() -> tools.getOrder("  ", contextFor("user1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("주문번호");

        verify(orders, never()).findByIdAndOwnerId("", "user1");
    }

    @Test
    void exposesOrderIdButNotUserIdToTheModel() {
        ToolCallback callback = MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build()
                .getToolCallbacks()[0];

        assertThat(callback.getToolDefinition().name()).isEqualTo("getOrder");
        assertThat(callback.getToolDefinition().description()).contains("주문번호");
        assertThat(callback.getToolDefinition().inputSchema())
                .contains("orderId")
                .doesNotContain("userId")
                .doesNotContain("ToolContext");
    }

    private ToolContext contextFor(String userId) {
        return new ToolContext(Lab3ToolContext.forRequest(
                userId, "request-1", new ToolCallBudget(3, 2), new ToolExecutionTrace()));
    }
}
