package com.sk.skala.day03.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.AssertTrue;

/**
 * {@code application.yml}의 {@code lab3.*}를 타입 안전하게 읽는 설정 계약.
 *
 * <p>{@code @Value} 문자열을 여러 클래스에 흩뿌리지 않고 한곳에서 범위까지 검증한다.
 * 환경 변수의 값이 잘못되면 애플리케이션 시작 시 바로 실패하므로, 실행 중에 호출
 * 상한이나 검색 임계값이 예상과 다르게 적용되는 일을 줄일 수 있다.
 *
 * <p>Advisor 순서와 권한 격리 방식은 여기에 두지 않는다. Audit(0), Safety(100),
 * Memory(200), RAG(300), TokenMeter(900) 순서와 Principal 기반 ToolContext는
 * 사용자가 환경 변수로 해제할 수 없는 코드 정책으로 구현한다.
 */
@Validated
@ConfigurationProperties(prefix = "lab3")
public record Lab3Properties(
        @DefaultValue("true")
        boolean enabled,

        @Valid @DefaultValue
        Chat chat,

        @Valid @DefaultValue
        Tools tools,

        @Valid @DefaultValue
        Safety safety,

        @Valid @DefaultValue
        Memory memory,

        @Valid @DefaultValue
        Rag rag,

        @Valid @DefaultValue
        Approval approval,

        @Valid @DefaultValue
        Audit audit,

        @Valid @DefaultValue
        Metrics metrics,

        @Valid @DefaultValue
        Security security
) {
    /** 모델이 한 번에 생성할 수 있는 응답 크기. */
    public record Chat(
            @DefaultValue("500")
            @Min(value = 1, message = "lab3.chat.max-output-tokens는 1 이상이어야 합니다.")
            @Max(value = 4_000, message = "lab3.chat.max-output-tokens는 4000 이하여야 합니다.")
            int maxOutputTokens
    ) {
    }

    /** 도구 무한 호출과 장시간 점유를 막는 실행 예산. */
    public record Tools(
            @DefaultValue("3")
            @Min(value = 1, message = "lab3.tools.max-calls-per-request는 1 이상이어야 합니다.")
            @Max(value = 10, message = "lab3.tools.max-calls-per-request는 10 이하여야 합니다.")
            int maxCallsPerRequest,

            @DefaultValue("3s")
            Duration timeout
    ) {
    }

    /** 모델 호출 전 적용할 입력 및 반복 호출 안전 한도. */
    public record Safety(
            @DefaultValue("4000")
            @Min(value = 1, message = "lab3.safety.max-input-characters는 1 이상이어야 합니다.")
            @Max(value = 20_000, message = "lab3.safety.max-input-characters는 20000 이하여야 합니다.")
            int maxInputCharacters,

            @DefaultValue("2")
            @Min(value = 1, message = "lab3.safety.repeated-tool-call-limit는 1 이상이어야 합니다.")
            int repeatedToolCallLimit
    ) {
    }

    /** userId + sessionId로 격리되는 멀티턴 메모리 범위. */
    public record Memory(
            @DefaultValue("5")
            @Min(value = 1, message = "lab3.memory.max-turns는 1 이상이어야 합니다.")
            @Max(value = 50, message = "lab3.memory.max-turns는 50 이하여야 합니다.")
            int maxTurns,

            @DefaultValue("30m")
            Duration ttl
    ) {
    }

    /** Day 2 VectorStore에서 상담 근거를 가져올 때 사용하는 검색 설정. */
    public record Rag(
            @DefaultValue("4")
            @Min(value = 1, message = "lab3.rag.top-k는 1 이상이어야 합니다.")
            @Max(value = 20, message = "lab3.rag.top-k는 20 이하여야 합니다.")
            int topK,

            @DefaultValue("0.3")
            @DecimalMin(value = "0.0", message = "lab3.rag.similarity-threshold는 0 이상이어야 합니다.")
            @DecimalMax(value = "1.0", message = "lab3.rag.similarity-threshold는 1 이하여야 합니다.")
            double similarityThreshold
    ) {
    }

    /** 되돌리기 어려운 환불 행동에 사람의 승인을 요구하는 게이트. */
    public record Approval(
            @DefaultValue("true")
            @AssertTrue(message = "lab3.approval.refund-required는 안전상 true여야 합니다.")
            boolean refundRequired
    ) {
    }

    /** 감사 기록 활성화와 개인정보 마스킹 정책. */
    public record Audit(
            @DefaultValue("true")
            boolean enabled,

            @DefaultValue("true")
            boolean maskSensitiveData
    ) {
    }

    /** 토큰·지연·도구 호출 지표 수집 여부. */
    public record Metrics(
            @DefaultValue("true")
            boolean enabled
    ) {
    }

    /** 실습용 HTTP Basic 비밀번호. 운영에서는 외부 인증과 Secret으로 교체한다. */
    public record Security(
            @DefaultValue("lab-user-password")
            String userPassword,

            @DefaultValue("lab-admin-password")
            String adminPassword
    ) {
    }
}
