package com.sk.skala.day03.security;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** 반복 유도 공격이 프롬프트가 아니라 실행 상한 코드에서 중단되는지 확인한다. */
class ToolCallBudgetTest {

    @Test
    void stopsRepeatedToolCalls() {
        ToolCallBudget budget = new ToolCallBudget(3, 2);

        budget.consume("getOrder");
        budget.consume("getOrder");

        assertThatThrownBy(() -> budget.consume("getOrder"))
                .isInstanceOf(ToolCallLimitException.class)
                .hasMessageContaining("상한");
    }

    @Test
    void stopsTotalCallsAcrossDifferentTools() {
        ToolCallBudget budget = new ToolCallBudget(2, 2);

        budget.consume("getOrder");
        budget.consume("requestRefund");

        assertThatThrownBy(() -> budget.consume("anotherTool"))
                .isInstanceOf(ToolCallLimitException.class);
    }
}
