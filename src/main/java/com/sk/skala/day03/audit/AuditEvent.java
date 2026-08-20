package com.sk.skala.day03.audit;

import java.time.Instant;

/** requestId로 상담 요청의 처음부터 끝까지 연결되는 구조화 감사 사건. */
public record AuditEvent(
        Instant timestamp,
        String requestId,
        String userId,
        String action,
        String target,
        String result,
        String details
) {
}
