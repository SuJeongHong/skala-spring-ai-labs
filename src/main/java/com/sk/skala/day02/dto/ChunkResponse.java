package com.sk.skala.day02.dto;

/** 검색 결과와 유사도 점수를 눈으로 확인하기 위한 응답. */
public record ChunkResponse(
        String source,
        Double score,
        String snippet
) {
}
