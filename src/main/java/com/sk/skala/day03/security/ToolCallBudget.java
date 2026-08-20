package com.sk.skala.day03.security;

import java.util.HashMap;
import java.util.Map;

/** 한 요청에서 전체·동일 도구 호출 횟수를 코드로 제한한다. */
public final class ToolCallBudget {

    private final int maxTotal;
    private final int maxPerTool;
    private final Map<String, Integer> callsByTool = new HashMap<>();
    private int total;

    public ToolCallBudget(int maxTotal, int maxPerTool) {
        this.maxTotal = maxTotal;
        this.maxPerTool = maxPerTool;
    }

    public synchronized void consume(String toolName) {
        int nextToolCount = callsByTool.getOrDefault(toolName, 0) + 1;
        if (total + 1 > maxTotal || nextToolCount > maxPerTool) {
            throw new ToolCallLimitException("도구 호출 상한을 초과했습니다.");
        }
        total++;
        callsByTool.put(toolName, nextToolCount);
    }
}
