package com.sk.skala.day02.dto;

import jakarta.validation.constraints.NotBlank;

/** POST /lab2/ask 요청 본문. */
public record AskRequest(
        @NotBlank(message = "question은 비어 있을 수 없습니다.")
        String question
) {
}
