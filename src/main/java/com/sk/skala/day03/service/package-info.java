/**
 * 상담 유스케이스를 연결하는 서비스 패키지.
 *
 * <p>서비스는 requestId 생성, 대화 ID 결정, ChatClient 호출, 최종 DTO 변환을
 * 조정한다. 주문 소유권 검증은 도구/저장소 경계에서 다시 강제하고, 서비스가
 * 사용자 입력의 userId를 신뢰해서는 안 된다.
 */
package com.sk.skala.day03.service;
