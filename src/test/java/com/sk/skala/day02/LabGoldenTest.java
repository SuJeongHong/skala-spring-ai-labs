package com.sk.skala.day02;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sk.skala.day01.Day01Application;
import com.sk.skala.day02.dto.AnswerDto;
import com.sk.skala.day02.dto.IngestResult;
import com.sk.skala.day02.service.Lab2IngestService;
import com.sk.skala.day02.service.Lab2RagService;

@SpringBootTest(classes = Day01Application.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@EnabledIfSystemProperty(named = "lab2.eval", matches = "true")
public class LabGoldenTest {

    private static final Logger log = LoggerFactory.getLogger(LabGoldenTest.class);

    @Autowired
    private Lab2IngestService ingestService;

    @Autowired
    private Lab2RagService ragService;

    @Autowired
    private ObjectMapper objectMapper;

    private List<IngestResult> firstIngest;
    private List<IngestResult> secondIngest;

    @BeforeAll
    void ingestTwice() {
        firstIngest = ingestService.ingestAll();
        secondIngest = ingestService.ingestAll();
    }

    @Test
    void reingestDoesNotIncreaseChunkCounts() {
        assertThat(secondIngest).containsExactlyElementsOf(firstIngest);
    }

    @Test
    void goldenSetPassesAtLeastEightQuestions() throws IOException {
        var resource = new ClassPathResource("golden.json");
        List<Golden> goldenSet;
        try (var input = resource.getInputStream()) {
            goldenSet = objectMapper.readValue(input, new TypeReference<>() {
            });
        }

        int pass = 0;
        for (Golden golden : goldenSet) {
            AnswerDto answer = ragService.ask(golden.q());
            boolean hit = golden.must().stream()
                    .allMatch(keyword -> answer.answer().contains(keyword));
            boolean citation = golden.src() == null
                    ? answer.sources().isEmpty() && !answer.grounded()
                    : answer.sources().stream().anyMatch(source -> source.contains(golden.src()));

            if (hit && citation) {
                pass++;
            }
            else {
                log.warn("실패 질문: {}\n답변: {}\n출처: {}\n근거 사용: {}",
                        golden.q(), answer.answer(), answer.sources(), answer.grounded());
            }
        }

        log.info("골든 세트 통과: {}/{}", pass, goldenSet.size());
        assertThat(pass).isGreaterThanOrEqualTo(8);
    }

    private record Golden(String q, List<String> must, String src) {
    }
}
