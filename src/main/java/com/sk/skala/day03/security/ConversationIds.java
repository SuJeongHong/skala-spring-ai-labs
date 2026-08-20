package com.sk.skala.day03.security;

/** 대화 ID 생성 규칙을 한곳에 두어 모든 메모리 접근이 같은 격리 키를 사용하게 한다. */
public final class ConversationIds {

    private ConversationIds() {
    }

    public static String of(String userId, String sessionId) {
        String user = requireText(userId, "userId");
        String session = requireText(sessionId, "sessionId");
        // 길이 접두사를 사용해 user/session 문자열 안에 구분자가 있어도 충돌하지 않는다.
        return user.length() + ":" + user + ":" + session;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + "가 필요합니다.");
        }
        return value.trim();
    }
}
