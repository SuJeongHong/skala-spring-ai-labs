package com.sk.skala.day03;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.sk.skala.day01.Day01Application;
import com.sk.skala.day03.repository.RefundTicketRepository;
import com.sk.skala.day03.service.Lab3ChatService;
import com.sk.skala.day03.tool.OrderTools;
import com.sk.skala.day03.tool.RefundTools;
import com.sk.skala.day03.web.Lab3Controller;

/** 외부 API 호출 없이 Day 3의 전체 Bean 연결과 JPA Repository 등록을 확인한다. */
@ActiveProfiles("test")
@SpringBootTest(
        classes = Day01Application.class,
        properties = {
                "lab3.enabled=true",
                "lab2.enabled=false",
                "spring.ai.vectorstore.type=none"
        }
)
class Lab3ApplicationContextTest {

    @MockitoBean ChatModel chatModel;
    @MockitoBean VectorStore vectorStore;

    @Autowired Lab3Controller controller;
    @Autowired Lab3ChatService chatService;
    @Autowired OrderTools orderTools;
    @Autowired RefundTools refundTools;
    @Autowired RefundTicketRepository refundTickets;

    @Test
    void wiresCompleteLab3Application() {
        assertThat(controller).isNotNull();
        assertThat(chatService).isNotNull();
        assertThat(orderTools).isNotNull();
        assertThat(refundTools).isNotNull();
        assertThat(refundTickets).isNotNull();
    }
}
