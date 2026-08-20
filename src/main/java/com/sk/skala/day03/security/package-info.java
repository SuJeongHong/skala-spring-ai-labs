/**
 * 도구 권한 격리와 승인 게이트 패키지.
 *
 * <p>ToolContext는 인증된 userId를 모델 바깥에서 주입한다. 주문 조회는 반드시
 * {@code orderId + ownerId} 조건으로 수행해 다른 사용자의 주문을 숨긴다. 환불은
 * 접수와 실행을 분리하며, 실제 실행 경로는 ADMIN 권한과 감사 로그를 요구한다.
 */
package com.sk.skala.day03.security;
