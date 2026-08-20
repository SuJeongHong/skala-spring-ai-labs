package com.sk.skala.day03.dto;

import java.time.LocalDate;

import com.sk.skala.day01.domain.Order;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 주문 조회 도구가 모델에 돌려주는 최소 정보.
 *
 * <p>ownerId, 원가, 주소 같은 내부 필드는 애초에 DTO에 넣지 않는다. 이 DTO로 변환하기
 * 전에 저장소에서 {@code orderId + ToolContext.userId} 소유권 검증이 끝나야 한다.
 */
@Schema(name = "Lab3OrderView", description = "상담에 필요한 최소 주문 정보")
public record OrderView(
        @Schema(description = "주문번호", example = "12345")
        String orderId,

        @Schema(description = "상품명", example = "무선 이어폰")
        String item,

        @Schema(description = "주문 상태", example = "배송중")
        String status,

        @Schema(description = "도착 예정일", example = "2026-08-22")
        LocalDate eta
) {
    /** 권한 검증을 마친 Order만 이 변환 메서드에 전달한다. */
    public static OrderView from(Order order) {
        return new OrderView(order.getId(), order.getItem(), order.getStatus().label(), order.getEta());
    }
}
