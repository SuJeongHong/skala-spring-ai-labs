package com.sk.skala.day03.advisor;

/** Advisor 사이에서만 전달하는 요청 문맥 키. */
public final class AdvisorContext {
    public static final String REQUEST_ID = "lab3.requestId";
    public static final String USER_ID = "lab3.userId";
    public static final String SESSION_ID = "lab3.sessionId";
    public static final String CONVERSATION_ID = "lab3.conversationId";
    public static final String RAG_SOURCES = "lab3.ragSources";
    public static final String MODEL_STARTED_NANOS = "lab3.modelStartedNanos";

    private AdvisorContext() {
    }
}
