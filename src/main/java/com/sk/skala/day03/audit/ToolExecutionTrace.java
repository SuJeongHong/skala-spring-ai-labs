package com.sk.skala.day03.audit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.sk.skala.day03.dto.ToolCallView;

/** 요청 하나에서 실행된 도구 결과를 최종 ChatResponse로 전달하는 요청 범위 추적기. */
public final class ToolExecutionTrace {

    private final List<ToolCallView> calls = new CopyOnWriteArrayList<>();

    public void add(ToolCallView call) {
        calls.add(call);
    }

    public List<ToolCallView> snapshot() {
        return List.copyOf(calls);
    }
}
