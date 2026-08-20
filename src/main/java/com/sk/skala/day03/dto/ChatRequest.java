package com.sk.skala.day03.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /lab3/chat} 요청.
 *
 * <p>userId를 필드로 추가하지 않는다. 사용자 권한은 HTTP 요청의 인증된 Principal에서
 * 얻어 ToolContext로 전달해야 하며, 모델이나 사용자가 주장한 ID를 신뢰하지 않는다.
 */
@Schema(name = "Lab3ChatRequest", description = "상담 에이전트 대화 요청")
public record ChatRequest(
        @Schema(description = "사용자가 만든 대화 세션 ID", example = "s1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "sessionId는 비어 있을 수 없습니다.")
        @Size(max = 100, message = "sessionId는 100자를 넘을 수 없습니다.")
        String sessionId,

        @Schema(description = "상담 질문 또는 요청", example = "제 주문 12345는 지금 어디예요?",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "message는 비어 있을 수 없습니다.")
        @Size(max = 4_000, message = "message는 4000자를 넘을 수 없습니다.")
        String message
) {
}
