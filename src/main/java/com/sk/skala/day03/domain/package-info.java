/**
 * 환불 티켓과 상담 상태 같은 Day 3 도메인 모델 패키지.
 *
 * <p>환불 티켓은 PENDING에서 시작하고 ADMIN 승인에 의해서만 APPROVED 또는
 * REJECTED로 이동한다. 이미 종결된 티켓을 다시 승인할 수 없도록 상태 전이를
 * 도메인 코드에서 강제한다.
 */
package com.sk.skala.day03.domain;
