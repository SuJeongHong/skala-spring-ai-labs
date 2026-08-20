package com.sk.skala.day03.web;

import java.security.Principal;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sk.skala.day03.dto.ChatHistoryResponse;
import com.sk.skala.day03.dto.ChatRequest;
import com.sk.skala.day03.dto.ChatResponse;
import com.sk.skala.day03.service.Lab3ChatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/** Day 3 상담 에이전트 API. 로그인 사용자는 Principal에서만 읽는다. */
@Validated
@RestController
@RequestMapping("/lab3")
@Tag(name = "Day3 실습 · 상담 에이전트")
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class Lab3Controller {

    private final Lab3ChatService chatService;

    public Lab3Controller(Lab3ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    @Operation(summary = "RAG와 도구를 사용하는 멀티턴 상담")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request, Principal principal) {
        return chatService.chat(principal.getName(), request);
    }

    @GetMapping("/chat/history")
    @Operation(summary = "현재 사용자의 세션 대화 기록")
    public ChatHistoryResponse history(
            @RequestParam @NotBlank String sessionId,
            Principal principal
    ) {
        return chatService.history(principal.getName(), sessionId);
    }
}
