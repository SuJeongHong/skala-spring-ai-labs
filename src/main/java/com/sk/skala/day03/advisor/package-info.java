/**
 * 모든 상담 요청에 공통 적용되는 Advisor 패키지.
 *
 * <p>AuditAdvisor는 요청 전체를 추적하고, SafetyAdvisor는 직접·간접 인젝션과
 * 개인정보 요구를 차단한다. MemoryAdvisor는 userId와 sessionId가 모두 같은
 * 대화만 불러오며, RagAdvisor는 정책 문서를 근거로 붙인다. TokenMeterAdvisor는
 * 토큰, 모델 지연, 도구 호출 수를 측정한다. Call과 Stream 경로 모두 같은 정책을
 * 적용해야 스트리밍에서 감사나 차단이 빠지지 않는다.
 */
package com.sk.skala.day03.advisor;
