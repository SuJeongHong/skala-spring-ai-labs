package com.sk.skala.day03.advisor;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** 순서를 바꾸면 안전성·메모리 동작이 달라지므로 숫자를 회귀 테스트로 고정한다. */
class AdvisorOrderTest {

    @Test
    void followsAuditSafetyMemoryRagMeterOrder() {
        assertThat(new int[] {
                AdvisorOrders.AUDIT,
                AdvisorOrders.SAFETY,
                AdvisorOrders.MEMORY,
                AdvisorOrders.RAG,
                AdvisorOrders.TOKEN_METER
        }).containsExactly(0, 100, 200, 300, 900).isSorted();
    }
}
