/**
 * 에이전트의 결정과 행동을 추적하는 감사 로그 패키지.
 *
 * <p>한 requestId로 질문, 안전성 판정, 검색 출처, 도구명, 도구 결과, 승인 상태,
 * 처리 시간을 연결한다. API 키와 원문 개인정보는 저장하지 않고 필요한 값만
 * 마스킹한다. 특히 REFUND_REQUESTED, APPROVED, REJECTED는 별도 사건으로 남긴다.
 */
package com.sk.skala.day03.audit;
