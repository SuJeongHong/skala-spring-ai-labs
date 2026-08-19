package com.sk.skala.day02.service;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.sk.skala.day02.dto.IngestResult;

/** 읽기 → 분할 → 메타데이터 주입 → 임베딩/저장을 담당한다. */
@Service
@ConditionalOnProperty(name = "lab2.enabled", havingValue = "true", matchIfMissing = true)
public class Lab2IngestService {

    private static final List<DocumentSpec> DOCUMENTS = List.of(
            new DocumentSpec("return-policy", "lab2-docs/return-policy.md"),
            new DocumentSpec("shipping-policy", "lab2-docs/shipping-policy.md"),
            new DocumentSpec("membership", "lab2-docs/membership.md")
    );

    private final VectorStore vectorStore;
    private final int chunkSize;
    private final int minChunkSizeChars;
    private final String documentVersion;

    public Lab2IngestService(
            VectorStore vectorStore,
            @Value("${lab2.rag.chunk-size:400}") int chunkSize,
            @Value("${lab2.rag.min-chunk-size-chars:200}") int minChunkSizeChars,
            @Value("${lab2.rag.document-version:v1}") String documentVersion
    ) {
        this.vectorStore = vectorStore;
        this.chunkSize = chunkSize;
        this.minChunkSizeChars = minChunkSizeChars;
        this.documentVersion = documentVersion;
    }

    public List<IngestResult> ingestAll() {
        return DOCUMENTS.stream()
                .map(spec -> ingest(
                        new ClassPathResource(spec.classpathLocation()),
                        spec.source(),
                        documentVersion))
                .toList();
    }

    public IngestResult ingest(Resource resource, String source, String version) {
        var reader = new TextReader(resource);
        List<Document> documents = reader.get();

        // TextReader가 source를 파일명으로 설정하므로 읽은 뒤 실습용 source로 확정한다.
        documents.forEach(document -> {
            document.getMetadata().put("source", source);
            document.getMetadata().put("version", version);
        });

        var splitter = TokenTextSplitter.builder()
                .withChunkSize(chunkSize)
                .withMinChunkSizeChars(minChunkSizeChars)
                .build();
        List<Document> chunks = splitter.apply(documents);

        if (chunks.isEmpty()) {
            throw new IllegalStateException("문서가 비어 있어 인제스트할 수 없습니다: " + source);
        }

        // 같은 source를 먼저 지워 재인제스트해도 중복 청크가 쌓이지 않게 한다.
        vectorStore.delete(new FilterExpressionBuilder().eq("source", source).build());
        vectorStore.add(chunks);

        return new IngestResult(source, chunks.size());
    }

    private record DocumentSpec(String source, String classpathLocation) {
    }
}
