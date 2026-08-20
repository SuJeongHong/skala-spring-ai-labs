package com.sk.skala.day03.advisor;

/**
 * Advisor 순서를 한곳에서 고정한다. 숫자가 작을수록 요청 바깥에서 먼저 실행된다.
 * 차단은 메모리 저장과 RAG 검색보다 앞에 있어야 악성 입력이 후속 계층에 남지 않는다.
 */
public final class AdvisorOrders {
    public static final int AUDIT = 0;
    public static final int SAFETY = 100;
    public static final int MEMORY = 200;
    public static final int RAG = 300;
    public static final int TOKEN_METER = 900;

    private AdvisorOrders() {
    }
}
