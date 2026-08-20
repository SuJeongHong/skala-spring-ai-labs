package com.sk.skala.day03.advisor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.service.ConversationMemoryStore;

/** 안전 검사를 통과한 요청만 userId + sessionId 대화에 저장하고 이전 턴을 붙인다. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class MemoryAdvisor implements BaseAdvisor {

    private final ConversationMemoryStore memory;

    public MemoryAdvisor(ConversationMemoryStore memory) {
        this.memory = memory;
    }

    @Override
    public int getOrder() { return AdvisorOrders.MEMORY; }

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        String conversationId = required(request.context().get(AdvisorContext.CONVERSATION_ID));
        List<Message> messages = new ArrayList<>();

        // 시스템 지시는 항상 첫 위치에 유지하고, 이전 대화 뒤에 현재 질문을 붙인다.
        request.prompt().getInstructions().stream()
                .filter(SystemMessage.class::isInstance)
                .forEach(messages::add);
        messages.addAll(memory.messages(conversationId));
        request.prompt().getInstructions().stream()
                .filter(message -> !(message instanceof SystemMessage))
                .forEach(messages::add);

        String currentQuestion = request.prompt().getUserMessage().getText();
        memory.addUser(conversationId, currentQuestion);
        return request.mutate().prompt(request.prompt().mutate().messages(messages).build()).build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        if (response.chatResponse() != null && response.chatResponse().getResult() != null) {
            String conversationId = required(response.context().get(AdvisorContext.CONVERSATION_ID));
            memory.addAssistant(conversationId, response.chatResponse().getResult().getOutput().getText());
        }
        return response;
    }

    private String required(Object value) {
        if (value == null || value.toString().isBlank()) {
            throw new IllegalStateException("대화 ID가 없습니다.");
        }
        return value.toString();
    }
}
