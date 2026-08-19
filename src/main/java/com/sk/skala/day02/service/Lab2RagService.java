package com.sk.skala.day02.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.sk.skala.day02.dto.AnswerDto;
import com.sk.skala.day02.dto.ChunkResponse;

/** 유사 문서 검색과 검색 결과에 근거한 최종 답변을 담당한다. */
@Service
@ConditionalOnProperty(name = "lab2.enabled", havingValue = "true", matchIfMissing = true)
public class Lab2RagService {

    private static final int SNIPPET_LENGTH = 120;

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final int defaultTopK;
    private final double similarityThreshold;

    public Lab2RagService(
            VectorStore vectorStore,
            @Qualifier("lab2ChatClient") ChatClient chatClient,
            @Value("${lab2.rag.top-k:4}") int defaultTopK,
            @Value("${lab2.rag.similarity-threshold:0.3}") double similarityThreshold
    ) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
        this.defaultTopK = defaultTopK;
        this.similarityThreshold = similarityThreshold;
    }

    public List<ChunkResponse> retrieve(String query, Integer requestedTopK) {
        int topK = requestedTopK == null ? defaultTopK : requestedTopK;
        return search(query, topK).stream()
                .map(document -> new ChunkResponse(
                        sourceOf(document),
                        document.getScore(),
                        snippet(document.getText(), SNIPPET_LENGTH)))
                .toList();
    }

    public AnswerDto ask(String question) {
        List<Document> documents = search(question, defaultTopK);
        if (documents.isEmpty()) {
            return AnswerDto.unknown();
        }

        String context = formatContext(documents);
        AnswerDto generated = chatClient.prompt()
                .system("""
                        너는 사내 규정 문서 QA 도우미다.
                        반드시 아래 [근거]에 명시된 내용만 사용해 한국어로 간결하게 답한다.
                        근거에 답이 명시되어 있지 않으면 "확인되지 않습니다."라고 답한다.
                        상식이나 모델의 사전 지식으로 추측하지 않는다.
                        sources에는 실제 사용한 [source] 값만 넣는다.
                        근거를 사용한 답이면 grounded는 true, 확인되지 않은 답이면 false로 둔다.
                        """
                )
                .user(user -> user
                        .text("[근거]\n{context}\n\n[질문]\n{question}")
                        .param("context", context)
                        .param("question", question))
                .call()
                .entity(AnswerDto.class);

        return normalize(generated, documents);
    }

    private List<Document> search(String query, int topK) {
        if (!StringUtils.hasText(query)) {
            throw new IllegalArgumentException("질문은 비어 있을 수 없습니다.");
        }
        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException("topK는 1 이상 20 이하여야 합니다.");
        }

        var request = SearchRequest.builder()
                .query(query.trim())
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                .build();
        return vectorStore.similaritySearch(request);
    }

    private AnswerDto normalize(AnswerDto generated, List<Document> documents) {
        if (generated == null || !StringUtils.hasText(generated.answer())
                || generated.answer().contains("확인되지")) {
            return AnswerDto.unknown();
        }

        Set<String> availableSources = documents.stream()
                .map(this::sourceOf)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        List<String> citedSources = generated.sources().stream()
                .filter(availableSources::contains)
                .distinct()
                .toList();

        // 구조화 출력에서 출처가 빠진 경우 가장 유사한 문서를 출처로 보완한다.
        if (citedSources.isEmpty()) {
            citedSources = List.of(sourceOf(documents.getFirst()));
        }

        return new AnswerDto(generated.answer(), citedSources, true);
    }

    private String formatContext(List<Document> documents) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < documents.size(); i++) {
            Document document = documents.get(i);
            context.append("[근거 ").append(i + 1).append("]\n")
                    .append("source: ").append(sourceOf(document)).append('\n')
                    .append(document.getText()).append("\n\n");
        }
        return context.toString().trim();
    }

    private String sourceOf(Document document) {
        return String.valueOf(document.getMetadata().getOrDefault("source", "unknown"));
    }

    private String snippet(String text, int maxLength) {
        String normalized = text == null ? "" : text.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "...";
    }
}
