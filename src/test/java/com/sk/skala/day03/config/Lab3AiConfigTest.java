package com.sk.skala.day03.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;

import com.sk.skala.day01.repository.OrderRepository;
import com.sk.skala.day03.advisor.AuditAdvisor;
import com.sk.skala.day03.advisor.MemoryAdvisor;
import com.sk.skala.day03.advisor.RagAdvisor;
import com.sk.skala.day03.advisor.SafetyAdvisor;
import com.sk.skala.day03.advisor.TokenMeterAdvisor;
import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.metrics.Lab3Metrics;
import com.sk.skala.day03.service.RefundService;
import com.sk.skala.day03.tool.OrderTools;
import com.sk.skala.day03.tool.RefundTools;
import com.sk.skala.day03.tool.ToolExecutionRecorder;

/** 두 @Tool과 다섯 Advisor가 상담 전용 ChatClient에 실제 등록 가능한지 확인한다. */
class Lab3AiConfigTest {

    @Test
    void buildsDedicatedChatClientWithToolsAndAdvisors() {
        Lab3AiConfig config = new Lab3AiConfig();
        AuditAdvisor auditAdvisor = mock(AuditAdvisor.class);
        SafetyAdvisor safetyAdvisor = mock(SafetyAdvisor.class);
        MemoryAdvisor memoryAdvisor = mock(MemoryAdvisor.class);
        RagAdvisor ragAdvisor = mock(RagAdvisor.class);
        TokenMeterAdvisor tokenAdvisor = mock(TokenMeterAdvisor.class);
        var advisors = config.lab3Advisors(
                auditAdvisor, safetyAdvisor, memoryAdvisor, ragAdvisor, tokenAdvisor);

        ToolExecutionRecorder recorder = new ToolExecutionRecorder(
                mock(AuditLogService.class), mock(Lab3Metrics.class));
        OrderTools orderTools = new OrderTools(mock(OrderRepository.class), recorder);
        RefundTools refundTools = new RefundTools(mock(RefundService.class), recorder);
        Lab3Properties properties = mock(Lab3Properties.class);
        Lab3Properties.Chat chat = mock(Lab3Properties.Chat.class);
        when(properties.chat()).thenReturn(chat);
        when(chat.maxOutputTokens()).thenReturn(500);

        ChatClient client = config.lab3ChatClient(
                ChatClient.builder(mock(ChatModel.class)), advisors, orderTools, refundTools, properties);

        assertThat(client).isNotNull();
        assertThat(advisors).containsExactly(
                auditAdvisor, safetyAdvisor, memoryAdvisor, ragAdvisor, tokenAdvisor);
    }
}
