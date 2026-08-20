package com.sk.skala.day03.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 사용자에게 공개해도 되는 도구 실행 요약.
 *
 * <p>도구 원시 인자에는 주문번호 외 개인정보가 섞일 수 있으므로 그대로 반환하지 않고,
 * 도구명·결과 상태·안전한 설명만 제공한다. 상세 인자는 마스킹 후 감사 로그에 남긴다.
 */
@Schema(name = "Lab3ToolCallView", description = "도구 실행 결과의 공개용 요약")
public record ToolCallView(
        @Schema(description = "호출한 도구 이름", example = "getOrder")
        String tool,

        @Schema(description = "도구 실행 결과", example = "SUCCESS")
        Status status,

        @Schema(description = "개인정보를 제거한 결과 설명", example = "주문 상태를 확인했습니다.")
        String summary
) {
    public enum Status {
        SUCCESS,
        FAILED,
        REJECTED
    }
}
