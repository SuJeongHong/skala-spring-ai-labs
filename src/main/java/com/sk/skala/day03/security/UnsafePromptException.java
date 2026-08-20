package com.sk.skala.day03.security;

/** SafetyAdvisor가 모델 호출 전에 요청을 차단했음을 서비스에 알린다. */
public class UnsafePromptException extends RuntimeException {
    private final String reason;

    public UnsafePromptException(String reason) {
        super("안전 정책에 의해 요청이 차단되었습니다.");
        this.reason = reason;
    }

    public String reason() {
        return reason;
    }
}
