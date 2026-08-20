package com.sk.skala.day03.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/** 대화 기록 한 건. 도구 내부 메시지와 시스템 프롬프트는 사용자에게 노출하지 않는다. */
@Schema(name = "Lab3ChatMessageView", description = "사용자에게 공개되는 대화 기록 한 건")
public record ChatMessageView(
        @Schema(description = "발화자", example = "USER")
        Role role,

        @Schema(description = "대화 내용")
        String content,

        @Schema(description = "저장 시각")
        Instant createdAt
) {
    public enum Role {
        USER,
        ASSISTANT
    }
}
