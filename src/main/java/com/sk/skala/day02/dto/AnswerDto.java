package com.sk.skala.day02.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** AI가 생성한 답변과 그 답변의 근거를 함께 반환한다. */
public record AnswerDto(
        @JsonPropertyDescription("사내 문서의 근거만 사용한 한국어 답변")
        String answer,

        @JsonPropertyDescription("답변에 사용한 문서의 source 메타데이터 목록")
        List<String> sources,

        @JsonPropertyDescription("검색된 문서를 실제 근거로 사용했는지 여부")
        boolean grounded
) {
    public AnswerDto {
        answer = answer == null ? "" : answer.trim();
        sources = sources == null ? List.of() : List.copyOf(sources);
    }

    public static AnswerDto unknown() {
        return new AnswerDto("확인되지 않습니다.", List.of(), false);
    }
}
