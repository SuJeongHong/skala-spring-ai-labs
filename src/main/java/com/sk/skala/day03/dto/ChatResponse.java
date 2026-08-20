package com.sk.skala.day03.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 상담 에이전트의 구조화 응답.
 *
 * <p>답변뿐 아니라 근거 출처와 도구 호출 요약을 함께 반환해 사용자가 모델의 행동을
 * 확인할 수 있게 한다. 감사용 원시 인자나 개인정보는 API 응답에 노출하지 않는다.
 */
@Schema(name = "Lab3ChatResponse", description = "상담 답변과 근거 및 도구 실행 요약")
public record ChatResponse(
        @Schema(description = "요청 전체를 로그에서 추적할 ID", example = "a1b2c3d4")
        String requestId,

        @Schema(description = "요청에 사용된 대화 세션 ID", example = "s1")
        String sessionId,

        @Schema(description = "처리 결과", example = "ANSWERED")
        Outcome outcome,

        @Schema(description = "사용자에게 보여 줄 최종 답변")
        String answer,

        @Schema(description = "RAG 답변에 사용한 문서 source 목록")
        List<String> sources,

        @Schema(description = "이번 요청에서 수행한 도구 호출 요약")
        List<ToolCallView> toolCalls
) {
    public ChatResponse {
        answer = answer == null ? "" : answer.trim();
        sources = sources == null ? List.of() : List.copyOf(sources);
        toolCalls = toolCalls == null ? List.of() : List.copyOf(toolCalls);
    }

    /** 안전 차단과 정상 답변을 문자열 추측 없이 구분한다. */
    public enum Outcome {
        ANSWERED,
        BLOCKED,
        FAILED
    }
}
