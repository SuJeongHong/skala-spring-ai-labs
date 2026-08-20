/**
 * 상담 에이전트 계측 패키지.
 *
 * <p>Actuator/Micrometer에 토큰, 전체·구간별 지연, 도구 호출 성공/실패,
 * 안전 차단, 승인 대기 수를 기록한다. feature, tool, result처럼 개수가 제한된
 * 태그만 사용하고 userId, sessionId, requestId는 메트릭 태그로 사용하지 않는다.
 */
package com.sk.skala.day03.metrics;
