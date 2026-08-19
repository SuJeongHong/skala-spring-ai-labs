package com.sk.skala.day02.web;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.sk.skala.day02.dto.AnswerDto;
import com.sk.skala.day02.dto.AskRequest;
import com.sk.skala.day02.dto.ChunkResponse;
import com.sk.skala.day02.dto.IngestResult;
import com.sk.skala.day02.service.Lab2IngestService;
import com.sk.skala.day02.service.Lab2RagService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Day 2 문서 QA API. */
@Validated
@RestController
@RequestMapping("/lab2")
@Tag(name = "Day2 실습 · 문서 Q&A")
@ConditionalOnProperty(name = "lab2.enabled", havingValue = "true", matchIfMissing = true)
public class Lab2Controller {

    private final Lab2IngestService ingestService;
    private final Lab2RagService ragService;

    public Lab2Controller(Lab2IngestService ingestService, Lab2RagService ragService) {
        this.ingestService = ingestService;
        this.ragService = ragService;
    }

    @PostMapping("/ingest")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "정책 문서 3종 인제스트", description = "기존 source 청크를 삭제한 뒤 다시 저장한다.")
    public List<IngestResult> ingest() {
        return ingestService.ingestAll();
    }

    @GetMapping("/retrieve")
    @Operation(summary = "유사 문서 검색", description = "답변 생성 전에 검색된 근거와 유사도 점수를 확인한다.")
    public List<ChunkResponse> retrieve(
            @RequestParam String q,
            @RequestParam(required = false) Integer topK
    ) {
        return ragService.retrieve(q, topK);
    }

    @PostMapping("/ask")
    @Operation(summary = "근거 기반 질문 답변")
    public AnswerDto ask(@Valid @RequestBody AskRequest request) {
        return ragService.ask(request.question());
    }
}
