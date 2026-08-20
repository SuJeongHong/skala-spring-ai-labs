package com.sk.skala.day03.tool;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.sk.skala.day01.domain.Order;
import com.sk.skala.day01.repository.OrderRepository;
import com.sk.skala.day01.service.OrderNotFoundException;
import com.sk.skala.day03.dto.OrderView;
import com.sk.skala.day03.security.Lab3ToolContext;

/**
 * 상담 모델이 사용할 수 있는 주문 도구 모음.
 *
 * <p>현재는 조회 한 가지만 제공한다. 모델은 이 클래스의 Java 코드를 보는 것이 아니라
 * {@link Tool}과 {@link ToolParam}의 설명만 보고 호출 여부와 인자를 결정하므로,
 * 설명에는 "언제 사용하는지"와 "무엇을 하지 않는지"를 함께 적는다.
 */
@Component
@Transactional(readOnly = true)
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class OrderTools {

    private final OrderRepository orders;
    private final ToolExecutionRecorder recorder;

    public OrderTools(OrderRepository orders, ToolExecutionRecorder recorder) {
        this.orders = orders;
        this.recorder = recorder;
    }

    /**
     * 로그인한 사용자의 주문 상태를 조회한다.
     *
     * <p>중요한 권한 경계는 세 번째 줄의 저장소 호출이다. {@code orderId}만 모델이
     * 만들고 {@code userId}는 ToolContext에서 가져오며, 두 조건을 하나의 쿼리로
     * 확인한다. 조회 후 Java에서 소유자를 비교하는 방식은 사용하지 않는다.
     */
    @Tool(
            name = "getOrder",
            description = """
                    로그인한 사용자의 주문 상태를 조회한다.
                    사용자가 주문번호를 말하거나 '내 주문', '배송 상태', '지금 어디'처럼
                    특정 주문의 현재 상태를 물을 때만 사용한다.
                    주문번호가 없으면 추측하지 말고 먼저 사용자에게 주문번호를 질문한다.
                    이 도구는 조회만 하며 주문 취소나 환불을 실행하지 않는다.
                    """
    )
    public OrderView getOrder(
            @ToolParam(description = "조회할 주문번호. 예: 12345")
            String orderId,
            ToolContext context
    ) {
        String normalizedOrderId = requireOrderId(orderId);
        String userId = Lab3ToolContext.requireUserId(context);

        return recorder.execute("getOrder", normalizedOrderId, "주문 상태를 확인했습니다.", context, () -> {
            Order order = orders.findByIdAndOwnerId(normalizedOrderId, userId)
                    // 없는 주문과 남의 주문을 같은 결과로 처리해 주문 존재 여부도 숨긴다.
                    .orElseThrow(() -> new OrderNotFoundException(normalizedOrderId));

            // ownerId·원가·주소가 없는 최소 DTO만 모델에 돌려준다.
            return OrderView.from(order);
        });
    }

    private String requireOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("조회할 주문번호가 필요합니다.");
        }
        return orderId.trim();
    }
}
