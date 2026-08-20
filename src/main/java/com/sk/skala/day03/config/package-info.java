/**
 * ChatClient, 도구, 메모리, Advisor를 조립하는 설정 패키지.
 *
 * <p>Advisor 순서는 곧 실행 정책이다. 기본 순서는 Audit(0), Safety(100),
 * Memory(200), RAG(300), TokenMeter(900)로 고정한다. 차단은 메모리 저장과
 * 모델 호출보다 앞에 두고, 계측은 전체 요청의 비용을 볼 수 있도록 가장 바깥에서
 * 시작과 종료를 함께 기록한다.
 */
package com.sk.skala.day03.config;
