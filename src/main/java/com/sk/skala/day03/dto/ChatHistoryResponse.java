package com.sk.skala.day03.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 한 사용자의 한 세션에 속한 대화 기록.
 *
 * <p>조회할 때도 인증 userId와 sessionId를 함께 조건으로 사용한다. 같은 sessionId를
 * 다른 사용자가 선택하더라도 대화가 섞이지 않아야 한다.
 */
@Schema(name = "Lab3ChatHistoryResponse", description = "사용자와 세션으로 격리된 대화 기록")
public record ChatHistoryResponse(
        @Schema(description = "대화 세션 ID", example = "s1")
        String sessionId,

        @Schema(description = "시간순 사용자·상담원 메시지")
        List<ChatMessageView> messages
) {
    public ChatHistoryResponse {
        messages = messages == null ? List.of() : List.copyOf(messages);
    }
}
