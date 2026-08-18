package com.sk.skala.day01.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * SummaryResponse
 */
public record SummaryResponse(

        @Schema(description = "주문번호", example = "12345")
        String orderId,

        @Schema(
                description = "AI가 생성한 주문 요약",
                example = "무선 이어폰이 배송 중이며 7월 30일 도착 예정입니다."
        )
        String summary
) {
}
