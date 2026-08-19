package com.sk.skala.day02.dto;

/** 문서 하나를 몇 개의 청크로 저장했는지 반환한다. */
public record IngestResult(
        String source,
        int chunks
) {
}
