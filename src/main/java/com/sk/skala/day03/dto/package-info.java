/**
 * Day 3 API 및 도구 경계의 DTO 패키지.
 *
 * <p>요청 DTO에는 의도적으로 userId가 없다. 사용자는 sessionId와 질문만 보내고,
 * 서버는 로그인 Principal에서 userId를 얻는다. 응답 DTO에도 ownerId, 주소, 결제정보
 * 같은 내부·개인정보를 넣지 않는다. 이 DTO 경계 자체가 데이터 유출 방지 장치다.
 */
package com.sk.skala.day03.dto;
