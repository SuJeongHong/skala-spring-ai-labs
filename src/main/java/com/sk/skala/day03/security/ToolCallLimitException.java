package com.sk.skala.day03.security;

/** 모델의 반복 도구 호출을 코드 경계에서 중단할 때 사용하는 예외. */
public class ToolCallLimitException extends RuntimeException {
    public ToolCallLimitException(String message) {
        super(message);
    }
}
